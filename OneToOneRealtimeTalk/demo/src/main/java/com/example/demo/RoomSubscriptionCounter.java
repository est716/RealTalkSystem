package com.example.demo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;

/** 依房間統計 STOMP 訂閱數。同一角色可能重複訂閱，計數不參與房間過期判斷。 */
@Component
public class RoomSubscriptionCounter {
    private final Map<String, AtomicInteger> subscriptionCounts = new ConcurrentHashMap<>();

    public RoomSubscriptionCounter() {

    }

    /** 在連線屬性記下訂閱識別碼對應的主題，供取消訂閱與斷線時反查。 */
    @EventListener
    public void handleSubscribe(SessionSubscribeEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = headerAccessor.getDestination();
        String subId = headerAccessor.getSubscriptionId();
        Map<String, Object> sessionAttributes = headerAccessor.getSessionAttributes();
        if(destination != null && destination.startsWith("/topic/")){
            Map<String, String> userSubs = (Map<String, String>) sessionAttributes.computeIfAbsent("userSubs", k -> new ConcurrentHashMap<String, String>());
            userSubs.put(subId, destination);
            // 同一條連線可有多筆訂閱，每筆各計一次。
            String roomId = destination.replace("/topic/", "");
            subscriptionCounts.computeIfAbsent(roomId, k -> new AtomicInteger(0))
                                            .incrementAndGet();
        }
    }
    /** 移除已取消的訂閱，避免斷線時重複扣除。 */
    @EventListener
    public void handleUnsubscribe(SessionUnsubscribeEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String subId = headerAccessor.getSubscriptionId();
        Map<String, Object> sessionAttributes = headerAccessor.getSessionAttributes();

        if(subId != null && sessionAttributes != null){
            Map<String, String> userSubs = (Map<String, String>) sessionAttributes.get("userSubs");
            String destination = userSubs != null ? userSubs.remove(subId) : null;
            decrementSubscriptionCount(destination);
        }
    }

    /** 一次清理此連線尚未取消的所有房間訂閱。 */
    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        Map<String, Object> sessionAttributes = headerAccessor.getSessionAttributes();
        if(sessionAttributes != null){
            Map<String, String> userSubs = (Map<String, String>) sessionAttributes.get("userSubs");
            if(userSubs != null){
                userSubs.values().forEach(this::decrementSubscriptionCount);
                userSubs.clear();
            }
        }
    }

    /** 查詢目前訂閱數，沒有計數器時回傳零。 */
    public int getSubscriptionCount(String roomId) {
        return subscriptionCounts.getOrDefault(roomId, new AtomicInteger(0)).get();
    }

    /** 僅處理房間主題，最後一筆訂閱離開時一併移除計數器。 */
    private void decrementSubscriptionCount(String destination) {
        if (destination != null && destination.startsWith("/topic/")) {
            String roomId = destination.replace("/topic/", "");
            subscriptionCounts.computeIfPresent(roomId, (k, count) ->
                count.decrementAndGet() > 0 ? count : null
            );
        }
    }
}
