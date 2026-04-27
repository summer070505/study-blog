<template>
  <div class="login-container">
    <div class="login-card">
      <div class="card-header">
        <h2>{{ isLogin ? '欢迎回来' : '创建账号' }}</h2>
        <p class="subtitle">{{ isLogin ? '请登录您的账户' : '注册成为新用户' }}</p>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
        <el-form-item prop="username">
          <el-input
              v-model="form.username"
              placeholder="用户名"
              :prefix-icon="User"
              size="large"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              show-password
              :prefix-icon="Lock"
              size="large"
          />
        </el-form-item>

        <el-form-item prop="confirmPassword" v-if="!isLogin">
          <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="确认密码"
              show-password
              :prefix-icon="Key"
              size="large"
          />
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              @click="submitForm"
              :loading="loading"
              size="large"
              class="submit-btn"
          >
            {{ isLogin ? '登录' : '注册' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="toggle-link">
        <span @click="toggleMode">
          {{ isLogin ? '没有账号？立即注册' : '已有账号？返回登录' }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Lock, Key } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { login, register } from '@/api/user'

const router = useRouter()
const isLogin = ref(true)
const loading = ref(false)
const formRef = ref(null)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const rules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 15, message: '长度在 3 到 15 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    {
      validator: (rule, value, callback) => {
        if (isLogin.value) return callback()
        if (!value) return callback(new Error('请再次输入密码'))
        if (value !== form.password) return callback(new Error('两次输入的密码不一致'))
        callback()
      },
      trigger: 'blur'
    }
  ]
})

// 隐藏顶部导航栏（登录页不需要）
onMounted(() => {
  const header = document.querySelector('.app-header')
  if (header) header.style.display = 'none'
})
onUnmounted(() => {
  const header = document.querySelector('.app-header')
  if (header) header.style.display = ''
})

const toggleMode = () => {
  isLogin.value = !isLogin.value
  nextTick(() => {
    formRef.value?.resetFields()
  })
}

const submitForm = () => {
  if (!formRef.value) return

  formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        let res
        if (isLogin.value) {
          res = await login(form)
          if (res.code === 200) {
            const token = res.data?.token
            const userInfo = res.data?.userInfo
            if (token) {
              localStorage.setItem('token', token)
              if (userInfo) localStorage.setItem('userInfo', JSON.stringify(userInfo))
              ElMessage.success('登录成功！')
              window.location.href = '/my/articles'
            } else {
              ElMessage.error('登录响应数据异常，请重试')
            }
          } else {
            ElMessage.error(res.msg || res.message || '登录失败')
          }
        } else {
          res = await register(form)
          if (res.code === 200) {
            ElMessage.success('注册成功，请登录！')
            isLogin.value = true
            formRef.value.resetFields()
          } else {
            ElMessage.error(res.msg || res.message || '注册失败')
          }
        }
      } catch (error) {
        console.error('请求异常:', error)
        ElMessage.error('服务器连接失败，请稍后再试')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
/* 背景全屏铺满，无滚动条 */
.login-container {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  background-image: url('/login.png');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-color: rgba(0, 0, 0, 0.15);
  background-blend-mode: overlay;
  z-index: 10;
}

/* 登录卡片：浅米白半透明，保留背景纹理 */
.login-card {
  width: 420px;
  padding: 40px 35px;
  background-color: rgba(247, 243, 233, 0.85); /* 奶白色半透明 */
  border-radius: 32px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(1px); /* 轻微模糊增强通透感 */
  transition: transform 0.3s ease;
}

.login-card:hover {
  transform: translateY(-5px);
}

.card-header {
  text-align: center;
  margin-bottom: 30px;
}

.card-header h2 {
  font-size: 28px;
  font-weight: 600;
  color: #333333; /* 深灰 */
  margin: 0 0 8px 0;
}

.subtitle {
  color: #666666; /* 略浅的深灰 */
  font-size: 14px;
  margin: 0;
}

.login-form .el-form-item {
  margin-bottom: 22px;
}

/* 输入框样式：圆润、浅灰边框 */
:deep(.el-input__wrapper) {
  border-radius: 12px;
  background-color: rgba(255, 255, 255, 0.9);
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 8px rgba(166, 124, 82, 0.15);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 2px 12px rgba(166, 124, 82, 0.2);
  border-color: #A67C52;
}

/* 按钮：浅棕色，扁平柔和 */
.submit-btn {
  width: 100%;
  border-radius: 30px;
  font-weight: 500;
  letter-spacing: 2px;
  background-color: #A67C52;
  border: none;
  color: white;
  transition: all 0.3s;
}

.submit-btn:hover {
  background-color: #8B5E3C;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(166, 124, 82, 0.3);
}

/* 切换链接 */
.toggle-link {
  text-align: center;
  margin-top: 20px;
}

.toggle-link span {
  cursor: pointer;
  color: #A67C52;
  font-size: 14px;
  transition: color 0.2s;
}

.toggle-link span:hover {
  color: #8B5E3C;
  text-decoration: underline;
}

/* 响应式 */
@media (max-width: 480px) {
  .login-card {
    width: 90%;
    padding: 30px 20px;
  }
  .card-header h2 {
    font-size: 24px;
  }
}
</style>