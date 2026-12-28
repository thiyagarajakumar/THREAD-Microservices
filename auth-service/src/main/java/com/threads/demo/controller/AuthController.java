
package com.threads.demo.controller;

import com.threads.demo.dto.RegisterRequest;
import com.threads.demo.service.AuthService;
import com.threads.demo.dto.LoginRequest;
import org.springframework.web.bind.annotation.*;
import com.threads.demo.dto.RefreshTokenResponse;
import com.threads.demo.dto.RefreshTokenRequest;
import org.springframework.security.core.Authentication;
import com.threads.demo.entity.User;
import com.threads.demo.repository.UserRepository;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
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

    @GetMapping("/me")
    public Map<String, Object> currentUser(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "role", user.getRole()
        );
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
