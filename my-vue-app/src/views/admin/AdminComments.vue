<template>
  <div class="admin-comments">
    <el-card class="main-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="title-section">
            <el-icon><ChatLineSquare /></el-icon>
            <span>评论管理</span>
          </div>
          <div class="search-section">
            <el-input
                v-model="searchKeyword"
                placeholder="按评论内容搜索"
                clearable
                style="width: 260px"
                @clear="handleSearch"
                @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" :icon="Refresh" @click="fetchComments">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table
          :data="paginatedComments"
          stripe
          style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="content" label="评论内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="username" label="评论者" width="120" />
        <el-table-column prop="articleId" label="文章ID" width="100" align="center" />
        <el-table-column prop="createTime" label="评论时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" size="small" plain :icon="View" @click.stop="viewArticle(row.articleId)">查看</el-button>
              <el-button type="danger" size="small" plain :icon="Delete" @click.stop="deleteComment(row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="filteredComments.length"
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
import { ChatLineSquare, Search, Refresh, Delete, View } from '@element-plus/icons-vue'
import adminApi from '@/api/admin'
import dayjs from 'dayjs'

const comments = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const filteredComments = computed(() => {
  if (!searchKeyword.value) return comments.value
  const keyword = searchKeyword.value.toLowerCase()
  return comments.value.filter(comment =>
      comment.content?.toLowerCase().includes(keyword)
  )
})

const paginatedComments = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredComments.value.slice(start, end)
})

const formatDate = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : ''

const fetchComments = async () => {
  try {
    const res = await adminApi.getComments()
    if (res.code === 200) comments.value = res.data
    else ElMessage.error(res.msg || '加载失败')
  } catch {
    ElMessage.error('加载评论列表失败')
  }
}

const handleSearch = () => {
  currentPage.value = 1
}

const deleteComment = (id) => {
  ElMessageBox.confirm('确定删除该评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await adminApi.deleteComment(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchComments()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const viewArticle = (articleId) => {
  if (articleId) {
    window.open(`/article/${articleId}`, '_blank')
  } else {
    ElMessage.warning('文章ID不存在')
  }
}

onMounted(() => {
  fetchComments()
})
</script>

<style scoped>
.admin-comments {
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

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  align-items: center;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  align-items: center;
}
@media (max-width: 768px) {
  .admin-comments {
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
  .action-buttons {
    flex-direction: column;
    gap: 6px;
  }
}
</style>