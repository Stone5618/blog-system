<template>
  <div class="home-page">
    <section class="hero-section">
      <div class="container">
        <div class="hero-content">
          <h1 class="hero-title">欢迎来到我的博客</h1>
          <p class="hero-subtitle">
            分享技术与生活，记录成长与思考
          </p>
          <div class="hero-actions">
            <el-button type="primary" size="large" @click="$router.push('/articles')">
              浏览文章
            </el-button>
            <el-button size="large" @click="$router.push('/about')">
              关于我
            </el-button>
          </div>
        </div>
      </div>
    </section>

    <section class="main-content">
      <div class="container">
        <el-row :gutter="24">
          <el-col :xs="24" :sm="24" :md="16">
            <div class="featured-section" v-if="featuredArticles.length > 0">
              <h2 class="section-title">
                <el-icon><Star /></el-icon>
                精选文章
              </h2>
              <el-carousel :interval="5000" type="card" height="320px">
                <el-carousel-item v-for="article in featuredArticles" :key="article.id">
                  <div class="carousel-card" @click="goToArticle(article.id)">
                    <div class="carousel-image" :style="{ backgroundImage: `url(${article.coverImage || '/default-cover.jpg'})` }"></div>
                    <div class="carousel-content">
                      <div class="carousel-tags">
                        <el-tag size="small" type="danger">置顶</el-tag>
                        <el-tag size="small">{{ article.category?.name }}</el-tag>
                      </div>
                      <h3 class="carousel-title">{{ article.title }}</h3>
                      <p class="carousel-summary">{{ article.summary }}</p>
                      <div class="carousel-meta">
                        <span><el-icon><User /></el-icon> {{ article.author?.nickname }}</span>
                        <span><el-icon><View /></el-icon> {{ article.viewCount }}</span>
                        <span><el-icon><ChatDotRound /></el-icon> {{ article.commentCount }}</span>
                      </div>
                    </div>
                  </div>
                </el-carousel-item>
              </el-carousel>
            </div>

            <div class="latest-section">
              <h2 class="section-title">
                <el-icon><Clock /></el-icon>
                最新文章
              </h2>
              <div v-if="loading" class="loading-container">
                <el-skeleton :rows="6" animated />
              </div>
              <div v-else class="article-list">
                <div v-for="article in latestArticles" :key="article.id" class="article-card">
                  <div class="article-image" @click="goToArticle(article.id)">
                    <el-image :src="article.coverImage || '/default-cover.jpg'" fit="cover" />
                  </div>
                  <div class="article-content">
                    <div class="article-tags">
                      <el-tag size="small" :type="getCategoryType(article.category?.name)">
                        {{ article.category?.name }}
                      </el-tag>
                      <el-tag v-for="tag in article.tags?.slice(0, 2)" :key="tag.id" size="small" effect="plain">
                        {{ tag.name }}
                      </el-tag>
                    </div>
                    <h3 class="article-title" @click="goToArticle(article.id)">{{ article.title }}</h3>
                    <p class="article-summary">{{ article.summary }}</p>
                    <div class="article-meta">
                      <div class="author-info">
                        <el-avatar :size="24" :src="article.author?.avatar">
                          {{ article.author?.nickname?.[0] }}
                        </el-avatar>
                        <span class="author-name">{{ article.author?.nickname }}</span>
                      </div>
                      <div class="article-stats">
                        <span><el-icon><Clock /></el-icon> {{ formatDate(article.createdAt) }}</span>
                        <span><el-icon><View /></el-icon> {{ article.viewCount }}</span>
                        <span><el-icon><Star /></el-icon> {{ article.likeCount }}</span>
                      </div>
                    </div>
                  </div>
                </div>
                <el-empty v-if="latestArticles.length === 0" description="暂无文章" />
              </div>

              <div class="pagination-wrapper">
                <el-pagination
                  v-model:current-page="currentPage"
                  :page-size="pageSize"
                  :total="totalArticles"
                  layout="prev, pager, next"
                  @current-change="handlePageChange"
                />
              </div>
            </div>
          </el-col>

          <el-col :xs="24" :sm="24" :md="8">
            <aside class="sidebar">
              <div class="sidebar-widget">
                <h3 class="widget-title">搜索</h3>
                <el-input
                  v-model="searchKeyword"
                  placeholder="搜索文章..."
                  @keyup.enter="handleSearch"
                >
                  <template #append>
                    <el-button :icon="Search" @click="handleSearch" />
                  </template>
                </el-input>
              </div>

              <div class="sidebar-widget">
                <h3 class="widget-title">分类</h3>
                <div v-if="categoriesLoading" class="loading-mini">
                  <el-skeleton :rows="3" />
                </div>
                <div v-else class="category-list">
                  <div
                    v-for="category in categories"
                    :key="category.id"
                    class="category-item"
                    @click="goToCategory(category.slug)"
                  >
                    <span class="category-name">{{ category.name }}</span>
                    <el-badge :value="category.articleCount" :max="99" class="category-badge" />
                  </div>
                </div>
              </div>

              <div class="sidebar-widget">
                <h3 class="widget-title">标签云</h3>
                <div v-if="tagsLoading" class="loading-mini">
                  <el-skeleton :rows="2" />
                </div>
                <div v-else class="tag-cloud">
                  <el-tag
                    v-for="tag in popularTags"
                    :key="tag.id"
                    class="tag-item"
                    :color="tag.color || '#409eff'"
                    effect="dark"
                    @click="goToTag(tag.slug)"
                  >
                    {{ tag.name }}
                  </el-tag>
                </div>
              </div>

              <div class="sidebar-widget">
                <h3 class="widget-title">热门文章</h3>
                <div v-if="hotLoading" class="loading-mini">
                  <el-skeleton :rows="3" />
                </div>
                <div v-else class="hot-articles">
                  <div
                    v-for="(article, index) in hotArticles"
                    :key="article.id"
                    class="hot-article-item"
                    @click="goToArticle(article.id)"
                  >
                    <span class="hot-rank" :class="'rank-' + (index + 1)">{{ index + 1 }}</span>
                    <div class="hot-article-info">
                      <h4 class="hot-article-title">{{ article.title }}</h4>
                      <span class="hot-article-views"><el-icon><View /></el-icon> {{ article.viewCount }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div class="sidebar-widget">
                <h3 class="widget-title">关于我</h3>
                <div class="about-widget">
                  <el-avatar :size="64" src="/avatar.jpg">B</el-avatar>
                  <p class="about-intro">
                    全栈开发者，热爱技术，热爱生活。专注于 Web 开发，分享学习心得。
                  </p>
                  <el-button size="small" @click="$router.push('/about')">了解更多</el-button>
                </div>
              </div>
            </aside>
          </el-col>
        </el-row>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Star, Clock, User, View, ChatDotRound, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { Article, Category, Tag } from '@/types'
import { formatDate } from '@/utils/format'
import { getArticleList, getHotArticles } from '@/api/modules/article'
import { getCategoryList } from '@/api/modules/category'
import { getTagList } from '@/api/modules/tag'

const router = useRouter()

const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const totalArticles = ref(0)
const loading = ref(false)
const categoriesLoading = ref(false)
const tagsLoading = ref(false)
const hotLoading = ref(false)

const featuredArticles = ref<Article[]>([])
const latestArticles = ref<Article[]>([])
const categories = ref<Category[]>([])
const popularTags = ref<Tag[]>([])
const hotArticles = ref<Article[]>([])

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

const goToArticle = (id: number) => {
  router.push('/article/' + id)
}

const goToCategory = (slug: string) => {
  router.push('/category/' + slug)
}

const goToTag = (slug: string) => {
  router.push('/tag/' + slug)
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push('/search?q=' + encodeURIComponent(searchKeyword.value))
  }
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadLatestArticles()
}

