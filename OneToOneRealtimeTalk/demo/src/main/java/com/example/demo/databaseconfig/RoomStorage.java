package com.example.demo.databaseconfig;

import com.example.demo.models.ChatRoom;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;

@RequiredArgsConstructor
class RoomStorage {
    private final MongoTemplate mongo;

    ChatRoom create(ChatRoom room) {
        return mongo.insert(room);
    }

    List<ChatRoom> list(LocalDateTime cutoff, boolean expired) {
        Criteria time = Criteria.where("lastActiveAt");
        return mongo.find(Query.query(expired ? time.lt(cutoff) : time.gte(cutoff)), ChatRoom.class);
    }

    boolean active(String id, LocalDateTime cutoff) {
        return mongo.exists(Query.query(Criteria.where("id").is(id).and("lastActiveAt").gte(cutoff)), ChatRoom.class);
    }

    void touch(String id, LocalDateTime time) {
        mongo.updateFirst(Query.query(Criteria.where("id").is(id)), new Update().max("lastActiveAt", time), ChatRoom.class);
    }

    private Query expired(String id, LocalDateTime cutoff) {
        return Query.query(Criteria.where("id").is(id).and("lastActiveAt").lt(cutoff));
    }

    boolean expiredNow(String id, LocalDateTime cutoff) {
        return mongo.exists(expired(id, cutoff), ChatRoom.class);
    }

    void remove(String id, LocalDateTime cutoff) {
        mongo.remove(expired(id, cutoff), ChatRoom.class);
    }
}
