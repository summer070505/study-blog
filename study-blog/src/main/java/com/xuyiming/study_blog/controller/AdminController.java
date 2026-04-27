package com.xuyiming.study_blog.controller;

import com.xuyiming.study_blog.common.Result;
import com.xuyiming.study_blog.common.RequireRole;
import com.xuyiming.study_blog.entity.Article;
import com.xuyiming.study_blog.entity.Comment;
import com.xuyiming.study_blog.entity.User;
import com.xuyiming.study_blog.service.AdminService;
import com.xuyiming.study_blog.service.ArticleService;
import com.xuyiming.study_blog.service.CommentService;
import com.xuyiming.study_blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequireRole("ADMIN") // 所有接口都需要 ADMIN 角色
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ArticleService articleService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private AdminService adminService;

    // 用户管理
    @GetMapping("/users")
    public Result<List<User>> getAllUsers() {
        return Result.success(userService.findAll());
    }

    @PutMapping("/users/{id}/role")
    public Result<String> updateUserRole(@PathVariable Long id, @RequestParam String role) {
        userService.updateUserRole(id, role);
        return Result.success("角色更新成功");
    }

    @DeleteMapping("/users/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("用户删除成功");
    }

    @GetMapping("/articles")
    public Result<List<Article>> getAllArticles() {
        // 管理员后台查看所有文章，不受可见性限制，传入 null 即可
        return Result.success(articleService.findAll(null));
    }

    @DeleteMapping("/articles/{id}")
    public Result<String> deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.success("文章删除成功");
    }

    // 评论管理
    @GetMapping("/comments")
    public Result<List<Comment>> getAllComments() {
        return Result.success(commentService.findAll());
    }

    @DeleteMapping("/comments/{id}")
    public Result<String> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success("评论删除成功");
    }

    // AdminController.java
    @PutMapping("/users/{id}/reset-password")
    public Result<String> resetPassword(@PathVariable Long id) {
        // 可以生成随机密码或使用固定默认密码，这里使用固定默认密码 123456
        String defaultPassword = "abc123456";
        userService.resetPassword(id, defaultPassword);
        return Result.success("密码已重置为 " + defaultPassword);
    }

    // AdminController.java
    @GetMapping("/dashboard/stats")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = adminService.getDashboardStats();
        return Result.success(stats);
    }

}