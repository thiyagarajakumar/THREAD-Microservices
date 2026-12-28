package com.thread.userservice;

import com.thread.userservice.entity.UserProfile;
import com.thread.userservice.repository.UserProfileRepository;
import com.thread.userservice.service.UserProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceApplicationTests {

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private UserProfileRepository repository;

    @Test
    void contextLoads() {
        assertNotNull(userProfileService);
    }

    @Test
    void createAndFetchUserProfile() {
        UserProfile request = new UserProfile();
        request.setUserId(101L);
        request.setUsername("viknesh");
        request.setDisplayName("Viknesh");
        request.setBio("Building Thread User Service");

        UserProfile saved = userProfileService.createOrUpdateProfile(request);
        assertNotNull(saved.getId());
        assertEquals("viknesh", saved.getUsername());

        UserProfile fetched = userProfileService.getByUserId(101L);
        assertEquals("Viknesh", fetched.getDisplayName());
        assertTrue(repository.existsByUserId(101L));
    }
}
