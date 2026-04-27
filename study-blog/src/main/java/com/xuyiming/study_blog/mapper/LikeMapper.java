package com.xuyiming.study_blog.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface LikeMapper {

    // 检查是否已点赞
    @Select("SELECT COUNT(*) FROM article_likes WHERE article_id = #{articleId} AND user_id = #{userId}")
    int exists(@Param("articleId") Long articleId, @Param("userId") Long userId);

    // 添加点赞
    @Insert("INSERT INTO article_likes(article_id, user_id) VALUES(#{articleId}, #{userId})")
    int insert(@Param("articleId") Long articleId, @Param("userId") Long userId);

    // 取消点赞
    @Delete("DELETE FROM article_likes WHERE article_id = #{articleId} AND user_id = #{userId}")
    int delete(@Param("articleId") Long articleId, @Param("userId") Long userId);

    // 在 LikeMapper.java 中添加
    @Select("SELECT COUNT(*) FROM article_likes WHERE article_id = #{articleId}")
    int countByArticleId(@Param("articleId") Long articleId);

    @Delete("DELETE FROM article_likes WHERE article_id = #{articleId}")
    int deleteByArticleId(@Param("articleId") Long articleId);

    @Delete("DELETE FROM article_likes WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM article_likes")
    int countAll();
}