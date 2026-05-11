<template>
  <div class="article-detail">
    <!-- Article Header -->
    <header class="article-header">
      <div class="container">
        <div class="header-content">
          <div class="breadcrumb">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item :to="{ path: getCategoryPath }">
                {{ article?.category?.name }}
              </el-breadcrumb-item>
              <el-breadcrumb-item>文章详情</el-breadcrumb-item>
            </el-breadcrumb>
          </div>

          <h1 class="article-title">{{ article?.title }}</h1>

          <div class="article-meta">
            <div class="author-info">
              <el-avatar :size="48" :src="article?.author?.avatar">
                {{ article?.author?.nickname?.[0] }}
              </el-avatar>
              <div class="author-details">
                <span class="author-name">{{ article?.author?.nickname }}</span>
                <span class="publish-time">{{ formatDate(article?.createdAt) }}</span>
              </div>
            </div>
            <div class="article-stats">
              <span class="stat-item">
                <el-icon><View /></el-icon>
                {{ article?.viewCount }} 阅读
              </span>
              <span class="stat-item">
                <el-icon><ChatDotRound /></el-icon>
                {{ article?.commentCount }} 评论
              </span>
              <span class="stat-item">
                <el-icon><Clock /></el-icon>
                {{ readingTime }} 分钟
              </span>
            </div>
          </div>

          <div class="article-tags">
            <el-tag
              v-for="tag in article?.tags"
              :key="tag.id"
              :color="tag.color || '#409eff'"
              effect="dark"
              @click="goToTag(tag.slug)"
            >
              {{ tag.name }}
            </el-tag>
          </div>
        </div>
      </div>
    </header>

    <!-- Cover Image -->
    <div class="cover-image" v-if="article?.coverImage">
      <el-image :src="article.coverImage" fit="cover" class="cover-img" />
    </div>

    <!-- Main Content -->
    <div class="article-body">
      <div class="container">
        <el-row :gutter="24">
          <!-- Table of Contents (Desktop) -->
          <el-col :xs="0" :sm="0" :md="6">
            <aside class="toc-sidebar" v-if="tocItems.length > 0">
              <div class="toc-container">
                <h3 class="toc-title">目录</h3>
                <nav class="toc-nav">
                  <a
                    v-for="item in tocItems"
                    :key="item.id"
                    :href="'#' + item.id"
                    :class="['toc-item', 'level-' + item.level, { active: activeSection === item.id }]"
                    @click.prevent="scrollToSection(item.id)"
                  >
                    {{ item.text }}
                  </a>
                </nav>
              </div>
            </aside>
          </el-col>

          <!-- Article Content -->
          <el-col :xs="24" :sm="24" :md="12">
            <article class="article-content markdown-body" v-html="renderedContent"></article>

            <!-- Like and Share -->
            <div class="article-actions">
              <div class="action-left">
                <el-button
                  :type="isLiked ? 'danger' : 'default'"
                  :icon="Like"
                  @click="handleLike"
                  size="large"
                >
                  点赞 ({{ likeCount }})
                </el-button>
                <el-button :icon="Pointer" @click="handleBookmark" size="large">
                  {{ isBookmarked ? '已收藏' : '收藏' }}
                </el-button>
              </div>
              <div class="action-right">
                <el-button-group>
                  <el-button @click="shareTo('weibo')">分享到微博</el-button>
                  <el-button @click="shareTo('wechat')">微信</el-button>
                  <el-button @click="copyLink">复制链接</el-button>
                </el-button-group>
              </div>
            </div>

            <!-- Mobile TOC -->
            <div class="mobile-toc" v-if="tocItems.length > 0">
              <el-collapse>
                <el-collapse-item title="文章目录" name="toc">
                  <a
                    v-for="item in tocItems"
                    :key="item.id"
                    :href="'#' + item.id"
                    :class="['mobile-toc-item', 'level-' + item.level]"
                    @click.prevent="scrollToSection(item.id)"
                  >
                    {{ item.text }}
                  </a>
                </el-collapse-item>
              </el-collapse>
            </div>

            <!-- Comments Section -->
            <section class="comments-section">
              <h2 class="section-title">
                <el-icon><ChatDotRound /></el-icon>
                评论 ({{ comments.length }})
              </h2>

              <!-- Comment Form -->
              <div class="comment-form" v-if="isLoggedIn">
                <el-avatar :size="40" :src="currentUser?.avatar">
                  {{ currentUser?.nickname?.[0] }}
                </el-avatar>
                <div class="form-content">
                  <el-input
                    v-model="newComment"
                    type="textarea"
                    :rows="3"
                    placeholder="写下你的评论..."
                  />
                  <el-button type="primary" @click="submitComment" :loading="submitting">
                    发布评论
                  </el-button>
                </div>
              </div>
              <div class="login-prompt" v-else>
                <p>登录后才能评论</p>
                <el-button type="primary" @click="$router.push('/login')">登录</el-button>
              </div>

              <!-- Comments List -->
              <div class="comments-list">
                <div v-for="comment in comments" :key="comment.id" class="comment-item">
                  <el-avatar :size="40" :src="comment.author?.avatar">
                    {{ comment.author?.nickname?.[0] }}
                  </el-avatar>
                  <div class="comment-content">
                    <div class="comment-header">
                      <span class="comment-author">{{ comment.author?.nickname }}</span>
                      <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
                    </div>
                    <p class="comment-text">{{ comment.content }}</p>
                    <div class="comment-actions">
                      <el-button link type="primary" @click="handleReply(comment.id)">
                        回复
                      </el-button>
                      <el-button link type="info" @click="handleLikeComment(comment.id)">
                        <el-icon><Like /></el-icon>
                        {{ comment.likeCount }}
                      </el-button>
                    </div>

                    <!-- Replies -->
                    <div v-if="comment.replies && comment.replies.length > 0" class="replies">
                      <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                        <el-avatar :size="32" :src="reply.author?.avatar">
                          {{ reply.author?.nickname?.[0] }}
                        </el-avatar>
                        <div class="reply-content">
                          <div class="comment-header">
                            <span class="comment-author">{{ reply.author?.nickname }}</span>
                            <span class="comment-time">{{ formatDate(reply.createdAt) }}</span>
                          </div>
                          <p class="comment-text">{{ reply.content }}</p>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <el-empty v-if="comments.length === 0" description="还没有评论，来抢沙发吧！" />
            </section>
          </el-col>

          <!-- Right Sidebar -->
          <el-col :xs="0" :sm="0" :md="6">
            <aside class="right-sidebar">
              <!-- Author Card -->
              <div class="author-card">
                <el-avatar :size="80" :src="article?.author?.avatar">
                  {{ article?.author?.nickname?.[0] }}
                </el-avatar>
                <h3 class="author-name">{{ article?.author?.nickname }}</h3>
                <p class="author-bio">{{ article?.author?.bio || '这个人很懒，什么都没写~' }}</p>
                <div class="author-stats">
                  <div class="stat">
                    <span class="stat-value">42</span>
                    <span class="stat-label">文章</span>
                  </div>
                  <div class="stat">
                    <span class="stat-value">1.2k</span>
                    <span class="stat-label">粉丝</span>
                  </div>
                  <div class="stat">
                    <span class="stat-value">500</span>
                    <span class="stat-label">获赞</span>
                  </div>
                </div>
              </div>

              <!-- Related Articles -->
              <div class="related-articles">
                <h3 class="widget-title">相关文章</h3>
                <div class="related-list">
                  <div
                    v-for="related in relatedArticles"
                    :key="related.id"
                    class="related-item"
                    @click="goToArticle(related.id)"
                  >
                    <el-image :src="related.coverImage || '/default-cover.jpg'" fit="cover" class="related-image" />
                    <div class="related-info">
                      <h4 class="related-title">{{ related.title }}</h4>
                      <span class="related-views">{{ related.viewCount }} 阅读</span>
                    </div>
                  </div>
                </div>
              </div>
            </aside>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { View, Clock, ChatDotRound, Star, Pointer, Delete } from '@element-plus/icons-vue'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import type { Article, Comment } from '@/types'
