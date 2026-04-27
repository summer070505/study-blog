package com.xuyiming.study_blog.service.impl;

import com.xuyiming.study_blog.entity.Follow;
import com.xuyiming.study_blog.mapper.FollowMapper;
import com.xuyiming.study_blog.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FollowServiceImpl implements FollowService {

    @Autowired
    private FollowMapper followMapper;

    @Override
    public void toggleFollow(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) {
            throw new RuntimeException("不能关注自己");
        }
        if (followMapper.exists(followerId, followeeId) > 0) {
            followMapper.delete(followerId, followeeId);
        } else {
            Follow follow = new Follow();
            follow.setFollowerId(followerId);
            follow.setFolloweeId(followeeId);
            followMapper.insert(follow);
        }
    }

    @Override
    public boolean isFollowing(Long followerId, Long followeeId) {
        return followMapper.exists(followerId, followeeId) > 0;
    }

    @Override
    public int getFolloweeCount(Long userId) {
        return followMapper.countFollowees(userId);
    }

    @Override
    public int getFollowerCount(Long userId) {
        return followMapper.countFollowers(userId);
    }

    @Override
    public List<Long> getFolloweeIds(Long userId) {
        return followMapper.findFolloweeIds(userId);
    }

    @Override
    public List<Long> getFollowerIds(Long userId) {
        return followMapper.findFollowerIds(userId);
    }
    @Override
    public void deleteByUserId(Long userId) {
        followMapper.deleteByUserId(userId);
    }
}