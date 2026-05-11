<template>
  <div class="flex justify-center items-center gap-2" v-if="total > 0">
    <el-button
      :disabled="currentPage <= 1"
      @click="handlePageChange(1)"
      class="!min-w-10"
    >
      首页
    </el-button>

    <el-button
      :disabled="currentPage <= 1"
      @click="handlePageChange(currentPage - 1)"
      class="!min-w-10"
    >
      <el-icon><ArrowLeft /></el-icon>
      上一页
    </el-button>

    <template v-for="page in displayedPages" :key="page">
      <el-button
        v-if="page !== '...'"
        :type="page === currentPage ? 'primary' : 'default'"
        @click="handlePageChange(page as number)"
        class="!min-w-10"
      >
        {{ page }}
      </el-button>
      <span v-else class="px-2 text-gray-400">...</span>
    </template>

    <el-button
      :disabled="currentPage >= totalPages"
      @click="handlePageChange(currentPage + 1)"
      class="!min-w-10"
    >
      下一页
      <el-icon><ArrowRight /></el-icon>
    </el-button>

    <el-button
      :disabled="currentPage >= totalPages"
      @click="handlePageChange(totalPages)"
      class="!min-w-10"
    >
      末页
    </el-button>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

const props = withDefaults(
  defineProps<{
    currentPage: number
    pageSize: number
    total: number
    maxVisiblePages?: number
  }>(),
  {
    maxVisiblePages: 5,
  }
)

const emit = defineEmits<{
  'update:currentPage': [page: number]
  'page-change': [page: number]
}>()

const totalPages = computed(() => Math.ceil(props.total / props.pageSize))

const displayedPages = computed(() => {
  const pages: (number | string)[] = []
  const total = totalPages.value
  const current = props.currentPage
  const visible = props.maxVisiblePages

  if (total <= visible) {
    for (let i = 1; i <= total; i++) {
      pages.push(i)
    }
  } else {
    const half = Math.floor(visible / 2)
    let start = current - half
    let end = current + half

    if (start < 1) {
      start = 1
      end = visible
    }

    if (end > total) {
      end = total
      start = total - visible + 1
    }

    if (start > 1) {
      pages.push(1)
      if (start > 2) {
        pages.push('...')
      }
    }

    for (let i = start; i <= end; i++) {
      pages.push(i)
    }

    if (end < total) {
      if (end < total - 1) {
        pages.push('...')
      }
      pages.push(total)
    }
  }

  return pages
})

const handlePageChange = (page: number) => {
  if (page < 1 || page > totalPages.value || page === props.currentPage) {
    return
  }
  emit('update:currentPage', page)
  emit('page-change', page)
}
</script>
