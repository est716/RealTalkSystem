package com.example.demo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;
/**
 * 
 * RoomUserCounter
 * 記錄每個房間的使用者數量
 * 
 */

@Component
public class RoomUserCounter {
    private final Map<String, AtomicInteger> roomUserCount = new ConcurrentHashMap<>();

    public RoomUserCounter() {

    }

    /**
     * 當使用者訂閱房間時，增加該房間的使用者數量
     * @param event
     */
    @EventListener 
    public void handleConnected(SessionConnectedEvent event){ 
        System.out.println("WebSocket 連線成功");
    }

    @EventListener 
    public void handleSubscribe(SessionSubscribeEvent event){
        System.out.println("WebSocket 訂閱成功");
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = headerAccessor.getDestination();
        String subId = headerAccessor.getSubscriptionId();
        Map<String, Object> sessionAttributes = headerAccessor.getSessionAttributes();
        if(destination != null && destination.startsWith("/topic/")){
            Map<String, String> userSubs = (Map<String, String>) sessionAttributes.computeIfAbsent("userSubs", k -> new ConcurrentHashMap<String, String>());
            userSubs.put(subId, destination);
            // 取得房間ID，並增加該房間的使用者數量
            String roomId = destination.replace("/topic/", "");
            roomUserCount.computeIfAbsent(roomId, k -> new AtomicInteger(0))
                                            .incrementAndGet();
        }
    }
    /**
     * 當使用者取消訂閱房間時，減少該房間的使用者數量
     * 如果使用者數量為 0，則移除該房間計數器
     * @param event
     */
    @EventListener 
    public void handleUnsubscribe(SessionUnsubscribeEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String subId = headerAccessor.getSubscriptionId();
        Map<String, Object> sessionAttributes = headerAccessor.getSessionAttributes();
        
        if(subId != null && sessionAttributes != null){
            Map<String, String> userSubs = (Map<String, String>) sessionAttributes.get("userSubs");
            String destination = userSubs != null ? userSubs.remove(subId) : null;
            decrementRoomUserCount(destination);
        }
    }

    

    @EventListener 
    public void handleDisconnect(SessionDisconnectEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        Map<String, Object> sessionAttributes = headerAccessor.getSessionAttributes();
        if(sessionAttributes != null){
            Map<String, String> userSubs = (Map<String, String>) sessionAttributes.get("userSubs");
            if(userSubs != null){
                userSubs.values().forEach(this::decrementRoomUserCount);
                userSubs.clear();
            }
        }
    }

    /**
     * 取得指定房間的使用者數量
     * @param roomId String
     * @return int
     */
    public int getCurrentCount(String roomId) {
        return roomUserCount.getOrDefault(roomId, new AtomicInteger(0)).get();
    }

    private void decrementRoomUserCount(String destination) {
        if (destination != null && destination.startsWith("/topic/")) {
            String roomId = destination.replace("/topic/", "");
            roomUserCount.computeIfPresent(roomId, (k, count) -> 
                count.decrementAndGet() > 0 ? count : null
            );
        }
    }
}   
