<template>
  <div class="dashboard">
    <el-row :gutter="20" class="mb-4">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-label">文章总数</p>
              <p class="stat-value">{{ stats.totalArticles }}</p>
            </div>
            <div class="stat-icon articles">
              <el-icon :size="32"><component :is="Document" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-label">用户总数</p>
              <p class="stat-value">{{ stats.totalUsers }}</p>
            </div>
            <div class="stat-icon users">
              <el-icon :size="32"><component :is="User" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-label">评论总数</p>
              <p class="stat-value">{{ stats.totalComments }}</p>
            </div>
            <div class="stat-icon comments">
              <el-icon :size="32"><component :is="ChatDotRound" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-label">总访问量</p>
              <p class="stat-value">{{ stats.totalViews }}</p>
            </div>
            <div class="stat-icon views">
              <el-icon :size="32"><component :is="View" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mb-4">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>近期文章</span>
              <el-button type="primary" text @click="router.push('/admin/articles')">
                查看更多
              </el-button>
            </div>
          </template>
          <el-table :data="recentArticles" style="width: 100%">
            <el-table-column prop="title" label="标题" min-width="200">
              <template #default="{ row }">
                <el-link type="primary" :underline="false" @click="router.push(`/article/${row.id}`)">
                  {{ row.title }}
                </el-link>
              </template>
            </el-table-column>
            <el-table-column prop="category.name" label="分类" width="120" />
            <el-table-column prop="viewCount" label="浏览" width="80" align="center" />
            <el-table-column prop="likeCount" label="点赞" width="80" align="center" />
            <el-table-column prop="createdAt" label="发布时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" class="action-btn" @click="router.push('/admin/articles/create')">
              <el-icon><component :is="Edit" /></el-icon>
              写文章
            </el-button>
            <el-button class="action-btn" @click="router.push('/admin/categories')">
              <el-icon><component :is="FolderAdd" /></el-icon>
              添加分类
            </el-button>
            <el-button class="action-btn" @click="router.push('/admin/tags')">
              <el-icon><component :is="PriceTag" /></el-icon>
              添加标签
            </el-button>
            <el-button class="action-btn" @click="router.push('/admin/comments')">
              <el-icon><component :is="ChatLineSquare" /></el-icon>
              审核评论
            </el-button>
          </div>
        </el-card>

        <el-card shadow="hover" class="mt-4">
          <template #header>
            <span>系统信息</span>
          </template>
          <div class="system-info">
            <div class="info-item">
              <span class="info-label">版本</span>
              <span class="info-value">1.0.0</span>
            </div>
            <div class="info-item">
              <span class="info-label">已发布文章</span>
              <span class="info-value">{{ stats.publishedArticles }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">草稿文章</span>
              <span class="info-value">{{ stats.draftArticles }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">今日新增</span>
              <span class="info-value">{{ stats.todayArticles }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Document,
  User,
  ChatDotRound,
  View,
  Edit,
  FolderAdd,
  PriceTag,
  ChatLineSquare
} from '@element-plus/icons-vue'
import { formatDate as formatDateUtil } from '@/utils/format'

defineOptions({
  name: 'AdminDashboard'
})

const router = useRouter()

const stats = ref({
  totalArticles: 0,
  totalUsers: 0,
  totalComments: 0,
  totalViews: 0,
  publishedArticles: 0,
  draftArticles: 0,
  todayArticles: 0
})

const recentArticles = ref<any[]>([])

const formatDate = (date: string) => {
  return formatDateUtil(date)
}

const fetchDashboardData = async () => {
  try {
    stats.value = {
      totalArticles: 128,
      totalUsers: 56,
      totalComments: 892,
      totalViews: 45678,
      publishedArticles: 98,
      draftArticles: 30,
      todayArticles: 2
    }

    recentArticles.value = [
      {
        id: 1,
        title: 'Vue3 组合式 API 完全指南',
        category: { name: '前端' },
        viewCount: 1234,
        likeCount: 89,
        createdAt: '2026-05-10T08:30:00Z'
      },
      {
        id: 2,
        title: 'TypeScript 高级类型技巧',
        category: { name: '前端' },
        viewCount: 987,
        likeCount: 67,
        createdAt: '2026-05-09T14:20:00Z'
      },
      {
        id: 3,
        title: 'Node.js 性能优化实践',
        category: { name: '后端' },
        viewCount: 756,
        likeCount: 45,
        createdAt: '2026-05-08T10:15:00Z'
      },
      {
        id: 4,
        title: 'Docker 容器化部署指南',
        category: { name: 'DevOps' },
        viewCount: 654,
        likeCount: 38,
        createdAt: '2026-05-07T16:45:00Z'
      },
      {
        id: 5,
        title: 'RESTful API 设计原则',
        category: { name: '后端' },
        viewCount: 543,
        likeCount: 32,
        createdAt: '2026-05-06T09:00:00Z'
      }
    ]
  } catch (error) {
    ElMessage.error('获取数据失败')
  }
}

onMounted(() => {
  fetchDashboardData()
})
</script>

<style scoped>
.dashboard {
  width: 100%;
}

.mb-4 {
  margin-bottom: 20px;
}

.mt-4 {
  margin-top: 20px;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info {
  flex: 1;
}

.stat-label {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #909399;
}

.stat-value {
  margin: 0;
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-icon.articles {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.users {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.comments {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.views {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.action-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.system-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.info-label {
  color: #909399;
  font-size: 14px;
}

.info-value {
  color: #303133;
  font-weight: 500;
}
</style>
