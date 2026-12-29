package com.example.demo.tags;

import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
@Slf4j
class TagReviewService {
    private final TagProposalStorage proposals;
    private final TagStorage tags;
    private final Clock clock;

    List<TagProposal> pending(int page) {
        if (page < 0) throw new ResponseStatusException(BAD_REQUEST);
        return proposals.list(ReviewStatus.PENDING, page);
    }

    boolean decide(String id, boolean approve) {
        var proposal = proposals.decide(id, approve, clock.instant());
        if (proposal == null) throw new ResponseStatusException(CONFLICT);
        return !approve || publish(proposal);
    }

    /** 先記錄審核決定，再寫入正式集合，單機 MongoDB 中斷後仍可重試。 */
    private boolean publish(TagProposal proposal) {
        try {
            var tag = tags.publish(proposal.nameKey(), proposal.displayName(), proposal.reviewedAt());
            proposals.complete(proposal.id(), tag.id());
            return true;
        } catch (DataAccessException ex) {
            log.warn("標籤發布待重試 {}", proposal.id(), ex);
            return false;
        }
    }

    @Scheduled(fixedDelay = 30000, initialDelay = 30000)
    void retryPublication() {
        proposals.list(ReviewStatus.PUBLISHING, 0).forEach(this::publish);
    }
}
