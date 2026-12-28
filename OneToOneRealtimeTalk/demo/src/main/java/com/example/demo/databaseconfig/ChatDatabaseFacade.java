package com.example.demo.databaseconfig;

import com.example.demo.models.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

/** 資料存取的統一入口。各集合的查詢細節由同一套件內的儲存類別負責。 */
@Component
public class ChatDatabaseFacade {
    private final RoomStorage rooms;
    private final MessageStorage messages;
    private final UserStorage users;

    public ChatDatabaseFacade(MongoTemplate mongo) {
        rooms = new RoomStorage(mongo);
        messages = new MessageStorage(mongo);
        users = new UserStorage(mongo);
    }

    /** 寫入匿名角色及資料庫清理期限，不保存連線憑證。 */
    public void createUser(User user, Instant deadline) {
        users.create(user, deadline);
    }

    /** 一次傳入需續期及移除的角色，減少逐一往返資料庫的成本。 */
    public void maintainUsers(List<String> live, List<String> gone, Instant deadline) {
        users.maintain(live, gone, deadline);
    }

    /** 保存房間的初始狀態。 */
    public ChatRoom createRoom(ChatRoom room) {
        return rooms.create(room);
    }

    /** 依同一條時間界線選出有效或過期的房間。 */
    public List<ChatRoom> list(LocalDateTime cutoff, boolean expired) {
        return rooms.list(cutoff, expired);
    }

    /** 以房間識別碼與時間界線一起確認房間是否可讀寫。 */
    public boolean active(String id, LocalDateTime cutoff) {
        return rooms.active(id, cutoff);
    }

    /** 將方向、游標與查詢上限交給訊息儲存層。 */
    public List<ChatMessage> page(String id, String before, String after, int limit) {
        return messages.page(id, before, after, limit);
    }

    /** 先存訊息再更新房間活躍時間。兩筆寫入各自執行，第二步失敗時第一步不會自動回滾。 */
    public ChatMessage post(ChatMessage message) {
        var saved = messages.save(message);
        rooms.touch(saved.roomId(), saved.timestamp());
        return saved;
    }

    /** 重新確認過期後先清除訊息再刪房間，清理中斷時下次仍可找到房間重試。 */
    public void deleteIfExpired(String id, LocalDateTime cutoff) {
        if (!rooms.expiredNow(id, cutoff)) return;
        messages.deleteRoomHistory(id);
        rooms.remove(id, cutoff);
    }
}
