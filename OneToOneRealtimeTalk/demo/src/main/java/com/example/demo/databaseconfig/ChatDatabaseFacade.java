package com.example.demo.databaseconfig;

import com.example.demo.models.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
public class ChatDatabaseFacade {
    private final RoomStorage rooms;
    private final MessageStorage messages;
    private final UserStorage users;

    public ChatDatabaseFacade(MongoTemplate mongo) {
        rooms = new RoomStorage(mongo);
        messages = new MessageStorage(mongo);
        users = new UserStorage(mongo);
    }

    public void createUser(User user, Instant deadline) {
        users.create(user, deadline);
    }

    public void maintainUsers(List<String> live, List<String> gone, Instant deadline) {
        users.maintain(live, gone, deadline);
    }

    public ChatRoom createRoom(ChatRoom room) {
        return rooms.create(room);
    }

    public List<ChatRoom> list(LocalDateTime cutoff, boolean expired) {
        return rooms.list(cutoff, expired);
    }

    public boolean active(String id, LocalDateTime cutoff) {
        return rooms.active(id, cutoff);
    }

    public List<ChatMessage> page(String id, String before, String after, int limit) {
        return messages.page(id, before, after, limit);
    }

    public ChatMessage post(ChatMessage message) {
        var saved = messages.save(message);
        rooms.touch(saved.roomId(), saved.timestamp());
        return saved;
    }

    public void deleteIfExpired(String id, LocalDateTime cutoff) {
        if (!rooms.expiredNow(id, cutoff)) return;
        messages.deleteRoomHistory(id);
        rooms.remove(id, cutoff);
    }
}
