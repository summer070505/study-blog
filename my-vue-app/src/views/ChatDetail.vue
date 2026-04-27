<template>
  <div class="chat-detail">
    <div class="chat-header">
      <el-button @click="$router.push('/my/messages')" link>返回</el-button>
      <h3>{{ otherUser?.nickname || otherUser?.username || '用户' }}</h3>
    </div>
    <div class="message-list" ref="messageListRef">
      <div v-for="msg in messages" :key="msg.id" class="message-item" :class="{ 'self': msg.fromUserId === currentUserId }">
        <div class="message-bubble">
          <div class="content">{{ msg.content }}</div>
          <div class="time">{{ formatTime(msg.createTime) }}</div>
        </div>
      </div>
    </div>
    <div class="input-area">
      <el-input v-model="inputContent" type="textarea" :rows="2" placeholder="输入消息..." />
      <el-button type="primary" @click="sendMessage" :loading="sending">发送</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import messageApi from '@/api/message'
import userApi from '@/api/user'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const otherUserId = ref(parseInt(route.params.id))
const messages = ref([])
const inputContent = ref('')
const sending = ref(false)
const currentUser = JSON.parse(localStorage.getItem('userInfo') || '{}')
const currentUserId = currentUser.id
const otherUser = ref(null)
const messageListRef = ref(null)

const fetchMessages = async () => {
  const res = await messageApi.getConversation(otherUserId.value, 1, 100)
  if (res.code === 200) {
    messages.value = res.data
    // 标记所有收到的消息为已读
    await messageApi.markAllAsRead(otherUserId.value)
    await nextTick()
    scrollToBottom()
  }
}

const fetchOtherUser = async () => {
  const res = await userApi.getUserInfoById(otherUserId.value)
  if (res.code === 200) otherUser.value = res.data
}

const sendMessage = async () => {
  if (!inputContent.value.trim()) return
  sending.value = true
  try {
    const res = await messageApi.send(otherUserId.value, inputContent.value)
    if (res.code === 200) {
      inputContent.value = ''
      await fetchMessages()
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  } catch (error) {
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

const formatTime = (time) => dayjs(time).format('HH:mm')
const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

onMounted(() => {
  fetchOtherUser()
  fetchMessages()
})
</script>

<style scoped>
.chat-detail {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 100px);
  max-width: 800px;
  margin: 0 auto;
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  overflow: hidden;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
}

.chat-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  background-color: transparent;
}
.chat-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.chat-header :deep(.el-button) {
  color: #A67C52;
  font-weight: 500;
}
.chat-header :deep(.el-button:hover) {
  color: #8B5E3C;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  background-color: transparent;
}

.message-item {
  display: flex;
}
.message-item.self {
  justify-content: flex-end;
}

.message-bubble {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 24px;
  background-color: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}
.message-item.self .message-bubble {
  background-color: #A67C52;
  color: white;
}

.content {
  word-break: break-all;
  font-size: 14px;
  line-height: 1.4;
}
.time {
  font-size: 10px;
  color: #8B5E3C;
  margin-top: 4px;
  text-align: right;
  opacity: 0.7;
}
.message-item.self .time {
  color: rgba(255, 255, 255, 0.8);
}

.input-area {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid rgba(166, 124, 82, 0.2);
  background-color: transparent;
}
.input-area :deep(.el-textarea__inner) {
  border-radius: 24px;
  border: 1px solid rgba(166, 124, 82, 0.3);
  background-color: rgba(255, 255, 255, 0.8);
  transition: all 0.2s;
}
.input-area :deep(.el-textarea__inner:focus) {
  border-color: #A67C52;
  box-shadow: 0 0 0 1px #A67C52;
}
.input-area .el-button--primary {
  background-color: #A67C52;
  border-color: #A67C52;
  border-radius: 30px;
  font-weight: 500;
  padding: 0 20px;
  height: 40px;
}
.input-area .el-button--primary:hover {
  background-color: #8B5E3C;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(166, 124, 82, 0.3);
}

@media (max-width: 768px) {
  .chat-detail {
    height: calc(100vh - 56px);
    margin: 12px;
    border-radius: 24px;
  }
  .chat-header {
    padding: 12px 16px;
  }
  .message-list {
    padding: 12px;
  }
  .message-bubble {
    max-width: 85%;
    padding: 8px 12px;
  }
  .input-area {
    padding: 12px;
    gap: 8px;
  }
  .input-area .el-button--primary {
    padding: 0 16px;
  }
}
</style>