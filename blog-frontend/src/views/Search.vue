<template>
  <div class="search-page">
    <header class="page-header">
      <div class="container">
        <h1 class="page-title">
          <el-icon><Search /></el-icon>
          搜索
        </h1>
        <div class="search-box">
          <el-input
            v-model="searchQuery"
            size="large"
            placeholder="搜索文章标题、内容、标签..."
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
        
        <div class="search-stats" v-if="hasSearched">
          <span class="result-count">找到 {{ totalResults }} 个结果</span>
          <div class="filter-tags">
            <span class="filter-label">筛选：</span>
            <el-tag
              v-for="filter in filters"
              :key="filter.key"
              :type="activeFilter === filter.key ? '' : 'info'"
              :effect="activeFilter === filter.key ? 'dark' : 'light'"
              class="filter-tag"
              @click="activeFilter = filter.key"
            >
              {{ filter.label }}
            </el-tag>
          </div>
        </div>
      </div>
    </header>

    <section class="search-results">
      <div class="container">
        <div v-if="loading" class="loading-state">
          <el-skeleton :rows="6" animated />
        </div>

        <div v-else-if="results.length > 0" class="results-list">
          <div v-for="result in results" :key="result.id" class="result-item" @click="goToArticle(result.id)">
            <div class="result-image">
              <el-image :src="result.coverImage || '/default-cover.jpg'" fit="cover" />
            </div>
            <div class="result-content">
              <div class="result-tags">
                <el-tag size="small" :type="getCategoryType(result.category?.name)">
                  {{ result.category?.name }}
                </el-tag>
                <el-tag v-for="tag in result.tags?.slice(0, 3)" :key="tag.id" size="small" effect="plain">
                  {{ tag.name }}
                </el-tag>
              </div>
              <h2 class="result-title" v-html="highlightKeyword(result.title)"></h2>
              <p class="result-summary" v-html="highlightKeyword(result.summary)"></p>
              <div class="result-meta">
                <div class="author-info">
                  <el-avatar :size="24" :src="result.author?.avatar">
                    {{ result.author?.nickname?.[0] }}
                  </el-avatar>
                  <span class="author-name">{{ result.author?.nickname }}</span>
                </div>
                <div class="result-stats">
                  <span><el-icon><View /></el-icon> {{ result.viewCount }}</span>
                  <span><el-icon><Star /></el-icon> {{ result.likeCount }}</span>
                  <span><el-icon><Clock /></el-icon> {{ formatDate(result.createdAt) }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :total="totalResults"
              layout="total, prev, pager, next"
              @current-change="handlePageChange"
            />
          </div>
        </div>

        <el-empty v-else-if="hasSearched" description="未找到相关文章，请尝试其他关键词" />

        <div v-else class="search-hints">
          <h3 class="hints-title">搜索建议</h3>
          <div class="hints-grid">
            <div class="hint-card">
              <el-icon :size="32" class="hint-icon"><Document /></el-icon>
              <div class="hint-content">
                <h4>使用精确关键词</h4>
                <p>使用完整的词语或短语，如 "Vue3 Composition API"</p>
              </div>
            </div>
            <div class="hint-card">
              <el-icon :size="32" class="hint-icon"><PriceTag /></el-icon>
              <div class="hint-content">
                <h4>搜索标签</h4>
                <p>尝试搜索标签名称，如 "Vue" 或 "TypeScript"</p>
              </div>
            </div>
            <div class="hint-card">
              <el-icon :size="32" class="hint-icon"><User /></el-icon>
              <div class="hint-content">
                <h4>搜索作者</h4>
                <p>搜索特定作者的文章</p>
              </div>
            </div>
          </div>

          <div class="popular-searches">
            <h3 class="hints-title">热门搜索</h3>
            <div class="popular-tags">
              <el-tag
                v-for="keyword in popularKeywords"
                :key="keyword"
                size="large"
                class="popular-tag"
                @click="searchFromPopular(keyword)"
              >
                {{ keyword }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, View, Star, Clock, Document, PriceTag, User } from '@element-plus/icons-vue'
import type { Article } from '@/types'
import { formatDate } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const searchQuery = ref('')
const activeFilter = ref('all')
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const hasSearched = ref(false)
const totalResults = ref(0)
const results = ref<Article[]>([])

const filters = [
  { key: 'all', label: '全部' },
  { key: 'frontend', label: '前端' },
  { key: 'backend', label: '后端' },
  { key: 'devops', label: 'DevOps' }
]

const popularKeywords = ['Vue3', 'React', 'TypeScript', 'Node.js', 'Docker', 'Python', 'JavaScript', 'CSS']

const getCategoryType = (name?: string) => {
  const typeMap: Record<string, string> = {
    '技术': 'primary',
    '生活': 'success',
    '随笔': 'warning',
    '前端': 'info',
    '后端': 'danger'
  }
  return typeMap[name || ''] || 'primary'
}

const highlightKeyword = (text: string | undefined) => {
  if (!text) return ''
  if (!searchQuery.value) return text
  
  const regex = new RegExp(`(${searchQuery.value})`, 'gi')
  return text.replace(regex, '<mark class="highlight">$1</mark>')
}

const handleSearch = () => {
  if (!searchQuery.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  
  currentPage.value = 1
  hasSearched.value = true
  loadResults()
}

const searchFromPopular = (keyword: string) => {
  searchQuery.value = keyword
  handleSearch()
}

const loadResults = () => {
  loading.value = true
  
  setTimeout(() => {
    results.value = [
      {
        id: 1,
        title: 'Vue3 Composition API 完全指南',
        summary: '深入理解 Vue3 Composition API 的核心概念和使用技巧，提升你的 Vue 开发能力。',
        coverImage: 'https://picsum.photos/600/400?random=1',
        viewCount: 1234,
        likeCount: 89,
        commentCount: 23,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 1, name: 'Vue3', slug: 'vue3', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-15T10:00:00Z',
        updatedAt: '2024-01-15T10:00:00Z',
        content: '',
        status: 'published'
      },
      {
        id: 2,
        title: 'Vue3 响应式原理深入解析',
        summary: '深入理解 Vue3 的响应式系统，包括 Proxy、Reflect、Effect 等核心概念的实现原理。',
        coverImage: 'https://picsum.photos/600/400?random=2',
        viewCount: 2345,
        likeCount: 156,
        commentCount: 45,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 1, name: 'Vue3', slug: 'vue3', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-14T10:00:00Z',
        updatedAt: '2024-01-14T10:00:00Z',
        content: '',
        status: 'published'
      },
      {
        id: 3,
        title: 'Vue3 与 TypeScript 最佳实践',
        summary: '学习如何在 Vue3 项目中优雅地使用 TypeScript，包括类型定义、泛型使用、类型推断等方面的最佳实践。',
        coverImage: 'https://picsum.photos/600/400?random=3',
        viewCount: 3456,
        likeCount: 234,
        commentCount: 67,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [
          { id: 1, name: 'Vue3', slug: 'vue3', createdAt: '', updatedAt: '' },
          { id: 3, name: 'TypeScript', slug: 'typescript', createdAt: '', updatedAt: '' }
        ],
        createdAt: '2024-01-13T10:00:00Z',
        updatedAt: '2024-01-13T10:00:00Z',
        content: '',
        status: 'published'
      },
      {
        id: 4,
        title: 'Vue3 生态工具链完整指南',
        summary: '全面了解 Vue3 生态系统中的各种工具，包括 Vite、Vue Router、Pinia、VueUse 等主流工具的使用方法。',
        coverImage: 'https://picsum.photos/600/400?random=4',
        viewCount: 4567,
        likeCount: 345,
        commentCount: 89,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 1, name: 'Vue3', slug: 'vue3', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-12T10:00:00Z',
        updatedAt: '2024-01-12T10:00:00Z',
        content: '',
        status: 'published'
      }
    ]
    totalResults.value = 42
    loading.value = false
  }, 500)
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadResults()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const goToArticle = (id: number) => {
  router.push(`/article/${id}`)
}

onMounted(() => {
  const query = route.query.q as string
  if (query) {
    searchQuery.value = query
    handleSearch()
  }
})
</script>

<style scoped>
.search-page {
  min-height: 100vh;
  background-color: var(--color-bg-primary);
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 3rem 0;
}

.page-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 2rem;
  color: white;
}

.search-box {
  max-width: 700px;
  margin: 0 auto 2rem;
}

.search-stats {
  text-align: center;
  margin-top: 1.5rem;
}

.result-count {
  display: block;
  font-size: 1.125rem;
  margin-bottom: 1rem;
}

.filter-tags {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.filter-label {
  font-weight: 600;
}

.filter-tag {
  cursor: pointer;
}

.search-results {
  padding: 2rem 0 4rem;
}

.loading-state {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.results-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.result-item {
  display: flex;
  gap: 1.5rem;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: pointer;
}

.result-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.result-image {
  flex-shrink: 0;
  width: 280px;
  height: 200px;
  overflow: hidden;
}

.result-image .el-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s ease;
}

.result-item:hover .result-image .el-image {
  transform: scale(1.1);
}

.result-content {
  flex: 1;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
}

.result-tags {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.result-title {
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 0.75rem;
  color: var(--color-text-primary);
  line-height: 1.4;
}

.result-summary {
  font-size: 0.9375rem;
  color: var(--color-text-secondary);
  line-height: 1.7;
  margin-bottom: 1rem;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.result-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 1rem;
  border-top: 1px solid var(--color-border);
}

.author-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.author-name {
  font-weight: 500;
  color: var(--color-text-primary);
}

.result-stats {
  display: flex;
  gap: 1.5rem;
  font-size: 0.875rem;
  color: var(--color-text-secondary);
}

.result-stats span {
  display: flex;
  align-items: center;
  gap: 0.375rem;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 2rem;
}

.search-hints {
  background: white;
  padding: 3rem;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.hints-title {
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
  color: var(--color-text-primary);
}

.hints-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
  margin-bottom: 3rem;
}

.hint-card {
  display: flex;
  gap: 1rem;
  padding: 1.5rem;
  background: var(--color-bg-secondary);
  border-radius: 8px;
  transition: transform 0.3s ease;
}

.hint-card:hover {
  transform: translateY(-4px);
}

.hint-icon {
  color: var(--color-primary);
  flex-shrink: 0;
}

.hint-content h4 {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: var(--color-text-primary);
}

.hint-content p {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
  line-height: 1.5;
}

.popular-searches {
  padding-top: 2rem;
  border-top: 1px solid var(--color-border);
}

.popular-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.popular-tag {
  cursor: pointer;
  transition: transform 0.3s ease;
}

.popular-tag:hover {
  transform: scale(1.05);
}

:deep(.highlight) {
  background-color: #fef08a;
  color: #854d0e;
  padding: 0.125rem 0.25rem;
  border-radius: 0.25rem;
  font-weight: 600;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 1.75rem;
  }

  .result-item {
    flex-direction: column;
  }

  .result-image {
    width: 100%;
    height: 200px;
  }

  .result-meta {
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }

  .result-stats {
    flex-wrap: wrap;
    gap: 1rem;
  }

  .hints-grid {
    grid-template-columns: 1fr;
  }

  .search-hints {
    padding: 2rem;
  }
}
</style>
