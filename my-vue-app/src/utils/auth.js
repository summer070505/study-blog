// src/utils/auth.js
import { useAuthStore } from '@/stores/auth'

// 获取Token
export const getToken = () => {
  const authStore = useAuthStore()
  return authStore.token
}

// 设置Token
export const setToken = (token) => {
  const authStore = useAuthStore()
  authStore.setToken(token)
}

// 删除Token
export const removeToken = () => {
  const authStore = useAuthStore()
  authStore.clearAuth()
}

// 获取用户信息
export const getUserInfo = () => {
  const authStore = useAuthStore()
  return authStore.userInfo
}

// 设置用户信息
export const setUserInfo = (userInfo) => {
  const authStore = useAuthStore()
  authStore.setUserInfo(userInfo)
}

// 删除用户信息
export const removeUserInfo = () => {
  const authStore = useAuthStore()
  authStore.clearAuth()
}

// 清除所有认证信息
export const clearAuth = () => {
  const authStore = useAuthStore()
  authStore.clearAuth()
}// src/utils/auth.js