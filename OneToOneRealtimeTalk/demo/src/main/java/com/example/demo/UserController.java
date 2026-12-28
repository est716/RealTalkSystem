package com.example.demo;

import org.springframework.web.bind.annotation.RestController;

import com.example.demo.databaseconfig.ChatDatabaseFacade;
import com.example.demo.models.User;

import lombok.AllArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;


@RestController
@AllArgsConstructor 
@RequestMapping("/api/user") // RequestMapping 走http連線，與websocket區隔
public class UserController {
    
    private final ChatDatabaseFacade chatDatabaseFacade;

    @PostMapping("/createUser")
    public ResponseEntity<?> createUser(@RequestBody String userName) {
        User user = new User(java.util.UUID.randomUUID().toString(), userName);
        User createdUser = chatDatabaseFacade.createUser(user);
        return ResponseEntity.ok(createdUser);
    }
    
}
