package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** 驗證 Spring 應用程式能載入，關閉資料移轉與過期清理以免影響既有房間。 */
@SpringBootTest(properties = {"chat.cleanup.enabled=false", "chat.schema.enabled=false"})
class RealTalkApplicationTests {

	@Test
	void contextLoads() {
	}

}
