package com.example.demo.databaseconfig;

import java.util.List;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import com.example.demo.models.ChatRoom;


@Component 
class RoomStorage {
    private final MongoTemplate mongoTemplate;

    public RoomStorage(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    private void checkNotNullOrEmpty(String value, String fieldName) {
        if (value == null || value.strip().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
    }

    public ChatRoom saveRoom(String roomName) {
        checkNotNullOrEmpty(roomName, "Room name");
        ChatRoom chatRoom = new ChatRoom(java.util.UUID.randomUUID().toString(), roomName, java.time.LocalDateTime.now());
        return this.mongoTemplate.save(chatRoom);
    }

    public Boolean deleteRoomById(String roomId) {
        checkNotNullOrEmpty(roomId, "Room ID");
        Query query = new Query(Criteria.where("id").is(roomId));
        return this.mongoTemplate.remove(query, ChatRoom.class).getDeletedCount() > 0;
    }

    public Boolean updateRoomLastActive(String roomId) {
        checkNotNullOrEmpty(roomId, "Room ID");
        Query query = new Query(Criteria.where("id").is(roomId));
        Update update = new Update().set("lastActiveAt", java.time.LocalDateTime.now());
        return this.mongoTemplate.updateFirst(query, update, ChatRoom.class).getModifiedCount() > 0;
    }

    public List<ChatRoom> findAllRooms() {
        return this.mongoTemplate.findAll(ChatRoom.class);
    }

}
