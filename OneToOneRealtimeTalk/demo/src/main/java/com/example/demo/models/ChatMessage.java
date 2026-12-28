package com.example.demo.models;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/** 已儲存的發言快照。保留發言時的暱稱與角色識別碼，角色失效後仍能顯示歷史訊息。 */
@Document(collection = "chat_messages")
// 先限定房間，再按時間和識別碼排序，支援同一毫秒內多筆訊息的雙向分頁。
@CompoundIndex(name = "room_history", def = "{'roomId': 1, 'timestamp': -1, '_id': -1}")
public record ChatMessage(@Id String id, String senderId, String senderName,
                          String roomId, String content, LocalDateTime timestamp) {}
