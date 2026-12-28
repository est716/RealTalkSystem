package com.example.demo;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

/** 定期觸發房間清理。可設定 chat.cleanup.enabled=false 停用，避免測試清除既有資料。 */
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "chat.cleanup.enabled", matchIfMissing = true)
@Component
@RequiredArgsConstructor
class RoomExpirationScheduler {
    private final ChatRoomService rooms;

    /** 每輪結束後再等一分鐘，是否過期由房間服務判斷。 */
    @Scheduled(fixedDelay = 60000)
    void run() {
        rooms.removeExpired();
    }
}
