package com.xuyiming.study_blog.controller;

import com.xuyiming.study_blog.entity.User;
import com.xuyiming.study_blog.mapper.LikeMapper;
import com.xuyiming.study_blog.common.JwtUtil;
import com.xuyiming.study_blog.common.Result;
import com.xuyiming.study_blog.common.RequireRole;
import com.xuyiming.study_blog.entity.Article;
import com.xuyiming.study_blog.enums.ArticleCategory;
import com.xuyiming.study_blog.service.ArticleService;
import com.xuyiming.study_blog.service.FavoriteService;
import com.xuyiming.study_blog.service.UserService;
import com.xuyiming.study_blog.util.MinioFileUploadUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType; // 【修正】导入 MediaType
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest; // 【修正】导入 HttpServletRequest

import java.util.List;
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private MinioFileUploadUtil fileUploadUtil;

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public Result<List<Article>> getAllArticles(@RequestHeader(value = "Authorization", required = false) String token) {
        Long currentUserId = null;
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            currentUserId = JwtUtil.getUserIdFromToken(token);
        }
        return Result.success(articleService.findAll(currentUserId));
    }



    // 4. 发布/保存文章
    @PostMapping(value = "/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireRole("USER")
    public Result<Article> saveArticle(
            HttpServletRequest request,
            @RequestHeader("Authorization") String token,
            @RequestPart("article") Article article,
            @RequestPart(value = "coverFile", required = false) MultipartFile coverFile,
            @RequestPart(value = "attachFile", required = false) MultipartFile attachFile) {

        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long currentUserId = JwtUtil.getUserIdFromToken(token);
            if (currentUserId == null) {
                return Result.error("用户未登录");
            }

            // 判断是新增还是更新
            boolean isUpdate = article.getId() != null;
            if (isUpdate) {
                // 查询原文章
                Article existingArticle = articleService.findById(article.getId());
                if (existingArticle == null) {
                    return Result.error("文章不存在");
                }
                // 检查权限：只有作者或管理员可以编辑
                User currentUser = userService.findById(currentUserId);
                boolean isAdmin = currentUser != null && "ADMIN".equals(currentUser.getRole());
                if (!existingArticle.getUserId().equals(currentUserId) && !isAdmin) {
                    return Result.error("无权编辑此文章");
                }
                // 保持原有的 userId 不变（防止前端伪造）
                article.setUserId(existingArticle.getUserId());
            } else {
                // 新增文章：绑定作者 ID
                article.setUserId(currentUserId);
            }

            // 处理文件上传（原有逻辑不变）
            // 注意：如果不上传新文件，coverFile 和 attachFile 为 null，不会覆盖原有字段
            if (coverFile != null && !coverFile.isEmpty()) {
                String filePath = fileUploadUtil.uploadFile(coverFile);
                article.setCoverImage(filePath);
            }
            if (attachFile != null && !attachFile.isEmpty()) {
                String filePath = fileUploadUtil.uploadFile(attachFile);
                article.setAttachment(filePath);
            }

            Article saved = articleService.saveArticle(article);
            return Result.success(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }


    // 5. 删除文章
    @DeleteMapping("/{id}")
    public Result<String> deleteArticle(@PathVariable Long id,
                                        @RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long currentUserId = JwtUtil.getUserIdFromToken(token);
        if (currentUserId == null) {
            return Result.error("用户未登录");
        }

        Article article = articleService.findById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }

        User currentUser = userService.findById(currentUserId);
        boolean isAdmin = currentUser != null && "ADMIN".equals(currentUser.getRole());
        if (!article.getUserId().equals(currentUserId) && !isAdmin) {
            return Result.error("无权删除此文章");
        }

        articleService.deleteArticle(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}")
    public Result<Article> getArticleById(@PathVariable Long id) {
        // 1. 增加浏览量
        articleService.incrementViews(id);
        // 2. 重新查询文章（获取最新数据，包括更新后的 views）
        Article article = articleService.findById(id);
        if (article != null) {
            return Result.success(article);
        } else {
            return Result.error("文章不存在");
        }
    }

    @GetMapping("/my")
    public Result<List<Article>> getMyArticles(@RequestHeader("Authorization") String token) {
        // 去除 "Bearer " 前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        try {
            Long userId = JwtUtil.getUserIdFromToken(token);
            List<Article> articles = articleService.findByUserId(userId);
            return Result.success(articles);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/like/status/{articleId}")
    public Result<Boolean> getLikeStatus(@PathVariable Long articleId,
                                         @RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return Result.success(false);
        }
        token = token.substring(7);
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.success(false);
        }
        boolean liked = likeMapper.exists(articleId, userId) > 0;
        return Result.success(liked);
    }

    /**
     * 获取文章点赞数（公开接口）
     */
    @GetMapping("/like/count/{articleId}")
    public Result<Integer> getLikeCount(@PathVariable Long articleId) {
        int count = likeMapper.countByArticleId(articleId);
        return Result.success(count);
    }

    /**
     * 点赞/取消点赞（需要登录）
     */
    @PostMapping("/like/{articleId}")
    public Result<String> toggleLike(@PathVariable Long articleId,
                                     @RequestHeader("Authorization") String token) {
        // 解析 token 获取 userId
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }

        // 检查是否已点赞
        int exists = likeMapper.exists(articleId, userId);
        if (exists > 0) {
            likeMapper.delete(articleId, userId);
            return Result.success("取消点赞成功");
        } else {
            likeMapper.insert(articleId, userId);
            return Result.success("点赞成功");
        }
    }

    // 搜索文章（支持标题、标签、分类，可选限定当前用户）
    @GetMapping("/search")
    public Result<List<Article>> searchArticles(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ArticleCategory category,
            @RequestParam(defaultValue = "false") boolean my,
            @RequestHeader(value = "Authorization", required = false) String token) {

        Long userId = null;
        Long currentUserId = null;

        // 获取当前登录用户的 ID（用于可见性过滤）
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            currentUserId = JwtUtil.getUserIdFromToken(token);
        }

        if (my) {
            // 如果需要查询当前用户的文章，使用 userId（即作者ID）
            if (currentUserId == null) {
                return Result.error("请先登录");
            }
            userId = currentUserId;
        }

        List<Article> articles = articleService.search(keyword, category, userId, currentUserId);
        return Result.success(articles);
    }



    // 收藏/取消收藏
    @PostMapping("/favorite/{articleId}")
    public Result<Boolean> toggleFavorite(@PathVariable Long articleId,
                                          @RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("请先登录");
        }
        boolean favorited = favoriteService.toggleFavorite(userId, articleId);
        return Result.success(favorited);
    }

    // 查询当前用户是否收藏了某篇文章
    @GetMapping("/favorite/status/{articleId}")
    public Result<Boolean> getFavoriteStatus(@PathVariable Long articleId,
                                             @RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return Result.success(false);
        }
        token = token.substring(7);
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.success(false);
        }
        boolean favorited = favoriteService.isFavorited(userId, articleId);
        return Result.success(favorited);
    }

    // 获取当前用户收藏的文章列表（需要分页，可复用之前的文章列表接口，这里返回文章ID列表）
    @GetMapping("/favorites")
    public Result<List<Long>> getUserFavorites(@RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        List<Long> articleIds = favoriteService.getUserFavoriteArticleIds(userId);
        return Result.success(articleIds);
    }

    @GetMapping("/favorites/articles")
    public Result<List<Article>> getFavoriteArticles(@RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        List<Long> articleIds = favoriteService.getUserFavoriteArticleIds(userId);
        if (articleIds.isEmpty()) {
            return Result.success(List.of());
        }
        List<Article> articles = articleService.findByUserFavorites(articleIds);
        return Result.success(articles);
    }

    @GetMapping("/category/{category}")
    public Result<List<Article>> getByCategory(@PathVariable ArticleCategory category) {
        return Result.success(articleService.findByCategory(category));
    }

}