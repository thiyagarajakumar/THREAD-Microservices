package com.thread.userservice.controller;

import com.thread.userservice.entity.UserProfile;
import com.thread.userservice.service.UserProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserProfileService userProfileService;

    public UserController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping("/dashboard")
    public String userDashboard() {
        return "Welcome USER! Access granted.";
    }

    @PostMapping
    public ResponseEntity<UserProfile> createProfile(@RequestBody UserProfile profile) {
        return ResponseEntity.ok(userProfileService.createOrUpdateProfile(profile));
    }

    @GetMapping
    public ResponseEntity<List<UserProfile>> getAllProfiles() {
        return ResponseEntity.ok(userProfileService.getAllProfiles());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserProfile> getProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(userProfileService.getByUserId(userId));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserProfile> updateProfile(
            @PathVariable Long userId,
            @RequestBody UserProfile profile) {
        profile.setUserId(userId);
        return ResponseEntity.ok(userProfileService.createOrUpdateProfile(profile));
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserProfile>> searchProfiles(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(userProfileService.searchProfiles(q));
    }
}
