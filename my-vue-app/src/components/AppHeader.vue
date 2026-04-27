<template>
  <div class="app-header">
    <div class="logo">
      <router-link to="/">我的学习博客</router-link>
    </div>

    <!-- 桌面端菜单 -->
    <div class="nav-menu desktop-only">
      <el-menu mode="horizontal" router :default-active="activeMenu" :ellipsis="false">
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item v-if="isLoggedIn" index="/my/articles">我的成果</el-menu-item>
        <el-menu-item v-if="isLoggedIn" index="/my/publish">发布成果</el-menu-item>
        <el-menu-item v-if="isLoggedIn" index="/my/dashboard">个人主页</el-menu-item>
      </el-menu>
    </div>

    <!-- 移动端汉堡按钮 -->
    <div class="mobile-menu-btn mobile-only" @click="drawerVisible = true">
      <el-icon><Expand /></el-icon>
    </div>

    <!-- 用户区域（桌面端与移动端共用） -->
    <div class="user-area">
      <template v-if="isLoggedIn">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="32" :src="userAvatar" />
            <span class="nickname desktop-only">{{ userNickname }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">编辑资料</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
      <template v-else>
        <el-button type="primary" @click="$router.push('/login')">登录</el-button>
      </template>
    </div>

    <!-- 移动端抽屉菜单 -->
    <el-drawer v-model="drawerVisible" direction="ltr" size="70%">
      <el-menu mode="vertical" :default-active="activeMenu" @select="handleMenuSelect">
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item v-if="isLoggedIn" index="/my/articles">我的成果</el-menu-item>
        <el-menu-item v-if="isLoggedIn" index="/my/publish">发布成果</el-menu-item>
        <el-menu-item v-if="isLoggedIn" index="/my/dashboard">个人主页</el-menu-item>
        <el-menu-item v-if="isLoggedIn" index="/my/profile">个人资料</el-menu-item>
        <el-menu-item v-if="isLoggedIn" @click="logout">退出登录</el-menu-item>
      </el-menu>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowDown, Expand } from '@element-plus/icons-vue'
import userApi from '@/api/user'

const router = useRouter()
const route = useRoute()
const drawerVisible = ref(false)

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const userNickname = computed(() => {
  const info = localStorage.getItem('userInfo')
  if (info) {
    try {
      const { nickname, username } = JSON.parse(info)
      return nickname || username || '用户'
    } catch(e) { return '用户' }
  }
  return '用户'
})
const userAvatar = computed(() => {
  const info = localStorage.getItem('userInfo')
  if (info) {
    try {
      return JSON.parse(info).avatar || '/default-avatar.png'
    } catch(e) { return '/default-avatar.png' }
  }
  return '/default-avatar.png'
})

const activeMenu = computed(() => route.path)

const handleCommand = async (cmd) => {
  if (cmd === 'logout') {
    await logout()
  } else if (cmd === 'profile') {
    router.push('/my/profile')
  }
}

const handleMenuSelect = (index) => {
  drawerVisible.value = false
  if (index === 'logout') {
    logout()
  } else {
    router.push(index)
  }
}

const logout = async () => {
  try {
    await userApi.logout()
  } catch (error) {
    console.error('退出失败', error)
  } finally {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/login')
  }
}
</script>

<style scoped>
.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  height: 60px;
  background-color: rgba(247, 243, 233, 0.95);
  backdrop-filter: blur(8px);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 100;
}

.logo a {
  font-size: 20px;
  font-weight: bold;
  color: #A67C52;
  text-decoration: none;
  transition: color 0.2s;
}
.logo a:hover {
  color: #8B5E3C;
}

.nav-menu {
  flex: 1;
  margin-left: 40px;
}

/* 覆盖 Element Plus 菜单样式 */
.nav-menu :deep(.el-menu) {
  background-color: transparent !important;
  border-bottom: none;
}
.nav-menu :deep(.el-menu-item) {
  color: #5D4037 !important;
  font-weight: 500;
  transition: all 0.2s;
}
.nav-menu :deep(.el-menu-item.is-active) {
  color: #A67C52 !important;
  background-color: rgba(166, 124, 82, 0.1) !important;
  border-bottom: 2px solid #A67C52;
}
.nav-menu :deep(.el-menu-item:hover) {
  background-color: rgba(166, 124, 82, 0.15) !important;
  color: #8B5E3C !important;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
}

.nickname {
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #5D4037;
  font-weight: 500;
}

.mobile-menu-btn {
  font-size: 24px;
  cursor: pointer;
  margin-right: 12px;
  color: #A67C52;
}
.mobile-menu-btn:hover {
  color: #8B5E3C;
}

/* 响应式：移动端隐藏桌面菜单，显示汉堡按钮 */
@media (max-width: 768px) {
  .desktop-only {
    display: none !important;
  }
  .mobile-only {
    display: block !important;
  }
  .app-header {
    padding: 0 12px;
  }
  .logo a {
    font-size: 18px;
  }
}

@media (min-width: 769px) {
  .mobile-only {
    display: none !important;
  }
}
</style>