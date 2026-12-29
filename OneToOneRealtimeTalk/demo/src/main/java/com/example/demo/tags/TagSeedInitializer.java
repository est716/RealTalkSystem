package com.example.demo.tags;

import jakarta.annotation.PostConstruct;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 只補入預先核准的興趣標籤，避免啟動時覆寫後台審核結果。 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "chat.schema.enabled", matchIfMissing = true)
class TagSeedInitializer {
    private final TagStorage tags;
    private final TagProposalStorage proposals;
    private final Clock clock;

    @PostConstruct
    void initialize() {
        tags.init();
        proposals.init();
        for (String name : "電影 影集 音樂 動漫 漫畫 遊戲 旅遊 登山 露營 球類 健身 跑步 攝影 繪畫 手作 美食 閱讀 寵物".split(" ")) {
            tags.publish(name, name, clock.instant());
        }
    }
}
