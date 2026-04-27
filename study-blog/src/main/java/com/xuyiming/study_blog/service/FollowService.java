package com.xuyiming.study_blog.service;

import java.util.List;
import java.util.Map;

public interface FollowService {
    void toggleFollow(Long followerId, Long followeeId);
    boolean isFollowing(Long followerId, Long followeeId);
    int getFolloweeCount(Long userId);
    int getFollowerCount(Long userId);
    List<Long> getFolloweeIds(Long userId);
    List<Long> getFollowerIds(Long userId);
    void deleteByUserId(Long userId);
}