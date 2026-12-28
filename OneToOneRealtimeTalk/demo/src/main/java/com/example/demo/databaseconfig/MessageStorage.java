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

@RequiredArgsConstructor
class MessageStorage {
    private final MongoTemplate mongo;

    ChatMessage save(ChatMessage message) {
        return mongo.insert(message);
    }

    // Resolve the cursor in this room so clients never round or convert the stored timestamp.
    List<ChatMessage> page(String room, String before, String after, int limit) {
        if (before != null && after != null) throw invalidCursor();
        boolean forward = after != null;
        String cursor = forward ? after : before;
        Criteria filter = Criteria.where("roomId").is(room);
        if (cursor != null && !(forward && cursor.equals("start"))) {
            if (!ObjectId.isValid(cursor)) throw invalidCursor();
            ObjectId key = new ObjectId(cursor);
            var anchor = mongo.findOne(Query.query(Criteria.where("roomId").is(room).and("_id").is(key)),
                    ChatMessage.class);
            if (anchor == null) throw invalidCursor();
            var time = anchor.timestamp();
            filter.orOperator(
                    forward ? Criteria.where("timestamp").gt(time) : Criteria.where("timestamp").lt(time),
                    Criteria.where("timestamp").is(time).andOperator(
                            forward ? Criteria.where("_id").gt(key) : Criteria.where("_id").lt(key)));
        }
        var direction = forward ? Sort.Direction.ASC : Sort.Direction.DESC;
        return mongo.find(Query.query(filter).with(Sort.by(direction, "timestamp", "_id")).limit(limit),
                ChatMessage.class);
    }

    private ResponseStatusException invalidCursor() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid room cursor");
    }

    void deleteRoomHistory(String room) {
        mongo.remove(Query.query(Criteria.where("roomId").is(room)), ChatMessage.class);
        String legacy = "chat_messages_" + room;
        if (mongo.collectionExists(legacy)) mongo.dropCollection(legacy);
    }
}
