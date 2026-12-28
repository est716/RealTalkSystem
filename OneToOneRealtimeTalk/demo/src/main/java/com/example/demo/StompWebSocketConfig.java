package com.example.demo;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/** 設定原生 WebSocket 端點、STOMP 訊息路由及心跳。 */
@Configuration
@EnableWebSocketMessageBroker // 啟用 STOMP 訊息路由
public class StompWebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final RoleAccessInterceptor access;

    public StompWebSocketConfig(RoleAccessInterceptor access) {
        this.access = access;
    }

    /** 在控制器與訊息代理收到用戶端訊框前先驗證權限。 */
    @Override
    public void configureClientInboundChannel(org.springframework.messaging.simp.config.ChannelRegistration registration) {
        registration.interceptors(access);
    }

    /** 啟用記憶體內的廣播代理，持久化的聊天紀錄另由 MongoDB 管理。 */
    @Override
    public void configureMessageBroker(@NonNull MessageBrokerRegistry config) {
        // 由獨立排程執行心跳，讓伺服器能察覺意外斷線。
        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        taskScheduler.setPoolSize(1);
        taskScheduler.setThreadNamePrefix("wss-heartbeat-thread-");
        taskScheduler.initialize();

        // 用戶端訂閱 /topic，傳往 /app 的訊息由控制器處理。
        config.enableSimpleBroker("/topic")
                .setHeartbeatValue(new long[]{10000, 10000}) // 雙向心跳協商值皆為 10 秒
                .setTaskScheduler(taskScheduler);
        config.setApplicationDestinationPrefixes("/app");
    }

    /**
     *
     * 前端以原生 WebSocket 連到 /chatroom，再送出帶有角色憑證的 STOMP CONNECT。
     */
    @Override
    public void registerStompEndpoints(@NonNull StompEndpointRegistry registry) {
        registry.addEndpoint("/chatroom")
                .setAllowedOriginPatterns("*");
    }
}
