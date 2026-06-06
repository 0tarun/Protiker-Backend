package com.pothikar.protikerbackend.controller;

import com.pothikar.protikerbackend.dto.AuthResponse;
import com.pothikar.protikerbackend.dto.LoginRequest;
import com.pothikar.protikerbackend.dto.RegisterRequest;
import com.pothikar.protikerbackend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * POST /api/auth/register
     * নতুন ইউজার রেজিস্ট্রেশন এন্ডপয়েন্ট।
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(response);
    }

    /**
     * POST /api/auth/login
     * ইউজার লগইন এন্ডপয়েন্ট।
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(response);
    }
}
