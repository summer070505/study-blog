<template>
  <div class="edit-container">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <el-page-header @back="goBack">
        <template #content>
          <span class="breadcrumb-text">编辑学习成果</span>
        </template>
      </el-page-header>
    </div>

    <!-- 编辑表单 -->
    <div class="publish-container">
      <el-card shadow="never" class="publish-card">
        <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="publish-form">
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入成果标题" class="form-input" />
          </el-form-item>
          <el-form-item label="分类" prop="category">
            <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%" class="form-select">
              <el-option label="课程项目" value="COURSE_PROJECT" />
              <el-option label="科研论文" value="RESEARCH_PAPER" />
              <el-option label="竞赛获奖" value="COMPETITION_AWARD" />
              <el-option label="实习经历" value="INTERNSHIP_EXPERIENCE" />
              <el-option label="技能证书" value="SKILL_CERTIFICATE" />
            </el-select>
          </el-form-item>
          <el-form-item label="标签" prop="tags">
            <el-select v-model="form.tags" multiple filterable allow-create default-first-option placeholder="请选择或输入标签" style="width: 100%" class="form-select">
              <el-option v-for="tag in tagOptions" :key="tag" :label="tag" :value="tag" />
            </el-select>
            <div class="form-tip">可多选，也支持自定义标签</div>
          </el-form-item>
          <el-form-item label="可见范围" prop="visibility">
            <el-radio-group v-model="form.visibility" class="custom-radio-group">
              <el-radio label="PUBLIC">所有人可见</el-radio>
              <el-radio label="FANS">仅粉丝可见</el-radio>
              <el-radio label="FOLLOWING">仅关注的人可见</el-radio>
              <el-radio label="PRIVATE">仅自己可见</el-radio>
            </el-radio-group>
          </el-form-item>
          <!-- 富文本内容 -->
          <el-form-item label="内容" prop="content">
            <QuillEditor
                ref="quillRef"
                v-model:content="form.content"
                content-type="html"
                theme="snow"
                :options="editorOptions"
                class="quill-editor-custom"
                style="height: 400px; margin-bottom: 50px;"
            />
          </el-form-item>
          <el-form-item label="封面图" prop="coverFile">
            <el-upload
                class="cover-uploader"
                :auto-upload="false"
                :limit="1"
                accept="image/*"
                v-model:file-list="coverFileList"
            >
              <el-button class="upload-btn">点击上传封面图（替换原图）</el-button>
              <template #tip>
                <div class="el-upload__tip">支持jpg/png，不超过5MB，不选择则保留原封面</div>
              </template>
            </el-upload>
          </el-form-item>
          <el-form-item label="附件" prop="attachFile">
            <el-upload :auto-upload="false" :limit="1" v-model:file-list="attachFileList">
              <el-button class="upload-btn">上传附件（替换原附件）</el-button>
              <template #tip>
                <div class="el-upload__tip">论文PDF、证书等，不选择则保留原附件</div>
              </template>
            </el-upload>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="submit-btn" @click="submitForm" :loading="loading">保存修改</el-button>
            <el-button class="reset-btn" @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
// 脚本部分完全保持不变（略，与原有相同）
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import articleApi from '@/api/article'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const articleId = ref(route.params.id)

const loading = ref(false)
const formRef = ref(null)
const coverFileList = ref([])
const attachFileList = ref([])
const quillRef = ref(null)

const tagOptions = ['前端', '后端', '人工智能', '数据库', '项目实践', '论文', '竞赛']

