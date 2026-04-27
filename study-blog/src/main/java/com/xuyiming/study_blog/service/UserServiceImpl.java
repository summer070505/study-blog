package com.xuyiming.study_blog.service;

import com.xuyiming.study_blog.common.JwtUtil;
import com.xuyiming.study_blog.entity.User;
import com.xuyiming.study_blog.mapper.ArticleMapper;
import com.xuyiming.study_blog.mapper.CommentMapper;
import com.xuyiming.study_blog.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired(required = false)   // 如果没有评论表，允许为 null
    private CommentMapper commentMapper;

    @Autowired private ArticleService articleService;
    @Autowired private CommentService commentService;
    @Autowired private LikeService likeService;
    @Autowired private FavoriteService favoriteService;
    @Autowired private FollowService followService;
    @Autowired private MessageService messageService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void register(String username, String password) {
        User existingUser = userMapper.findByUsername(username);
        if (existingUser != null) {
            throw new RuntimeException("用户名 " + username + " 已存在！");
        }

        String encodedPassword = passwordEncoder.encode(password);
        User user = new User();
        user.setUsername(username);
        user.setPassword(encodedPassword);
        user.setRole("admin".equals(username) ? "ADMIN" : "USER");
        userMapper.insert(user);
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        String token = JwtUtil.generateToken(claims);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        user.setPassword(null);
        result.put("userInfo", user);
        return result;
    }

    @Override
    public User getUserInfoByToken(String token) {
        try {
            Claims claims = JwtUtil.parseToken(token);
            Object userIdObj = claims.get("userId");
            Long userId = null;
            if (userIdObj instanceof Integer) {
                userId = ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof Long) {
                userId = (Long) userIdObj;
            }
            if (userId != null) {
                return userMapper.selectById(userId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void updateProfile(User user) {
        userMapper.updateById(user);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码输入错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    @Override
    public Map<String, Object> getUserStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 文章总数
        int articleCount = articleMapper.countByUserId(userId);
        stats.put("articleCount", articleCount);

        // 总浏览量
        Long totalViews = articleMapper.sumViewsByUserId(userId);
        stats.put("totalViews", totalViews != null ? totalViews : 0L);

        // 总点赞数（从 article_likes 表统计）
        Long totalLikes = articleMapper.sumLikesByUserId(userId);
        stats.put("totalLikes", totalLikes != null ? totalLikes : 0L);

        // 总评论数（从 comments 表统计）
        int totalComments = commentMapper.countCommentsByUserId(userId);
        stats.put("totalComments", totalComments);

        // 近6个月文章发布趋势
        List<Map<String, Object>> monthlyActivity = articleMapper.getMonthlyArticleCount(userId);
        List<String> months = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthStart = now.minusMonths(i);
            String month = monthStart.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            months.add(month);
            int count = 0;
            for (Map<String, Object> item : monthlyActivity) {
                if (month.equals(item.get("month"))) {
                    count = ((Number) item.get("count")).intValue();
                    break;
                }
            }
            counts.add(count);
        }
        Map<String, Object> activity = new HashMap<>();
        activity.put("months", months);
        activity.put("counts", counts);
        stats.put("monthlyActivity", activity);

        return stats;
    }


    // ========== 原有方法（如有需要请保留） ==========
    @Override
    public List<User> findAll() {
        return userMapper.findAll();
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public void updateUserRole(Long userId, String role) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setRole(role);
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 1. 删除用户的所有文章（会级联删除每篇文章的评论、点赞、收藏）
        articleService.deleteArticlesByUserId(userId);
        // 2. 删除用户直接发表的评论（可能在其他文章下，未被文章删除级联清理）
        commentService.deleteByUserId(userId);
        // 3. 删除用户的点赞记录（可能点赞其他文章）
        likeService.deleteByUserId(userId);
        // 4. 删除用户的收藏记录
        favoriteService.deleteByUserId(userId);
        // 5. 删除用户的关注关系
        followService.deleteByUserId(userId);
        // 6. 删除用户的私信记录
        messageService.deleteByUserId(userId);
        // 7. 最后删除用户本身
        userMapper.deleteById(userId);
    }

    @Override
    public User findById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public List<User> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return userMapper.selectByIds(ids);
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 对密码进行加密
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword);
        userMapper.updateById(user);
    }
}