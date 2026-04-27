<template>
  <div id="app">

    <AppHeader v-if="!isMyRoute" />
    <main class="main-content" :class="{ 'no-header': isMyRoute }">
      <!-- 登录页不需要额外容器 -->
      <div v-if="isLoginPage" class="login-wrapper">
        <router-view />
      </div>

      <div v-else-if="isMyRoute" class="my-route-wrapper">
        <router-view />
      </div>
      <!-- 其他页面（首页、详情页等）使用统一内容容器 -->
      <div v-else class="content-container">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const isMyRoute = computed(() => {
  return route.path.startsWith('/my') ||
      route.path.startsWith('/admin') ||
      route.path.startsWith('/messages')
})
const isLoginPage = computed(() => route.path === '/login')
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  background-image: url('/login.png');  /* 背景图路径 */
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  background-color: rgba(0, 0, 0, 0.2);
  background-blend-mode: overlay;
}
#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.main-content {
  flex: 1;
}
.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 20px 20px 20px;  /* 顶部增加20px间距 */
  width: 100%;
}
.login-wrapper,
.my-route-wrapper {
  width: 100%;
  height: 100%;
}

/* 响应式适配：移动端缩小内边距 */
@media (max-width: 768px) {
  .content-container {
    padding: 12px;
  }
}
</style>