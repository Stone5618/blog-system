<template>
  <div class="category-page">
    <!-- Page Header -->
    <header class="page-header">
      <div class="container">
        <div class="header-content">
          <h1 class="page-title">
            <el-icon><Folder /></el-icon>
            {{ category?.name || '分类' }}
          </h1>
          <p class="page-description">{{ category?.description || '浏览该分类下的所有文章' }}</p>
          <div class="category-stats">
            <span class="stat-item">
              <el-icon><Document /></el-icon>
              {{ totalArticles }} 篇文章
            </span>
          </div>
        </div>
      </div>
    </header>

    <!-- Category Navigation -->
    <section class="category-nav">
      <div class="container">
        <el-tabs v-model="activeCategory" @tab-change="handleCategoryChange">
          <el-tab-pane 
            v-for="cat in allCategories" 
            :key="cat.id" 
            :label="`${cat.name} (${cat.articleCount})`" 
            :name="cat.slug"
          />
        </el-tabs>
      </div>
    </section>

    <!-- Articles Grid -->
    <section class="articles-section">
      <div class="container">
        <div v-if="loading" class="loading-state">
          <el-skeleton :rows="6" animated />
        </div>

        <div v-else-if="articles.length > 0" class="articles-grid">
          <el-row :gutter="20">
            <el-col 
              v-for="article in articles" 
              :key="article.id" 
              :xs="24" 
              :sm="12" 
              :md="8"
            >
              <div class="article-card" @click="goToArticle(article.id)">
                <div class="card-image">
                  <el-image :src="article.coverImage || '/default-cover.jpg'" fit="cover" />
                  <div class="card-overlay">
                    <el-tag size="small" effect="dark">{{ article.category?.name }}</el-tag>
                  </div>
                </div>
                <div class="card-content">
                  <h3 class="card-title">{{ article.title }}</h3>
                  <p class="card-summary">{{ article.summary }}</p>
                  <div class="card-tags">
                    <el-tag 
                      v-for="tag in article.tags?.slice(0, 2)" 
                      :key="tag.id" 
                      size="small" 
                      effect="plain"
                    >
                      {{ tag.name }}
                    </el-tag>
                  </div>
                  <div class="card-meta">
                    <div class="author-info">
                      <el-avatar :size="24" :src="article.author?.avatar">
                        {{ article.author?.nickname?.[0] }}
                      </el-avatar>
                      <span class="author-name">{{ article.author?.nickname }}</span>
                    </div>
                    <div class="article-stats">
                      <span><el-icon><View /></el-icon> {{ article.viewCount }}</span>
                      <span><el-icon><Clock /></el-icon> {{ formatDate(article.createdAt) }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <el-empty v-else description="该分类下暂无文章" />

        <!-- Pagination -->
        <div v-if="totalArticles > 0" class="pagination-wrapper">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="totalArticles"
            layout="total, prev, pager, next"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Folder, Document, View, Clock } from '@element-plus/icons-vue'
import type { Article, Category } from '@/types'
import { formatDate } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const totalArticles = ref(0)
const activeCategory = ref('')

const category = ref<Category | null>(null)
const articles = ref<Article[]>([])
const allCategories = ref<Category[]>([])

const loadCategory = () => {
  const slug = route.params.slug as string
  category.value = {
    id: 1,
    name: '前端',
    slug: slug,
    description: '分享前端开发相关的技术文章，包括 Vue、React、TypeScript 等热门技术栈的实战经验。',
    sort: 1,
    articleCount: 25,
    createdAt: '',
    updatedAt: ''
  }
  activeCategory.value = slug
}

const loadCategories = () => {
  allCategories.value = [
    { id: 1, name: '前端', slug: 'frontend', description: '前端技术文章', sort: 1, articleCount: 25, createdAt: '', updatedAt: '' },
    { id: 2, name: '后端', slug: 'backend', description: '后端技术文章', sort: 2, articleCount: 18, createdAt: '', updatedAt: '' },
    { id: 3, name: 'DevOps', slug: 'devops', description: '运维相关文章', sort: 3, articleCount: 12, createdAt: '', updatedAt: '' },
    { id: 4, name: '数据库', slug: 'database', description: '数据库技术文章', sort: 4, articleCount: 10, createdAt: '', updatedAt: '' },
    { id: 5, name: '人工智能', slug: 'ai', description: 'AI 技术文章', sort: 5, articleCount: 8, createdAt: '', updatedAt: '' }
  ]
}

