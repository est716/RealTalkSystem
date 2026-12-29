package com.example.demo.tags;

import java.text.Normalizer;
import java.time.Clock;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
class TagProposalService {
    private final TagStorage tags;
    private final TagProposalStorage proposals;
    private final Clock clock;
    // 只在記憶體保留短期限流資訊，與提案文件分離。
    private final Map<String, Instant> cooldown = new HashMap<>();

    private synchronized void limit(String role, Instant now) {
        cooldown.values().removeIf(end -> !end.isAfter(now));
        if (cooldown.putIfAbsent(role, now.plusSeconds(5)) != null)
            throw new ResponseStatusException(TOO_MANY_REQUESTS);
    }

    void submit(String raw, String role) {
        if (raw == null || raw.length() > 128) throw new ResponseStatusException(BAD_REQUEST);
        String name = Normalizer.normalize(raw, Normalizer.Form.NFKC).strip().replaceAll(" +", " ");
        if (name.isBlank() || name.codePointCount(0, name.length()) > 20
                || name.codePoints().anyMatch(c -> Character.isISOControl(c) || Character.getType(c) == Character.FORMAT))
            throw new ResponseStatusException(BAD_REQUEST);
        String key = name.toLowerCase(Locale.ROOT);
        if (tags.exists(key)) throw new ResponseStatusException(CONFLICT);
        var now = clock.instant();
        limit(role, now);
        try {
            proposals.add(new TagProposal(UUID.randomUUID().toString(), name, key, key,
                    ReviewStatus.PENDING, now, null, null));
        } catch (DuplicateKeyException duplicate) {
            throw new ResponseStatusException(CONFLICT);
        }
    }
}
