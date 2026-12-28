package com.example.demo;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "chat.cleanup.enabled", matchIfMissing = true)
@Component
@RequiredArgsConstructor
class RoomCleanup {
    private final ChatRoomService rooms;

    @Scheduled(fixedDelay = 60000)
    void run() {
        rooms.removeExpired();
    }
}
