package com.example.demo;

import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {
    private final RoleSessions roles;

    @PostMapping("/createUser")
    public RoleSessions.Created createUser(@RequestBody String userName) {
        return roles.create(userName);
    }
}
