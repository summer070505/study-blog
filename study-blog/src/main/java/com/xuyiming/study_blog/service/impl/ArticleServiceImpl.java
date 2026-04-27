package com.xuyiming.study_blog.service.impl;

import com.xuyiming.study_blog.entity.Article;
import com.xuyiming.study_blog.enums.ArticleCategory;
import com.xuyiming.study_blog.mapper.ArticleMapper;
import com.xuyiming.study_blog.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArticleServiceImpl implements ArticleService {

    // 注入 Mapper
    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private CommentService commentService;   // 新增
    @Autowired
    private LikeService likeService;


    /**
     * 根据ID查询文章
     */
    @Override
    public Article findById(Long id) {
        String cacheKey = "article:" + id;
        // 1. 从缓存获取（使用泛型方法）
        Article article = redisService.get(cacheKey, Article.class);
        if (article != null) {
            return article;
        }
        // 2. 缓存未命中，查数据库
        article = articleMapper.findById(id);
        if (article != null) {
            redisService.set(cacheKey, article, 3600);
        }
        return article;
    }
    /**
     * 删除文章
     */
    @Override
    public void deleteArticle(Long id) {
        // 1. 检查文章是否存在
        Article article = articleMapper.findById(id);
        if (article == null) {
            throw new RuntimeException("文章不存在，无法删除");
        }

        // 2. 删除关联数据（保持数据完整性）
        favoriteService.deleteByArticleId(id);   // 删除所有收藏记录
        commentService.deleteByArticleId(id);
        likeService.deleteByArticleId(id);
        // 如果消息表中有关联 articleId 的字段，也需要删除
        // messageService.deleteByArticleId(id);

        // 3. 删除文章
        articleMapper.deleteById(id);

        // 4. 清除 Redis 缓存
        redisService.delete("article:" + id);
    }

    /**
     * 保存或更新文章
     */
    @Override
    public Article saveArticle(Article article) {

        if (article.getContent() != null && !article.getContent().isEmpty()) {
            // 自定义 Safelist：允许常用文本标签 + img，允许 src 任何值（包括相对路径）
            Safelist safeList = Safelist.relaxed()
                    .addTags("img")
                    .addAttributes("img", "src", "alt", "title", "width", "height");
            // 关键：不限制协议，允许任何 src（包括 data: 等，但相对路径不受影响）
            // 因为相对路径没有协议，不会被过滤。如果依然被过滤，可以暂时不用 Jsoup 清理 img
            String safeContent = Jsoup.clean(article.getContent(), safeList);
            article.setContent(safeContent);
        }
        // 如果是新增文章（没有ID）
        if (article.getId() == null) {
            article.setCreateTime(LocalDateTime.now());
            articleMapper.insert(article);
        } else {
            // 如果是修改文章（有ID）
            article.setUpdateTime(LocalDateTime.now());
            articleMapper.update(article);
            // 更新后删除缓存
            redisService.delete("article:" + article.getId());
        }
        return article;

    }

    /**
     * 根据标题关键词搜索
     */
    @Override
    public List<Article> searchByTitle(String keyword) {
        return articleMapper.findByTitleContaining(keyword);
    }

    /**
     * 根据分类查询
     */
    @Override
    public List<Article> findByCategory(ArticleCategory category) {
        return articleMapper.findByCategory(category);
    }

    @Override
    public List<Article> findByUserId(Long userId) {
        return articleMapper.findByUserId(userId);
    }


    @Override
    public List<Article> findByUserFavorites(List<Long> articleIds) {
        if (articleIds == null || articleIds.isEmpty()) return List.of();
        return articleMapper.findByUserFavorites(articleIds);
    }

    @Override
    public void incrementViews(Long id) {

        articleMapper.incrementViews(id);
        // 清除缓存，使下次查询重新从数据库加载
        redisService.delete("article:" + id);
    }

    @Override
    public List<Article> findAll(Long currentUserId) {
        return articleMapper.findAll(currentUserId);
    }

    @Override
    public List<Article> search(String keyword, ArticleCategory category, Long userId, Long currentUserId) {
        return articleMapper.search(keyword, category, userId, currentUserId);
    }

    @Override
    @Transactional
    public void deleteArticlesByUserId(Long userId) {
        List<Long> articleIds = articleMapper.findIdsByUserId(userId);
        for (Long articleId : articleIds) {
            deleteArticle(articleId); // 复用现有方法，会级联删除评论、点赞、收藏
        }
    }
}