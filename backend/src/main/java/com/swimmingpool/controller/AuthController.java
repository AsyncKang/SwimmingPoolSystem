package com.swimmingpool.controller;

import com.swimmingpool.common.Result;
import com.swimmingpool.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private AdminService adminService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        
        String token = adminService.login(username, password);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", username);
        
        return Result.success(data);
    }

    @PostMapping("/logout")
    public Result<?> logout() {
        // JWT是无状态的，客户端删除token即可
        return Result.success();
    }
}

