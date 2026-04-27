<template>
  <div class="article-list-container">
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
        <el-button type="primary" class="search-btn" @click="handleSearch">搜索</el-button>
        <el-button class="reset-btn" @click="resetSearch">重置</el-button>
      </div>
      <div class="filter-tags">
        <el-tag
            v-for="cat in categories"
            :key="cat.value"
            :type="currentCategory === cat.value ? 'primary' : 'info'"
            class="tag-item"
            :class="{ 'active-tag': currentCategory === cat.value }"
            @click="handleFilter(cat.value)"
        >
          {{ cat.label }}
        </el-tag>
      </div>
    </el-card>

    <!-- 文章列表 -->
    <el-row :gutter="24" class="article-row">
      <el-col
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
          v-for="article in articles"
          :key="article.id"
      >
        <el-card
            :body-style="{ padding: '0px' }"
            class="article-card"
            shadow="hover"
            @click="goToDetail(article.id)"
        >
          <div class="image-wrapper">
            <img v-if="article.coverImage" :src="article.coverImage" class="card-image" />
            <div v-else class="no-image">
              <el-icon><Picture /></el-icon>
              <span>暂无封面</span>
            </div>
          </div>
          <div class="card-content">
            <h3 class="article-title">{{ article.title }}</h3>
            <div class="tags-wrapper">
              <el-tag
                  v-for="tag in (article.tags?.split(',') || [])"
                  :key="tag"
                  size="small"
                  effect="plain"
                  class="tag"
              >
                {{ tag.trim() }}
              </el-tag>
              <span v-if="!article.tags" class="no-tags">暂无标签</span>
            </div>
            <div class="card-footer">
              <span class="category-tag">{{ getCategoryLabel(article.category) }}</span>
              <span class="date">{{ formatDate(article.createTime) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import articleApi from '@/api/article'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()

const categories = [
  { label: '全部', value: 'ALL' },
  { label: '课程项目', value: 'COURSE_PROJECT' },
  { label: '科研论文', value: 'RESEARCH_PAPER' },
  { label: '竞赛获奖', value: 'COMPETITION_AWARD' },
  { label: '实习经历', value: 'INTERNSHIP_EXPERIENCE' },
  { label: '技能证书', value: 'SKILL_CERTIFICATE' }
]

const articles = ref([])
const currentCategory = ref('ALL')
const searchKeyword = ref('')
const searchCategory = ref('')

const fetchList = async () => {
  try {
    let res
    if (currentCategory.value === 'ALL') {
      res = await articleApi.getList()
    } else {
      res = await articleApi.getByCategory(currentCategory.value)
    }
    if (res.code === 200) {
      articles.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载文章列表失败')
    console.error(error)
  }
}

const handleFilter = (cat) => {
  currentCategory.value = cat
  fetchList()
}

const handleSearch = async () => {
  try {
    const params = {
      keyword: searchKeyword.value || undefined,
      category: searchCategory.value || undefined,
      my: false
    }
    const res = await articleApi.search(params)
    if (res.code === 200) {
      articles.value = res.data
    }
  } catch (error) {
    ElMessage.error('搜索失败')
  }
}

const resetSearch = () => {
  searchKeyword.value = ''
  searchCategory.value = ''
  fetchList()
}

const goToDetail = (id) => {
  router.push(`/article/${id}`)
}

const getCategoryLabel = (value) => {
  const found = categories.find(cat => cat.value === value)
  return found ? found.label : value
}

const formatDate = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD')
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.article-list-container {
  padding: 0;
  min-height: auto;
}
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
  margin-bottom: 20px;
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

.filter-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 8px;
}
.tag-item {
  cursor: pointer;
  padding: 6px 16px;
  font-size: 14px;
  border-radius: 30px;
  background-color: rgba(255, 255, 255, 0.7);
  transition: all 0.2s;
  border: none;
}
.tag-item:hover {
  background-color: rgba(166, 124, 82, 0.2);
}
.tag-item.active-tag {
  background-color: #A67C52 !important;
  color: #fff !important;
  border: none;
}
.tag-item.active-tag:hover {
  background-color: #8B5E3C !important;
}

.article-card {
  display: flex;
  flex-direction: column;
  border-radius: 32px;
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(2px);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
  overflow: hidden;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  //margin-bottom: 28px;  /* 适中间距 */
  height: 100%;
}
.article-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 20px 35px rgba(0, 0, 0, 0.15);
}

.image-wrapper {
  width: 100%;
  height: 180px;
  background-color: #f0f2f5;
  overflow: hidden;
  flex-shrink: 0;
}
.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.no-image {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  background-color: #e0e0e0;
}
.no-image .el-icon {
  font-size: 40px;
  margin-bottom: 5px;
}

.card-content {
  padding: 18px 16px 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.article-title {
  margin: 0 0 12px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.tags-wrapper {
  margin-bottom: 16px;
  min-height: 32px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.tag {
  background-color: rgba(166, 124, 82, 0.15);
  border: none;
  color: #A67C52;
  font-weight: 500;
}
.no-tags {
  font-size: 12px;
  color: #909399;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid rgba(166, 124, 82, 0.2);
  padding-top: 12px;
  margin-top: auto;
}
.category-tag {
  font-size: 12px;
  color: #A67C52;
  background-color: rgba(166, 124, 82, 0.1);
  padding: 4px 12px;
  border-radius: 20px;
}
.date {
  font-size: 12px;
  color: #8B5E3C;
}
/* 给每一列添加下边距，确保卡片之间间距 */
.article-row .el-col {
  margin-bottom: 28px;
}
/* 同时移除卡片原有的 margin-bottom */
.article-card {
  margin-bottom: 0;  /* 覆盖之前的 margin-bottom */
}

@media (max-width: 768px) {
  .article-list-container {
    padding: 12px;
    padding-top: calc(60px + 12px);
  }
  .filter-card {
    padding: 16px;
  }
  .search-bar {
    flex-direction: column;
    align-items: stretch;
  }
  .search-input {
    width: 100%;
  }
  .search-btn, .reset-btn {
    width: 100%;
  }
  .filter-tags {
    justify-content: center;
    gap: 8px;
  }
  .tag-item {
    padding: 4px 12px;
    font-size: 12px;
  }
  .image-wrapper {
    height: 140px;
  }
  .article-title {
    font-size: 16px;
  }
  .card-content {
    padding: 14px;
  }
  .article-card {
    margin-bottom: 24px;
  }
}
</style>