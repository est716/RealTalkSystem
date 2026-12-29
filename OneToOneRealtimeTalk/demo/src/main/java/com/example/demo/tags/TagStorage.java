package com.example.demo.tags;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import static org.springframework.data.domain.Sort.Direction.ASC;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.core.FindAndModifyOptions.options;

@Repository
@RequiredArgsConstructor
class TagStorage {
    private final MongoTemplate mongo;

    void init() {
        mongo.indexOps(Tag.class).createIndex(new Index().on("nameKey", ASC).unique());
    }

    List<Tag> list() {
        return mongo.findAll(Tag.class);
    }

    boolean exists(String key) {
        return mongo.exists(query(where("nameKey").is(key)), Tag.class);
    }

    long count(List<String> ids) {
        return mongo.count(query(where("id").in(ids)), Tag.class);
    }

    /** 重啟或重試發布時沿用原 ID，既有房間的標籤引用不受影響。 */
    Tag publish(String key, String name, Instant time) {
        return mongo.findAndModify(query(where("nameKey").is(key)),
                new Update().setOnInsert("_id", UUID.randomUUID().toString())
                        .setOnInsert("displayName", name).setOnInsert("approvedAt", time),
                options().upsert(true).returnNew(true), Tag.class);
    }
}
