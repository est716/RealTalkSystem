package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"chat.cleanup.enabled=false", "chat.schema.enabled=false"})
@AutoConfigureMockMvc
class FrontendControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void browserRoutesUseTheSameEntryPoint() throws Exception {
        for (String route : new String[]{"/", "/startPage", "/welcomePage", "/recent", "/chatRoom/example"}) {
            mvc.perform(get(route)).andExpect(forwardedUrl("/index.html"));
        }
        mvc.perform(get("/index.html")).andExpect(status().isOk())
                .andExpect(result -> org.junit.jupiter.api.Assertions.assertTrue(result.getResponse()
                        .getContentAsString(java.nio.charset.StandardCharsets.UTF_8).contains("微觀世界")));
        mvc.perform(get("/assets/missing.js")).andExpect(status().isNotFound());
        mvc.perform(get("/api/rooms/getRoomList")).andExpect(status().isUnauthorized());
    }
}
