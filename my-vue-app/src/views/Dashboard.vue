<template>
  <div class="dashboard">
    <el-card class="user-info-card dashboard-card">
      <div class="user-header">
        <el-avatar :size="80" :src="userAvatar" />
        <div class="user-detail">
          <h2>{{ userNickname }}</h2>
          <p>{{ userEmail }}</p>
          <div class="follow-stats">
            <span @click="goToFollowing">关注 {{ followeeCount }}</span>
            <span @click="goToFollowers">粉丝 {{ followerCount }}</span>
          </div>
          <div class="favorites-entry" @click="goToFavorites">
            <el-icon><Star /></el-icon>
            <span>我的收藏 ({{ favoritesCount }})</span>
          </div>
        </div>
        <div class="action-buttons">
          <el-button v-if="isAdmin" class="admin-btn" plain @click="goToAdmin">管理后台</el-button>
          <el-button class="edit-btn" plain @click="goToProfile">编辑资料</el-button>
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="msg-badge">
            <el-button :icon="Message" circle plain class="msg-btn" @click="goToMessages" />
          </el-badge>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片行 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card dashboard-card">
          <div class="stat-value">{{ stats.articleCount }}</div>
          <div class="stat-label">文章数</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card dashboard-card">
          <div class="stat-value">{{ stats.totalViews }}</div>
          <div class="stat-label">总浏览量</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card dashboard-card">
          <div class="stat-value">{{ stats.totalLikes }}</div>
          <div class="stat-label">总点赞数</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card dashboard-card">
          <div class="stat-value">{{ stats.totalComments }}</div>
          <div class="stat-label">总评论数</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="chart-card dashboard-card">
          <template #header>
            <span>文章分类占比</span>
          </template>
          <div ref="pieChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="chart-card dashboard-card">
          <template #header>
            <span>常用标签词云</span>
          </template>
          <div ref="wordCloudRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="chart-card dashboard-card">
      <div ref="lineChartRef" style="height: 400px;"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import 'echarts-wordcloud'
import userApi from '@/api/user'
import articleApi from '@/api/article'
import { Star } from '@element-plus/icons-vue'
import { Message } from '@element-plus/icons-vue'
import messageApi from '@/api/message'
import followApi from '@/api/follow'


const router = useRouter()
const lineChartRef = ref(null)
const pieChartRef = ref(null)
const wordCloudRef = ref(null)

const stats = ref({
  articleCount: 0,
  totalViews: 0,
  totalLikes: 0,
  totalComments: 0,
  favoritesCount: 0,
  categoryStats: [],
  tagStats: []
})

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const userNickname = computed(() => userInfo.nickname || userInfo.username || '用户')
const userAvatar = computed(() => userInfo.avatar || '')
const userEmail = computed(() => userInfo.email || '未设置')
const favoritesCount = computed(() => stats.value.favoritesCount || 0)
const isAdmin = computed(() => userInfo.role === 'ADMIN')
const currentUserId = userInfo.id

const goToProfile = () => router.push('/my/profile')
const goToFavorites = () => router.push('/my/favorites')

const followeeCount = ref(0)
const followerCount = ref(0)

const fetchFollowStats = async () => {
  try {
    const userId = userInfo.id
    if (!userId) return
    const res = await followApi.getStats(userId)
    if (res.code === 200) {
      followeeCount.value = res.data.followeeCount
      followerCount.value = res.data.followerCount
    }
  } catch (error) {
    console.error('获取关注统计失败', error)
  }
}

const goToFollowing = () => {
  router.push('/my/following')
}

const goToFollowers = () => {
  router.push('/my/followers')
}

const fetchStats = async () => {
  try {
    const res = await userApi.getStats()
    if (res.code === 200) {
      stats.value = { ...stats.value, ...res.data }
      renderCharts()
    }
  } catch (error) {
    console.error('获取统计失败', error)
  }
}