const loadArticles = () => {
  loading.value = true
  
  setTimeout(() => {
    articles.value = [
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
        title: 'React Hooks 深入浅出',
        summary: '全面掌握 React Hooks 的使用方法，包括 useState、useEffect、useContext 等核心 hooks。',
        coverImage: 'https://picsum.photos/600/400?random=2',
        viewCount: 2345,
        likeCount: 156,
        commentCount: 45,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 2, name: 'React', slug: 'react', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-14T10:00:00Z',
        updatedAt: '2024-01-14T10:00:00Z',
        content: '',
        status: 'published'
      },
      {
        id: 3,
        title: 'TypeScript 高级类型技巧',
        summary: '掌握 TypeScript 的高级类型系统，让你的代码更加类型安全和可维护。',
        coverImage: 'https://picsum.photos/600/400?random=3',
        viewCount: 3456,
        likeCount: 234,
        commentCount: 67,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 3, name: 'TypeScript', slug: 'typescript', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-13T10:00:00Z',
        updatedAt: '2024-01-13T10:00:00Z',
        content: '',
        status: 'published'
      },
      {
        id: 4,
        title: 'CSS Grid 布局实战',
        summary: '深入学习 CSS Grid 布局系统，实现复杂的页面布局效果。',
        coverImage: 'https://picsum.photos/600/400?random=4',
        viewCount: 4567,
        likeCount: 345,
        commentCount: 89,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 4, name: 'CSS', slug: 'css', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-12T10:00:00Z',
        updatedAt: '2024-01-12T10:00:00Z',
        content: '',
        status: 'published'
      },
      {
        id: 5,
        title: '前端性能优化指南',
        summary: '全面的前端性能优化策略，包括加载性能、渲染性能、交互性能等方面。',
        coverImage: 'https://picsum.photos/600/400?random=5',
        viewCount: 5678,
        likeCount: 456,
        commentCount: 123,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 5, name: '性能', slug: 'performance', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-11T10:00:00Z',
        updatedAt: '2024-01-11T10:00:00Z',
        content: '',
        status: 'published'
      },
      {
        id: 6,
        title: 'JavaScript ES2024 新特性',
        summary: '了解 JavaScript 最新的语言特性和语法更新。',
        coverImage: 'https://picsum.photos/600/400?random=6',
        viewCount: 6789,
        likeCount: 567,
        commentCount: 156,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 6, name: 'JavaScript', slug: 'javascript', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-10T10:00:00Z',
        updatedAt: '2024-01-10T10:00:00Z',
        content: '',
        status: 'published'
      }
    ]
    totalArticles.value = 25
    loading.value = false
  }, 500)
}

const handleCategoryChange = (slug: string) => {
  router.push(`/category/${slug}`)
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadArticles()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const goToArticle = (id: number) => {
  router.push(`/article/${id}`)
}

watch(
  () => route.params.slug,
  () => {
    loadCategory()
    loadArticles()
  }
)

onMounted(() => {
  loadCategory()
  loadCategories()
  loadArticles()
})
</script>

<style scoped>
.category-page {
  min-height: 100vh;
  background-color: var(--color-bg-primary);
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 3rem 0;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
}

.page-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
  color: white;
}

.page-description {
  font-size: 1.125rem;
  opacity: 0.9;
  margin-bottom: 1.5rem;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

.category-stats {
  display: flex;
  justify-content: center;
  gap: 2rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1rem;
}

.category-nav {
  background: white;
  padding: 1rem 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 10;
}

.articles-section {
  padding: 2rem 0 4rem;
}

.loading-state {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.articles-grid {
  margin-bottom: 2rem;
}

.article-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: pointer;
  margin-bottom: 20px;
}

.article-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.card-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.card-image .el-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s ease;
}

.article-card:hover .card-image .el-image {
  transform: scale(1.1);
}

.card-overlay {
  position: absolute;
  top: 1rem;
  left: 1rem;
}

.card-content {
  padding: 1.5rem;
}

.card-title {
  font-size: 1.125rem;
  font-weight: 600;
  margin-bottom: 0.75rem;
  color: var(--color-text-primary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.card-summary {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin-bottom: 1rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-tags {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 1rem;
  border-top: 1px solid var(--color-border);
}

.author-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.author-name {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
}

.article-stats {
  display: flex;
  gap: 1rem;
  font-size: 0.75rem;
  color: var(--color-text-secondary);
}

.article-stats span {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 2rem;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 1.75rem;
  }

  .page-description {
    font-size: 1rem;
  }

  .category-stats {
    flex-direction: column;
    gap: 0.5rem;
  }
}
</style>
