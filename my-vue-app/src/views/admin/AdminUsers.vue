<template>
  <div class="admin-users">
    <el-card class="main-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="title-section">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </div>
          <div class="search-section">
            <el-input
                v-model="searchKeyword"
                placeholder="按用户名/昵称搜索"
                clearable
                style="width: 240px"
                @clear="handleSearch"
                @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" :icon="Refresh" @click="fetchUsers">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table
          :data="paginatedUsers"
          stripe
          style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="nickname" label="昵称" width="150" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="role" label="角色" width="120" align="center">
          <template #default="{ row }">
            <el-select v-model="row.role" size="small" @change="updateRole(row)" class="role-select">
              <el-option label="普通用户" value="USER" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="warning" size="small" plain :icon="Key" @click.stop="resetPassword(row)">重置</el-button>
              <el-button type="danger" size="small" plain :icon="Delete" @click.stop="deleteUser(row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="filteredUsers.length"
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
import { User, Search, Refresh, Delete } from '@element-plus/icons-vue'
import adminApi from '@/api/admin'

const users = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const filteredUsers = computed(() => {
  if (!searchKeyword.value) return users.value
  const keyword = searchKeyword.value.toLowerCase()
  return users.value.filter(user =>
      user.username?.toLowerCase().includes(keyword) ||
      user.nickname?.toLowerCase().includes(keyword)
  )
})

const paginatedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredUsers.value.slice(start, end)
})

const fetchUsers = async () => {
  try {
    const res = await adminApi.getUsers()
    if (res.code === 200) users.value = res.data
    else ElMessage.error(res.msg || '加载失败')
  } catch {
    ElMessage.error('加载用户列表失败')
  }
}

const handleSearch = () => {
  currentPage.value = 1
}

const updateRole = async (user) => {
  try {
    const res = await adminApi.updateUserRole(user.id, user.role)
    if (res.code === 200) {
      ElMessage.success(`用户 ${user.username} 角色已更新为 ${user.role === 'ADMIN' ? '管理员' : '普通用户'}`)
    } else {
      ElMessage.error(res.msg || '更新失败')
      // 回滚角色显示（重新获取列表）
      fetchUsers()
    }
  } catch {
    ElMessage.error('更新失败')
    fetchUsers()
  }
}

const resetPassword = (user) => {
  ElMessageBox.confirm(`确定重置用户 “${user.username}” 的密码吗？重置后密码为 123456。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await adminApi.resetPassword(user.id)
      if (res.code === 200) {
        ElMessage.success(res.msg || '密码重置成功')
      } else {
        ElMessage.error(res.msg || '重置失败')
      }
    } catch {
      ElMessage.error('重置失败')
    }
  }).catch(() => {})
}
const deleteUser = (id) => {
  ElMessageBox.confirm('确定删除该用户吗？删除后该用户所有数据将被清除。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await adminApi.deleteUser(id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchUsers()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.admin-users {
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

.role-select {
  width: 100px;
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
  flex-wrap: nowrap;  /* 强制不换行 */
}

@media (max-width: 768px) {
  .admin-users {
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
  :deep(.el-table) {
    font-size: 12px;
  }
}
</style>