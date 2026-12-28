package com.thread.feed.controller;

import com.thread.feed.client.FollowGrpcClient;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test")
public class GrpcTestController {

    private final FollowGrpcClient followGrpcClient;

    public GrpcTestController(FollowGrpcClient followGrpcClient) {
        this.followGrpcClient = followGrpcClient;
    }

    @GetMapping("/following/{userId}")
    public List<Long> getFollowingUsers(@PathVariable Long userId) {

        return followGrpcClient.getFollowingUsers(userId);
    }
}