<template>
  <div class="profile-container">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <el-page-header @back="goBack">
        <template #content>
          <span class="breadcrumb-text">编辑资料</span>
        </template>
      </el-page-header>
    </div>

    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>

      <el-form
          :model="profileForm"
          :rules="rules"
          ref="formRef"
          label-width="100px"
          class="profile-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="profileForm.username" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色">
              <el-tag :type="profileForm.role === 'ADMIN' ? 'danger' : 'success'">
                {{ profileForm.role === 'ADMIN' ? '管理员' : '普通用户' }}
              </el-tag>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="头像">
          <div class="avatar-upload">
            <el-upload
                class="avatar-uploader"
                :auto-upload="false"
                :show-file-list="false"
                :on-change="handleAvatarChange"
                :before-upload="beforeAvatarUpload"
                accept="image/jpeg, image/png"
            >
              <img v-if="profileForm.avatar" :src="profileForm.avatar" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <p class="avatar-tips">点击上传头像，支持 JPG/PNG 格式，大小不超过2MB</p>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">保存信息</el-button>
          <el-button @click="resetForm">重置</el-button>
          <el-button type="warning" plain @click="openPasswordDialog">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitChangePassword" :loading="changingPassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import userApi, { changePassword } from '@/api/user'
import { Plus } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'

const router = useRouter()

// 响应式数据
const formRef = ref()
const submitting = ref(false)

const profileForm = reactive({
  id: null,
  username: '',
  nickname: '',
  email: '',
  role: '',
  avatar: ''
})

// 上传配置（用于手动上传时携带 token，但拦截器已自动添加，此处保留备用）
const uploadHeaders = {
  'Authorization': `Bearer ${getToken()}`
}

// 表单验证规则
const rules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度应在2-20个字符之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 修改密码相关
const passwordDialogVisible = ref(false)
const changingPassword = ref(false)
const passwordFormRef = ref()

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的新密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 上传前验证
const beforeAvatarUpload = (rawFile) => {
  const allowedTypes = ['image/jpeg', 'image/png']
  const isAllowedType = allowedTypes.includes(rawFile.type)
  const isLt2M = rawFile.size / 1024 / 1024 < 2

  if (!isAllowedType) {
    ElMessage.error('头像只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
    return false
  }
  return isAllowedType && isLt2M
}

// 处理头像选择
const handleAvatarChange = async (file) => {
  try {
    const isValid = beforeAvatarUpload(file.raw)
    if (!isValid) return

    const formData = new FormData()
    formData.append('file', file.raw)

    const response = await userApi.uploadAvatar(formData)

    if (response.code === 200) {
      profileForm.avatar = response.data.url
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(response.message || '头像上传失败')
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败')
  }
}

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const res = await userApi.getUserInfo()
    if (res.code === 200) {
      Object.assign(profileForm, res.data)
    } else {
      ElMessage.error(res.message || '获取用户信息失败')
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
    console.error(error)
  }
}

// 提交表单（更新个人信息）
const submitForm = async () => {
  if (submitting.value) return

  try {
    submitting.value = true
    const res = await userApi.updateProfile(profileForm)

    if (res.code === 200) {
      ElMessage.success('个人信息更新成功')
      localStorage.setItem('userInfo', JSON.stringify(profileForm))
    } else {
      ElMessage.error(res.message || '更新失败')
    }
  } catch (error) {
    ElMessage.error('更新失败')
    console.error(error)
  } finally {
    submitting.value = false
  }
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
  fetchUserInfo()
}

// 打开修改密码对话框
const openPasswordDialog = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordDialogVisible.value = true
  setTimeout(() => {
    passwordFormRef.value?.clearValidate()
  }, 100)
}

// 提交修改密码
const submitChangePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      changingPassword.value = true
      try {
        const userId = profileForm.id
        if (!userId) {
          ElMessage.error('未获取到用户ID，请重新登录')
          return
        }
        const res = await changePassword(userId, passwordForm.oldPassword, passwordForm.newPassword)
        if (res.code === 200) {
          ElMessage.success('密码修改成功，请重新登录')
          passwordDialogVisible.value = false
          // 清除本地 token 和用户信息
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          // 跳转到登录页
          setTimeout(() => {
            window.location.href = '/login'
          }, 1500)
        } else {
          ElMessage.error(res.msg || res.message || '密码修改失败')
        }
      } catch (error) {
        console.error('修改密码失败:', error)
        ElMessage.error('修改密码失败，请检查网络或联系管理员')
      } finally {
        changingPassword.value = false
      }
    }
  })
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.profile-container {
  background: transparent;
  min-height: calc(100vh - 40px);
  padding: 20px;
}

/* 顶部导航 */
.top-nav {
  max-width: 800px;
  margin: 0 auto 24px auto;
}
.breadcrumb-text {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.top-nav :deep(.el-page-header) {
  --el-page-header-text-color: #A67C52;
}
.top-nav :deep(.el-page-header:hover) {
  --el-page-header-text-color: #8B5E3C;
}

/* 卡片样式 - 磨砂玻璃效果 */
.profile-card {
  max-width: 800px;
  margin: 0 auto;
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  border: none;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}
.profile-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 20px 35px rgba(0, 0, 0, 0.15);
}
.profile-card :deep(.el-card__header) {
  background-color: transparent;
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  padding: 20px 24px 12px;
}
.card-header {
  font-weight: 600;
  color: #333;
}
.profile-card :deep(.el-card__body) {
  padding: 24px;
}

