package com.example.demo.tags;

import com.mongodb.client.MongoClients;
import java.time.Clock;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class TagWorkflowIntegrationTest {
    /** 模擬重啟、同名提案、駁回重送、重複審核，以及核准後中斷再發布。 */
    @Test
    @EnabledIfEnvironmentVariable(named = "SPRING_DATA_MONGODB_URI", matches = "mongodb://127[.]0[.]0[.]1:27017/.*")
    void onlyApprovedTagsCanBeUsed() {
        try (var client = MongoClients.create("mongodb://127.0.0.1:27017")) {
            var db = client.getDatabase("test_" + UUID.randomUUID());
            try {
                var mongo = new MongoTemplate(client, db.getName());
                var clock = Clock.systemUTC();
                var tags = new TagStorage(mongo);
                var proposals = new TagProposalStorage(mongo);
                var init = new TagSeedInitializer(tags, proposals, clock);
                init.initialize();
                var initial = new HashSet<>(tags.list());
                assertEquals(18, initial.size());
                init.initialize();
                assertEquals(initial, new HashSet<>(tags.list()));

                var catalog = new TagCatalogService(tags);
                var ids = initial.stream().map(Tag::id).toList();
                for (int n = 1; n <= 3; n++) assertEquals(n, catalog.requireApproved(ids.subList(0, n)).size());
                assertThrows(ResponseStatusException.class, () -> catalog.requireApproved(null));
                assertThrows(ResponseStatusException.class, () -> catalog.requireApproved(List.of()));
                assertThrows(ResponseStatusException.class, () -> catalog.requireApproved(ids.subList(0, 4)));
                assertThrows(ResponseStatusException.class, () -> catalog.requireApproved(List.of(ids.get(0), ids.get(0))));

                var submit = new TagProposalService(tags, proposals, clock);
                var review = new TagReviewService(proposals, tags, clock);
                submit.submit("  ＪＡＺＺ ", "a");
                assertThrows(ResponseStatusException.class, () -> submit.submit("jazz", "b"));
                var first = review.pending(0).getFirst();
                assertThrows(ResponseStatusException.class, () -> catalog.requireApproved(List.of(first.id())));
                review.decide(first.id(), false);
                assertThrows(ResponseStatusException.class, () -> review.decide(first.id(), true));
                assertFalse(tags.exists("jazz"));
                submit.submit("Jazz", "c");
                var next = review.pending(0).getFirst();
                proposals.decide(next.id(), true, clock.instant());
                review.retryPublication();
                review.retryPublication();
                assertEquals(19, tags.list().size());
                assertTrue(tags.exists("jazz"));
                assertTrue(review.pending(0).isEmpty());
                assertThrows(ResponseStatusException.class, () -> submit.submit("jazz", "d"));
            } finally {
                db.drop();
            }
        }
    }
}
