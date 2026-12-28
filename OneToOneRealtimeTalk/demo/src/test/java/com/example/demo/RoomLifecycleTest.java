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

class RoomLifecycleTest {
    @Test
    @EnabledIfEnvironmentVariable(named = "SPRING_DATA_MONGODB_URI", matches = "mongodb://127[.]0[.]0[.]1:27017/.*")
    void onlyMessagesExtendLifetimeAndCleanupRemovesHistory() {
        try (var client = MongoClients.create("mongodb://127.0.0.1:27017")) {
            var db = client.getDatabase("test_" + UUID.randomUUID());
            try {
                var mongo = new MongoTemplate(client, db.getName());
                var store = new ChatDatabaseFacade(mongo);
                var start = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
                var rooms = new ChatRoomService(store, start);
                var idle = rooms.createRoom("idle");
                var active = rooms.createRoom("active");
                var user = new User("id", "name");
                var later = new ChatRoomService(store, Clock.offset(start, Duration.ofSeconds(2)));
                later.post(active.getId(), user, "hello");
                later.getChatRoomRecord(idle.getId());
                assertThrows(IllegalArgumentException.class, () -> later.post(idle.getId(), user, " "));
                var boundary = new ChatRoomService(store, Clock.offset(start, Duration.ofDays(1)));
                boundary.removeExpired();
                assertEquals(2, boundary.getRoomList().size());
                var expired = new ChatRoomService(store, Clock.offset(start, Duration.ofSeconds(86401)));
                assertThrows(ResponseStatusException.class, () -> expired.post(idle.getId(), user, "late"));
                expired.removeExpired();
                assertEquals(1, expired.getRoomList().size());
                assertEquals(1, expired.getChatRoomRecord(active.getId()).size());
                new RoomCleanup(new ChatRoomService(store, Clock.offset(start, Duration.ofDays(2)))).run();
                assertEquals(0, db.getCollection("chat_rooms").countDocuments());
                assertEquals(0, db.getCollection("chat_messages").countDocuments());
            } finally {
                db.drop();
            }
        }
    }
}
