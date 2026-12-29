package com.example.demo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import lombok.RequiredArgsConstructor;

/** 將 HTTP 與 STOMP 的身分驗證交給同一份角色連線紀錄。 */
@Component
@RequiredArgsConstructor
class RoleAccessInterceptor implements WebMvcConfigurer, HandlerInterceptor, ChannelInterceptor {
    private final RoleSessionRegistry roles;

    /** 保護房間與標籤 API，讓尚未取得憑證的訪客能開啟網頁與建立角色。 */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/rooms/**", "/api/tags", "/api/tags/**");
    }

    /** 在進入控制器前檢查 HTTP 的 Bearer 憑證。 */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("role", roles.authenticate(request.getHeader("Authorization")));
        return true;
    }

    /** 連線時綁定角色，發言與訂閱時檢查連線及目的地格式。 */
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var headers = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        // 心跳等沒有 STOMP 指令的訊框不需要比對房間路徑。
        if (headers == null || headers.getCommand() == null) return message;
        String id = headers.getSessionId();
        String destination = headers.getDestination();
        switch (headers.getCommand()) {
            case CONNECT, STOMP -> roles.connect(headers.getFirstNativeHeader("Authorization"), id);
            case SEND, SUBSCRIBE -> {
                roles.sender(id);
                // 發言必須先經過控制器，禁止用戶端直接向廣播主題發布訊息。
                String prefix = headers.getCommand() == StompCommand.SEND ? "/app/chat/" : "/topic/";
                if (destination == null || !destination.matches(prefix + "[0-9a-f-]{36}")) {
                    throw new MessageDeliveryException("Invalid destination");
                }
            }
            default -> { }
        }
        return message;
    }

    /** 以連線識別碼通知角色服務，開始計算重新連線的寬限期。 */
    @EventListener
    void disconnected(SessionDisconnectEvent event) {
        roles.disconnect(event.getSessionId());
    }
}
