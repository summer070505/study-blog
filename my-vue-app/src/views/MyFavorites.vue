<template>
  <div class="favorites-container">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <el-page-header @back="goBack">
        <template #content>
          <span class="breadcrumb-text">我的收藏</span>
        </template>
      </el-page-header>
    </div>

    <!-- 收藏列表 -->
    <div class="my-favorites">
      <el-card shadow="never">
        <div v-if="articles.length === 0" class="empty-tip">
          <el-empty description="暂无收藏文章" />
        </div>
        <div v-else class="article-list">
          <div v-for="article in articles" :key="article.id" class="article-item" @click="goToDetail(article.id)">
            <div class="cover">
              <img v-if="article.coverImage" :src="article.coverImage" />
              <div v-else class="no-cover">暂无封面</div>
            </div>
            <div class="info">
              <h3>{{ article.title }}</h3>
              <div class="meta">
                <el-tag size="small" type="primary">{{ getCategoryLabel(article.category) }}</el-tag>
                <span class="date">{{ formatDate(article.createTime) }}</span>
              </div>
              <div class="tags">
                <el-tag v-for="tag in (article.tags?.split(',') || [])" :key="tag" size="small" effect="plain">
                  {{ tag }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import articleApi from '@/api/article'
import { ElMessage } from 'element-plus'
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

const fetchFavorites = async () => {
  try {
    const res = await articleApi.getFavoriteArticles()
    if (res.code === 200) {
      articles.value = res.data
    } else {
      ElMessage.error(res.msg || '获取收藏列表失败')
    }
  } catch (error) {
    ElMessage.error('加载失败')
  }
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

const goBack = () => {
  router.back()
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.favorites-container {
  max-width: 1000px;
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
.my-favorites :deep(.el-card) {
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  border: none;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}
.my-favorites :deep(.el-card__body) {
  padding: 20px;
}
.article-item {
  display: flex;
  gap: 20px;
  padding: 20px 0;
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  cursor: pointer;
  transition: background-color 0.2s;
  border-radius: 24px;
  padding: 16px 12px;
}
.article-item:last-child {
  border-bottom: none;
}
.article-item:hover {
  background-color: rgba(166, 124, 82, 0.08);
}
.cover {
  width: 180px;
  height: 120px;
  flex-shrink: 0;
  border-radius: 24px;
  overflow: hidden;
  background-color: #e0e0e0;
}
.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.no-cover {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  font-size: 14px;
  background-color: #e0e0e0;
}
.info {
  flex: 1;
}
.info h3 {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  transition: color 0.2s;
}
.info h3:hover {
  color: #A67C52;
}
.meta {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
  align-items: center;
}
.meta :deep(.el-tag) {
  background-color: rgba(166, 124, 82, 0.15);
  border: none;
  color: #A67C52;
  border-radius: 20px;
  font-weight: 500;
}
.date {
  color: #8B5E3C;
  font-size: 13px;
}
.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.tags :deep(.el-tag) {
  background-color: rgba(166, 124, 82, 0.15);
  border: none;
  color: #A67C52;
  border-radius: 20px;
}
.empty-tip {
  padding: 40px 0;
}
.empty-tip :deep(.el-empty__description) {
  color: #8B5E3C;
}
@media (max-width: 768px) {
  .favorites-container {
    margin: 12px;
  }
  .my-favorites :deep(.el-card__body) {
    padding: 12px;
  }
  .article-item {
    flex-direction: column;
    gap: 12px;
    padding: 12px;
  }
  .cover {
    width: 100%;
    height: 160px;
  }
  .info h3 {
    font-size: 16px;
  }
  .meta {
    flex-wrap: wrap;
    gap: 8px;
  }
}
</style>