const form = reactive({
  title: '',
  category: '',
  tags: [],
  content: '',
  visibility: 'PUBLIC'
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const uploadImageToServer = (file) => {
  return new Promise((resolve, reject) => {
    const formData = new FormData()
    formData.append('file', file)
    request.post('/user/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    }).then(res => {
      if (res.code === 200 && res.data?.url) {
        resolve(res.data.url)
      } else {
        reject(res.msg || '上传失败')
      }
    }).catch(err => reject(err))
  })
}

const imageHandler = () => {
  const input = document.createElement('input')
  input.setAttribute('type', 'file')
  input.setAttribute('accept', 'image/*')
  input.click()
  input.onchange = async () => {
    const file = input.files[0]
    if (!file) return
    try {
      const url = await uploadImageToServer(file)
      const quill = quillRef.value.getQuill()
      const range = quill.getSelection()
      if (range) {
        quill.insertEmbed(range.index, 'image', url)
      } else {
        quill.insertEmbed(quill.getLength() - 1, 'image', url)
      }
      form.content = quill.root.innerHTML
    } catch (error) {
      ElMessage.error('图片上传失败：' + (error.message || error))
    }
  }
}

const editorOptions = {
  modules: {
    toolbar: {
      container: [
        ['bold', 'italic', 'underline', 'strike'],
        ['blockquote', 'code-block'],
        [{ header: 1 }, { header: 2 }],
        [{ list: 'ordered' }, { list: 'bullet' }],
        [{ script: 'sub' }, { script: 'super' }],
        [{ indent: '-1' }, { indent: '+1' }],
        [{ direction: 'rtl' }],
        [{ size: ['small', false, 'large', 'huge'] }],
        [{ header: [1, 2, 3, 4, 5, 6, false] }],
        [{ color: [] }, { background: [] }],
        [{ font: [] }],
        [{ align: [] }],
        ['clean'],
        ['link', 'image', 'video']
      ],
      handlers: {
        image: imageHandler
      }
    }
  }
}

const loadArticle = async () => {
  try {
    const res = await articleApi.getById(articleId.value)
    if (res.code === 200) {
      const data = res.data
      form.title = data.title
      form.category = data.category
      form.tags = data.tags ? data.tags.split(',') : []
      form.content = data.content
    } else {
      ElMessage.error('加载文章失败')
      router.push('/my/articles')
    }
  } catch (error) {
    ElMessage.error('加载文章失败')
    router.push('/my/articles')
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
  coverFileList.value = []
  attachFileList.value = []
  form.tags = []
  form.content = ''
  if (quillRef.value) {
    const quill = quillRef.value.getQuill()
    quill.setText('')
  }
  loadArticle()
}

const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      const formData = new FormData()
      const articleData = {
        id: articleId.value,
        title: form.title,
        content: form.content,
        category: form.category,
        tags: form.tags.join(','),
        visibility: form.visibility
      }
      const articleBlob = new Blob([JSON.stringify(articleData)], { type: 'application/json' })
      formData.append('article', articleBlob)
      if (coverFileList.value.length) {
        formData.append('coverFile', coverFileList.value[0].raw)
      }
      if (attachFileList.value.length) {
        formData.append('attachFile', attachFileList.value[0].raw)
      }

      loading.value = true
      try {
        await articleApi.saveArticle(formData)
        ElMessage.success('修改成功！')
        router.push('/my/articles')
      } catch (err) {
        ElMessage.error('修改失败：' + (err.message || '未知错误'))
      } finally {
        loading.value = false
      }
    }
  })
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadArticle()
})
</script>

<style scoped>
.edit-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0;
}

.top-nav {
  margin-bottom: 20px;
}

.breadcrumb-text {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

/* 卡片样式 - 与首页一致 */
.publish-card {
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  border: none;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.publish-card :deep(.el-card__body) {
  padding: 24px;
}

/* 表单项样式 */
.publish-form .el-form-item {
  margin-bottom: 22px;
}

.publish-form .el-form-item__label {
  font-weight: 500;
  color: #333;
}

/* 输入框、选择器样式 */
.form-input :deep(.el-input__wrapper),
.form-select :deep(.el-input__wrapper) {
  border-radius: 30px;
  background-color: rgba(255, 255, 255, 0.9);
  box-shadow: 0 0 0 1px rgba(166, 124, 82, 0.2) inset;
  transition: all 0.2s;
}

.form-input :deep(.el-input__wrapper:hover),
.form-select :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #A67C52 inset;
}

.form-input :deep(.el-input__wrapper.is-focus),
.form-select :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #A67C52 inset, 0 2px 12px rgba(166, 124, 82, 0.2);
}

