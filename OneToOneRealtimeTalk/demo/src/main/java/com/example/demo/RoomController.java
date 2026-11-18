package com.example.demo;

import org.springframework.web.bind.annotation.RestController;

import com.example.demo.models.ChatMessage;
import com.example.demo.models.ChatRoom;

import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@AllArgsConstructor
@RequestMapping("/api/rooms") // RequestMapping 走http連線，與websocket區隔
public class RoomController {
    
    private ChatRoomService chatRoomService;

    protected record CreateRoomRequest(String roomName) {}

    @PostMapping("/createRoom")
    public ResponseEntity<ChatRoom> createRoom(@RequestBody CreateRoomRequest request) {
        ChatRoom chatRoom = chatRoomService.createRoom(request.roomName());
        return ResponseEntity.ok(chatRoom);
    }

    @GetMapping("/getRoomList")
    public ResponseEntity<List<ChatRoom>> getRoomList() {
        return ResponseEntity.ok(chatRoomService.getRoomList());
    }
    
    @GetMapping("/getChatRoomRecord/{roomId}")
    public ResponseEntity<List<ChatMessage>> getChatRoomRecord(@PathVariable String roomId) {
        return ResponseEntity.ok(chatRoomService.getChatRoomRecord(roomId));
    }
    
    protected record DeleteRoomRequest(String roomId) {}

    @PostMapping("/deleteRoom")
    public String postMethodName(@RequestBody DeleteRoomRequest request) {
        chatRoomService.deleteRoom(request.roomId());
        return "Room deleted successfully";
    }
    

}
