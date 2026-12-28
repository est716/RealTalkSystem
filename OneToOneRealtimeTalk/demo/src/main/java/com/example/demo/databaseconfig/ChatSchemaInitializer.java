package com.example.demo.databaseconfig;

import com.example.demo.models.ChatMessage;
import com.mongodb.client.model.IndexOptions;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

/** 啟動時建立索引並匯入舊版歷史紀錄。可透過 chat.schema.enabled 停用這段初始化。 */
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "chat.schema.enabled", matchIfMissing = true)
@Component
public class ChatSchemaInitializer {
    // 僅掃描舊版依房間分開存放的集合，排除目前共用的 chat_messages。
    private static final Pattern LEGACY = Pattern.compile("chat_messages_([0-9a-f-]{36})");

    public ChatSchemaInitializer(MongoTemplate mongo) {
        // 使用文件本身的 expiresAt 作為到期時間，實際刪除由 MongoDB 背景工作執行。
        mongo.getCollection("users").createIndex(new Document("expiresAt", 1),
                new IndexOptions().expireAfter(0L, TimeUnit.SECONDS));
        var target = mongo.getCollectionName(ChatMessage.class);
        // 索引欄位順序須與 ChatMessage 的複合索引及分頁排序一致。
        mongo.getCollection(target).createIndex(new Document("roomId", 1).append("timestamp", -1).append("_id", -1),
                new IndexOptions().name("room_history"));
        for (String name : mongo.getCollectionNames()) {
            var match = LEGACY.matcher(name);
            if (!match.matches()) continue;
            // 只匯入房間與集合名稱相符的訊息。重啟時保留目標集合的同 ID 文件，原集合留到房間過期。
            mongo.getCollection(name).aggregate(List.of(
                    new Document("$match", new Document("roomId", match.group(1))),
                    new Document("$merge", new Document("into", target).append("on", "_id")
                            .append("whenMatched", "keepExisting").append("whenNotMatched", "insert"))
            )).toCollection();
        }
    }
}
