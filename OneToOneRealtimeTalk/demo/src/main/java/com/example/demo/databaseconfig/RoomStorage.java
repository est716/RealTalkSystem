package com.example.demo.databaseconfig;

import com.example.demo.models.ChatRoom;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;

/** 管理 chat_rooms 的建立、活躍時間與過期條件。 */
@RequiredArgsConstructor
class RoomStorage {
    private final MongoTemplate mongo;

    /** 只允許新增，避免相同識別碼覆寫已存在的房間。 */
    ChatRoom create(ChatRoom room) {
        return mongo.insert(room);
    }

    /** 過期查詢採嚴格小於，有效查詢包含界線本身。 */
    List<ChatRoom> list(LocalDateTime cutoff, boolean expired) {
        Criteria time = Criteria.where("lastActiveAt");
        return mongo.find(Query.query(expired ? time.lt(cutoff) : time.gte(cutoff)), ChatRoom.class);
    }

    /** 只檢查符合條件的房間是否存在，無須載入整份文件。 */
    boolean active(String id, LocalDateTime cutoff) {
        return mongo.exists(Query.query(Criteria.where("id").is(id).and("lastActiveAt").gte(cutoff)), ChatRoom.class);
    }

    /** 使用 MongoDB 的最大值更新，避免較晚完成的舊訊息把活躍時間往回推。 */
    void touch(String id, LocalDateTime time) {
        mongo.updateFirst(Query.query(Criteria.where("id").is(id)), new Update().max("lastActiveAt", time), ChatRoom.class);
    }

    /** 限定房間與截止時間，讓檢查和刪除共用同一組條件。 */
    private Query expired(String id, LocalDateTime cutoff) {
        return Query.query(Criteria.where("id").is(id).and("lastActiveAt").lt(cutoff));
    }

    /** 清理歷史前確認房間仍符合過期條件。 */
    boolean expiredNow(String id, LocalDateTime cutoff) {
        return mongo.exists(expired(id, cutoff), ChatRoom.class);
    }

    /** 刪除時再次套用期限條件，保留已恢復活躍的房間。 */
    void remove(String id, LocalDateTime cutoff) {
        mongo.remove(expired(id, cutoff), ChatRoom.class);
    }
}
