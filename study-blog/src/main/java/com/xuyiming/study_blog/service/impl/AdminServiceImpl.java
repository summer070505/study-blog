package com.xuyiming.study_blog.service.impl;

import com.xuyiming.study_blog.mapper.*;
import com.xuyiming.study_blog.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private LikeMapper likeMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> result = new HashMap<>();

        // 总数统计
        int totalUsers = userMapper.findAll().size();          // 总用户数
        int totalArticles = articleMapper.findAll(null).size(); // 总文章数
        int totalComments = commentMapper.findAll().size();     // 总评论数
        int totalLikes = likeMapper.countAll();                 // 总点赞数（需在 LikeMapper 中添加）

        result.put("totalUsers", totalUsers);
        result.put("totalArticles", totalArticles);
        result.put("totalComments", totalComments);
        result.put("totalLikes", totalLikes);

        // 近7天新增文章趋势
        List<Map<String, Object>> articleTrend = articleMapper.getLast7DaysArticleCount();
        result.put("articleTrend", articleTrend);

        // 文章分类占比
        List<Map<String, Object>> categoryStats = articleMapper.getCategoryStats();
        result.put("categoryStats", categoryStats);

        return result;
    }
}