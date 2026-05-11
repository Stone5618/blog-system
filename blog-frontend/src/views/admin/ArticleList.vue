<template>
  <div class="article-list">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>文章管理</span>
          <el-button type="primary" @click="router.push('/admin/articles/create')">
            <el-icon><component :is="Plus" /></el-icon>
            新建文章
          </el-button>
        </div>
      </template>

      <div class="filter-container">
        <el-form :inline="true" :model="filterForm" class="filter-form">
          <el-form-item label="关键词">
            <el-input
              v-model="filterForm.keyword"
              placeholder="搜索标题"
              clearable
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="filterForm.categoryId" placeholder="全部分类" clearable>
              <el-option
                v-for="cat in categories"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
              <el-option label="已发布" value="published" />
              <el-option label="草稿" value="draft" />
              <el-option label="已归档" value="archived" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><component :is="Search" /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table
        v-loading="loading"
        :data="articles"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="article-title">
              <el-avatar v-if="row.coverImage" :size="40" :src="row.coverImage" />
              <div class="title-info">
                <el-link type="primary" :underline="false" @click="router.push(`/article/${row.id}`)">
                  {{ row.title }}
                </el-link>
                <div class="title-tags">
                  <el-tag v-if="row.isTop" size="small" type="danger">置顶</el-tag>
                  <el-tag v-if="row.isFeatured" size="small" type="warning">推荐</el-tag>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="category.name" label="分类" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.category?.name || '未分类' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="标签" width="180">
          <template #default="{ row }">
            <el-tag
              v-for="tag in row.tags?.slice(0, 2)"
              :key="tag.id"
              size="small"
              :color="tag.color"
              class="mr-1"
            >
              {{ tag.name }}
            </el-tag>
            <span v-if="row.tags?.length > 2" class="more-tags">+{{ row.tags.length - 2 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" align="center" />
        <el-table-column prop="likeCount" label="点赞" width="80" align="center" />
        <el-table-column prop="commentCount" label="评论" width="80" align="center" />
        <el-table-column prop="createdAt" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><component :is="Edit" /></el-icon>
            </el-button>
            <el-button link :type="row.isTop ? 'warning' : 'default'" @click="handleToggleTop(row)">
              <el-icon><component :is="Top" /></el-icon>
            </el-button>
            <el-button link :type="row.isFeatured ? 'warning' : 'default'" @click="handleToggleFeatured(row)">
              <el-icon><component :is="Star" /></el-icon>
            </el-button>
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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Search,
  Edit,
  Delete,
  Top,
  Star
} from '@element-plus/icons-vue'
import { formatDate as formatDateUtil } from '@/utils/format'
import type { Article } from '@/types'

defineOptions({
  name: 'AdminArticleList'
})

const router = useRouter()

const loading = ref(false)
const articles = ref<any[]>([])
const categories = ref<any[]>([])
const selectedRows = ref<any[]>([])

const filterForm = reactive({
  keyword: '',
  categoryId: undefined as number | undefined,
  status: undefined as string | undefined
})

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
    published: 'success',
    draft: 'info',
    archived: 'warning'
  }
  return types[status] || 'info'
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    published: '已发布',
    draft: '草稿',
    archived: '已归档'
  }
  return texts[status] || status
}

const fetchCategories = async () => {
  categories.value = [
    { id: 1, name: '前端' },
    { id: 2, name: '后端' },
    { id: 3, name: 'DevOps' },
    { id: 4, name: '数据库' }
  ]
}

const fetchArticles = async () => {
  loading.value = true
  try {
    articles.value = [
      {
        id: 1,
        title: 'Vue3 组合式 API 完全指南',
        coverImage: 'https://picsum.photos/200/150?random=1',
        category: { id: 1, name: '前端' },
        tags: [
          { id: 1, name: 'Vue3', color: '#42b883' },
          { id: 2, name: 'JavaScript', color: '#f7df1e' }
        ],
        status: 'published',
        isTop: true,
        isFeatured: true,
        viewCount: 1234,
        likeCount: 89,
        commentCount: 23,
        createdAt: '2026-05-10T08:30:00Z'
      },
      {
        id: 2,
        title: 'TypeScript 高级类型技巧',
        coverImage: 'https://picsum.photos/200/150?random=2',
        category: { id: 1, name: '前端' },
        tags: [
          { id: 3, name: 'TypeScript', color: '#3178c6' }
        ],
        status: 'published',
        isTop: false,
        isFeatured: true,
        viewCount: 987,
        likeCount: 67,
        commentCount: 15,
        createdAt: '2026-05-09T14:20:00Z'
      },
      {
        id: 3,
        title: 'Node.js 性能优化实践',
        coverImage: 'https://picsum.photos/200/150?random=3',
        category: { id: 2, name: '后端' },
        tags: [
          { id: 4, name: 'Node.js', color: '#339933' },
          { id: 5, name: '性能', color: '#ff6b6b' }
        ],
        status: 'draft',
        isTop: false,
        isFeatured: false,
        viewCount: 0,
        likeCount: 0,
        commentCount: 0,
        createdAt: '2026-05-08T10:15:00Z'
      }
    ]
    pagination.total = 3
  } catch (error) {
    ElMessage.error('获取文章列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchArticles()
}

const handleReset = () => {
  filterForm.keyword = ''
  filterForm.categoryId = undefined
  filterForm.status = undefined
  handleSearch()
}

const handleSelectionChange = (rows: any[]) => {
  selectedRows.value = rows
}

const handleEdit = (row: any) => {
  router.push(`/admin/articles/edit/${row.id}`)
}

const handleToggleTop = async (row: any) => {
  try {
    row.isTop = !row.isTop
    ElMessage.success(row.isTop ? '已置顶' : '已取消置顶')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleToggleFeatured = async (row: any) => {
  try {
    row.isFeatured = !row.isFeatured
    ElMessage.success(row.isFeatured ? '已推荐' : '已取消推荐')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除文章《${row.title}》吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('删除成功')
    fetchArticles()
  } catch {
    // 取消操作
  }
}

const handleSizeChange = () => {
  fetchArticles()
}

const handlePageChange = () => {
  fetchArticles()
}

onMounted(() => {
  fetchCategories()
  fetchArticles()
})
</script>

<style scoped>
.article-list {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-container {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.article-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.title-tags {
  display: flex;
  gap: 4px;
}

.mr-1 {
  margin-right: 4px;
}

.more-tags {
  font-size: 12px;
  color: #909399;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
