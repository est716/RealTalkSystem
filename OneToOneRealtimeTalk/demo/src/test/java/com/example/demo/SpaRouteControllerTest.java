package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 透過模擬 HTTP 請求，檢查前端路由與後端錯誤回應的界線。 */
@SpringBootTest(properties = {"chat.cleanup.enabled=false", "chat.schema.enabled=false"})
@AutoConfigureMockMvc
class SpaRouteControllerTest {
    @Autowired
    private MockMvc mvc;

    /** 驗證直接開啟 Vue 路徑會轉送至入口，遺失資源與未授權請求則保留原狀態碼。 */
    @Test
    void browserRoutesUseTheSameEntryPoint() throws Exception {
        for (String route : new String[]{"/", "/startPage", "/welcomePage", "/recent", "/admin/tag-reviews", "/chatRoom/example"}) {
            mvc.perform(get(route)).andExpect(forwardedUrl("/index.html"));
        }
        mvc.perform(get("/index.html")).andExpect(status().isOk())
                .andExpect(result -> org.junit.jupiter.api.Assertions.assertTrue(result.getResponse()
                        .getContentAsString(java.nio.charset.StandardCharsets.UTF_8).contains("微觀世界")));
        mvc.perform(get("/assets/missing.js")).andExpect(status().isNotFound());
        mvc.perform(get("/api/rooms/getRoomList")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/tags")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/tag-reviews").header("Authorization", "Bearer anonymous"))
                .andExpect(status().isUnauthorized());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/admin/login"))
                .andExpect(status().isForbidden());
    }
}
