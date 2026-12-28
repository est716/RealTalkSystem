package com.example.demo;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;


@Configuration
@EnableWebSocketMessageBroker // 僅使用websocket連線會到這裡
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final RoleAccess access;

    public WebSocketConfig(RoleAccess access) {
        this.access = access;
    }

    @Override
    public void configureClientInboundChannel(org.springframework.messaging.simp.config.ChannelRegistration registration) {
        registration.interceptors(access);
    }

    @Override
    public void configureMessageBroker(@NonNull MessageBrokerRegistry config) {
        // heartbeat scheduler
        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        taskScheduler.setPoolSize(1);
        taskScheduler.setThreadNamePrefix("wss-heartbeat-thread-");
        taskScheduler.initialize();
        
        // configure message broker with heartbeat
        config.enableSimpleBroker("/topic")
                .setHeartbeatValue(new long[]{10000, 10000}) // 10 seconds for both server and client
                .setTaskScheduler(taskScheduler);
        config.setApplicationDestinationPrefixes("/app");
    }
    

    /**
     * 
     * 作為 WebSocket 連線的端點，前端會使用 SockJS 連線到這個端點
     */
    @Override
    public void registerStompEndpoints(@NonNull StompEndpointRegistry registry) {
        registry.addEndpoint("/chatroom")
                .setAllowedOriginPatterns("*");
                //.withSockJS();
    }
}
