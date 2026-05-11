<template>
  <aside
    class="bg-white dark:bg-gray-800 rounded-xl shadow-sm p-6 space-y-8"
    :class="{ 'hidden lg:block': !showAlways }"
  >
    <div v-if="categories.length > 0" class="space-y-4">
      <h3 class="text-lg font-bold text-gray-800 dark:text-white flex items-center gap-2">
        <el-icon><Folder /></el-icon>
        分类目录
      </h3>
      <ul class="space-y-2">
        <li v-for="category in categories" :key="category.id">
          <router-link
            :to="`/category/${category.slug}`"
            class="flex items-center justify-between py-2 px-3 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors group"
          >
            <span class="text-gray-600 dark:text-gray-300 group-hover:text-blue-600 dark:group-hover:text-blue-400">
              {{ category.name }}
            </span>
            <span
              class="text-xs bg-gray-100 dark:bg-gray-700 px-2 py-1 rounded-full text-gray-500 dark:text-gray-400"
            >
              {{ category.articleCount || 0 }}
            </span>
          </router-link>
        </li>
      </ul>
    </div>

    <div v-if="tags.length > 0" class="space-y-4">
      <h3 class="text-lg font-bold text-gray-800 dark:text-white flex items-center gap-2">
        <el-icon><PriceTag /></el-icon>
        标签云
      </h3>
      <div class="flex flex-wrap gap-2">
        <router-link
          v-for="tag in tags"
          :key="tag.id"
          :to="`/tag/${tag.slug}`"
        >
          <Tag :tag="tag" />
        </router-link>
      </div>
    </div>

    <div v-if="popularArticles.length > 0" class="space-y-4">
      <h3 class="text-lg font-bold text-gray-800 dark:text-white flex items-center gap-2">
        <el-icon><TrendCharts /></el-icon>
        热门文章
      </h3>
      <ul class="space-y-3">
        <li v-for="(article, index) in popularArticles" :key="article.id">
          <router-link
            :to="`/article/${article.id}`"
            class="flex gap-3 group"
          >
            <span
              class="flex-shrink-0 w-6 h-6 rounded-full flex items-center justify-center text-sm font-bold"
              :class="getRankClass(index)"
            >
              {{ index + 1 }}
            </span>
            <div class="flex-1 min-w-0">
              <h4
                class="text-sm text-gray-600 dark:text-gray-300 group-hover:text-blue-600 dark:group-hover:text-blue-400 transition-colors line-clamp-2"
              >
                {{ article.title }}
              </h4>
              <span class="text-xs text-gray-400">
                {{ article.viewCount }} 阅读
              </span>
            </div>
          </router-link>
        </li>
      </ul>
    </div>

    <div v-if="recentComments.length > 0" class="space-y-4">
      <h3 class="text-lg font-bold text-gray-800 dark:text-white flex items-center gap-2">
        <el-icon><ChatDotRound /></el-icon>
        最新评论
      </h3>
      <ul class="space-y-3">
        <li v-for="comment in recentComments" :key="comment.id" class="flex gap-3">
          <el-avatar
            :size="36"
            :src="comment.author?.avatar || defaultAvatar"
            class="flex-shrink-0"
          />
          <div class="flex-1 min-w-0">
            <div class="flex items-center gap-2 mb-1">
              <span class="text-sm font-medium text-gray-700 dark:text-gray-300">
                {{ comment.author?.nickname || comment.author?.username }}
              </span>
              <span class="text-xs text-gray-400">
                {{ formatRelativeTime(comment.createdAt) }}
              </span>
            </div>
            <router-link
              :to="`/article/${comment.article?.id}`"
              class="text-xs text-gray-500 dark:text-gray-400 line-clamp-2 hover:text-blue-500 transition-colors"
            >
              {{ comment.content }}
            </router-link>
          </div>
        </li>
      </ul>
    </div>

    <div v-if="!showAlways" class="lg:hidden">
      <el-button class="w-full" @click="$emit('toggle-sidebar')">
        {{ isExpanded ? '收起侧边栏' : '展开侧边栏' }}
      </el-button>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { Folder, PriceTag, TrendCharts, ChatDotRound } from '@element-plus/icons-vue'
import type { Category, Tag as TagType, Article, Comment } from '@/types'
import Tag from './Tag.vue'

withDefaults(
  defineProps<{
    categories?: Category[]
    tags?: TagType[]
    popularArticles?: Article[]
    recentComments?: Comment[]
    showAlways?: boolean
    isExpanded?: boolean
  }>(),
  {
    categories: () => [],
    tags: () => [],
    popularArticles: () => [],
    recentComments: () => [],
    showAlways: false,
    isExpanded: true,
  }
)

defineEmits<{
  'toggle-sidebar': []
}>()

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const getRankClass = (index: number) => {
  const classes = [
    'bg-red-500 text-white',
    'bg-orange-500 text-white',
    'bg-yellow-500 text-white',
    'bg-gray-200 dark:bg-gray-600 text-gray-700 dark:text-gray-300',
  ]
  return classes[index] || classes[3]
}

const formatRelativeTime = (date: string) => {
  const now = new Date()
  const time = new Date(date)
  const diff = now.getTime() - time.getTime()

  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`

  return time.toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
