package com.example.demo.tags;

import java.time.Instant;
import org.springframework.data.mongodb.core.mapping.Document;

/** 不保存角色資訊。只有未完成的申請保留 activeKey，以便駁回後重新申請。 */
@Document("tag_proposals")
record TagProposal(String id, String displayName, String nameKey, String activeKey,
                   ReviewStatus status, Instant submittedAt, Instant reviewedAt, String tagId) {}

enum ReviewStatus { PENDING, PUBLISHING, APPROVED, REJECTED }
