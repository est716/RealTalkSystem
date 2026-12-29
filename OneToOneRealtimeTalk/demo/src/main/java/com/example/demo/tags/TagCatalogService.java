package com.example.demo.tags;

import java.util.HashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@RequiredArgsConstructor
public class TagCatalogService {
    private final TagStorage tags;

    List<Tag> listApproved() {
        return tags.list();
    }

    /** 建房前一次核對所有 ID，禁止把待審提案當成正式標籤。 */
    public List<String> requireApproved(List<String> ids) {
        if (ids == null || ids.isEmpty() || ids.size() > 3
                || ids.stream().anyMatch(id -> id == null || id.length() != 36)
                || new HashSet<>(ids).size() != ids.size() || tags.count(ids) != ids.size()) {
            throw new ResponseStatusException(BAD_REQUEST, "請選擇一至三個不同的正式標籤");
        }
        return List.copyOf(ids);
    }
}
