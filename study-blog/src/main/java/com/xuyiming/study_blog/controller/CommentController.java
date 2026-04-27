package com.xuyiming.study_blog.controller;

import com.xuyiming.study_blog.common.JwtUtil;
import com.xuyiming.study_blog.common.Result;
import com.xuyiming.study_blog.entity.Comment;
import com.xuyiming.study_blog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    // 获取某篇文章的评论列表
    @GetMapping("/article/{articleId}")
    public Result<List<Comment>> getComments(@PathVariable Long articleId) {
        List<Comment> comments = commentService.getCommentsByArticleId(articleId);
        return Result.success(comments);
    }

    // 发表评论
    @PostMapping("/article/{articleId}")
    public Result<Map<String, String>> addComment(@PathVariable Long articleId,
                                                  @RequestBody Map<String, String> body,
                                                  @RequestHeader("Authorization") String token) {
        String content = body.get("content");
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("请先登录");
        }
        try {
            commentService.addComment(articleId, userId, content);
            Map<String, String> result = new HashMap<>();
            result.put("message", "评论成功");
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 删除评论
    @DeleteMapping("/{commentId}")
    public Result<String> deleteComment(@PathVariable Long commentId,
                                        @RequestHeader("Authorization") String token,
                                        @RequestHeader(value = "X-User-Role", required = false) String role) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("请先登录");
        }
        boolean isAdmin = "ADMIN".equals(role);
        try {
            commentService.deleteComment(commentId, userId, isAdmin);
            return Result.success("删除成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 回复某条评论
    @PostMapping("/reply/{articleId}/{parentId}")
    public Result<Map<String, String>> replyComment(@PathVariable Long articleId,
                                                    @PathVariable Long parentId,
                                                    @RequestBody Map<String, String> body,
                                                    @RequestHeader("Authorization") String token) {
        String content = body.get("content");
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("请先登录");
        }
        try {
            commentService.replyComment(articleId, parentId, userId, content);
            Map<String, String> result = new HashMap<>();
            result.put("message", "回复成功");
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}