package com.example.demo.tags;

import com.example.demo.models.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
class TagController {
    private final TagCatalogService catalog;
    private final TagProposalService proposals;

    @GetMapping
    List<Tag> list() {
        return catalog.listApproved();
    }

    record ProposalRequest(String name) {}

    @PostMapping("/proposals")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void propose(@RequestBody ProposalRequest request, @RequestAttribute("role") User role) {
        proposals.submit(request.name(), role.uuid());
    }
}
