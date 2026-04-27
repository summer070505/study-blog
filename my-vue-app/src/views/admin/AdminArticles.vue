<template>
  <div class="admin-articles">
    <el-card class="main-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="title-section">
            <el-icon><Document /></el-icon>
            <span>文章管理</span>
          </div>
          <div class="search-section">
            <el-input
                v-model="searchKeyword"
                placeholder="按标题搜索"
                clearable
                style="width: 240px"
                @clear="handleSearch"
                @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" :icon="Refresh" @click="fetchArticles">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table
          :data="paginatedArticles"
          stripe
          style="width: 100%"
          @cell-click="handleCellClick"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="authorName" label="作者" width="120" />
        <el-table-column prop="createTime" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
                type="danger"
                size="small"
                plain
                :icon="Delete"
                @click.stop="deleteArticle(row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="filteredArticles.length"
            layout="total, sizes, prev, pager, next, jumper"
            background
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Search, Refresh, Delete } from '@element-plus/icons-vue'
import adminApi from '@/api/admin'
import dayjs from 'dayjs'

const articles = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const filteredArticles = computed(() => {
  if (!searchKeyword.value) return articles.value
  const keyword = searchKeyword.value.toLowerCase()
  return articles.value.filter(article =>
      article.title?.toLowerCase().includes(keyword)
  )
})

const paginatedArticles = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredArticles.value.slice(start, end)
})

const formatDate = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : ''

const fetchArticles = async () => {
  try {
    const res = await adminApi.getArticles()
    if (res.code === 200) articles.value = res.data
    else ElMessage.error(res.msg || '加载失败')
  } catch {
    ElMessage.error('加载文章列表失败')
  }
}

const handleSearch = () => {
  currentPage.value = 1
}

const deleteArticle = (id) => {
  ElMessageBox.confirm('确定删除该文章吗？删除后所有评论、点赞、收藏也会被清除。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await adminApi.deleteArticle(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchArticles()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleCellClick = (row, column) => {
  // 避免点击操作按钮时触发，已在按钮上 stopPropagation
}

onMounted(() => {
  fetchArticles()
})
</script>

<style scoped>
.admin-articles {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.main-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.title-section {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 500;
  color: #303133;
}

.search-section {
  display: flex;
  gap: 12px;
  align-items: center;
}

:deep(.el-table) {
  border-radius: 12px;
  overflow: hidden;
  margin-top: 8px;
}

:deep(.el-table th) {
  background-color: #fafafa;
  font-weight: 600;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .admin-articles {
    padding: 12px;
  }
  .card-header {
    flex-direction: column;
    align-items: stretch;
  }
  .search-section {
    width: 100%;
  }
  .search-section .el-input {
    flex: 1;
  }
}
</style>