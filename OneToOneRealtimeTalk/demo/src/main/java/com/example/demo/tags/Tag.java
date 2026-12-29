package com.example.demo.tags;

import java.time.Instant;
import org.springframework.data.mongodb.core.mapping.Document;

/** 正式標籤。顯示名稱保留使用者輸入的大小寫，唯一鍵供查重。 */
@Document("tags")
public record Tag(String id, String displayName, String nameKey, Instant approvedAt) {}
