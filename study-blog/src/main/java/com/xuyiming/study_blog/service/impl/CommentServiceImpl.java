package com.xuyiming.study_blog.service.impl;

import com.xuyiming.study_blog.entity.Comment;
import com.xuyiming.study_blog.mapper.CommentMapper;
import com.xuyiming.study_blog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public List<Comment> getCommentsByArticleId(Long articleId) {
        return commentMapper.findByArticleId(articleId);
    }

    @Override
    public void addComment(Long articleId, Long userId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }
        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setContent(content.trim());
        comment.setParentId(null); // 暂不支持嵌套
        commentMapper.insert(comment);
    }

    @Override
    public void deleteComment(Long commentId, Long userId, boolean isAdmin) {
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        // 仅评论作者或管理员可删除
        if (!comment.getUserId().equals(userId) && !isAdmin) {
            throw new RuntimeException("无权删除此评论");
        }
        commentMapper.deleteById(commentId);
    }

    @Override
    public void replyComment(Long articleId, Long parentId, Long userId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("回复内容不能为空");
        }
        // 检查父评论是否存在且属于同一篇文章
        Comment parent = commentMapper.findById(parentId);
        if (parent == null) {
            throw new RuntimeException("要回复的评论不存在");
        }
        if (!parent.getArticleId().equals(articleId)) {
            throw new RuntimeException("回复的评论不属于该文章");
        }
        Comment reply = new Comment();
        reply.setArticleId(articleId);
        reply.setUserId(userId);
        reply.setContent(content.trim());
        reply.setParentId(parentId);
        commentMapper.insert(reply);
    }

    @Override
    public List<Comment> findAll() {
        return commentMapper.findAll();
    }

    @Override
    public void deleteComment(Long id) {
        Comment comment = commentMapper.findById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        commentMapper.deleteById(id);
    }

    @Override
    public void deleteByArticleId(Long articleId) {
        commentMapper.deleteByArticleId(articleId);
    }

    @Override
    public void deleteByUserId(Long userId) {
        commentMapper.deleteByUserId(userId);
    }
}