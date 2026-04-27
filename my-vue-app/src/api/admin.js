import request from '@/utils/request'

export default {
    // 用户管理
    getUsers() {
        return request.get('/admin/users')
    },
    updateUserRole(id, role) {
        return request.put(`/admin/users/${id}/role`, null, { params: { role } })
    },
    deleteUser(id) {
        return request.delete(`/admin/users/${id}`)
    },
    resetPassword(userId) {
        return request.put(`/admin/users/${userId}/reset-password`)
    },
    // 文章管理
    getArticles() {
        return request.get('/admin/articles')
    },
    deleteArticle(id) {
        return request.delete(`/admin/articles/${id}`)
    },
    // 评论管理
    getComments() {
        return request.get('/admin/comments')
    },
    deleteComment(id) {
        return request.delete(`/admin/comments/${id}`)
    },
    // 仪表盘统计
    getDashboardStats() {
        return request.get('/admin/dashboard/stats')
    }
}