package com.xuyiming.study_blog.service.impl;

import com.xuyiming.study_blog.mapper.FavoriteMapper;
import com.xuyiming.study_blog.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Override
    public boolean toggleFavorite(Long userId, Long articleId) {
        if (favoriteMapper.exists(userId, articleId) > 0) {
            favoriteMapper.delete(userId, articleId);
            return false; // 取消收藏
        } else {
            com.xuyiming.study_blog.entity.Favorite favorite = new com.xuyiming.study_blog.entity.Favorite();
            favorite.setUserId(userId);
            favorite.setArticleId(articleId);
            favoriteMapper.insert(favorite);
            return true; // 已收藏
        }
    }

    @Override
    public boolean isFavorited(Long userId, Long articleId) {
        return favoriteMapper.exists(userId, articleId) > 0;
    }

    @Override
    public List<Long> getUserFavoriteArticleIds(Long userId) {
        return favoriteMapper.findArticleIdsByUserId(userId);
    }

    // FavoriteServiceImpl.java
    @Override
    public void deleteByArticleId(Long articleId) {
        favoriteMapper.deleteByArticleId(articleId);
    }

    @Override
    public void deleteByUserId(Long userId) {
        favoriteMapper.deleteByUserId(userId);
    }
}