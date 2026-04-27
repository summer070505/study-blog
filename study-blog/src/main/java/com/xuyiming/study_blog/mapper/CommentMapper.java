package com.xuyiming.study_blog.mapper;

import com.xuyiming.study_blog.entity.Comment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CommentMapper {

    // 根据文章ID查询评论列表（按时间正序）
    List<Comment> findByArticleId(@Param("articleId") Long articleId);

    // 插入评论
    int insert(Comment comment);

    // 删除评论（仅作者或管理员可调用）
    int deleteById(@Param("id") Long id);

    // 查询某条评论（用于权限校验）
    Comment findById(@Param("id") Long id);

    // 统计某用户文章收到的评论总数（关联 articles 表）
    int countCommentsByUserId(@Param("userId") Long userId);

    List<Comment> findAll();

    int deleteByArticleId(@Param("articleId") Long articleId);

    @Delete("DELETE FROM comments WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
