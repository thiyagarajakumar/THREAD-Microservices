package com.thread.userservice.service;

import com.thread.userservice.entity.UserProfile;
import com.thread.userservice.repository.UserProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserProfileService {

    private final UserProfileRepository repository;

    public UserProfileService(UserProfileRepository repository) {
        this.repository = repository;
    }

    public UserProfile createOrUpdateProfile(UserProfile request) {
        UserProfile profile = repository.findByUserId(request.getUserId())
                .orElseGet(UserProfile::new);
        profile.setUserId(request.getUserId());
        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            profile.setUsername(request.getUsername());
        } else if (profile.getUsername() == null) {
            profile.setUsername("user_" + request.getUserId());
        }
        if (request.getDisplayName() != null) {
            profile.setDisplayName(request.getDisplayName());
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }
        if (request.getAvatarUrl() != null) {
            profile.setAvatarUrl(request.getAvatarUrl());
        }
        return repository.save(profile);
    }

    public UserProfile getByUserId(Long userId) {
        return repository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User profile not found for userId: " + userId));
    }

    public List<UserProfile> getAllProfiles() {
        return repository.findAll();
    }

    public List<UserProfile> searchProfiles(String query) {
        if (query == null || query.isBlank()) {
            return repository.findAll();
        }
        String trimmed = query.trim();
        return repository.findByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCase(trimmed, trimmed);
    }
}
