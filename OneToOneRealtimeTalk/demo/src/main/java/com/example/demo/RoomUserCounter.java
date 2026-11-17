package com.example.demo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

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
    public void handleSubscribe(SessionSubscribeEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = headerAccessor.getDestination();
        
        if(destination != null && destination.startsWith("/topic/")){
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
    public void handleUnsubscribe(SessionSubscribeEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = headerAccessor.getDestination();
        
        if(destination != null && destination.startsWith("/topic/")){
            String roomId = destination.replace("/topic/", "");
            roomUserCount.computeIfPresent(roomId, (k, count) -> {
                return count.decrementAndGet() > 0 ? count : null;
            });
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
}   
