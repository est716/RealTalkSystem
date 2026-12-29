package com.example.demo.tags;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
class TagReviewController {
    private final TagReviewService reviews;

    @GetMapping("/csrf")
    CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @GetMapping("/tag-reviews")
    List<TagProposal> pending(@RequestParam(name = "page", defaultValue = "0") int page) {
        return reviews.pending(page);
    }

    enum Decision { APPROVE, REJECT }
    record Request(Decision decision) {}

    @PostMapping("/tag-reviews/{id}/decision")
    ResponseEntity<Void> decide(@PathVariable("id") String id, @RequestBody Request request) {
        if (request.decision() == null) throw new ResponseStatusException(BAD_REQUEST);
        return reviews.decide(id, request.decision() == Decision.APPROVE)
                ? ResponseEntity.noContent().build() : ResponseEntity.accepted().build();
    }
}
