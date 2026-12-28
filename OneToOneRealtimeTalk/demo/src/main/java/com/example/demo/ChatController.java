package com.example.demo;

import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatController {
    private final SimpMessagingTemplate broker;
    private final ChatRoomService rooms;
    private final RoleSessions roles;

    public record Incoming(String content) {}

    @MessageMapping("/chat/{roomId}")
    public void sendMessage(@DestinationVariable String roomId, @Header("simpSessionId") String session,
                            Incoming message) {
        var saved = rooms.post(roomId, roles.sender(session), message.content());
        broker.convertAndSend("/topic/" + roomId, saved);
    }
}
