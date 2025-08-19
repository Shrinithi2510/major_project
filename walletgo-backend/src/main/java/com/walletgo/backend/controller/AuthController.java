package com.walletgo.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.walletgo.backend.dto.AuthDtos.*;
import com.walletgo.backend.dto.AuthDtos;
import com.walletgo.backend.model.User;
import com.walletgo.backend.service.UserService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    private final UserService userService;
    public AuthController(UserService userService) { this.userService = userService; }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Validated @RequestBody RegisterRequest req) {
        User u = userService.register(req.username, req.password);
        return ResponseEntity.ok(new UserResponse(u.getId(), u.getUsername()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Validated @RequestBody LoginRequest req) {
        User u = userService.findByUsername(req.username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!userService.verifyPassword(u, req.password)) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return ResponseEntity.ok(new UserResponse(u.getId(), u.getUsername()));
    }
}
