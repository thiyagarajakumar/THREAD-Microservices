package com.thread.follow.repository;

import com.thread.follow.entity.Follow;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FollowRepository extends JpaRepository<Follow, Long> {

    // Check existing follow relationship
    boolean existsByFollowerIdAndFollowingId(
            Long followerId, Long followingId
    );

    // Find specific follow relationship
    Optional<Follow> findByFollowerIdAndFollowingId(
            Long followerId, Long followingId
    );

    // Get followers
    List<Follow> findByFollowingId(Long followingId);

    // Get following
    List<Follow> findByFollowerId(Long followerId);

    // Get following count
    long countByFollowerId(Long followerId);

    // Get followers count
    long countByFollowingId(Long followingId);

    // Find relationships where follower ID is in a list
    List<Follow> findByFollowerIdIn(List<Long> followerIds);
}