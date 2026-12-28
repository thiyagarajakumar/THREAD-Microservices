
package com.threads.demo.service;

import com.threads.demo.dto.RegisterRequest;
import com.threads.demo.entity.User;
import com.threads.demo.repository.UserRepository;
import com.threads.demo.dto.LoginRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.threads.demo.security.JwtService;
import com.threads.demo.dto.RefreshTokenResponse;
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    public AuthService(UserRepository userRepository,
                       JwtService jwtService,
                       RefreshTokenService refreshTokenService,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.passwordEncoder = passwordEncoder;
    }

    // User Registration
    public String register(RegisterRequest request) {

        // Check whether email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return "Email already exists!";
        }

        // Create new user
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        // Encrypt password using BCrypt
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        user.setRole("USER");
        // Save user in database
        userRepository.save(user);

        return "Registration successful!";
    }

    // User Login
    public RefreshTokenResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (user == null) {
            throw new RuntimeException("User not found!");
        }

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password!");
        }

        String accessToken =
                jwtService.generateToken(user.getEmail(), user.getId());

        String refreshToken =
                refreshTokenService.createRefreshToken(user.getId());

        return new RefreshTokenResponse(
                accessToken,
                refreshToken,
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }

    // Refresh Access Token
    public RefreshTokenResponse refreshAccessToken(
            String refreshToken) {

        // Verify old refresh token
        Long userId =
                refreshTokenService.verifyRefreshToken(refreshToken);

        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Generate new access token
        String newAccessToken =
                jwtService.generateToken(user.getEmail(), user.getId());

        // Generate new refresh token
        String newRefreshToken =
                refreshTokenService.createRefreshToken(userId);

        // Revoke old refresh token
        refreshTokenService.revokeRefreshToken(refreshToken);

        return new RefreshTokenResponse(
                newAccessToken,
                newRefreshToken,
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }

    // User Logout
    public String logout(String refreshToken) {

        refreshTokenService.revokeRefreshToken(refreshToken);

        return "Logout successful!";
    }


}
