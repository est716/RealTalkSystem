package com.example.demo.databaseconfig;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import com.example.demo.models.ChatMessage;

@Component 
class MessageStorage {
    private final MongoTemplate mongoTemplate;
    
    public MessageStorage(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public ChatMessage saveMessage(ChatMessage message) {
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null");
        }
        return this.mongoTemplate.save(message);
    }

    public Boolean deleteMessageByRoomId(String roomId) {
        if (roomId == null || roomId.trim().isEmpty()) {
            throw new IllegalArgumentException("Room ID cannot be null or empty");
        }
        Query query = new Query(Criteria.where("roomId").is(roomId));
        return this.mongoTemplate.remove(query, ChatMessage.class).getDeletedCount() > 0;
    }

    public List<ChatMessage> findMessagesByRoomId(String roomId, LocalDateTime timestamp, int limit) {
        if (roomId == null || roomId.trim().isEmpty()) {
            throw new IllegalArgumentException("Room ID cannot be null or empty");
        }
        
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp cannot be null");
        }
        Criteria criteria = Criteria.where("roomId").is(roomId)
                                    .and("timestamp").lt(timestamp);
        Query query = new Query(criteria);
        query.with(Sort.by(Sort.Direction.DESC, "timestamp"))
             .limit(limit);
        return this.mongoTemplate.find(query, ChatMessage.class);
    }
}
