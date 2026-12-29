package com.example.demo;

import java.time.*;
import com.example.demo.databaseconfig.ChatDatabaseFacade;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.server.ResponseStatusException;
import com.example.demo.models.User;
import com.mongodb.client.MongoClients;

import static org.junit.jupiter.api.Assertions.*;

/** 以不同時鐘讀寫同一份測試資料，驗證只有有效發言會延長房間壽命。 */
class RoomLifecycleIntegrationTest {
    @Test
    @EnabledIfEnvironmentVariable(named = "SPRING_DATA_MONGODB_URI", matches = "mongodb://127[.]0[.]0[.]1:27017/.*")
    void onlyMessagesExtendLifetimeAndCleanupRemovesHistory() {
        try (var client = MongoClients.create("mongodb://127.0.0.1:27017")) {
            var db = client.getDatabase("test_" + UUID.randomUUID());
            try {
                var mongo = new MongoTemplate(client, db.getName());
                var tags = new com.example.demo.tags.TagFixture(mongo);
                var store = new ChatDatabaseFacade(mongo);
                var start = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
                var rooms = new ChatRoomService(store, start, tags.catalog);
                var idle = rooms.createRoom("idle", tags.ids);
                var active = rooms.createRoom("active", tags.ids);
                var user = new User("id", "name");
                var later = new ChatRoomService(store, Clock.offset(start, Duration.ofSeconds(2)), tags.catalog);
                later.post(active.getId(), user, "hello");
                later.getChatRoomRecord(idle.getId());
                assertThrows(IllegalArgumentException.class, () -> later.post(idle.getId(), user, " "));
                var lobby = new ChatRoomService(store, Clock.offset(start, Duration.ofHours(21)), tags.catalog);
                assertEquals(1260, lobby.getRoomList().stream()
                        .filter(room -> room.id().equals(idle.getId())).findFirst().orElseThrow().idleMinutes());
                // 剛好滿 24 小時仍保留；再過一秒，只有從未發言的房間到期。
                var boundary = new ChatRoomService(store, Clock.offset(start, Duration.ofDays(1)), tags.catalog);
                boundary.removeExpired();
                assertEquals(2, boundary.getRoomList().size());
                var expired = new ChatRoomService(store, Clock.offset(start, Duration.ofSeconds(86401)), tags.catalog);
                assertThrows(ResponseStatusException.class, () -> expired.post(idle.getId(), user, "late"));
                expired.removeExpired();
                assertEquals(1, expired.getRoomList().size());
                assertEquals(1, expired.getChatRoomRecord(active.getId()).size());
                // 閒置 29 小時時，先確認清單已隱藏房間，再驗證排程實際刪除資料。
                var overdue = new ChatRoomService(store, Clock.offset(start, Duration.ofHours(29).plusSeconds(2)), tags.catalog);
                assertTrue(overdue.getRoomList().isEmpty());
                new RoomExpirationScheduler(overdue).run();
                assertEquals(0, db.getCollection("chat_rooms").countDocuments());
                assertEquals(0, db.getCollection("chat_messages").countDocuments());
            } finally {
                db.drop();
            }
        }
    }
}
