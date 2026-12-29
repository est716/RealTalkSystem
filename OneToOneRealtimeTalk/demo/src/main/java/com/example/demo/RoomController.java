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
import org.springframework.web.bind.annotation.RequestParam;

/** 提供建立房間、列出有效房間及查詢訊息的 HTTP 介面。刪除只由系統排程執行。 */
@RestController
@AllArgsConstructor
@RequestMapping("/api/rooms") // 房間管理與歷史查詢走 HTTP，即時發言走 STOMP。
public class RoomController {

    private ChatRoomService chatRoomService;

    protected record CreateRoomRequest(String roomName, List<String> tagIds) {}

    /** 以房間名稱建立公開聊天室，建立者沒有額外管理權。 */
    @PostMapping("/createRoom")
    public ResponseEntity<ChatRoom> createRoom(@RequestBody CreateRoomRequest request) {
        ChatRoom chatRoom = chatRoomService.createRoom(request.roomName(), request.tagIds());
        return ResponseEntity.ok(chatRoom);
    }

    /** 回傳可加入的房間，讓前端同步大廳與近期清單。 */
    @GetMapping("/getRoomList")
    public ResponseEntity<List<ChatRoomService.RoomSummary>> getRoomList() {
        return ResponseEntity.ok(chatRoomService.getRoomList());
    }

    /** 舊版查詢只回傳最新訊息陣列。 */
    @GetMapping("/getChatRoomRecord/{roomId}")
    public ResponseEntity<List<ChatMessage>> getChatRoomRecord(@PathVariable("roomId") String roomId) {
        return ResponseEntity.ok(chatRoomService.getChatRoomRecord(roomId));
    }

    /** before 與 after 擇一使用，兩者皆省略時載入最新一頁。 */
    @GetMapping("/{roomId}/messages")
    public ChatRoomService.MessagePage history(@PathVariable("roomId") String roomId,
            @RequestParam(name = "before", required = false) String before,
            @RequestParam(name = "after", required = false) String after) {
        return chatRoomService.history(roomId, before, after);
    }
}
