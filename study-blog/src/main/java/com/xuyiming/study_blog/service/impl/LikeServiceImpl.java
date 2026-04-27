package com.xuyiming.study_blog.service.impl;

import com.xuyiming.study_blog.mapper.LikeMapper;
import com.xuyiming.study_blog.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LikeServiceImpl implements LikeService {

    @Autowired
    private LikeMapper likeMapper;

    @Override
    public void deleteByArticleId(Long articleId) {
        likeMapper.deleteByArticleId(articleId);
    }

    @Override
    public void deleteByUserId(Long userId) {
        likeMapper.deleteByUserId(userId);
    }
}