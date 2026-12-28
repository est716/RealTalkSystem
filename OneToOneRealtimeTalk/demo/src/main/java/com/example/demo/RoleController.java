package com.example.demo;

import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

/** 匿名角色入口，無需既有憑證。 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class RoleController {
    private final RoleSessionRegistry roles;

    /** 以純文字接收暱稱，回傳角色資料及本次分頁使用的憑證。 */
    @PostMapping("/createUser")
    public RoleSessionRegistry.CreatedRole createUser(@RequestBody String userName) {
        return roles.create(userName);
    }
}
