import request from '@/utils/request'

export default {
    send(toUserId, content) {
        return request.post(`/messages/send/${toUserId}`, { content })
    },
    getConversation(userId, page = 1, size = 20) {
        return request.get(`/messages/conversation/${userId}`, { params: { page, size } })
    },
    markAllAsRead(userId) {
        return request.put(`/messages/read/${userId}`)
    },
    getUnreadCount() {
        return request.get('/messages/unread/count')
    },
    getRecentConversations() {
        return request.get('/messages/conversations')
    }
}