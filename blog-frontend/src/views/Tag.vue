<template>
  <div class="tag-page">
    <header class="page-header">
      <div class="container">
        <div class="header-content">
          <h1 class="page-title">
            <el-icon><PriceTag /></el-icon>
            {{ tag?.name || '标签' }}
          </h1>
          <p class="page-description">{{ tag?.description || '浏览该标签下的所有文章' }}</p>
          <div class="tag-stats">
            <span class="stat-item">
              <el-icon><Collection /></el-icon>
              {{ totalArticles }} 篇文章
            </span>
          </div>
        </div>
      </div>
    </header>

    <section class="popular-tags">
      <div class="container">
        <div class="tags-cloud">
          <span class="cloud-label">热门标签：</span>
          <el-tag
            v-for="t in allTags"
            :key="t.id"
            :type="currentTagId === t.id ? '' : 'info'"
            :effect="currentTagId === t.id ? 'dark' : 'light'"
            size="large"
            class="cloud-tag"
            @click="goToTag(t.slug)"
          >
            {{ t.name }} ({{ t.articleCount }})
          </el-tag>
        </div>
      </div>
    </section>

    <section class="articles-section">
      <div class="container">
        <div v-if="loading" class="loading-state">
          <el-skeleton :rows="6" animated />
        </div>

        <div v-else-if="articles.length > 0" class="articles-list">
          <div v-for="article in articles" :key="article.id" class="article-item" @click="goToArticle(article.id)">
            <div class="article-image">
              <el-image :src="article.coverImage || '/default-cover.jpg'" fit="cover" />
            </div>
            <div class="article-content">
              <div class="article-tags">
                <el-tag size="small" :type="getCategoryType(article.category?.name)">
                  {{ article.category?.name }}
                </el-tag>
                <el-tag
                  v-for="t in article.tags"
                  :key="t.id"
                  size="small"
                  :color="t.color || '#409eff'"
                  effect="dark"
                >
                  {{ t.name }}
                </el-tag>
              </div>
              <h2 class="article-title">{{ article.title }}</h2>
              <p class="article-summary">{{ article.summary }}</p>
              <div class="article-meta">
                <div class="author-info">
                  <el-avatar :size="32" :src="article.author?.avatar">
                    {{ article.author?.nickname?.[0] }}
                  </el-avatar>
                  <span class="author-name">{{ article.author?.nickname }}</span>
                </div>
                <div class="article-stats">
                  <span class="stat">
                    <el-icon><View /></el-icon>
                    {{ article.viewCount }}
                  </span>
                  <span class="stat">
                    <el-icon><Star /></el-icon>
                    {{ article.likeCount }}
                  </span>
                  <span class="stat">
                    <el-icon><ChatDotRound /></el-icon>
                    {{ article.commentCount }}
                  </span>
                  <span class="stat">
                    <el-icon><Clock /></el-icon>
                    {{ formatDate(article.createdAt) }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-else description="该标签下暂无文章" />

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
import { PriceTag, Collection, View, Star, ChatDotRound, Clock } from '@element-plus/icons-vue'
import type { Article, Tag } from '@/types'
import { formatDate } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalArticles = ref(0)
const currentTagId = ref(0)

const tag = ref<Tag | null>(null)
const articles = ref<Article[]>([])
const allTags = ref<Tag[]>([])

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

const loadTag = () => {
  const slug = route.params.slug as string
  tag.value = {
    id: 1,
    name: 'Vue3',
    slug: slug,
    color: '#42b983',
    articleCount: 15,
    createdAt: '',
    updatedAt: ''
  }
  currentTagId.value = tag.value.id
}

const loadTags = () => {
  allTags.value = [
    { id: 1, name: 'Vue3', slug: 'vue3', color: '#42b983', articleCount: 15, createdAt: '', updatedAt: '' },
    { id: 2, name: 'React', slug: 'react', color: '#61dafb', articleCount: 12, createdAt: '', updatedAt: '' },
    { id: 3, name: 'TypeScript', slug: 'typescript', color: '#3178c6', articleCount: 10, createdAt: '', updatedAt: '' },
    { id: 4, name: 'Node.js', slug: 'nodejs', color: '#339933', articleCount: 8, createdAt: '', updatedAt: '' },
    { id: 5, name: 'Python', slug: 'python', color: '#3776ab', articleCount: 6, createdAt: '', updatedAt: '' },
    { id: 6, name: 'Docker', slug: 'docker', color: '#2496ed', articleCount: 5, createdAt: '', updatedAt: '' },
    { id: 7, name: 'JavaScript', slug: 'javascript', color: '#f7df1e', articleCount: 20, createdAt: '', updatedAt: '' },
    { id: 8, name: 'CSS', slug: 'css', color: '#264de4', articleCount: 7, createdAt: '', updatedAt: '' }
  ]
}

const loadArticles = () => {
  loading.value = true

  setTimeout(() => {
    articles.value = [
      {
        id: 1,
        title: 'Vue3 Composition API 完全指南',
        summary: '深入理解 Vue3 Composition API 的核心概念和使用技巧，包括 ref、reactive、computed、watch 等核心函数的用法。',
        coverImage: 'https://picsum.photos/600/400?random=1',
        viewCount: 1234,
        likeCount: 89,
        commentCount: 23,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 1, name: 'Vue3', slug: 'vue3', color: '#42b983', createdAt: '', updatedAt: '' }],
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
        tags: [{ id: 1, name: 'Vue3', slug: 'vue3', color: '#42b983', createdAt: '', updatedAt: '' }],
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
          { id: 1, name: 'Vue3', slug: 'vue3', color: '#42b983', createdAt: '', updatedAt: '' },
          { id: 3, name: 'TypeScript', slug: 'typescript', color: '#3178c6', createdAt: '', updatedAt: '' }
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
        tags: [{ id: 1, name: 'Vue3', slug: 'vue3', color: '#42b983', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-12T10:00:00Z',
        updatedAt: '2024-01-12T10:00:00Z',
        content: '',
        status: 'published'
      },
      {
        id: 5,
        title: 'Vue3 Teleport 组件详解',
        summary: '深入理解 Vue3 新增的 Teleport 组件，学习如何在不同 DOM 节点间灵活地传送内容。',
        coverImage: 'https://picsum.photos/600/400?random=5',
        viewCount: 5678,
        likeCount: 456,
        commentCount: 123,
        author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
        category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
        tags: [{ id: 1, name: 'Vue3', slug: 'vue3', color: '#42b983', createdAt: '', updatedAt: '' }],
        createdAt: '2024-01-11T10:00:00Z',
        updatedAt: '2024-01-11T10:00:00Z',
        content: '',
        status: 'published'
      }
    ]
    totalArticles.value = 15
    loading.value = false
  }, 500)
}

const goToTag = (slug: string) => {
  router.push(`/tag/${slug}`)
}

const goToArticle = (id: number) => {
  router.push(`/article/${id}`)
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadArticles()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

watch(
  () => route.params.slug,
  () => {
    loadTag()
    loadArticles()
  }
)

onMounted(() => {
  loadTag()
  loadTags()
  loadArticles()
})
</script>

<style scoped>
.tag-page {
  min-height: 100vh;
  background-color: var(--color-bg-primary);
}

.page-header {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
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
}

.tag-stats {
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

.popular-tags {
  background: white;
  padding: 1.5rem 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.tags-cloud {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.cloud-label {
  font-weight: 600;
  color: var(--color-text-primary);
  flex-shrink: 0;
}

.cloud-tag {
  cursor: pointer;
  transition: transform 0.3s ease;
}

.cloud-tag:hover {
  transform: scale(1.05);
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

.articles-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.article-item {
  display: flex;
  gap: 1.5rem;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: pointer;
}

.article-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.article-image {
  flex-shrink: 0;
  width: 280px;
  height: 200px;
  overflow: hidden;
}

.article-image .el-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s ease;
}

.article-item:hover .article-image .el-image {
  transform: scale(1.1);
}

.article-content {
  flex: 1;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
}

.article-tags {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.article-title {
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 0.75rem;
  color: var(--color-text-primary);
  line-height: 1.4;
}

.article-summary {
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

.article-meta {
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

.article-stats {
  display: flex;
  gap: 1.5rem;
  font-size: 0.875rem;
  color: var(--color-text-secondary);
}

.stat {
  display: flex;
  align-items: center;
  gap: 0.375rem;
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

  .article-item {
    flex-direction: column;
  }

  .article-image {
    width: 100%;
    height: 200px;
  }

  .article-meta {
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }

  .article-stats {
    flex-wrap: wrap;
    gap: 1rem;
  }

  .tags-cloud {
    justify-content: center;
  }

  .cloud-label {
    width: 100%;
    text-align: center;
  }
}
</style>
