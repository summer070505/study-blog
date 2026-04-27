import request from '@/utils/request'

export default {
    toggle(followeeId) {
        return request.post(`/follow/${followeeId}`)
    },
    getStatus(followeeId) {
        return request.get(`/follow/status/${followeeId}`)
    },
    getStats(userId) {
        return request.get(`/follow/stats/${userId}`)
    },
    getList(url) {
        return request.get(url)
    },
    // 获取关注列表（某人关注的用户）
    getFollowing(userId) {
        return request.get(`/follow/following/${userId}`)
    },
// 获取粉丝列表（关注某人的人）
    getFollowers(userId) {
        return request.get(`/follow/followers/${userId}`)
    }
}