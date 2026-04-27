import request from '@/utils/request'

export default {
    // 1. 获取文章列表（全部）
    getList() {
        // 【修改】加上 /api
        return request({
            url: '/articles/list',
            method: 'get'
        })
    },

    // 【新增】获取特定分类的文章
    // 对应后端：@GetMapping("/category/{category}")
    getByCategory(category) {
        return request({
            url: `/articles/category/${category}`, // 使用路径参数
            method: 'get'
        })
    },

    // 2. 发布/保存文章
    saveArticle(data) {
        return request({
            url: '/articles/save', // 【修改】加上 /api
            method: 'post',
            data: data,
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
    },

    // 【新增】根据ID获取详情
    // 对应后端：@GetMapping("/{id}")
    getById(id) {
        return request({
            url: `/articles/${id}`, // 【修改】加上 /api
            method: 'get'
        })
    },

    // 3. 删除文章
    deleteArticle(id) {
        return request({
            url: `/articles/${id}`, // 【修改】加上 /api
            method: 'delete'
        })
    },

    // 获取当前登录用户的文章列表
    getMyArticles() {
        return request({
            url: '/articles/my',
            method: 'get'
        })
    },

    // 获取文章点赞数
    getLikeCount(id) {
        return request({
            url: `/articles/like/count/${id}`,
            method: 'get'
        })
    },

// 获取当前用户是否已点赞
    getLikeStatus(id) {
        return request({
            url: `/articles/like/status/${id}`,
            method: 'get'
        })
    },

// 点赞/取消点赞
    toggleLike(id) {
        return request({
            url: `/articles/like/${id}`,
            method: 'post'
        })
    },

    // 获取文章评论列表
    getComments(articleId) {
        return request({
            url: `/comments/article/${articleId}`,
            method: 'get'
        })
    },

// 发表评论
    addComment(articleId, content) {
        return request({
            url: `/comments/article/${articleId}`,
            method: 'post',
            data: { content }
        })
    },
    // 回复评论
    replyComment(articleId, parentId, data) {
        return request({
            url: `/comments/reply/${articleId}/${parentId}`,
            method: 'post',
            data
        })
    },

    deleteComment(commentId, role) {
        return request({
            url: `/comments/${commentId}`,
            method: 'delete',
            headers: { 'X-User-Role': role }
        })
    },

    // 搜索文章
    search(params) {
        return request({
            url: '/articles/search',
            method: 'get',
            params
        })
    },

    // 收藏/取消收藏
    toggleFavorite(articleId) {
        return request({
            url: `/articles/favorite/${articleId}`,
            method: 'post'
        })
    },
// 获取收藏状态
    getFavoriteStatus(articleId) {
        return request({
            url: `/articles/favorite/status/${articleId}`,
            method: 'get'
        })
    },
// 获取用户收藏的文章ID列表
    getUserFavorites() {
        return request({
            url: `/articles/favorites`,
            method: 'get'
        })
    },
// 获取用户收藏的文章详情（如果有该接口）
    getFavoriteArticles() {
        return request({
            url: `/articles/favorites/articles`,
            method: 'get'
        })
    }
}