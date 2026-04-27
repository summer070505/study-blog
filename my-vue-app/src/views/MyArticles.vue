<template>
  <div class="my-articles">
    <!-- 筛选卡片 -->
    <el-card class="filter-card" shadow="never">
      <div class="search-bar">
        <el-input
            v-model="searchKeyword"
            placeholder="按标题或标签搜索"
            clearable
            @keyup.enter="handleSearch"
            class="search-input"
        />
        <el-select v-model="searchCategory" placeholder="全部分类" clearable class="category-select">
          <el-option
              v-for="cat in categories"
              :key="cat.value"
              :label="cat.label"
              :value="cat.value"
          />
        </el-select>
        <el-button type="primary" class="search-btn" @click="handleSearch">搜索</el-button>
        <el-button class="reset-btn" @click="resetSearch">重置</el-button>
      </div>
    </el-card>

    <!-- 文章列表 -->
    <div class="articles-list">
      <el-card v-for="article in articles" :key="article.id" class="article-card" shadow="hover" @click="goToDetail(article.id)">
        <div class="row-content">
          <div class="cover">
            <img v-if="article.coverImage" :src="article.coverImage" />
            <div v-else class="no-cover">暂无封面</div>
          </div>
          <div class="info">
            <h3 class="title">{{ article.title }}</h3>
            <div class="meta">
              <el-tag size="small" class="category-tag">{{ getCategoryLabel(article.category) }}</el-tag>
              <span class="date">{{ formatDate(article.createTime) }}</span>
            </div>
            <div class="tags">
              <el-tag v-for="tag in (article.tags?.split(',') || [])" :key="tag" size="small" effect="plain" class="tag">
                {{ tag.trim() }}
              </el-tag>
            </div>
            <div class="actions" @click.stop>
              <el-button class="edit-btn" size="small" plain @click="editArticle(article.id)">编辑</el-button>
              <el-button class="delete-btn" size="small" plain @click="deleteArticle(article.id)">删除</el-button>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <el-empty v-if="articles.length === 0" description="暂无成果，快去发布吧~" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import articleApi from '@/api/article'
import { ElMessage ,ElMessageBox} from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const articles = ref([])

const categories = [
  { label: '全部', value: 'ALL' },
  { label: '课程项目', value: 'COURSE_PROJECT' },
  { label: '科研论文', value: 'RESEARCH_PAPER' },
  { label: '竞赛获奖', value: 'COMPETITION_AWARD' },
  { label: '实习经历', value: 'INTERNSHIP_EXPERIENCE' },
  { label: '技能证书', value: 'SKILL_CERTIFICATE' }
]

// 搜索参数
const searchKeyword = ref('')
const searchCategory = ref('')

const fetchMyArticles = async () => {
  try {
    const params = {
      keyword: searchKeyword.value || undefined,
      category: (searchCategory.value && searchCategory.value !== 'ALL') ? searchCategory.value : undefined,
      my: true
    }
    const res = await articleApi.search(params)
    if (res.code === 200) {
      articles.value = res.data
    } else {
      ElMessage.error(res.msg || '获取我的文章失败')
    }
  } catch (error) {
    ElMessage.error('加载我的文章失败')
    console.error(error)
  }
}

const editArticle = (id) => {
  router.push(`/my/articles/edit/${id}`)
}

