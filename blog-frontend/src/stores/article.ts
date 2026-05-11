import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface ArticleStats {
  totalArticles: number
  totalViews: number
  totalLikes: number
  totalComments: number
  publishedArticles: number
  draftArticles: number
}

export const useArticleStore = defineStore('article', () => {
  const articles = ref<any[]>([])
  const currentArticle = ref<any | null>(null)
  const loading = ref(false)
  const total = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(10)
  const stats = ref<ArticleStats | null>(null)

  const setArticles = (newArticles: any[]) => {
    articles.value = newArticles
  }

  const setCurrentArticle = (article: any | null) => {
    currentArticle.value = article
  }

  const setLoading = (value: boolean) => {
    loading.value = value
  }

  const setTotal = (value: number) => {
    total.value = value
  }

  const setCurrentPage = (value: number) => {
    currentPage.value = value
  }

  const setPageSize = (value: number) => {
    pageSize.value = value
  }

  const setStats = (value: ArticleStats) => {
    stats.value = value
  }

  return {
    articles,
    currentArticle,
    loading,
    total,
    currentPage,
    pageSize,
    stats,
    setArticles,
    setCurrentArticle,
    setLoading,
    setTotal,
    setCurrentPage,
    setPageSize,
    setStats
  }
})
