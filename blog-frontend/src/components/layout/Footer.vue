<template>
  <footer class="bg-gray-800 dark:bg-gray-900 text-gray-300 mt-auto">
    <div class="container mx-auto px-4 py-12">
      <div class="grid grid-cols-1 md:grid-cols-4 gap-8">
        <div class="md:col-span-2">
          <div class="flex items-center gap-2 mb-4">
            <div
              class="w-10 h-10 bg-gradient-to-br from-blue-500 to-purple-600 rounded-lg flex items-center justify-center"
            >
              <span class="text-white font-bold text-xl">B</span>
            </div>
            <span class="text-2xl font-bold text-white">我的博客</span>
          </div>
          <p class="text-gray-400 mb-6 max-w-md">
            一个专注于技术分享的博客网站，分享前端、后端、DevOps 等领域的知识和经验。
          </p>
          <div class="flex gap-4">
            <a
              v-for="social in socialLinks"
              :key="social.name"
              :href="social.url"
              target="_blank"
              rel="noopener noreferrer"
              class="w-10 h-10 rounded-full bg-gray-700 hover:bg-blue-600 flex items-center justify-center transition-colors"
              :title="social.name"
            >
              <component :is="social.icon" :size="20" class="text-gray-300 hover:text-white" />
            </a>
          </div>
        </div>

        <div>
          <h3 class="text-white font-bold mb-4">快速链接</h3>
          <ul class="space-y-2">
            <li v-for="link in quickLinks" :key="link.path">
              <router-link
                :to="link.path"
                class="text-gray-400 hover:text-white transition-colors"
              >
                {{ link.label }}
              </router-link>
            </li>
          </ul>
        </div>

        <div>
          <h3 class="text-white font-bold mb-4">联系我们</h3>
          <ul class="space-y-2 text-gray-400">
            <li class="flex items-center gap-2">
              <el-icon><Message /></el-icon>
              <span>contact@example.com</span>
            </li>
            <li class="flex items-center gap-2">
              <el-icon><Location /></el-icon>
              <span>北京市朝阳区</span>
            </li>
          </ul>
        </div>
      </div>

      <el-divider class="!border-gray-700 !my-8" />

      <div class="flex flex-col md:flex-row justify-between items-center gap-4">
        <p class="text-gray-400 text-sm">
          &copy; {{ currentYear }} 我的博客. 保留所有权利.
        </p>
        <div class="flex gap-6 text-sm text-gray-400">
          <a href="https://beian.miit.gov.cn/" target="_blank" rel="noopener noreferrer" class="hover:text-white transition-colors">
            京ICP备XXXXXXXX号
          </a>
          <span>|</span>
          <router-link to="/privacy" class="hover:text-white transition-colors">
            隐私政策
          </router-link>
          <span>|</span>
          <router-link to="/terms" class="hover:text-white transition-colors">
            使用条款
          </router-link>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Github, Twitter, Youtube } from 'lucide-vue-next'
import { Message, Location } from '@element-plus/icons-vue'

const currentYear = computed(() => new Date().getFullYear())

const socialLinks = [
  { name: 'GitHub', url: 'https://github.com', icon: Github },
  { name: 'Twitter', url: 'https://twitter.com', icon: Twitter },
  { name: 'YouTube', url: 'https://youtube.com', icon: Youtube },
]

const quickLinks = [
  { label: '首页', path: '/' },
  { label: '文章列表', path: '/articles' },
  { label: '分类目录', path: '/categories' },
  { label: '标签云', path: '/tags' },
  { label: '关于我', path: '/about' },
]
</script>
