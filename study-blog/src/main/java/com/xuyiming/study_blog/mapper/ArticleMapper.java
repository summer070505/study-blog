package com.xuyiming.study_blog.mapper;

import com.xuyiming.study_blog.entity.Article;
import com.xuyiming.study_blog.enums.ArticleCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ArticleMapper {

    // 2. 根据ID查询
    Article findById(Long id);

    // 3. 保存文章 (对应 JPA 的 save)
    void insert(Article article);

    // 4. 更新文章
    void update(Article article);

    // 5. 删除文章
    void deleteById(Long id);

    // --- 对应你原来 ArticleRepository 里的自定义方法 ---

    // 根据标题模糊查询 (对应 findByTitleContaining)
    List<Article> findByTitleContaining(String keyword);

    // 根据分类查询 (对应 findByCategory)
    List<Article> findByCategory(ArticleCategory category);

    // 根据用户ID查询文章列表
    List<Article> findByUserId(Long userId);

    // 统计用户文章总数
    int countByUserId(Long userId);

    // 统计用户所有文章总浏览量（需要 articles 表有 views 字段）
    Long sumViewsByUserId(Long userId);

    // 统计用户所有文章总点赞数（如果从文章表直接统计，但你说用单独表，可以暂时不用）
     Long sumLikesByUserId(Long userId);

    // 统计用户收到的总评论数
    int countCommentsByUserId(Long userId);

    // 按月统计用户文章数量（近6个月）
    List<Map<String, Object>> getMonthlyArticleCount(Long userId);

    List<Article> findAll(@Param("currentUserId") Long currentUserId);
    List<Article> search(@Param("keyword") String keyword,
                         @Param("category") ArticleCategory category,
                         @Param("userId") Long userId,
                         @Param("currentUserId") Long currentUserId);

    List<Article> findByUserFavorites(@Param("list") List<Long> articleIds);

    // 增加文章浏览量
    void incrementViews(@Param("id") Long id);

    // 在 ArticleMapper 接口中添加
    List<Long> findIdsByUserId(@Param("userId") Long userId);

    List<Map<String, Object>> getLast7DaysArticleCount();

    List<Map<String, Object>> getCategoryStats();



}