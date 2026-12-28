
package com.threads.demo.controller;

import com.threads.demo.dto.RegisterRequest;
import com.threads.demo.service.AuthService;
import com.threads.demo.dto.LoginRequest;
import org.springframework.web.bind.annotation.*;
import com.threads.demo.dto.RefreshTokenResponse;
import com.threads.demo.dto.RefreshTokenRequest;
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Register API
    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }
    // Login API
    @PostMapping("/login")
    public RefreshTokenResponse login(@RequestBody LoginRequest request) {
        System.out.println("LOGIN API HIT");
        return authService.login(request);
    }
    @GetMapping("/test")
    public String test() {
        return "JWT Authentication Successful!";
    }

    @PostMapping("/refresh")
    public RefreshTokenResponse refresh(
            @RequestBody RefreshTokenRequest request) {

        return authService.refreshAccessToken(
                request.getRefreshToken()
        );
    }

    // Logout API
    @PostMapping("/logout")
    public String logout(
            @RequestBody RefreshTokenRequest request) {

        return authService.logout(
                request.getRefreshToken()
        );
    }

}
