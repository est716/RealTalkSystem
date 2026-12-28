package com.example.demo.models;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "chat_messages")
@CompoundIndex(name = "room_history", def = "{'roomId': 1, 'timestamp': -1, '_id': -1}")
public record ChatMessage(@Id String id, String senderId, String senderName,
                          String roomId, String content, LocalDateTime timestamp) {}
