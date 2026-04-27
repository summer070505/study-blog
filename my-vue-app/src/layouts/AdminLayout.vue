<template>
  <div class="admin-layout">
    <!-- 左侧侧边栏 -->
    <div class="admin-sidebar">
      <div class="logo">
        <h2>后台管理</h2>
      </div>
      <el-menu
          :default-active="$route.path"
          router
          background-color="#2c3e50"
          text-color="#fff"
          active-text-color="#409EFF"
          class="admin-menu"
      >
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/articles">
          <el-icon><Document /></el-icon>
          <span>文章管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <el-icon><ChatLineRound /></el-icon>
          <span>评论管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>数据仪表盘</span>
        </el-menu-item>
      </el-menu>
      <!-- 回到前台按钮 -->
      <div class="back-to-front">
        <el-button type="info" plain @click="goToFront" style="width: 90%; margin: 0 auto;">
          <el-icon><House /></el-icon>
          回到前台
        </el-button>
      </div>
    </div>

    <!-- 右侧内容区域 -->
    <div class="admin-content">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { User, Document, ChatLineRound, House } from '@element-plus/icons-vue'

const router = useRouter()

const goToFront = () => {
  router.push('/')
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.admin-sidebar {
  width: 250px;
  background-color: #2c3e50;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.logo {
  text-align: center;
  padding: 20px 0;
  border-bottom: 1px solid #3a4a5a;
}

.logo h2 {
  margin: 0;
  font-size: 20px;
  color: #fff;
  font-weight: 500;
}

.admin-menu {
  flex: 1;
  border-right: none;
}

/* 菜单项垂直居中对齐，统一高度 */
.admin-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
  display: flex;
  align-items: center;
  justify-content: flex-start;
}

/* 图标和文字垂直居中 */
.admin-menu .el-menu-item .el-icon {
  margin-right: 8px;
  vertical-align: middle;
}

/* 回到前台按钮容器 */
.back-to-front {
  padding: 20px 0;
  text-align: center;
  border-top: 1px solid #3a4a5a;
}

.admin-content {
  flex: 1;
  overflow-y: auto;
  background-color: #f5f7fa;
  padding: 20px;
}

/* 统一管理页面容器样式 */
.admin-container {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.admin-container h2 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: 500;
  color: #303133;
}

/* 表格样式微调 */
.el-table {
  border-radius: 8px;
  overflow: hidden;
}
</style>