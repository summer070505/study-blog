<template>
  <div class="follow-list-container">
    <div class="top-nav">
      <el-page-header @back="goBack">
        <template #content>
          <span class="breadcrumb-text">{{ pageTitle }}</span>
        </template>
      </el-page-header>
    </div>

    <div class="follow-list">
      <div v-if="users.length === 0" class="empty-tip">
        <el-empty :description="emptyText" />
      </div>
      <div v-else class="user-list">
        <div v-for="user in users" :key="user.id" class="user-item">
          <div class="user-info" @click="goToUserHome(user.id)">
            <el-avatar :size="50" :src="user.avatar || defaultAvatar" />
            <div class="info">
              <div class="nickname">{{ user.nickname || user.username }}</div>
              <div class="username">@{{ user.username }}</div>
            </div>
          </div>
          <!-- 仅在关注列表中显示取消关注按钮 -->
          <el-button v-if="isFollowing" type="danger" size="small" plain @click.stop="unfollow(user.id)">
            取消关注
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import followApi from '@/api/follow'

const route = useRoute()
const router = useRouter()
const users = ref([])
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const isFollowing = computed(() => route.name === 'Following')
const pageTitle = computed(() => isFollowing.value ? '我的关注' : '我的粉丝')
const emptyText = computed(() => isFollowing.value ? '暂无关注的人' : '暂无粉丝')

const fetchList = async () => {
  const currentUser = JSON.parse(localStorage.getItem('userInfo') || '{}')
  const userId = currentUser.id
  if (!userId) return
  try {
    let res
    if (isFollowing.value) {
      res = await followApi.getFollowing(userId)
    } else {
      res = await followApi.getFollowers(userId)
    }
    if (res.code === 200) {
      users.value = res.data
    } else {
      ElMessage.error(res.msg || '加载失败')
    }
  } catch (error) {
    ElMessage.error('加载失败')
    console.error(error)
  }
}

const unfollow = (followeeId) => {
  ElMessageBox.confirm('确定取消关注吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await followApi.toggle(followeeId) // 复用切换关注接口
      if (res.code === 200) {
        ElMessage.success('已取消关注')
        // 从列表中移除该用户
        users.value = users.value.filter(u => u.id !== followeeId)
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const goBack = () => router.back()
const goToUserHome = (userId) => {
  router.push(`/user/${userId}`)
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.follow-list-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0;
}

.top-nav {
  margin-bottom: 24px;
}

.breadcrumb-text {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.user-list {
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  overflow: hidden;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
}

.user-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  transition: background-color 0.2s;
}
.user-item:last-child {
  border-bottom: none;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  flex: 1;
  border-radius: 24px;
  padding: 4px;
  transition: background-color 0.2s;
}
.user-info:hover {
  background-color: rgba(166, 124, 82, 0.1);
}

.info {
  flex: 1;
}
.nickname {
  font-weight: 600;
  font-size: 16px;
  color: #333;
}
.username {
  font-size: 13px;
  color: #8B5E3C;
  margin-top: 2px;
}

/* 取消关注按钮样式 */
:deep(.el-button--danger.is-plain) {
  border-radius: 30px;
  background-color: transparent;
  border-color: #f56c6c;
  color: #f56c6c;
  font-weight: 500;
  padding: 6px 16px;
}
:deep(.el-button--danger.is-plain:hover) {
  background-color: rgba(245, 108, 108, 0.1);
  border-color: #f56c6c;
  color: #f56c6c;
  transform: translateY(-2px);
}

.empty-tip {
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  padding: 40px;
  text-align: center;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
}
:deep(.el-empty__description) {
  color: #8B5E3C;
}

/* 响应式 */
@media (max-width: 768px) {
  .follow-list-container {
    margin: 12px;
  }
  .user-item {
    padding: 12px 16px;
  }
  .user-info {
    gap: 12px;
  }
  .nickname {
    font-size: 15px;
  }
  :deep(.el-button--danger.is-plain) {
    padding: 5px 12px;
    font-size: 12px;
  }
}
</style>