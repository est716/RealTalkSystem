package com.example.demo;

import java.time.LocalDateTime;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.example.demo.databaseconfig.ChatDatabaseFacade;
import com.example.demo.models.ChatMessage;


@Controller
public class ChatController {
    
    private final ChatDatabaseFacade chatDatabaseFacade;
    private final SimpMessagingTemplate messagingTemplate;

    ChatController(
        ChatDatabaseFacade chatDatabaseFacade,
        SimpMessagingTemplate messagingTemplate
    ) {
        this.chatDatabaseFacade = chatDatabaseFacade;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * 儲存時間戳記，並將訊息廣播給訂閱該房間的使用者
     * @param roomId String
     * @param message ChatMessage
     */
    @MessageMapping("/room/{roomId}")
    public void sendMessage(@DestinationVariable("roomId") String roomId, ChatMessage message){
        System.out.println("====== 成功進入 Controller！收到房間: " + roomId + "，內容: " + message);
        ChatMessage messageToSave = message.withTimestamp(LocalDateTime.now());
        if (messageToSave != null){
            ChatMessage savedMessage = chatDatabaseFacade.saveMessageAndUpdateRoomLastActive(roomId, messageToSave);
            if(savedMessage != null){
                messagingTemplate.convertAndSend("/topic/" + roomId, savedMessage);
            }
        }
    }
    
}