/* 多选标签样式 */
.form-select :deep(.el-select__tags) {
  padding-left: 8px;
}
.form-select :deep(.el-tag) {
  background-color: rgba(166, 124, 82, 0.15);
  border: none;
  color: #A67C52;
  border-radius: 20px;
}

/* 单选框组样式 - 棕色主题 */
.custom-radio-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}
.custom-radio-group :deep(.el-radio) {
  --el-radio-checked-text-color: #A67C52;
  --el-radio-checked-border-color: #A67C52;
  --el-radio-checked-bg-color: #A67C52;
}
.custom-radio-group :deep(.el-radio__input.is-checked .el-radio__inner) {
  background-color: #A67C52;
  border-color: #A67C52;
}
.custom-radio-group :deep(.el-radio__input.is-checked + .el-radio__label) {
  color: #A67C52;
}
.custom-radio-group :deep(.el-radio__inner:hover) {
  border-color: #A67C52;
}

/* 富文本编辑器样式 - 宽度修复 + 边框圆角 */
.quill-editor-custom {
  width: 100%;
}
.quill-editor-custom :deep(.ql-toolbar) {
  border-radius: 30px 30px 0 0;
  border: 1px solid rgba(166, 124, 82, 0.3);
  background-color: rgba(255, 255, 255, 0.8);
  width: 100%;
  box-sizing: border-box;
}
.quill-editor-custom :deep(.ql-container) {
  border-radius: 0 0 30px 30px;
  border: 1px solid rgba(166, 124, 82, 0.3);
  border-top: none;
  background-color: rgba(255, 255, 255, 0.9);
  width: 100%;
  box-sizing: border-box;
}
/* 保证编辑器容器宽度一致（关键修复） */
:deep(.quill-editor) {
  width: 100%;
}
:deep(.ql-container) {
  width: 100%;
  box-sizing: border-box;
}
:deep(.ql-toolbar) {
  width: 100%;
  box-sizing: border-box;
}

/* 上传组件样式 */
.upload-btn {
  border-radius: 30px;
  background-color: transparent;
  border-color: #A67C52;
  color: #A67C52;
  font-weight: 500;
}
.upload-btn:hover {
  background-color: rgba(166, 124, 82, 0.1);
  color: #8B5E3C;
}
:deep(.el-upload__tip) {
  color: #8B5E3C;
  font-size: 12px;
  margin-top: 6px;
}
:deep(.el-upload-list) {
  margin-top: 8px;
}
:deep(.el-upload-list__item) {
  border-radius: 20px;
  background-color: rgba(247, 243, 233, 0.6);
}

/* 提交按钮和重置按钮 */
.submit-btn {
  background-color: #A67C52;
  border-color: #A67C52;
  border-radius: 30px;
  font-weight: 500;
  padding: 10px 24px;
}
.submit-btn:hover {
  background-color: #8B5E3C;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(166, 124, 82, 0.3);
}
.reset-btn {
  background-color: transparent;
  border-color: #A67C52;
  color: #A67C52;
  border-radius: 30px;
  font-weight: 500;
  padding: 10px 24px;
}
.reset-btn:hover {
  background-color: rgba(166, 124, 82, 0.1);
  color: #8B5E3C;
}

.form-tip {
  font-size: 12px;
  color: #8B5E3C;
  margin-top: 6px;
}

/* 响应式 */
@media (max-width: 768px) {
  .edit-container {
    margin: 12px;
  }
  .publish-card :deep(.el-card__body) {
    padding: 16px;
  }
  .publish-form .el-form-item__label {
    width: 100% !important;
    text-align: left;
    margin-bottom: 8px;
  }
  :deep(.el-form-item__content) {
    margin-left: 0 !important;
  }
  .custom-radio-group {
    flex-direction: column;
    gap: 8px;
  }
  .quill-editor-custom :deep(.ql-toolbar) {
    border-radius: 20px 20px 0 0;
  }
  .quill-editor-custom :deep(.ql-container) {
    border-radius: 0 0 20px 20px;
  }
  .submit-btn, .reset-btn {
    width: 100%;
    margin-bottom: 8px;
  }
}
</style>