import { formatDate } from '@/utils/format'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const getCategoryPath = computed(() => {
  return article.value?.category?.slug ? '/category/' + article.value.category.slug : '/'
})

const article = ref<Article | null>(null)
const isLiked = ref(false)
const isBookmarked = ref(false)
const likeCount = ref(0)
const newComment = ref('')
const submitting = ref(false)
const comments = ref<Comment[]>([])
const relatedArticles = ref<Article[]>([])
const activeSection = ref('')
const isLoggedIn = ref(false)
const currentUser = ref<any>(null)

interface TocItem {
  id: string
  text: string
  level: number
}

const tocItems = ref<TocItem[]>([])

const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight: function (str: string, lang: string) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return '<pre class="hljs"><code>' +
          hljs.highlight(str, { language: lang, ignoreIllegals: true }).value +
          '</code></pre>'
      } catch (__) {}
    }
    return '<pre class="hljs"><code>' + md.utils.escapeHtml(str) + '</code></pre>'
  }
})

const renderedContent = computed(() => {
  if (!article.value?.content) return ''
  return md.render(article.value.content)
})

const readingTime = computed(() => {
  if (!article.value?.content) return 0
  const words = article.value.content.length
  return Math.ceil(words / 500)
})

const loadArticle = () => {
  const id = Number(route.params.id)
  article.value = {
    id: id,
    title: 'Vue3 Composition API 完全指南',
    content: '# 什么是 Composition API\n\nComposition API 是 Vue3 引入的一种新的编写组件逻辑的方式。\n\n## 为什么使用 Composition API\n\n1. 更好的逻辑复用\n2. 更灵活的代码组织\n3. 更好的类型推断支持\n4. 更小的生产包体积\n\n## 核心函数\n\n### setup()\n\nsetup() 是 Composition API 的入口点，在组件实例创建之前执行。\n\n### ref 和 reactive\n\n- ref 用于基本类型数据\n- reactive 用于对象类型数据\n\n### watch 和 computed\n\n计算属性和监听器用于响应式数据处理。\n\n## 生命周期钩子\n\n| 钩子名称 | 对应函数 |\n|---------|----------|\n| created | setup() |\n| mounted | onMounted() |\n| updated | onUpdated() |\n| unmounted | onUnmounted() |\n\n## 总结\n\nComposition API 为 Vue 开发者提供了更灵活、更强大的逻辑组织方式。',
    summary: '深入理解 Vue3 Composition API 的核心概念和使用技巧',
    coverImage: 'https://picsum.photos/1200/600?random=1',
    viewCount: 1234,
    likeCount: 89,
    commentCount: 23,
    author: {
      id: 1,
      username: 'admin',
      nickname: '技术达人',
      avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=admin',
      bio: '热爱技术，热爱分享',
      role: 'admin',
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: '2024-01-01T00:00:00Z'
    },
    category: {
      id: 1,
      name: '前端',
      slug: 'frontend',
      sort: 1,
      articleCount: 25,
      createdAt: '',
      updatedAt: ''
    },
    tags: [
      { id: 1, name: 'Vue3', slug: 'vue3', color: '#42b983', articleCount: 10, createdAt: '', updatedAt: '' },
      { id: 2, name: 'JavaScript', slug: 'javascript', color: '#f7df1e', articleCount: 15, createdAt: '', updatedAt: '' }
    ],
    createdAt: '2024-01-15T10:00:00Z',
    updatedAt: '2024-01-15T10:00:00Z',
    publishedAt: '2024-01-15T10:00:00Z',
    status: 'published'
  }
  likeCount.value = article.value.likeCount

  setTimeout(() => {
    extractToc()
  }, 100)
}

