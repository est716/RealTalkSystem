package com.example.demo.databaseconfig;

import com.example.demo.models.ChatMessage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** 所有房間共用訊息集合，歷史查詢與刪除都必須限定房間。 */
@RequiredArgsConstructor
class MessageStorage {
    private final MongoTemplate mongo;

    /** 新增訊息並取得資料庫產生的識別碼，供廣播和歷史分頁共用。 */
    ChatMessage save(ChatMessage message) {
        return mongo.insert(message);
    }

    /** 以訊息識別碼找到同房間的時間錨點，前端不必轉換時間或處理精度差異。 */
    List<ChatMessage> page(String room, String before, String after, int limit) {
        if (before != null && after != null) throw invalidCursor();
        boolean forward = after != null;
        String cursor = forward ? after : before;
        Criteria filter = Criteria.where("roomId").is(room);
        // 空房斷線時沒有最後一筆識別碼，after=start 會從最早的訊息開始補回。
        if (cursor != null && !(forward && cursor.equals("start"))) {
            if (!ObjectId.isValid(cursor)) throw invalidCursor();
            ObjectId key = new ObjectId(cursor);
            var anchor = mongo.findOne(Query.query(Criteria.where("roomId").is(room).and("_id").is(key)),
                    ChatMessage.class);
            if (anchor == null) throw invalidCursor();
            var time = anchor.timestamp();
            // 先比較時間，同毫秒再比較 _id。使用嚴格不等式讓相鄰兩頁不包含同一個錨點。
            filter.orOperator(
                    forward ? Criteria.where("timestamp").gt(time) : Criteria.where("timestamp").lt(time),
                    Criteria.where("timestamp").is(time).andOperator(
                            forward ? Criteria.where("_id").gt(key) : Criteria.where("_id").lt(key)));
        }
        // 補訊從最早缺漏處往後查，往上捲動則從最接近游標的舊訊息往前查。
        var direction = forward ? Sort.Direction.ASC : Sort.Direction.DESC;
        return mongo.find(Query.query(filter).with(Sort.by(direction, "timestamp", "_id")).limit(limit),
                ChatMessage.class);
    }

    /** 無效格式與其他房間的識別碼都回傳 400，避免透露其他房間的訊息。 */
    private ResponseStatusException invalidCursor() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid room cursor");
    }

    /** 清除共用集合內該房間的訊息，並移除可能仍保留的舊集合。 */
    void deleteRoomHistory(String room) {
        mongo.remove(Query.query(Criteria.where("roomId").is(room)), ChatMessage.class);
        String legacy = "chat_messages_" + room;
        if (mongo.collectionExists(legacy)) mongo.dropCollection(legacy);
    }
}
