<template>
  <div class="user-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-form :inline="true" :model="filterForm" class="filter-form">
            <el-form-item>
              <el-input
                v-model="filterForm.keyword"
                placeholder="搜索用户名/邮箱"
                clearable
                @keyup.enter="handleSearch"
              >
                <template #prefix>
                  <el-icon><component :is="Search" /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </el-form-item>
          </el-form>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="users"
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="用户信息" width="250">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="48" :src="row.avatar">
                {{ row.nickname?.[0] || row.username?.[0] }}
              </el-avatar>
              <div class="user-detail">
                <span class="username">{{ row.nickname || row.username }}</span>
                <span class="email">{{ row.email }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'danger' : 'success'" size="small">
              {{ getRoleText(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'" size="small">
              {{ row.status === 'active' ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="统计" width="200">
          <template #default="{ row }">
            <div class="user-stats">
              <span>文章: {{ row.articleCount }}</span>
              <span>评论: {{ row.commentCount }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginAt" label="最后登录" width="180">
          <template #default="{ row }">
            {{ formatDate(row.lastLoginAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><component :is="Edit" /></el-icon>
            </el-button>
            <el-button
              v-if="row.status === 'active'"
              link
              type="warning"
              @click="handleToggleStatus(row)"
            >
              <el-icon><component :is="Lock" /></el-icon>
            </el-button>
            <el-button
              v-else
              link
              type="success"
              @click="handleToggleStatus(row)"
            >
              <el-icon><component :is="Unlock" /></el-icon>
            </el-button>
            <el-dropdown @command="(cmd: string) => handleRoleCommand(cmd, row)">
              <el-button link type="default">
                <el-icon><component :is="UserFilled" /></el-icon>
                <el-icon class="el-icon--right"><component :is="ArrowDown" /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="user">设为用户</el-dropdown-item>
                  <el-dropdown-item command="admin">设为管理员</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      title="编辑用户"
      width="500px"
    >
      <el-form
        ref="formRef"
        :model="form"
        label-width="100px"
      >
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="个人简介">
          <el-input
            v-model="form.bio"
            type="textarea"
            placeholder="请输入个人简介"
            :rows="3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Edit,
  Lock,
  Unlock,
  UserFilled,
  ArrowDown
} from '@element-plus/icons-vue'
import { formatDate as formatDateUtil } from '@/utils/format'

defineOptions({
  name: 'AdminUserManage'
})

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref()

const filterForm = reactive({
  keyword: ''
})

const form = reactive({
  id: 0,
  username: '',
  nickname: '',
  email: '',
  bio: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const users = ref<any[]>([])

const formatDate = (date: string) => {
  return formatDateUtil(date)
}

const getRoleText = (role: string) => {
  const texts: Record<string, string> = {
    admin: '管理员',
    user: '用户'
  }
  return texts[role] || role
}

const fetchUsers = async () => {
  loading.value = true
  try {
    users.value = [
      {
        id: 1,
        username: 'admin',
        nickname: '管理员',
        email: 'admin@example.com',
        avatar: 'https://picsum.photos/100/100?random=1',
        role: 'admin',
        status: 'active',
        articleCount: 25,
        commentCount: 156,
        bio: '系统管理员，负责博客日常运营',
        createdAt: '2024-01-01T00:00:00Z',
        lastLoginAt: '2026-05-10T08:30:00Z'
      },
      {
        id: 2,
        username: 'zhangsan',
        nickname: '张三',
        email: 'zhangsan@example.com',
        avatar: 'https://picsum.photos/100/100?random=2',
        role: 'user',
        status: 'active',
        articleCount: 15,
        commentCount: 45,
        bio: '前端开发工程师',
        createdAt: '2024-03-15T10:30:00Z',
        lastLoginAt: '2026-05-09T14:20:00Z'
      },
      {
        id: 3,
        username: 'lisi',
        nickname: '李四',
        email: 'lisi@example.com',
        avatar: 'https://picsum.photos/100/100?random=3',
        role: 'user',
        status: 'active',
        articleCount: 8,
        commentCount: 23,
        bio: '后端开发工程师',
        createdAt: '2024-05-20T08:00:00Z',
        lastLoginAt: '2026-05-08T16:45:00Z'
      },
      {
        id: 4,
        username: 'wangwu',
        nickname: '王五',
        email: 'wangwu@example.com',
        avatar: undefined,
        role: 'user',
        status: 'disabled',
        articleCount: 3,
        commentCount: 5,
        bio: '',
        createdAt: '2024-08-10T12:00:00Z',
        lastLoginAt: '2026-04-15T10:00:00Z'
      },
      {
        id: 5,
        username: 'zhaoliu',
        nickname: '赵六',
        email: 'zhaoliu@example.com',
        avatar: 'https://picsum.photos/100/100?random=5',
        role: 'user',
        status: 'active',
        articleCount: 12,
        commentCount: 34,
        bio: '全栈开发工程师',
        createdAt: '2024-09-01T09:30:00Z',
        lastLoginAt: '2026-05-10T07:15:00Z'
      }
    ]
    pagination.total = 5
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchUsers()
}

const handleEdit = (row: any) => {
  form.id = row.id
  form.username = row.username
  form.nickname = row.nickname
  form.email = row.email
  form.bio = row.bio
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    const index = users.value.findIndex(u => u.id === form.id)
    if (index !== -1) {
      users.value[index] = {
        ...users.value[index],
        nickname: form.nickname,
        email: form.email,
        bio: form.bio
      }
    }
    ElMessage.success('用户信息更新成功')
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const handleToggleStatus = async (row: any) => {
  const action = row.status === 'active' ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户「${row.nickname || row.username}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    row.status = row.status === 'active' ? 'disabled' : 'active'
    ElMessage.success(`${action}成功`)
  } catch {
    // 取消操作
  }
}

const handleRoleCommand = async (command: string, row: any) => {
  const roleText = command === 'admin' ? '管理员' : '用户'
  try {
    await ElMessageBox.confirm(`确定要将用户「${row.nickname || row.username}」设为${roleText}吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    row.role = command
    ElMessage.success(`已设为${roleText}`)
  } catch {
    // 取消操作
  }
}

const handleSizeChange = () => {
  fetchUsers()
}

const handlePageChange = () => {
  fetchUsers()
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-manage {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-form {
  display: flex;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-detail {
  display: flex;
  flex-direction: column;
}

.username {
  font-weight: 500;
  color: #303133;
}

.email {
  font-size: 12px;
  color: #909399;
}

.user-stats {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #606266;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
