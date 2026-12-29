package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** 讓瀏覽器直接開啟或重新整理 Vue 頁面時，仍能取得單頁應用程式入口。 */
@Controller
public class SpaRouteController {
    /** 只轉送已知的前端路徑，保留 API 錯誤與遺失資源的 HTTP 狀態碼。 */
    @GetMapping({"/", "/admin/tag-reviews", "/welcomePage", "/startPage", "/recent", "/chatRoom/{roomId}"})
    public String index() {
        return "forward:/index.html";
    }
}