/* 表单样式 */
.profile-form {
  margin-top: 0;
}
.profile-form .el-form-item {
  margin-bottom: 22px;
}
.profile-form .el-form-item__label {
  font-weight: 500;
  color: #333;
}

/* 输入框样式 - 圆角30px */
.profile-form :deep(.el-input__wrapper) {
  border-radius: 30px;
  background-color: rgba(255, 255, 255, 0.9);
  box-shadow: 0 0 0 1px rgba(166, 124, 82, 0.2) inset;
  transition: all 0.2s;
}
.profile-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #A67C52 inset;
}
.profile-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #A67C52 inset, 0 2px 12px rgba(166, 124, 82, 0.2);
}
/* 禁用输入框（用户名）保持透明 */
.profile-form :deep(.el-input.is-disabled .el-input__wrapper) {
  background-color: rgba(247, 243, 233, 0.5);
  box-shadow: 0 0 0 1px rgba(166, 124, 82, 0.1) inset;
}
.profile-form :deep(.el-input.is-disabled .el-input__inner) {
  color: #8B5E3C;
}

/* 标签样式 */
.profile-form :deep(.el-tag) {
  background-color: rgba(166, 124, 82, 0.15);
  border: none;
  color: #A67C52;
  border-radius: 30px;
  font-weight: 500;
  padding: 0 16px;
  line-height: 32px;
}

/* 头像上传区域 */
.avatar-upload {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}
.avatar-uploader :deep(.el-upload) {
  border: 2px dashed rgba(166, 124, 82, 0.4);
  border-radius: 32px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.2s;
  background-color: rgba(255, 255, 255, 0.6);
}
.avatar-uploader :deep(.el-upload:hover) {
  border-color: #A67C52;
  background-color: rgba(255, 255, 255, 0.9);
}
.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #A67C52;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}
.avatar {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
  border-radius: 32px;
}
.avatar-tips {
  color: #8B5E3C;
  font-size: 13px;
  line-height: 1.5;
  max-width: 200px;
}

/* 按钮样式 */
.profile-form .el-button {
  border-radius: 30px;
  font-weight: 500;
  padding: 10px 24px;
  transition: all 0.2s;
}
.profile-form .el-button--primary {
  background-color: #A67C52;
  border-color: #A67C52;
}
.profile-form .el-button--primary:hover {
  background-color: #8B5E3C;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(166, 124, 82, 0.3);
}
.profile-form .el-button--default {
  background-color: transparent;
  border-color: #A67C52;
  color: #A67C52;
}
.profile-form .el-button--default:hover {
  background-color: rgba(166, 124, 82, 0.1);
  color: #8B5E3C;
  transform: translateY(-2px);
}
.profile-form .el-button--warning.is-plain {
  background-color: transparent;
  border-color: #e6a23c;
  color: #e6a23c;
}
.profile-form .el-button--warning.is-plain:hover {
  background-color: rgba(230, 162, 60, 0.1);
  transform: translateY(-2px);
}

/* 对话框样式 - 修改密码弹窗 */
:deep(.el-dialog) {
  border-radius: 32px;
  background-color: rgba(247, 243, 233, 0.95);
  backdrop-filter: blur(8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
  border: none;
}
:deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  padding: 20px 24px 12px;
  margin: 0;
}
:deep(.el-dialog__title) {
  font-weight: 600;
  color: #333;
}
:deep(.el-dialog__body) {
  padding: 24px;
}
:deep(.el-dialog__footer) {
  border-top: 1px solid rgba(166, 124, 82, 0.2);
  padding: 16px 24px;
}
:deep(.el-dialog .el-form-item__label) {
  color: #333;
  font-weight: 500;
}
:deep(.el-dialog .el-input__wrapper) {
  border-radius: 30px;
  background-color: rgba(255, 255, 255, 0.9);
  box-shadow: 0 0 0 1px rgba(166, 124, 82, 0.2) inset;
}
:deep(.el-dialog .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #A67C52 inset, 0 2px 12px rgba(166, 124, 82, 0.2);
}
:deep(.el-dialog .el-button--default) {
  border-radius: 30px;
  background-color: transparent;
  border-color: #A67C52;
  color: #A67C52;
}
:deep(.el-dialog .el-button--default:hover) {
  background-color: rgba(166, 124, 82, 0.1);
}
:deep(.el-dialog .el-button--primary) {
  border-radius: 30px;
  background-color: #A67C52;
  border-color: #A67C52;
}
:deep(.el-dialog .el-button--primary:hover) {
  background-color: #8B5E3C;
}

/* 响应式 */
@media (max-width: 768px) {
  .profile-container {
    padding: 12px;
  }
  .profile-card {
    margin: 0;
  }
  .profile-card :deep(.el-card__body) {
    padding: 16px;
  }
  .profile-form .el-form-item__label {
    width: 100% !important;
    text-align: left;
    margin-bottom: 8px;
  }
  :deep(.el-form-item__content) {
    margin-left: 0 !important;
  }
  .avatar-upload {
    flex-direction: column;
    align-items: flex-start;
  }
  .el-icon.avatar-uploader-icon,
  .avatar {
    width: 120px;
    height: 120px;
  }
  .el-icon.avatar-uploader-icon {
    line-height: 120px;
  }
  .avatar-tips {
    margin-left: 0;
    max-width: none;
  }
  .profile-form .el-button {
    width: 100%;
    margin-bottom: 8px;
  }
  .profile-form .el-button + .el-button {
    margin-left: 0;
  }
  .top-nav {
    margin-left: 0;
    margin-right: 0;
  }
}
</style>