package com.fitness.controller;

import com.fitness.common.Result;
import com.fitness.dto.LoginRequest;
import com.fitness.dto.RegisterRequest;
import com.fitness.entity.User;
import com.fitness.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/me")
    public Result<User> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return userService.getCurrentUser(userDetails.getUsername());
    }

    @PutMapping("/me")
    public Result<User> updateUser(@AuthenticationPrincipal UserDetails userDetails, @RequestBody User user) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return userService.updateUser(userDetails.getUsername(), user);
    }
}
