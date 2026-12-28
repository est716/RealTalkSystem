package com.example.demo.databaseconfig;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import com.example.demo.models.User;

@Component 
class UserStorage {
    private final MongoTemplate mongoTemplate;

    public UserStorage(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public User saveUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }       
        return this.mongoTemplate.save(user);
    }

    public User findUserByUUID(String UUID) {
        if (UUID == null || UUID.isEmpty()) {
            throw new IllegalArgumentException("UUID cannot be null or empty");
        }
        Query query = new Query(Criteria.where("UUID").is(UUID));
        return this.mongoTemplate.findOne(query, User.class);
    }

    public Boolean deleteUserByUUID(String UUID) {
        if (UUID == null || UUID.isEmpty()) {
            throw new IllegalArgumentException("UUID cannot be null or empty");
        }
        Query query = new Query(Criteria.where("UUID").is(UUID));
        return this.mongoTemplate.remove(query, User.class).getDeletedCount() > 0;
    }
}
