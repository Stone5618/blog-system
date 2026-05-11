<template>
  <article
    class="bg-white dark:bg-gray-800 rounded-xl overflow-hidden shadow-sm hover:shadow-xl transition-all duration-300 group cursor-pointer"
    @click="goToArticle"
  >
    <div class="relative h-48 overflow-hidden">
      <el-image
        :src="article.coverImage || defaultCover"
        :alt="article.title"
        class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500"
        fit="cover"
      />
      <div
        class="absolute top-3 left-3 bg-blue-600 text-white text-xs px-3 py-1 rounded-full"
      >
        {{ article.category?.name || '未分类' }}
      </div>
    </div>

    <div class="p-5">
      <h3
        class="text-lg font-bold text-gray-800 dark:text-white mb-2 line-clamp-2 group-hover:text-blue-600 dark:group-hover:text-blue-400 transition-colors"
      >
        {{ article.title }}
      </h3>

      <p class="text-gray-500 dark:text-gray-400 text-sm mb-4 line-clamp-2">
        {{ article.summary || '暂无摘要' }}
      </p>

      <div class="flex flex-wrap gap-2 mb-4">
        <Tag
          v-for="tag in article.tags?.slice(0, 3)"
          :key="tag.id"
          :tag="tag"
          size="small"
        />
        <span
          v-if="article.tags && article.tags.length > 3"
          class="text-xs text-gray-400 self-center"
        >
          +{{ article.tags.length - 3 }}
        </span>
      </div>

      <div class="flex items-center justify-between text-sm text-gray-400 dark:text-gray-500">
        <div class="flex items-center gap-2">
          <el-avatar :size="24" :src="article.author?.avatar || defaultAvatar" />
          <span class="text-gray-600 dark:text-gray-300">{{ article.author?.nickname || article.author?.username }}</span>
        </div>

        <div class="flex items-center gap-4">
          <span class="flex items-center gap-1">
            <el-icon><Clock /></el-icon>
            {{ formatDate(article.publishedAt || article.createdAt) }}
          </span>
          <span class="flex items-center gap-1">
            <el-icon><View /></el-icon>
            {{ article.viewCount }}
          </span>
        </div>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { Clock, View } from '@element-plus/icons-vue'
import type { Article } from '@/types'
import { formatDate as formatDateUtil } from '@/utils/format'
import Tag from './Tag.vue'

const props = defineProps<{
  article: Article
}>()

const router = useRouter()

const defaultCover = 'https://picsum.photos/800/400'
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const formatDate = (date: string) => {
  return formatDateUtil(date)
}

const goToArticle = () => {
  router.push(`/article/${props.article.id}`)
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
