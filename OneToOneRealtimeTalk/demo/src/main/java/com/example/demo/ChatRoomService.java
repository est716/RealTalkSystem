package com.example.demo;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import com.example.demo.databaseconfig.ChatDatabaseFacade;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.models.ChatMessage;
import com.example.demo.models.ChatRoom;
import com.example.demo.models.User;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatRoomService {
    private final ChatDatabaseFacade db;
    private final Clock clock;
    // Serialize writes and cleanup for the same room in this single-instance server.
    private final Object[] locks = Stream.generate(Object::new).limit(128).toArray(Object[]::new);

    private Object lock(String id) {
        return locks[Math.floorMod(id.hashCode(), locks.length)];
    }

    private LocalDateTime cutoff() {
        return LocalDateTime.ofInstant(clock.instant().minusSeconds(86400), clock.getZone());
    }

    private void requireRoom(String id) {
        if (!db.active(id, cutoff())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    public List<ChatRoom> getRoomList() {
        return db.list(cutoff(), false);
    }

    public ChatRoom createRoom(String roomName) {
        return db.createRoom(new ChatRoom(UUID.randomUUID().toString(), roomName, LocalDateTime.now(clock)));
    }

    public record Page(List<ChatMessage> messages, boolean hasMore) {}
    private static final int PAGE_SIZE = 50;

    public Page history(String roomId, String before, String after) {
        requireRoom(roomId);
        var rows = db.page(roomId, before, after, PAGE_SIZE + 1);
        boolean more = rows.size() > PAGE_SIZE;
        return new Page(more ? rows.subList(0, PAGE_SIZE) : rows, more);
    }

    public List<ChatMessage> getChatRoomRecord(String roomId) {
        return history(roomId, null, null).messages();
    }

    public ChatMessage post(String id, User sender, String content) {
        if (content == null || content.isBlank()) throw new IllegalArgumentException("Empty message");
        synchronized (lock(id)) {
            requireRoom(id);
            var now = LocalDateTime.now(clock).truncatedTo(java.time.temporal.ChronoUnit.MILLIS);
            return db.post(new ChatMessage(null, sender.uuid(), sender.name(), id, content, now));
        }
    }

    void removeExpired() {
        for (ChatRoom room : db.list(cutoff(), true)) {
            String id = room.getId();
            synchronized (lock(id)) {
                db.deleteIfExpired(id, cutoff());
            }
        }
    }
}