const extractToc = () => {
  const content = article.value?.content || ''
  const headingRegex = /^(#{1,6})\s+(.+)$/gm
  const toc: TocItem[] = []
  let match

  while ((match = headingRegex.exec(content)) !== null) {
    const level = match[1].length
    const text = match[2]
    const id = text.toLowerCase().replace(/[^\w\u4e00-\u9fa5]+/g, '-')
    toc.push({ id, text, level })
  }

  tocItems.value = toc
}

const scrollToSection = (id: string) => {
  const element = document.getElementById(id)
  if (element) {
    element.scrollIntoView({ behavior: 'smooth' })
    activeSection.value = id
  }
}

const handleScroll = () => {
  const sections = document.querySelectorAll('.markdown-body h1, .markdown-body h2, .markdown-body h3')
  for (const section of sections) {
    const rect = section.getBoundingClientRect()
    if (rect.top <= 100) {
      activeSection.value = section.id
    }
  }
}

const handleLike = () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  isLiked.value = !isLiked.value
  likeCount.value += isLiked.value ? 1 : -1
}

const handleBookmark = () => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  isBookmarked.value = !isBookmarked.value
}

const shareTo = (platform: string) => {
  const url = encodeURIComponent(window.location.href)
  const title = encodeURIComponent(article.value?.title || '')

  if (platform === 'weibo') {
    window.open('https://service.weibo.com/share/share.php?url=' + url + '&title=' + title, '_blank')
  }
}

