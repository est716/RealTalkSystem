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

@Component
@RequiredArgsConstructor
class RoleAccess implements WebMvcConfigurer, HandlerInterceptor, ChannelInterceptor {
    private final RoleSessions roles;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/rooms/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        roles.authenticate(request.getHeader("Authorization"));
        return true;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var headers = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (headers == null || headers.getCommand() == null) return message;
        String id = headers.getSessionId();
        String destination = headers.getDestination();
        switch (headers.getCommand()) {
            case CONNECT, STOMP -> roles.connect(headers.getFirstNativeHeader("Authorization"), id);
            case SEND, SUBSCRIBE -> {
                roles.sender(id);
                // Clients must never publish directly to the broker.
                String prefix = headers.getCommand() == StompCommand.SEND ? "/app/chat/" : "/topic/";
                if (destination == null || !destination.matches(prefix + "[0-9a-f-]{36}")) {
                    throw new MessageDeliveryException("Invalid destination");
                }
            }
            default -> { }
        }
        return message;
    }

    @EventListener
    void disconnected(SessionDisconnectEvent event) {
        roles.disconnect(event.getSessionId());
    }
}
