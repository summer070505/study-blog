<template>
  <div class="dashboard">
    <!-- 统计卡片行 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon">
            <el-icon size="32"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalUsers }}</div>
            <div class="stat-label">总用户数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon">
            <el-icon size="32"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalArticles }}</div>
            <div class="stat-label">总文章数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon">
            <el-icon size="32"><ChatLineSquare /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalComments }}</div>
            <div class="stat-label">总评论数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon">
            <el-icon size="32"><Star /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalLikes }}</div>
            <div class="stat-label">总点赞数</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表行 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24" :sm="24" :md="14" :lg="14">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <span>近7天文章发布趋势</span>
          </template>
          <div ref="trendChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :md="10" :lg="10">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <span>文章分类占比</span>
          </template>
          <div ref="pieChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import adminApi from '@/api/admin'
import { ElMessage } from 'element-plus'
import { User, Document, ChatLineSquare,Star } from '@element-plus/icons-vue'

const stats = ref({
  totalUsers: 0,
  totalArticles: 0,
  totalComments: 0,
  totalLikes: 0,
  articleTrend: [],
  categoryStats: []
})

const trendChartRef = ref(null)
const pieChartRef = ref(null)

// 获取统计数据
const fetchStats = async () => {
  try {
    const res = await adminApi.getDashboardStats()
    if (res.code === 200) {
      stats.value = res.data
      renderCharts()
    } else {
      ElMessage.error(res.msg || '加载失败')
    }
  } catch {
    ElMessage.error('加载统计数据失败')
  }
}

// 渲染图表
const renderCharts = () => {
  renderTrendChart()
  renderPieChart()
}

const renderTrendChart = () => {
  if (!trendChartRef.value) return
  const chart = echarts.init(trendChartRef.value)
  const data = stats.value.articleTrend || []
  const dates = data.map(item => item.date)
  const counts = data.map(item => item.count)

  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: dates, name: '日期' },
    yAxis: { type: 'value', name: '文章数' },
    series: [{
      type: 'line',
      data: counts,
      smooth: true,
      lineStyle: { color: '#A67C52', width: 2 },
      areaStyle: { opacity: 0.1, color: '#A67C52' },
      symbol: 'circle',
      symbolSize: 6,
      itemStyle: { color: '#A67C52' }
    }]
  })
}

const renderPieChart = () => {
  if (!pieChartRef.value) return
  const chart = echarts.init(pieChartRef.value)
  const data = (stats.value.categoryStats || []).map(item => ({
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
      itemStyle: {
        color: (params) => ['#A67C52', '#C9A87C', '#D4B895', '#E0C9A6', '#ECDBC0'][params.dataIndex % 5]
      }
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

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  padding: 16px;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding: 0;
}

.stat-icon {
  background-color: rgba(166, 124, 82, 0.1);
  border-radius: 50%;
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #A67C52;
}

.stat-info {
  text-align: right;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #8B5E3C;
  margin-top: 4px;
}

.charts-row {
  margin-bottom: 0;
}

.chart-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.chart-card :deep(.el-card__header) {
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  padding: 16px 20px;
  font-weight: 500;
  color: #333;
}

@media (max-width: 768px) {
  .dashboard {
    padding: 12px;
  }
  .stat-value {
    font-size: 22px;
  }
  .stat-icon {
    width: 44px;
    height: 44px;
  }
  .stat-icon .el-icon {
    font-size: 24px;
  }
}
</style>