package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@org.springframework.scheduling.annotation.EnableScheduling
@SpringBootApplication
public class RealTalkApplication {
    @org.springframework.context.annotation.Bean
    java.time.Clock clock() {
        return java.time.Clock.systemDefaultZone();
    }

    public static void main(String[] args) {
        SpringApplication.run(RealTalkApplication.class, args);
    }

}
