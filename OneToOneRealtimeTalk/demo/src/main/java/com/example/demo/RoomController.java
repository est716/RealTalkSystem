package com.example.demo;

import org.springframework.web.bind.annotation.RestController;

import com.example.demo.databaseconfig.ChatDatabaseFacade;
import com.example.demo.models.ChatRoom;

import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@AllArgsConstructor
@RequestMapping("/api/rooms") // RequestMapping 走http連線，與websocket區隔
public class RoomController {
    
    private final ChatDatabaseFacade chatDatabaseFacade;

    protected record CreateRoomRequest(String roomName) {}

    @PostMapping("/createRoom")
    public ResponseEntity<ChatRoom> createRoom(@RequestBody CreateRoomRequest request) {
        ChatRoom chatRoom = chatDatabaseFacade.createRoom(request.roomName());
        return ResponseEntity.ok(chatRoom);
    }

    @GetMapping("/getRoomList")
    public ResponseEntity<List<ChatRoom>> getRoomList() {
        return ResponseEntity.ok(chatDatabaseFacade.getAllRoomList());
    }
    
    protected record ChatRoomRecordRequest(String roomId, LocalDateTime timestamp) {}

    @PostMapping("/getChatRoomRecord/{roomId}")
    public ResponseEntity<?> getChatRoomRecord(@PathVariable String roomId, @RequestBody ChatRoomRecordRequest request) {
        if (!Objects.equals(roomId, request.roomId())) {
            return ResponseEntity.badRequest().body(
                Map.of(
                    "code", "ROOM_ID_MISMATCH",
                    "message", "路徑與請求內容的 roomId 不一致"
                )
            );
        }
        return ResponseEntity.ok(chatDatabaseFacade.getChatRoomRecord(roomId, request.timestamp(), 50));
    }
    
    protected record DeleteRoomRequest(String roomId) {}

    @PostMapping("/deleteRoom")
    public String postMethodName(@RequestBody DeleteRoomRequest request) {
        chatDatabaseFacade.deleteRoomById(request.roomId());
        return "Room deleted successfully";
    }
}
