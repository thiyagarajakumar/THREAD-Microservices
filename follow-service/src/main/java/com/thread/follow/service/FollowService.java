package com.thread.follow.service;

import com.thread.follow.entity.Follow;
import com.thread.follow.exception.FollowAlreadyExistsException;
import com.thread.follow.exception.FollowNotFoundException;
import com.thread.follow.exception.SelfFollowException;
import com.thread.follow.repository.FollowRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

@Service
public class FollowService {

    private final FollowRepository followRepository;

    public FollowService(FollowRepository followRepository) {
        this.followRepository = followRepository;
    }

    // 1. Follow User
    @Transactional
    public Follow followUser(Long followerId, Long followingId) {

        if (followerId.equals(followingId)) {
            throw new SelfFollowException(
                "You cannot follow yourself"
            );
        }

        if (followRepository.existsByFollowerIdAndFollowingId(
                followerId, followingId)) {

            throw new FollowAlreadyExistsException(
                "Already following this user"
            );
        }

        Follow follow = new Follow();

        follow.setFollowerId(followerId);
        follow.setFollowingId(followingId);

        return followRepository.save(follow);
    }

    // 2. Unfollow User
    @Transactional
    public void unfollowUser(Long followerId, Long followingId) {

        Follow follow = followRepository
                .findByFollowerIdAndFollowingId(
                    followerId, followingId
                )
                .orElseThrow(() -> new FollowNotFoundException(
                    "Follow relationship not found"
                ));

        followRepository.delete(follow);
    }

    // 3. Get Followers List
    public List<Follow> getFollowers(Long userId) {

        return followRepository.findByFollowingId(userId);
    }

    // 4. Get Following List
    public List<Follow> getFollowing(Long userId) {

        return followRepository.findByFollowerId(userId);
    }

    // 5. Get Following Count
    public long getFollowingCount(Long userId) {

        return followRepository.countByFollowerId(userId);
    }

    // 6. Get Followers Count
    public long getFollowersCount(Long userId) {

        return followRepository.countByFollowingId(userId);
    }

    // 7. Get Mutual Connections
    // Example: A follows B, B follows C.
    // When A visits C, B is the mutual connection.
    @Transactional(readOnly = true)
    public List<Long> getMutualFollowers(
            Long currentUserId,
            Long profileUserId) {

        List<Follow> myFollowing =
                followRepository.findByFollowerId(currentUserId);

        List<Long> myFollowingIds = myFollowing.stream()
                .map(Follow::getFollowingId)
                .toList();

        if (myFollowingIds.isEmpty()) {
            return List.of();
        }

        List<Follow> profileFollowing =
                followRepository.findByFollowerIdIn(myFollowingIds);

        return profileFollowing.stream()
                .filter(follow ->
                        follow.getFollowingId().equals(profileUserId))
                .map(Follow::getFollowerId)
                .distinct()
                .toList();
    }

    // 8. Follow Suggestions
    @Transactional(readOnly = true)
    public List<Long> getFollowSuggestions(Long currentUserId) {

        List<Follow> myFollowing =
                followRepository.findByFollowerId(currentUserId);

        Set<Long> myFollowingIds = myFollowing.stream()
                .map(Follow::getFollowingId)
                .collect(Collectors.toSet());

        // Don't suggest yourself
        myFollowingIds.add(currentUserId);

        if (myFollowingIds.size() == 1) {
            return List.of();
        }

        List<Follow> secondDegreeFollows =
                followRepository.findByFollowerIdIn(
                        new ArrayList<>(myFollowingIds)
                );

        Set<Long> suggestions = new HashSet<>();

        for (Follow follow : secondDegreeFollows) {

            Long suggestedUserId = follow.getFollowingId();

            if (!myFollowingIds.contains(suggestedUserId)) {
                suggestions.add(suggestedUserId);
            }
        }

        return new ArrayList<>(suggestions);
    }
}