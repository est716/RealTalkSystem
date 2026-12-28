package com.example.demo;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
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
    private final MongoTemplate mongo;
    private final Clock clock;
    // Serialize writes and cleanup for the same room in this single-instance server.
    private final Object[] locks = Stream.generate(Object::new).limit(128).toArray(Object[]::new);

    private Object lock(String id) {
        return locks[Math.floorMod(id.hashCode(), locks.length)];
    }

    private LocalDateTime cutoff() {
        return LocalDateTime.ofInstant(clock.instant().minusSeconds(86400), clock.getZone());
    }

    private Query activeRooms() {
        return Query.query(Criteria.where("lastActiveAt").gte(cutoff()));
    }

    private Query requireRoom(String id) {
        Query query = activeRooms().addCriteria(Criteria.where("id").is(id));
        if (!mongo.exists(query, ChatRoom.class)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return query;
    }

    public List<ChatRoom> getRoomList() {
        return mongo.find(activeRooms(), ChatRoom.class);
    }

    public ChatRoom createRoom(String roomName) {
        return mongo.insert(new ChatRoom(UUID.randomUUID().toString(), roomName, LocalDateTime.now(clock)));
    }

    public List<ChatMessage> getChatRoomRecord(String roomId) {
        requireRoom(roomId);
        Sort sort = Sort.by(Sort.Order.desc("timestamp"), Sort.Order.desc("id"));
        Query query = Query.query(Criteria.where("roomId").is(roomId)).with(sort).limit(50);
        return mongo.find(query, ChatMessage.class, "chat_messages_" + roomId);
    }

    public ChatMessage post(String id, User sender, String content) {
        if (content == null || content.isBlank()) throw new IllegalArgumentException("Empty message");
        synchronized (lock(id)) {
            Query room = requireRoom(id);
            LocalDateTime now = LocalDateTime.now(clock);
            ChatMessage message = new ChatMessage(null, sender.uuid(), sender.name(), id, content, now);
            ChatMessage saved = mongo.insert(message, "chat_messages_" + id);
            mongo.updateFirst(room, Update.update("lastActiveAt", now), ChatRoom.class);
            return saved;
        }
    }

    void removeExpired() {
        Query expired = Query.query(Criteria.where("lastActiveAt").lt(cutoff()));
        for (ChatRoom room : mongo.find(expired, ChatRoom.class)) {
            String id = room.getId();
            synchronized (lock(id)) {
                Query stale = Query.query(Criteria.where("id").is(id).and("lastActiveAt").lt(cutoff()));
                if (!mongo.exists(stale, ChatRoom.class)) continue;
                // Keep the room until its history is gone so cleanup can retry on failure.
                mongo.dropCollection("chat_messages_" + id);
                mongo.remove(stale, ChatRoom.class);
            }
        }
    }
}