const deleteArticle = (id) => {
  ElMessageBox.confirm('确定删除该文章吗？删除后不可恢复。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await articleApi.deleteArticle(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchMyArticles()  // 刷新列表
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 处理搜索
const handleSearch = () => {
  fetchMyArticles()
}

// 重置搜索
const resetSearch = () => {
  searchKeyword.value = ''
  searchCategory.value = ''
  fetchMyArticles()
}

const goToDetail = (id) => {
  router.push(`/article/${id}`)
}

const getCategoryLabel = (value) => {
  const found = categories.find(cat => cat.value === value)
  return found ? found.label : value
}

const formatDate = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD') : ''
}

onMounted(() => {
  fetchMyArticles()
})
</script>

<style scoped>
.my-articles {
  padding: 0;
  min-height: auto;
}

/* 筛选卡片 - 与首页一致 */
.filter-card {
  margin-top: 0;
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  border: none;
  margin-bottom: 24px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  padding: 20px 24px;
}

.search-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.search-input {
  flex: 1;
  min-width: 200px;
}
.search-input :deep(.el-input__wrapper) {
  border-radius: 30px;
  background-color: rgba(255, 255, 255, 0.9);
}
.search-input :deep(.el-input__wrapper:hover),
.search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 2px 12px rgba(166, 124, 82, 0.2);
}

.category-select {
  width: 150px;
}
.category-select :deep(.el-input__wrapper) {
  border-radius: 30px;
  background-color: rgba(255, 255, 255, 0.9);
}

.search-btn, .reset-btn {
  border-radius: 30px;
  font-weight: 500;
  padding: 8px 20px;
}
.search-btn {
  background-color: #A67C52;
  border-color: #A67C52;
}
.search-btn:hover {
  background-color: #8B5E3C;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(166, 124, 82, 0.3);
}
.reset-btn {
  background-color: transparent;
  border-color: #A67C52;
  color: #A67C52;
}
.reset-btn:hover {
  background-color: rgba(166, 124, 82, 0.1);
  color: #8B5E3C;
}

/* 文章卡片 - 横向卡片，风格统一 */
.articles-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.article-card {
  border-radius: 32px;
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(2px);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
  overflow: hidden;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  border: none;
}
.article-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 35px rgba(0, 0, 0, 0.15);
}

.row-content {
  display: flex;
  gap: 20px;
  padding: 16px;
}

.cover {
  width: 180px;
  height: 120px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 24px;
  background-color: #f0f2f5;
}
.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.no-cover {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 14px;
  background-color: #e0e0e0;
}

.info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.title {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
  transition: color 0.2s;
}
.title:hover {
  color: #A67C52;
}

.meta {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}
.category-tag {
  background-color: rgba(166, 124, 82, 0.15);
  border: none;
  color: #A67C52;
  font-weight: 500;
}
.date {
  font-size: 13px;
  color: #8B5E3C;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}
.tag {
  background-color: rgba(166, 124, 82, 0.15);
  border: none;
  color: #A67C52;
  font-weight: 500;
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 4px;
}
.edit-btn, .delete-btn {
  border-radius: 30px;
  font-weight: 500;
  padding: 5px 16px;
}
.edit-btn {
  background-color: transparent;
  border-color: #A67C52;
  color: #A67C52;
}
.edit-btn:hover {
  background-color: rgba(166, 124, 82, 0.1);
  color: #8B5E3C;
}
.delete-btn {
  background-color: transparent;
  border-color: #f56c6c;
  color: #f56c6c;
}
.delete-btn:hover {
  background-color: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

/* 空状态样式 */
:deep(.el-empty) {
  background-color: rgba(247, 243, 233, 0.7);
  border-radius: 32px;
  padding: 40px 0;
  backdrop-filter: blur(2px);
}

/* 响应式 */
@media (max-width: 768px) {
  .my-articles {
    padding: 12px;
  }
  .filter-card {
    padding: 16px;
  }
  .search-bar {
    flex-direction: column;
    align-items: stretch;
  }
  .search-input, .category-select {
    width: 100%;
  }
  .category-select {
    min-width: auto;
  }
  .search-btn, .reset-btn {
    width: 100%;
  }

  .row-content {
    flex-direction: column;
    gap: 12px;
    padding: 12px;
  }
  .cover {
    width: 100%;
    height: 140px;
  }
  .title {
    font-size: 16px;
  }
  .meta {
    flex-wrap: wrap;
    gap: 8px;
  }
  .actions {
    margin-top: 8px;
  }
}
</style>