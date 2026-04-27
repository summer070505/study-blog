package com.xuyiming.study_blog.mapper;

import com.xuyiming.study_blog.entity.Favorite;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FavoriteMapper {
    int insert(Favorite favorite);
    int delete(@Param("userId") Long userId, @Param("articleId") Long articleId);
    int exists(@Param("userId") Long userId, @Param("articleId") Long articleId);
    List<Favorite> findByUserId(@Param("userId") Long userId);
    List<Long> findArticleIdsByUserId(@Param("userId") Long userId);
    // FavoriteMapper.java
    int deleteByArticleId(@Param("articleId") Long articleId);

    @Delete("DELETE FROM favorites WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}