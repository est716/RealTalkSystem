package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {
    // Forward only Vue routes. API errors and missing assets must keep their HTTP status.
    @GetMapping({"/", "/welcomePage", "/startPage", "/recent", "/chatRoom/{roomId}"})
    public String index() {
        return "forward:/index.html";
    }
}
