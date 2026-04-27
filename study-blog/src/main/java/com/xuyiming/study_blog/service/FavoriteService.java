package com.xuyiming.study_blog.service;

import java.util.List;

public interface FavoriteService {
    boolean toggleFavorite(Long userId, Long articleId);
    boolean isFavorited(Long userId, Long articleId);
    List<Long> getUserFavoriteArticleIds(Long userId);
    // FavoriteService.java
    void deleteByArticleId(Long articleId);
    void deleteByUserId(Long userId);
}