const fetchFavoritesCount = async () => {
  try {
    const res = await articleApi.getUserFavorites()
    if (res.code === 200) {
      stats.value.favoritesCount = res.data.length
    }
  } catch (error) {
    console.error('获取收藏数量失败', error)
  }
}

const goToAdmin = () => {
  router.push('/admin/users')
}

const fetchCategoryAndTagStats = async () => {
  try {
    const res = await articleApi.getMyArticles()
    if (res.code === 200) {
      const articles = res.data
      const categoryMap = new Map()
      articles.forEach(article => {
        const cat = article.category || '未分类'
        categoryMap.set(cat, (categoryMap.get(cat) || 0) + 1)
      })
      stats.value.categoryStats = Array.from(categoryMap.entries()).map(([category, count]) => ({ category, count }))

      const tagMap = new Map()
      articles.forEach(article => {
        if (article.tags) {
          article.tags.split(',').forEach(tag => {
            tag = tag.trim()
            if (tag) tagMap.set(tag, (tagMap.get(tag) || 0) + 1)
          })
        }
      })
      stats.value.tagStats = Array.from(tagMap.entries()).map(([name, value]) => ({ name, value }))
      renderCharts()
    }
  } catch (error) {
    console.error('获取文章统计失败', error)
  }
}

const renderCharts = () => {
  renderLineChart()
  renderPieChart()
  renderWordCloud()
}

const renderLineChart = () => {
  if (!lineChartRef.value) return
  const chart = echarts.init(lineChartRef.value)
  chart.setOption({
    title: { text: '近6个月学习成果趋势', textStyle: { color: '#333' } },
    xAxis: { type: 'category', data: stats.value.monthlyActivity?.months || [], axisLabel: { color: '#8B5E3C' } },
    yAxis: { type: 'value', axisLabel: { color: '#8B5E3C' } },
    series: [{ type: 'line', data: stats.value.monthlyActivity?.counts || [], smooth: true, lineStyle: { color: '#A67C52' }, areaStyle: { opacity: 0.1, color: '#A67C52' } }]
  })
}

const renderPieChart = () => {
  if (!pieChartRef.value) return
  const chart = echarts.init(pieChartRef.value)
  const data = stats.value.categoryStats.map(item => ({
    name: getCategoryLabel(item.category),
    value: item.count
  }))
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left', textStyle: { color: '#8B5E3C' } },
    series: [{
      type: 'pie',
      radius: '50%',
      data,
      emphasis: { scale: true },
      label: { show: true, formatter: '{b}: {d}%', color: '#8B5E3C' },
      itemStyle: { color: (params) => ['#A67C52', '#C9A87C', '#D4B895', '#E0C9A6', '#ECDBC0'][params.dataIndex % 5] }
    }]
  })
}

const renderWordCloud = () => {
  if (!wordCloudRef.value) return
  const chart = echarts.init(wordCloudRef.value)
  const data = stats.value.tagStats.map(item => ({
    name: item.name,
    value: item.value
  }))
  chart.setOption({
    series: [{
      type: 'wordCloud',
      shape: 'circle',
      width: '100%',
      height: '100%',
      gridSize: 20,
      sizeRange: [12, 50],
      rotationRange: [-45, 90],
      rotationStep: 45,
      drawOutOfBound: false,
      textStyle: {
        fontFamily: 'sans-serif',
        fontWeight: 'normal',
        color: function () {
          return ['#A67C52', '#C9A87C', '#D4B895', '#8B5E3C'][Math.floor(Math.random() * 4)]
        }
      },
      data
    }]
  })
}

const getCategoryLabel = (val) => {
  const map = {
    COURSE_PROJECT: '课程项目',
    RESEARCH_PAPER: '科研论文',
    COMPETITION_AWARD: '竞赛获奖',
    INTERNSHIP_EXPERIENCE: '实习经历',
    SKILL_CERTIFICATE: '技能证书',
    ALL: '全部'
  }
  return map[val] || val
}

