package com.example.demo.databaseconfig;

import com.example.demo.models.ChatMessage;
import com.mongodb.client.model.IndexOptions;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "chat.schema.enabled", matchIfMissing = true)
@Component
public class ChatSchema {
    private static final Pattern LEGACY = Pattern.compile("chat_messages_([0-9a-f-]{36})");

    public ChatSchema(MongoTemplate mongo) {
        mongo.getCollection("users").createIndex(new Document("expiresAt", 1),
                new IndexOptions().expireAfter(0L, TimeUnit.SECONDS));
        var target = mongo.getCollectionName(ChatMessage.class);
        mongo.getCollection(target).createIndex(new Document("roomId", 1).append("timestamp", -1).append("_id", -1),
                new IndexOptions().name("room_history"));
        for (String name : mongo.getCollectionNames()) {
            var match = LEGACY.matcher(name);
            if (!match.matches()) continue;
            // Keep the original collection until expiry. Replaying after a restart is safe.
            mongo.getCollection(name).aggregate(List.of(
                    new Document("$match", new Document("roomId", match.group(1))),
                    new Document("$merge", new Document("into", target).append("on", "_id")
                            .append("whenMatched", "keepExisting").append("whenNotMatched", "insert"))
            )).toCollection();
        }
    }
}
