package com.xuyiming.study_blog.service;

import com.xuyiming.study_blog.entity.Article;
import com.xuyiming.study_blog.enums.ArticleCategory;

import java.util.List;
import java.util.Map;

public interface ArticleService {

    Article findById(Long id);
    Article saveArticle(Article article);
    List<Article> searchByTitle(String keyword);
    // 在接口中添加这个方法
    List<Article> findByCategory(ArticleCategory category);
    void deleteArticle(Long id);

    List<Article> findByUserId(Long userId);
    List<Article> findByUserFavorites(List<Long> articleIds);
    void incrementViews(Long id);
    List<Article> findAll(Long currentUserId);
    List<Article> search(String keyword, ArticleCategory category, Long userId, Long currentUserId);

    void deleteArticlesByUserId(Long userId);

}