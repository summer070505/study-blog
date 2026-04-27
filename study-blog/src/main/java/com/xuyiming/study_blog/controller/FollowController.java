package com.xuyiming.study_blog.controller;

import com.xuyiming.study_blog.common.JwtUtil;
import com.xuyiming.study_blog.common.Result;
import com.xuyiming.study_blog.entity.User;
import com.xuyiming.study_blog.service.FollowService;
import com.xuyiming.study_blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/follow")
public class FollowController {

    @Autowired
    private FollowService followService;

    @Autowired
    private UserService userService;

    // 关注/取消关注
    @PostMapping("/{followeeId}")
    public Result<String> toggleFollow(@PathVariable Long followeeId,
                                       @RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long followerId = JwtUtil.getUserIdFromToken(token);
        if (followerId == null) {
            return Result.error("请先登录");
        }
        try {
            followService.toggleFollow(followerId, followeeId);
            return Result.success("操作成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 查询是否已关注
    @GetMapping("/status/{followeeId}")
    public Result<Boolean> getFollowStatus(@PathVariable Long followeeId,
                                           @RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return Result.success(false);
        }
        token = token.substring(7);
        Long followerId = JwtUtil.getUserIdFromToken(token);
        if (followerId == null) {
            return Result.success(false);
        }
        boolean following = followService.isFollowing(followerId, followeeId);
        return Result.success(following);
    }

    // 查询用户的关注数和粉丝数
    @GetMapping("/stats/{userId}")
    public Result<Map<String, Integer>> getFollowStats(@PathVariable Long userId) {
        int followeeCount = followService.getFolloweeCount(userId);
        int followerCount = followService.getFollowerCount(userId);
        Map<String, Integer> stats = new HashMap<>();
        stats.put("followeeCount", followeeCount);
        stats.put("followerCount", followerCount);
        return Result.success(stats);
    }

    // 获取用户的关注列表（对方用户ID列表）
    @GetMapping("/following/{userId}")
    public Result<List<User>> getFollowing(@PathVariable Long userId) {
        List<Long> followeeIds = followService.getFolloweeIds(userId);
        if (followeeIds.isEmpty()) {
            return Result.success(List.of());
        }
        List<User> users = userService.findByIds(followeeIds);
        // 移除密码等敏感信息
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    // 获取用户的粉丝列表
    @GetMapping("/followers/{userId}")
    public Result<List<User>> getFollowers(@PathVariable Long userId) {
        List<Long> followerIds = followService.getFollowerIds(userId);
        if (followerIds.isEmpty()) {
            return Result.success(List.of());
        }
        List<User> users = userService.findByIds(followerIds);
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }
}