const loadFeaturedArticles = async () => {
  try {
    const response = await getArticleList({ page: 1, pageSize: 6, status: 'published' })
    featuredArticles.value = response.data.list.filter((a: Article) => a.isTop === 1 || a.isRecommend === 1).slice(0, 3)
  } catch (error) {
    console.error('加载精选文章失败:', error)
  }
}

const loadLatestArticles = async () => {
  try {
    loading.value = true
    const response = await getArticleList({
      page: currentPage.value,
      pageSize: pageSize.value,
      status: 'published'
    })
    latestArticles.value = response.data.list
    totalArticles.value = response.data.total
  } catch (error) {
    console.error('加载最新文章失败:', error)
    ElMessage.error('加载文章失败')
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    categoriesLoading.value = true
    const response = await getCategoryList()
    categories.value = response.data
  } catch (error) {
    console.error('加载分类失败:', error)
  } finally {
    categoriesLoading.value = false
  }
}

const loadTags = async () => {
  try {
    tagsLoading.value = true
    const response = await getTagList()
    popularTags.value = response.data
  } catch (error) {
    console.error('加载标签失败:', error)
  } finally {
    tagsLoading.value = false
  }
}

const loadHotArticles = async () => {
  try {
    hotLoading.value = true
    const response = await getHotArticles(5)
    hotArticles.value = response.data
  } catch (error) {
    console.error('加载热门文章失败:', error)
  } finally {
    hotLoading.value = false
  }
}

