import request from '@/utils/request'

export const login = (data) => request.post('/user/login', data)
export const register = (data) => request.post('/user/register', data)
export const getUserInfo = () => request.get('/user/info')
export const updateProfile = (data) => request.put('/user/profile', data)
export const changePassword = (userId, oldPassword, newPassword) => request({
    url: '/user/password',
    method: 'put',
    params: { userId, oldPassword, newPassword }
})
export const uploadAvatar = (formData) => request.post('/user/avatar', formData)
export const getStats = () => request.get('/user/stats')
export const getUserInfoById = (userId) => {
    return request.get(`/user/${userId}`)
}
export const logout = () => request.post('/user/logout')
const userApi = {
    login,
    register,
    getUserInfo,
    updateProfile,
    changePassword,
    uploadAvatar,
    getStats,
    getUserInfoById,
    logout,
}
export default userApi