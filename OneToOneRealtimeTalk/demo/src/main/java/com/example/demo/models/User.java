package com.example.demo.models;




import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Document(collection = "users")
@Getter
@AllArgsConstructor
public class User {
    @Id 
    private String UUID;
    private String name;
}
