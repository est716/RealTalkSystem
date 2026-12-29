package com.example.demo;

import com.example.demo.databaseconfig.ChatDatabaseFacade;
import com.example.demo.databaseconfig.ChatSchemaInitializer;
import com.example.demo.models.ChatMessage;
import com.example.demo.models.User;
import com.mongodb.client.MongoClients;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

/** 使用獨立的本機 MongoDB 測試資料庫，驗證移轉、游標分頁、房間隔離與角色清理。 */
class MessageHistoryIntegrationTest {
    /** 模擬建立房間後立即查詢第一頁，空房必須回傳空陣列且沒有下一頁。 */
    @Test
    @EnabledIfEnvironmentVariable(named = "SPRING_DATA_MONGODB_URI", matches = "mongodb://127[.]0[.]0[.]1:27017/.*")
    void newlyCreatedRoomReturnsEmptyFirstPage() throws Exception {
        try (var client = MongoClients.create("mongodb://127.0.0.1:27017")) {
            var db = client.getDatabase("test_" + UUID.randomUUID());
            try {
                var mongo = new MongoTemplate(client, db.getName());
                var tags = new com.example.demo.tags.TagFixture(mongo);
                var facade = new ChatDatabaseFacade(mongo);
                var service = new ChatRoomService(facade, Clock.systemDefaultZone(), tags.catalog);
                var mvc = MockMvcBuilders.standaloneSetup(new RoomController(service)).build();
                var room = service.createRoom("新聊天室", tags.ids);
                mvc.perform(get("/api/rooms/{roomId}/messages", room.getId()))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.messages").isArray())
                        .andExpect(jsonPath("$.messages").isEmpty())
                        .andExpect(jsonPath("$.hasMore").value(false));
            } finally {
                db.drop();
            }
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "SPRING_DATA_MONGODB_URI", matches = "mongodb://127[.]0[.]0[.]1:27017/.*")
    void legacyMigrationTiesBothDirectionsAndRoomIsolation() {
        try (var client = MongoClients.create("mongodb://127.0.0.1:27017")) {
            var db = client.getDatabase("test_" + UUID.randomUUID());
            try {
                var mongo = new MongoTemplate(client, db.getName());
                var tags = new com.example.demo.tags.TagFixture(mongo);
                var facade = new ChatDatabaseFacade(mongo);
                var clock = Clock.fixed(Instant.now(), ZoneOffset.UTC);
                var service = new ChatRoomService(facade, clock, tags.catalog);
                var room = service.createRoom("legacy", tags.ids).getId();
                var other = service.createRoom("other", tags.ids).getId();
                var user = new User(UUID.randomUUID().toString(), "tester");
                var ids = new ArrayList<String>();
                var time = LocalDateTime.now(clock);
                // 讓 121 筆訊息共用時間戳記，強制分頁跨越同一毫秒的資料。
                for (int i = 0; i < 121; i++) {
                    var msg = new ChatMessage(null, user.uuid(), user.name(), room, "m" + i, time);
                    ids.add(mongo.insert(msg, "chat_messages_" + room).id());
                }
                // 連續執行兩次移轉，模擬重啟後再次掃描舊集合。
                new ChatSchemaInitializer(mongo);
                new ChatSchemaInitializer(mongo);
                assertEquals(121, db.getCollection("chat_messages").countDocuments());
                var latest = service.history(room, null, null);
                assertTrue(latest.hasMore());
                assertEquals(ids.reversed().subList(0, 50), latest.messages().stream().map(ChatMessage::id).toList());
                // 雙向逐頁走完整份紀錄，比對所有 ID 與順序，避免只比筆數漏掉重複資料。
                for (boolean forward : List.of(true, false)) {
                    var result = new ArrayList<String>();
                    String cursor = forward ? "start" : null;
                    while (true) {
                        var page = service.history(room, forward ? null : cursor, forward ? cursor : null);
                        result.addAll(page.messages().stream().map(ChatMessage::id).toList());
                        if (!page.hasMore()) break;
                        cursor = result.getLast();
                        assertTrue(result.size() <= ids.size());
                    }
                    assertEquals(forward ? ids : ids.reversed(), result);
                }
                assertThrows(ResponseStatusException.class, () -> service.history(other, ids.getFirst(), null));
                assertThrows(ResponseStatusException.class, () -> service.history(room, "bad", null));
                assertThrows(ResponseStatusException.class, () -> service.history(room, ids.getFirst(), ids.getLast()));
                // 只讓另一個房間續期，確認刪除舊房間時不會清空整個共用集合。
                var future = new ChatRoomService(facade, Clock.offset(clock, Duration.ofHours(20)), tags.catalog);
                future.post(other, user, "keep");
                new ChatRoomService(facade, Clock.offset(clock, Duration.ofHours(25)), tags.catalog).removeExpired();
                assertFalse(mongo.collectionExists("chat_messages_" + room));
                assertEquals(1, db.getCollection("chat_messages").countDocuments());
                assertEquals("keep", future.getChatRoomRecord(other).getFirst().content());

                facade.createUser(user, clock.instant().plusSeconds(120));
                var stored = db.getCollection("users").find().first();
                assertEquals(user.uuid(), stored.getString("_id"));
                assertFalse(stored.containsKey("token"));
                facade.maintainUsers(List.of(), List.of(user.uuid()), clock.instant());
                assertEquals(0, db.getCollection("users").countDocuments());
            } finally {
                // 只刪除本次測試以隨機名稱建立的資料庫。
                db.drop();
            }
        }
    }
}
