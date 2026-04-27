<template>
  <div class="message-list-container">
    <div class="message-header">
      <el-button @click="goBack" link>
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h3>私信</h3>
      <div class="placeholder"></div>
    </div>

    <div class="message-list">
      <div v-if="conversations.length === 0" class="empty">暂无消息</div>
      <div v-else class="conversation-list">
        <div v-for="conv in conversations" :key="conv.id" class="conversation-item" @click="openChat(conv)">
          <el-avatar :size="40" :src="conv.userAvatar || defaultAvatar" />
          <div class="info">
            <div class="name">{{ conv.username || '用户' }}</div>
            <div class="last-msg">{{ conv.content }}</div>
          </div>
          <div class="time">{{ formatDate(conv.createTime) }}</div>
          <div v-if="!conv.isRead && conv.toUserId === currentUserId" class="unread-badge">新</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import messageApi from '@/api/message'
import userApi from '@/api/user'
import dayjs from 'dayjs'

const router = useRouter()
const conversations = ref([])
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
const currentUser = JSON.parse(localStorage.getItem('userInfo') || '{}')
const currentUserId = currentUser.id

const goBack = () => {
  router.push('/my/dashboard')
}

const fetchConversations = async () => {
  const res = await messageApi.getRecentConversations()
  if (res.code === 200) {
    const convs = res.data
    for (let conv of convs) {
      const otherId = conv.fromUserId === currentUserId ? conv.toUserId : conv.fromUserId
      const userRes = await userApi.getUserInfoById(otherId)
      if (userRes.code === 200) {
        conv.username = userRes.data.nickname || userRes.data.username
        conv.userAvatar = userRes.data.avatar
      }
    }
    conversations.value = convs
  } else {
    ElMessage.error(res.msg || '加载失败')
  }
}

const openChat = (conv) => {
  const otherId = conv.fromUserId === currentUserId ? conv.toUserId : conv.fromUserId
  router.push(`/my/messages/chat/${otherId}`)
}

const formatDate = (time) => time ? dayjs(time).format('MM-DD HH:mm') : ''

onMounted(() => {
  fetchConversations()
})
</script>

<style scoped>
.message-list-container {
  max-width: 800px;
  margin: 0 auto;
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  overflow: hidden;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
}
.message-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  background-color: transparent;
}
.message-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.message-header :deep(.el-button) {
  color: #A67C52;
  font-weight: 500;
}
.message-header :deep(.el-button:hover) {
  color: #8B5E3C;
}
.placeholder {
  width: 60px;
}
.message-list {
  padding: 0;
}
.conversation-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  border-bottom: 1px solid rgba(166, 124, 82, 0.15);
  cursor: pointer;
  transition: background 0.2s;
}
.conversation-item:last-child {
  border-bottom: none;
}
.conversation-item:hover {
  background-color: rgba(166, 124, 82, 0.1);
}
.info {
  flex: 1;
}
.name {
  font-weight: 600;
  margin-bottom: 4px;
  color: #333;
}
.last-msg {
  font-size: 13px;
  color: #8B5E3C;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.time {
  font-size: 12px;
  color: #8B5E3C;
  opacity: 0.7;
}
.unread-badge {
  background-color: #f56c6c;
  color: white;
  border-radius: 20px;
  padding: 2px 8px;
  font-size: 12px;
  line-height: 18px;
  font-weight: 500;
}
.empty {
  text-align: center;
  padding: 40px;
  color: #8B5E3C;
}
@media (max-width: 768px) {
  .message-list-container {
    margin: 12px;
    border-radius: 24px;
  }
  .message-header {
    padding: 12px 16px;
  }
  .conversation-item {
    padding: 12px 16px;
    gap: 10px;
  }
  .el-avatar {
    width: 36px;
    height: 36px;
  }
  .name {
    font-size: 15px;
  }
  .last-msg {
    font-size: 12px;
  }
}
</style>