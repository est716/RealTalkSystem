package com.example.demo;

import java.time.Clock;
import java.util.ArrayList;
import com.example.demo.databaseconfig.ChatDatabaseFacade;
import com.example.demo.models.User;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** 管理單一伺服器內的匿名角色與連線。公開 UUID 僅用於辨識，私密憑證才可授權。 */
@Service
public class RoleSessionRegistry {
    /** 建立角色時才回傳私密憑證，聊天廣播只包含公開識別資料。 */
    public record CreatedRole(String uuid, String name, String token) {}
    /** 連線期間 deadline 為空；等待連線時 connection 為空。 */
    private record Session(User role, String connection, Instant deadline) {}

    private final Clock clock;
    private final ChatDatabaseFacade db;
    // 兩張表以同一把鎖維護，分別供 HTTP 憑證查詢及 STOMP 連線反查。
    private final Map<String, Session> tokens = new HashMap<>();
    private final Map<String, String> connections = new HashMap<>();

    public RoleSessionRegistry(Clock clock, ChatDatabaseFacade db) {
        this.db = db;
        this.clock = clock;
    }

    /** 允許同名角色，分別產生公開識別碼與私密憑證，只將角色資料寫入資料庫。 */
    public CreatedRole create(String name) {
        if (name == null || name.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        User role = new User(UUID.randomUUID().toString(), name);
        String token = UUID.randomUUID().toString();
        db.createUser(role, clock.instant().plusSeconds(120));
        synchronized (this) {
            tokens.put(token, detached(role));
        }
        return new CreatedRole(role.uuid(), name, token);
    }

    /** 新角色與剛斷線的角色都有 60 秒可建立連線，讓重新整理能沿用原身分。 */
    private Session detached(User role) {
        return new Session(role, null, clock.instant().plusSeconds(60));
    }

    /** 驗證 HTTP 請求，不因讀取資料而延長斷線寬限期。 */
    public synchronized User authenticate(String header) {
        return require(tokenOf(header)).role();
    }

    /** 只接受 Bearer 格式，缺少標頭與格式錯誤都回傳相同錯誤。 */
    private String tokenOf(String header) {
        if (header == null || !header.startsWith("Bearer ")) throw unauthorized();
        return header.substring(7);
    }

    /** 每次使用都即時檢查期限，避免排程尚未執行時接受過期憑證。 */
    private Session require(String token) {
        Session session = tokens.get(token);
        if (session == null || expired(session)) throw unauthorized();
        return session;
    }

    /** 已連線的角色沒有寬限期限，未連線角色在期限當下即失效。 */
    private boolean expired(Session session) {
        return session.deadline() != null && !clock.instant().isBefore(session.deadline());
    }

    /** 統一回傳 401，避免透露憑證是否曾存在。 */
    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    /** 同一角色只保留最新連線的發言權，移除舊連線對應後才綁定新連線。 */
    public synchronized void connect(String header, String id) {
        String token = tokenOf(header);
        Session session = require(token);
        if (connections.containsKey(id)) throw unauthorized();
        connections.remove(session.connection());
        connections.put(id, token);
        tokens.put(token, new Session(session.role(), id, null));
    }

    /** 從伺服器持有的連線對應找出發送者。 */
    public synchronized User sender(String id) {
        return require(connections.get(id)).role();
    }

    /** 只有仍綁定的連線才會進入寬限期，延遲到達的舊斷線事件不影響新連線。 */
    public synchronized void disconnect(String id) {
        String token = connections.remove(id);
        if (token != null) tokens.put(token, detached(tokens.get(token).role()));
    }

    /** 每輪整理過期角色，並替尚有效的角色延長資料庫保留期限。 */
    @Scheduled(fixedDelay = 30000)
    void purge() {
        var live = new ArrayList<String>();
        var gone = new ArrayList<String>();
        synchronized (this) {
            tokens.values().removeIf(session -> {
                boolean expired = expired(session);
                (expired ? gone : live).add(session.role().uuid());
                return expired;
            });
        }
        // 離開同步區塊後才操作資料庫。程序異常停止時，資料庫仍可透過 TTL 清理。
        db.maintainUsers(live, gone, clock.instant().plusSeconds(120));
    }
}
