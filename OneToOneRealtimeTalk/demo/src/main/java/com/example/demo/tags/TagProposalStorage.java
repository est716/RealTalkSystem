package com.example.demo.tags;

import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import static org.springframework.data.domain.Sort.Direction.ASC;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.core.FindAndModifyOptions.options;

@Repository
@RequiredArgsConstructor
class TagProposalStorage {
    private final MongoTemplate mongo;

    void init() {
        var indexes = mongo.indexOps(TagProposal.class);
        indexes.createIndex(new Index().on("activeKey", ASC).unique().sparse());
        indexes.createIndex(new Index().on("status", ASC).on("submittedAt", ASC).on("_id", ASC));
    }

    void add(TagProposal proposal) {
        mongo.insert(proposal);
    }

    List<TagProposal> list(ReviewStatus status, int page) {
        return mongo.find(query(where("status").is(status)).with(Sort.by("submittedAt", "_id"))
                .skip(20L * page).limit(20), TagProposal.class);
    }

    /** 僅允許第一位審核員更動待審狀態，避免通過和駁回同時生效。 */
    TagProposal decide(String id, boolean approve, Instant time) {
        var update = new Update().set("reviewedAt", time)
                .set("status", approve ? ReviewStatus.PUBLISHING : ReviewStatus.REJECTED);
        if (!approve) update.unset("activeKey");
        return mongo.findAndModify(query(where("id").is(id).and("status").is(ReviewStatus.PENDING)),
                update, options().returnNew(true), TagProposal.class);
    }

    void complete(String id, String tagId) {
        mongo.updateFirst(query(where("id").is(id).and("status").is(ReviewStatus.PUBLISHING)),
                new Update().set("tagId", tagId).set("status", ReviewStatus.APPROVED)
                        .unset("activeKey"), TagProposal.class);
    }
}