const copyLink = async () => {
  try {
    await navigator.clipboard.writeText(window.location.href)
    ElMessage.success('链接已复制到剪贴板')
  } catch (err) {
    ElMessage.error('复制失败')
  }
}

const submitComment = () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  submitting.value = true
  setTimeout(() => {
    ElMessage.success('评论发布成功')
    newComment.value = ''
    submitting.value = false
    loadComments()
  }, 1000)
}

const handleReply = (commentId: number) => {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  ElMessage.info('回复功能开发中')
}

const handleLikeComment = (commentId: number) => {
  if (!isLoggedIn.value) {
    router.push('/login')
  }
}

const goToTag = (slug: string) => {
  router.push('/tag/' + slug)
}

const goToArticle = (id: number) => {
  router.push('/article/' + id)
}

const loadComments = () => {
  comments.value = [
    {
      id: 1,
      content: '写得真好！受益匪浅，感谢博主的分享！',
      author: {
        id: 2,
        username: 'user1',
        nickname: '前端小白',
        avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user1',
        role: 'user',
        createdAt: '',
        updatedAt: ''
      },
      article: article.value!,
      likeCount: 12,
      status: 'approved',
      createdAt: '2024-01-16T08:00:00Z',
      updatedAt: '2024-01-16T08:00:00Z',
      replies: [
        {
          id: 2,
          content: '同意，确实很实用！',
          author: {
            id: 3,
            username: 'user2',
            nickname: '技术达人',
            avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user2',
            role: 'user',
            createdAt: '',
            updatedAt: ''
          },
          article: article.value!,
          likeCount: 5,
          status: 'approved',
          createdAt: '2024-01-16T09:00:00Z',
          updatedAt: '2024-01-16T09:00:00Z'
        }
      ]
    }
  ]
}

const loadRelatedArticles = () => {
  relatedArticles.value = [
    {
      id: 2,
      title: 'Vue3 响应式原理深入解析',
      coverImage: 'https://picsum.photos/300/200?random=2',
      viewCount: 2345,
      author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
      category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
      tags: [],
      createdAt: '2024-01-14T10:00:00Z',
      updatedAt: '2024-01-14T10:00:00Z',
      content: '',
      summary: '',
      likeCount: 0,
      commentCount: 0,
      status: 'published'
    },
    {
      id: 3,
      title: 'Vue3 与 TypeScript 最佳实践',
      coverImage: 'https://picsum.photos/300/200?random=3',
      viewCount: 1890,
      author: { id: 1, username: 'admin', nickname: '博主', avatar: '', role: 'admin', createdAt: '', updatedAt: '' },
      category: { id: 1, name: '前端', slug: 'frontend', sort: 1, articleCount: 10, createdAt: '', updatedAt: '' },
      tags: [],
      createdAt: '2024-01-13T10:00:00Z',
      updatedAt: '2024-01-13T10:00:00Z',
      content: '',
      summary: '',
      likeCount: 0,
      commentCount: 0,
      status: 'published'
    }
  ]
}

