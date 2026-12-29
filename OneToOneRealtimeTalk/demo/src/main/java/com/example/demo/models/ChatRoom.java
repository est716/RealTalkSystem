package com.example.demo.models;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/** 房間的基本資料。訊息以房間識別碼關聯，避免房間文件隨聊天紀錄持續增長。 */
@Document(collection = "chat_rooms")
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoom {
    @Id
    private String id;
    private String name;
    // 舊房間沒有此欄位，讀取時沿用空清單。
    @lombok.Getter
    private java.util.List<String> tagIds = java.util.List.of();
    // 建立房間時初始化，之後由發言流程更新，訂閱與閱讀不會續期。
    private LocalDateTime lastActiveAt;

    public String getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getLastActiveAt() {
        return lastActiveAt;
    }

    public void setLastActiveAt(LocalDateTime lastActiveAt) {
        this.lastActiveAt = lastActiveAt;
    }
}