const loadAllData = async () => {
  await Promise.all([
    loadFeaturedArticles(),
    loadLatestArticles(),
    loadCategories(),
    loadTags(),
    loadHotArticles()
  ])
}

onMounted(() => {
  loadAllData()
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 80px 0;
  text-align: center;
}

.hero-content {
  max-width: 800px;
  margin: 0 auto;
}

.hero-title {
  font-size: 3rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  color: white;
}

.hero-subtitle {
  font-size: 1.25rem;
  margin-bottom: 2rem;
  opacity: 0.9;
}

.hero-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.main-content {
  padding: 3rem 0;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
  color: var(--color-text-primary);
}

.featured-section {
  margin-bottom: 3rem;
}

.carousel-card {
  height: 100%;
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  background-size: cover;
  background-position: center;
}

.carousel-image {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  transition: transform 0.3s ease;
}

.carousel-card:hover .carousel-image {
  transform: scale(1.05);
}

.carousel-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 1.5rem;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  color: white;
}

.carousel-tags {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
}

.carousel-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: white;
}

.carousel-summary {
  font-size: 0.875rem;
  opacity: 0.9;
  margin-bottom: 0.5rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.carousel-meta {
  display: flex;
  gap: 1rem;
  font-size: 0.875rem;
  opacity: 0.8;
}

.carousel-meta span {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.latest-section {
  margin-bottom: 3rem;
}

.loading-container {
  padding: 2rem;
  background: white;
  border-radius: 8px;
}

.loading-mini {
  padding: 0.5rem;
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.article-card {
  display: flex;
  gap: 1.5rem;
  padding: 1.5rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.article-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}

.article-image {
  flex-shrink: 0;
  width: 200px;
  height: 150px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.article-image .el-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s ease;
}

.article-card:hover .article-image .el-image {
  transform: scale(1.1);
}

.article-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.article-tags {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
  flex-wrap: wrap;
}

.article-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 0.75rem;
  color: var(--color-text-primary);
  cursor: pointer;
  transition: color 0.3s ease;
}

.article-title:hover {
  color: var(--color-primary);
}

.article-summary {
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin-bottom: 1rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
  font-size: 0.875rem;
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

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.sidebar-widget {
  background: white;
  padding: 1.5rem;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.widget-title {
  font-size: 1.125rem;
  font-weight: 600;
  margin-bottom: 1rem;
  padding-bottom: 0.75rem;
  border-bottom: 2px solid var(--color-primary);
  color: var(--color-text-primary);
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.category-item:hover {
  background-color: var(--color-bg-secondary);
}

.category-name {
  font-weight: 500;
}

.category-badge {
  margin-top: 0;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.tag-item {
  cursor: pointer;
  transition: transform 0.3s ease;
}

.tag-item:hover {
  transform: scale(1.05);
}

.hot-articles {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.hot-article-item {
  display: flex;
  gap: 1rem;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 4px;
  transition: background-color 0.3s ease;
}

.hot-article-item:hover {
  background-color: var(--color-bg-secondary);
}

.hot-rank {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  font-weight: 600;
  font-size: 0.875rem;
  color: white;
}

.rank-1 {
  background: linear-gradient(135deg, #ffd700, #ffb347);
}

.rank-2 {
  background: linear-gradient(135deg, #c0c0c0, #a8a8a8);
}

.rank-3 {
  background: linear-gradient(135deg, #cd7f32, #b87333);
}

.hot-article-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.hot-article-title {
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--color-text-primary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.hot-article-views {
  font-size: 0.75rem;
  color: var(--color-text-secondary);
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.about-widget {
  text-align: center;
}

.about-intro {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin: 1rem 0;
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 2rem;
  }

  .hero-section {
    padding: 3rem 0;
  }

  .article-card {
    flex-direction: column;
  }

  .article-image {
    width: 100%;
    height: 200px;
  }

  .article-meta {
    flex-direction: column;
    gap: 0.75rem;
    align-items: flex-start;
  }

  .article-stats {
    flex-wrap: wrap;
  }

  .carousel-content {
    padding: 1rem;
  }

  .carousel-title {
    font-size: 1rem;
  }
}
</style>
