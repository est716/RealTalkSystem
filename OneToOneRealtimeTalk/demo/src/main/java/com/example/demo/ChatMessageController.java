package com.example.demo;

import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import lombok.RequiredArgsConstructor;

/** 接收房間的 STOMP 發言，將已儲存的訊息廣播給同一房間的訂閱者。 */
@Controller
@RequiredArgsConstructor
public class ChatMessageController {
    private final SimpMessagingTemplate broker;
    private final ChatRoomService rooms;
    private final RoleSessionRegistry roles;

    // 用戶端只需提供內文，訊息識別碼與發送時間由後端產生。
    public record SendMessageRequest(String content) {}

    /** 房間取自目的地，發送者取自連線，避免採用用戶端自行指定的身分。 */
    @MessageMapping("/chat/{roomId}")
    public void sendMessage(@DestinationVariable("roomId") String roomId, @Header("simpSessionId") String session,
                            SendMessageRequest message) {
        var saved = rooms.post(roomId, roles.sender(session), message.content());
        broker.convertAndSend("/topic/" + roomId, saved);
    }
}
