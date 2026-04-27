package com.xuyiming.study_blog.service;

import com.xuyiming.study_blog.entity.Comment;
import java.util.List;

public interface CommentService {
    List<Comment> getCommentsByArticleId(Long articleId);
    void addComment(Long articleId, Long userId, String content);
    void deleteComment(Long commentId, Long userId, boolean isAdmin);
    // 回复某条评论
    void replyComment(Long articleId, Long parentId, Long userId, String content);

    List<Comment> findAll();
    void deleteComment(Long id);
    void deleteByArticleId(Long articleId);

    void deleteByUserId(Long userId);
}