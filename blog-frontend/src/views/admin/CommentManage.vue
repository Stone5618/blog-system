<template>
  <div class="comment-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>评论管理</span>
          <div class="header-actions">
            <el-select v-model="filterStatus" placeholder="全部状态" clearable style="width: 120px">
              <el-option label="待审核" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="已拒绝" value="rejected" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="comments"
        style="width: 100%"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="评论内容" min-width="250">
          <template #default="{ row }">
            <div class="comment-content">
              <p class="comment-text">{{ row.content }}</p>
              <p class="comment-reply" v-if="row.parentId">
                <el-icon><component :is="ChatLineRound" /></el-icon>
                回复 {{ row.parentAuthor }}
              </p>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评论者" width="150">
          <template #default="{ row }">
            <div class="comment-author">
              <el-avatar :size="32" :src="row.author.avatar">
                {{ row.author.nickname?.[0] || row.author.username?.[0] }}
              </el-avatar>
              <div class="author-info">
                <span class="author-name">{{ row.author.nickname || row.author.username }}</span>
                <span class="author-email">{{ row.author.email }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="文章" min-width="150">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="router.push(`/article/${row.article.id}`)">
              {{ row.article.title }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="likeCount" label="点赞" width="80" align="center" />
        <el-table-column prop="createdAt" label="时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'pending'">
              <el-button link type="success" @click="handleApprove(row)">
                <el-icon><component :is="Check" /></el-icon>
                通过
              </el-button>
              <el-button link type="danger" @click="handleReject(row)">
                <el-icon><component :is="Close" /></el-icon>
                拒绝
              </el-button>
            </template>
            <template v-else-if="row.status === 'approved'">
              <el-button link type="warning" @click="handleReject(row)">
                <el-icon><component :is="Close" /></el-icon>
                禁用
              </el-button>
            </template>
            <template v-else>
              <el-button link type="success" @click="handleApprove(row)">
                <el-icon><component :is="Check" /></el-icon>
                恢复
              </el-button>
            </template>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><component :is="Delete" /></el-icon>
            </el-button>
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Check,
  Close,
  Delete,
  ChatLineRound
} from '@element-plus/icons-vue'
import { formatDate as formatDateUtil } from '@/utils/format'

defineOptions({
  name: 'AdminCommentManage'
})

const router = useRouter()

const loading = ref(false)
const filterStatus = ref<string | undefined>()
const comments = ref<any[]>([])

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const formatDate = (date: string) => {
  return formatDateUtil(date)
}

const getStatusType = (status: string) => {
  const types: Record<string, any> = {
    pending: 'warning',
    approved: 'success',
    rejected: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return texts[status] || status
}

const fetchComments = async () => {
  loading.value = true
  try {
    comments.value = [
      {
        id: 1,
        content: '非常详细的教程，学到了很多！感谢博主的分享。',
        author: {
          id: 1,
          username: 'user1',
          nickname: '技术爱好者',
          email: 'user1@example.com',
          avatar: 'https://picsum.photos/100/100?random=1'
        },
        article: {
          id: 1,
          title: 'Vue3 组合式 API 完全指南'
        },
        parentId: null,
        likeCount: 12,
        status: 'approved',
        createdAt: '2026-05-10T08:30:00Z'
      },
      {
        id: 2,
        content: '这个实现方式很巧妙，收藏了！',
        author: {
          id: 2,
          username: 'user2',
          nickname: '前端开发',
          email: 'user2@example.com',
          avatar: 'https://picsum.photos/100/100?random=2'
        },
        article: {
          id: 1,
          title: 'Vue3 组合式 API 完全指南'
        },
        parentId: 1,
        parentAuthor: '技术爱好者',
        likeCount: 5,
        status: 'approved',
        createdAt: '2026-05-10T09:15:00Z'
      },
      {
        id: 3,
        content: '请问有配套的源码吗？',
        author: {
          id: 3,
          username: 'user3',
          nickname: '学习者',
          email: 'user3@example.com',
          avatar: undefined
        },
        article: {
          id: 2,
          title: 'TypeScript 高级类型技巧'
        },
        parentId: null,
        likeCount: 0,
        status: 'pending',
        createdAt: '2026-05-10T10:00:00Z'
      },
      {
        id: 4,
        content: '垃圾评论内容',
        author: {
          id: 4,
          username: 'spammer',
          nickname: '垃圾用户',
          email: 'spam@example.com',
          avatar: undefined
        },
        article: {
          id: 1,
          title: 'Vue3 组合式 API 完全指南'
        },
        parentId: null,
        likeCount: 0,
        status: 'pending',
        createdAt: '2026-05-10T11:30:00Z'
      },
      {
        id: 5,
        content: '希望博主能出一期视频教程',
        author: {
          id: 5,
          username: 'user5',
          nickname: '视频学习者',
          email: 'user5@example.com',
          avatar: 'https://picsum.photos/100/100?random=5'
        },
        article: {
          id: 3,
          title: 'Node.js 性能优化实践'
        },
        parentId: null,
        likeCount: 3,
        status: 'rejected',
        createdAt: '2026-05-09T14:20:00Z'
      }
    ]
    pagination.total = 5
  } catch (error) {
    ElMessage.error('获取评论列表失败')
  } finally {
    loading.value = false
  }
}

const handleApprove = async (row: any) => {
  try {
    row.status = 'approved'
    ElMessage.success('评论已通过')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleReject = async (row: any) => {
  try {
    row.status = 'rejected'
    ElMessage.success('评论已拒绝')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const index = comments.value.findIndex(c => c.id === row.id)
    if (index !== -1) {
      comments.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  } catch {
    // 取消操作
  }
}

const handleSizeChange = () => {
  fetchComments()
}

const handlePageChange = () => {
  fetchComments()
}

watch(filterStatus, () => {
  pagination.page = 1
  fetchComments()
})

onMounted(() => {
  fetchComments()
})
</script>

<style scoped>
.comment-manage {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.comment-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.comment-text {
  margin: 0;
  color: #303133;
  line-height: 1.5;
}

.comment-reply {
  margin: 0;
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
}

.comment-author {
  display: flex;
  align-items: center;
  gap: 8px;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-size: 14px;
  color: #303133;
}

.author-email {
  font-size: 12px;
  color: #909399;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
