package com.xuyiming.study_blog.service;

public interface LikeService {
    void deleteByArticleId(Long articleId);

    void deleteByUserId(Long userId);
}