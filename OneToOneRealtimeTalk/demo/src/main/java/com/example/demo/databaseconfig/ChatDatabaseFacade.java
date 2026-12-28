package com.example.demo.databaseconfig;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;

import com.example.demo.models.ChatMessage;
import com.example.demo.models.ChatRoom;
import com.example.demo.models.User;

@Component 
public class ChatDatabaseFacade {
    private final UserStorage userStorage;
    private final MessageStorage messageStorage;
    private final RoomStorage roomStorage;

    public ChatDatabaseFacade(UserStorage userStorage, MessageStorage messageStorage, RoomStorage roomStorage) {
        this.userStorage = userStorage;
        this.messageStorage = messageStorage;
        this.roomStorage = roomStorage;
    }

    public ChatRoom createRoom(String roomName) {
        return roomStorage.saveRoom(roomName);
    }

    public Boolean deleteRoomById(String roomId) {
        return roomStorage.deleteRoomById(roomId);
    }

    public List<ChatRoom> getAllRoomList() {
        return roomStorage.findAllRooms();
    }

    public User createUser(User user) {
        return userStorage.saveUser(user);
    }

    public User findUserByUUID(String UUID) {
        return userStorage.findUserByUUID(UUID);
    }

    public Boolean deleteUserByUUID(String UUID) {
        return userStorage.deleteUserByUUID(UUID);
    }

    public ChatMessage saveMessageAndUpdateRoomLastActive(String roomId, ChatMessage message) {
        ChatMessage savedMessage = messageStorage.saveMessage(message);
        roomStorage.updateRoomLastActive(roomId);
        return savedMessage;
    }

    public List<ChatMessage> getChatRoomRecord(String roomId, LocalDateTime timestamp, int limit) {
        return messageStorage.findMessagesByRoomId(roomId, timestamp, limit);
    }

}
