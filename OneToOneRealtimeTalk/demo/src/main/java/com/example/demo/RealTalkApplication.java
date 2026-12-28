package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 啟動聊天室服務，並啟用房間清理及角色續期排程。 */
@org.springframework.scheduling.annotation.EnableScheduling
@SpringBootApplication
public class RealTalkApplication {
    /** 集中提供系統時區的時鐘，方便測試以固定時間重現過期邊界。 */
    @org.springframework.context.annotation.Bean
    java.time.Clock clock() {
        return java.time.Clock.systemDefaultZone();
    }

    public static void main(String[] args) {
        SpringApplication.run(RealTalkApplication.class, args);
    }

}