const unreadCount = ref(0)

const fetchUnreadCount = async () => {
  try {
    const res = await messageApi.getUnreadCount()
    if (res.code === 200) unreadCount.value = res.data
  } catch (error) {
    console.error('获取未读消息数失败', error)
  }
}

const goToMessages = () => {
  router.push('/my/messages')
}

onMounted(() => {
  fetchStats()
  fetchFavoritesCount()
  fetchCategoryAndTagStats()
  fetchUnreadCount()
  fetchFollowStats()
})
</script>

<style scoped>
.dashboard {
  margin: 0 auto;
  padding: 0;
}

/* 所有卡片统一风格 */
.dashboard-card {
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  border: none;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}
.dashboard-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 20px 35px rgba(0, 0, 0, 0.15);
}

/* 用户信息卡片内部样式 */
.user-info-card {
  margin-bottom: 24px;
}
.user-header {
  display: flex;
  align-items: center;
  gap: 24px;
  flex-wrap: wrap;
}
.user-detail {
  flex: 1;
}
.user-detail h2 {
  margin: 0 0 6px;
  font-size: 22px;
  font-weight: 600;
  color: #333;
}
.user-detail p {
  margin: 0 0 8px;
  color: #8B5E3C;
  font-size: 14px;
}
.follow-stats {
  display: flex;
  gap: 20px;
  margin: 8px 0;
}
.follow-stats span {
  cursor: pointer;
  color: #A67C52;
  font-size: 14px;
  font-weight: 500;
  transition: color 0.2s;
}
.follow-stats span:hover {
  color: #8B5E3C;
  text-decoration: underline;
}
.favorites-entry {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  cursor: pointer;
  color: #A67C52;
  font-size: 14px;
  font-weight: 500;
}
.favorites-entry:hover {
  color: #8B5E3C;
  text-decoration: underline;
}
.action-buttons {
  display: flex;
  align-items: center;
  gap: 12px;
}
.admin-btn, .edit-btn {
  border-radius: 30px;
  font-weight: 500;
  padding: 8px 20px;
  background-color: transparent;
  border-color: #A67C52;
  color: #A67C52;
}
.admin-btn:hover, .edit-btn:hover {
  background-color: rgba(166, 124, 82, 0.1);
  color: #8B5E3C;
  transform: translateY(-2px);
}
.msg-btn {
  border-radius: 50%;
  background-color: transparent;
  border-color: #A67C52;
  color: #A67C52;
}
.msg-btn:hover {
  background-color: rgba(166, 124, 82, 0.1);
  color: #8B5E3C;
  transform: translateY(-2px);
}
.msg-badge :deep(.el-badge__content) {
  background-color: #f56c6c;
  border: none;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 24px;
}
.stat-card {
  text-align: center;
  padding: 8px 0;
}
.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #A67C52;
}
.stat-label {
  font-size: 14px;
  color: #8B5E3C;
  margin-top: 8px;
  font-weight: 500;
}

/* 图表卡片 */
.charts-row {
  margin-bottom: 24px;
}
.chart-card {
  margin-bottom: 0;
}
.chart-card :deep(.el-card__header) {
  background-color: transparent;
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  padding: 16px 20px;
  font-weight: 600;
  color: #333;
}
.chart-card :deep(.el-card__body) {
  padding: 20px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .dashboard {
    padding: 12px;
  }
  .user-header {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }
  .user-detail {
    text-align: center;
  }
  .follow-stats {
    justify-content: center;
  }
  .favorites-entry {
    justify-content: center;
  }
  .action-buttons {
    justify-content: center;
    width: 100%;
  }
  .stat-value {
    font-size: 24px;
  }
  .stat-label {
    font-size: 12px;
  }
  .chart-card :deep(.el-card__body) {
    padding: 12px;
  }
  .dashboard-card {
    border-radius: 24px;
  }
}
</style>