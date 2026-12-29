package com.example.demo;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import com.example.demo.databaseconfig.ChatDatabaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.models.ChatMessage;
import com.example.demo.models.ChatRoom;
import com.example.demo.tags.TagCatalogService;
import com.example.demo.models.User;
import lombok.RequiredArgsConstructor;

/** 集中處理聊天室的有效期限、發言與歷史查詢規則。 */
@Service
@RequiredArgsConstructor
public class ChatRoomService {
    private final ChatDatabaseFacade db;
    private final Clock clock;
    private final TagCatalogService catalog;
    // 鎖只協調目前的 JVM，多個後端實例不會共用。
    private final Object[] locks = Stream.generate(Object::new).limit(128).toArray(Object[]::new);

    /** 同一房間固定使用同一把鎖。鎖數量固定，雜湊碰撞時不同房間也會依序執行。 */
    private Object lock(String id) {
        return locks[Math.floorMod(id.hashCode(), locks.length)];
    }

    /** 計算往前 24 小時的界線。剛好落在界線上的房間仍有效。 */
    private LocalDateTime cutoff() {
        return cutoff(clock.instant());
    }

    private LocalDateTime cutoff(Instant now) {
        return LocalDateTime.ofInstant(now.minus(Duration.ofHours(24)), clock.getZone());
    }

    /** 在排程實際清除前就拒絕存取過期房間，與房間不存在時同樣回傳 404。 */
    private void requireRoom(String id) {
        if (!db.active(id, cutoff())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    /** 保留原有時間欄位，另提供由伺服器計算的閒置分鐘數，避免瀏覽器時區影響顯示。 */
    public record RoomSummary(String id, String name, LocalDateTime lastActiveAt, long idleMinutes, List<String> tagIds) {}

    /** 只列出尚未過期的房間，瀏覽清單不會延長房間壽命。 */
    public List<RoomSummary> getRoomList() {
        var now = clock.instant();
        return db.list(cutoff(now), false).stream().map(room -> {
            var last = room.getLastActiveAt();
            var idle = Duration.between(last.atZone(clock.getZone()).toInstant(), now);
            return new RoomSummary(room.getId(), room.getName(), last, Math.max(0, idle.toMinutes()), room.getTagIds());
        }).toList();
    }

    /** 建立時就設定活躍時間，使從未發言的房間也能到期。 */
    public ChatRoom createRoom(String roomName, List<String> tagIds) {
        return db.createRoom(new ChatRoom(UUID.randomUUID().toString(), roomName, catalog.requireApproved(tagIds), LocalDateTime.now(clock)));
    }

    /** hasMore 表示沿本次查詢方向仍有下一頁，呼叫端以末筆 ID 繼續。 */
    public record MessagePage(List<ChatMessage> messages, boolean hasMore) {}
    private static final int PAGE_SIZE = 50;

    /** 首次或往前查詢時由新到舊回傳，斷線補訊時由舊到新回傳。 */
    public MessagePage history(String roomId, String before, String after) {
        requireRoom(roomId);
        // 多取一筆判斷後面是否還有資料，省去計算總筆數的查詢。
        var rows = db.page(roomId, before, after, PAGE_SIZE + 1);
        boolean more = rows.size() > PAGE_SIZE;
        return new MessagePage(more ? rows.subList(0, PAGE_SIZE) : rows, more);
    }

    /** 保留舊版 API 的陣列格式，僅傳回最新一頁。 */
    public List<ChatMessage> getChatRoomRecord(String roomId) {
        return history(roomId, null, null).messages();
    }

    /** 在同一把鎖內驗證房間與寫入，避免清理排程在兩者之間刪除房間。 */
    public ChatMessage post(String id, User sender, String content) {
        if (content == null || content.isBlank()) throw new IllegalArgumentException("Empty message");
        synchronized (lock(id)) {
            requireRoom(id);
            // 對齊 MongoDB 日期的毫秒精度，讓即時廣播與歷史紀錄使用相同時間。
            var now = LocalDateTime.now(clock).truncatedTo(java.time.temporal.ChronoUnit.MILLIS);
            return db.post(new ChatMessage(null, sender.uuid(), sender.name(), id, content, now));
        }
    }

    /** 先找出候選房間，取得鎖後再檢查活躍時間，避免誤刪剛收到訊息的房間。 */
    void removeExpired() {
        for (ChatRoom room : db.list(cutoff(), true)) {
            String id = room.getId();
            synchronized (lock(id)) {
                db.deleteIfExpired(id, cutoff());
            }
        }
    }
}
