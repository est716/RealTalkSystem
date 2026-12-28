package com.example.demo.databaseconfig;

import com.example.demo.models.User;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;

@RequiredArgsConstructor
class UserStorage {
    private final MongoTemplate mongo;

    void create(User user, Instant deadline) {
        mongo.upsert(Query.query(Criteria.where("uuid").is(user.uuid())),
                Update.update("name", user.name()).set("expiresAt", deadline), User.class);
    }

    void maintain(List<String> live, List<String> gone, Instant deadline) {
        if (!live.isEmpty()) mongo.updateMulti(Query.query(Criteria.where("uuid").in(live)),
                Update.update("expiresAt", deadline), User.class);
        if (!gone.isEmpty()) mongo.remove(Query.query(Criteria.where("uuid").in(gone)), User.class);
    }
}