onMounted(() => {
  loadArticle()
  loadComments()
  loadRelatedArticles()
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
.article-detail {
  min-height: 100vh;
  background-color: var(--color-bg-primary);
}

.article-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 3rem 0;
}

.header-content {
  max-width: 900px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 1.5rem;
}

.breadcrumb :deep(.el-breadcrumb__item) {
  color: rgba(255, 255, 255, 0.8);
}

.breadcrumb :deep(.el-breadcrumb__inner) {
  color: rgba(255, 255, 255, 0.9) !important;
}

.breadcrumb :deep(.el-breadcrumb__inner:hover) {
  color: white !important;
}

.article-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  line-height: 1.3;
  color: white;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1.5rem;
  margin-bottom: 1.5rem;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.author-details {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.author-name {
  font-weight: 600;
  font-size: 1.125rem;
}

.publish-time {
  font-size: 0.875rem;
  opacity: 0.8;
}

.article-stats {
  display: flex;
  gap: 1.5rem;
  font-size: 0.875rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  opacity: 0.9;
}

.article-tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.article-tags .el-tag {
  cursor: pointer;
}

.cover-image {
  width: 100%;
  max-height: 500px;
  overflow: hidden;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-body {
  padding: 2rem 0 4rem;
}

.toc-sidebar {
  position: sticky;
  top: 2rem;
}

.toc-container {
  background: white;
  padding: 1.5rem;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.toc-title {
  font-size: 1.125rem;
  font-weight: 600;
  margin-bottom: 1rem;
  color: var(--color-text-primary);
}

.toc-nav {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.toc-item {
  display: block;
  padding: 0.5rem;
  border-radius: 4px;
  color: var(--color-text-secondary);
  text-decoration: none;
  transition: all 0.3s ease;
  font-size: 0.875rem;
}

.toc-item.level-1 {
  padding-left: 1rem;
}

.toc-item.level-2 {
  padding-left: 1.5rem;
}

.toc-item.level-3 {
  padding-left: 2rem;
  font-size: 0.8125rem;
}

.toc-item:hover,
.toc-item.active {
  background-color: var(--color-bg-secondary);
  color: var(--color-primary);
}

.article-content {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  line-height: 1.8;
}

.article-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 2rem;
  padding: 1.5rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  flex-wrap: wrap;
  gap: 1rem;
}

.action-left,
.action-right {
  display: flex;
  gap: 1rem;
}

.mobile-toc {
  margin-top: 2rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.mobile-toc-item {
  display: block;
  padding: 0.75rem;
  color: var(--color-text-secondary);
  text-decoration: none;
  border-bottom: 1px solid var(--color-border);
  font-size: 0.875rem;
}

.mobile-toc-item.level-2 {
  padding-left: 1.5rem;
}

.mobile-toc-item.level-3 {
  padding-left: 2.5rem;
}

.comments-section {
  margin-top: 3rem;
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 2rem;
  color: var(--color-text-primary);
}

.comment-form {
  display: flex;
  gap: 1rem;
  margin-bottom: 2rem;
}

.form-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.login-prompt {
  text-align: center;
  padding: 2rem;
  background: var(--color-bg-secondary);
  border-radius: 8px;
  margin-bottom: 2rem;
}

.login-prompt p {
  margin-bottom: 1rem;
  color: var(--color-text-secondary);
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.comment-item {
  display: flex;
  gap: 1rem;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  gap: 1rem;
  align-items: center;
  margin-bottom: 0.5rem;
}

.comment-author {
  font-weight: 600;
  color: var(--color-text-primary);
}

.comment-time {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
}

.comment-text {
  line-height: 1.6;
  color: var(--color-text-primary);
  margin-bottom: 0.5rem;
}

.comment-actions {
  display: flex;
  gap: 1rem;
}

.replies {
  margin-top: 1rem;
  padding-left: 1rem;
  border-left: 2px solid var(--color-border);
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.reply-item {
  display: flex;
  gap: 0.75rem;
}

.reply-content {
  flex: 1;
}

.right-sidebar {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.author-card {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  text-align: center;
}

.author-card .el-avatar {
  margin-bottom: 1rem;
}

.author-name {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: var(--color-text-primary);
}

.author-bio {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin-bottom: 1.5rem;
}

.author-stats {
  display: flex;
  justify-content: space-around;
}

.stat {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--color-primary);
}

.stat-label {
  font-size: 0.75rem;
  color: var(--color-text-secondary);
}

.related-articles {
  background: white;
  padding: 1.5rem;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.widget-title {
  font-size: 1.125rem;
  font-weight: 600;
  margin-bottom: 1rem;
  color: var(--color-text-primary);
}

.related-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.related-item {
  display: flex;
  gap: 1rem;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 4px;
  transition: background-color 0.3s ease;
}

.related-item:hover {
  background-color: var(--color-bg-secondary);
}

.related-image {
  width: 80px;
  height: 60px;
  border-radius: 4px;
  flex-shrink: 0;
}

.related-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.related-title {
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--color-text-primary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.related-views {
  font-size: 0.75rem;
  color: var(--color-text-secondary);
}

/* Markdown Styles */
.markdown-body {
  color: var(--color-text-primary);
  font-size: 1rem;
  line-height: 1.8;
}

.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3),
.markdown-body :deep(h4),
.markdown-body :deep(h5),
.markdown-body :deep(h6) {
  margin-top: 1.5em;
  margin-bottom: 0.75em;
  font-weight: 600;
  line-height: 1.3;
  color: var(--color-text-primary);
}

.markdown-body :deep(h1) {
  font-size: 2em;
  padding-bottom: 0.3em;
  border-bottom: 1px solid var(--color-border);
}

.markdown-body :deep(h2) {
  font-size: 1.5em;
  padding-bottom: 0.3em;
  border-bottom: 1px solid var(--color-border);
}

.markdown-body :deep(h3) {
  font-size: 1.25em;
}

.markdown-body :deep(p) {
  margin-bottom: 1em;
}

.markdown-body :deep(a) {
  color: var(--color-primary);
  text-decoration: none;
}

.markdown-body :deep(a:hover) {
  text-decoration: underline;
}

.markdown-body :deep(code) {
  padding: 0.2em 0.4em;
  background-color: var(--color-bg-secondary);
  border-radius: 4px;
  font-family: var(--font-family-mono);
  font-size: 0.875em;
}

.markdown-body :deep(pre) {
  margin: 1em 0;
  padding: 1em;
  background-color: #1e1e1e;
  border-radius: 8px;
  overflow-x: auto;
}

.markdown-body :deep(pre code) {
  padding: 0;
  background-color: transparent;
  color: #d4d4d4;
  font-size: 0.875rem;
}

.markdown-body :deep(blockquote) {
  margin: 1em 0;
  padding: 0.5em 1em;
  border-left: 4px solid var(--color-primary);
  background-color: var(--color-bg-secondary);
  color: var(--color-text-secondary);
}

.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  margin: 1em 0;
  padding-left: 2em;
}

.markdown-body :deep(li) {
  margin: 0.5em 0;
}

.markdown-body :deep(table) {
  width: 100%;
  margin: 1em 0;
  border-collapse: collapse;
}

.markdown-body :deep(th),
.markdown-body :deep(td) {
  padding: 0.75em;
  border: 1px solid var(--color-border);
  text-align: left;
}

.markdown-body :deep(th) {
  background-color: var(--color-bg-secondary);
  font-weight: 600;
}

.markdown-body :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 1em 0;
}

.markdown-body :deep(hr) {
  margin: 2em 0;
  border: none;
  border-top: 1px solid var(--color-border);
}

/* Highlight.js Theme */
.hljs {
  background: #1e1e1e;
  color: #d4d4d4;
}

.hljs-keyword,
.hljs-selector-tag,
.hljs-built_in {
  color: #569cd6;
}

.hljs-string,
.hljs-title,
.hljs-section,
.hljs-attribute,
.hljs-literal,
.hljs-template-tag,
.hljs-template-variable,
.hljs-type {
  color: #ce9178;
}

.hljs-comment,
.hljs-quote {
  color: #6a9955;
  font-style: italic;
}

.hljs-number,
.hljs-symbol,
.hljs-bullet,
.hljs-meta {
  color: #b5cea8;
}

.hljs-function {
  color: #dcdcaa;
}

@media (max-width: 768px) {
  .article-title {
    font-size: 1.75rem;
  }

  .article-meta {
    flex-direction: column;
    align-items: flex-start;
  }

  .article-stats {
    flex-wrap: wrap;
  }

  .article-content {
    padding: 1rem;
  }

  .article-actions {
    flex-direction: column;
    align-items: stretch;
  }

  .action-left,
  .action-right {
    justify-content: center;
    flex-wrap: wrap;
  }
}
</style>
