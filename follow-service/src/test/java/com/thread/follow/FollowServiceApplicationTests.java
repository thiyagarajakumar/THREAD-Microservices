package com.thread.follow;

import com.thread.follow.entity.Follow;
import com.thread.follow.service.FollowService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FollowServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FollowService followService;

    @Value("${jwt.secret}")
    private String jwtSecret;

    private String generateTokenForUser(Long userId, String email) {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 600000))
                .signWith(key)
                .compact();
    }

    @Test
    void contextLoads() {
        assertNotNull(followService);
    }

    @Test
    void followAndUnfollowUseAuthenticatedJwtUserForTwoDifferentUsers() throws Exception {
        String tokenUser101 = generateTokenForUser(101L, "u101@example.com");
        String tokenUser202 = generateTokenForUser(202L, "u202@example.com");

        // Unauthenticated request is rejected
        mockMvc.perform(post("/api/follows/303"))
                .andExpect(status().isUnauthorized());

        // User 101 follows user 303
        mockMvc.perform(post("/api/follows/303")
                        .header("Authorization", "Bearer " + tokenUser101))
                .andExpect(status().isOk());

        // User 202 follows user 303
        mockMvc.perform(post("/api/follows/303")
                        .header("Authorization", "Bearer " + tokenUser202))
                .andExpect(status().isOk());

        List<Follow> followersOf303 = followService.getFollowers(303L);
        assertEquals(2, followersOf303.size());
        assertTrue(followersOf303.stream().anyMatch(f -> f.getFollowerId().equals(101L)));
        assertTrue(followersOf303.stream().anyMatch(f -> f.getFollowerId().equals(202L)));

        // User 101 unfollows user 303; user 202 remains a follower
        mockMvc.perform(delete("/api/follows/303")
                        .header("Authorization", "Bearer " + tokenUser101))
                .andExpect(status().isOk());

        List<Follow> remaining = followService.getFollowers(303L);
        assertEquals(1, remaining.size());
        assertEquals(202L, remaining.get(0).getFollowerId());
    }
}
