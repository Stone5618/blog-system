<template>
  <header
    class="fixed top-0 left-0 right-0 z-50 bg-white/95 dark:bg-gray-900/95 backdrop-bl-md border-b border-gray-200 dark:border-gray-700 transition-colors duration-300"
  >
    <div class="container mx-auto px-4">
      <div class="flex items-center justify-between h-16">
        <div class="flex items-center gap-8">
          <router-link to="/" class="flex items-center gap-2">
            <div
              class="w-8 h-8 bg-gradient-to-br from-blue-500 to-purple-600 rounded-lg flex items-center justify-center"
            >
              <span class="text-white font-bold text-lg">B</span>
            </div>
            <span class="text-xl font-bold text-gray-800 dark:text-white hidden sm:block">
              我的博客
            </span>
          </router-link>

          <nav class="hidden md:flex items-center gap-6">
            <router-link
              v-for="item in navItems"
              :key="item.path"
              :to="item.path"
              class="text-gray-600 dark:text-gray-300 hover:text-blue-600 dark:hover:text-blue-400 transition-colors font-medium"
              active-class="text-blue-600 dark:text-blue-400"
            >
              {{ item.label }}
            </router-link>
          </nav>
        </div>

        <div class="flex items-center gap-3">
          <el-input
            v-model="searchQuery"
            placeholder="搜索文章..."
            class="!w-48 !hidden lg:!flex"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-button
            :icon="isDark ? Sunny : Moon"
            circle
            @click="toggleTheme"
            class="!border-gray-300 dark:!border-gray-600"
          />

          <template v-if="isLoggedIn">
            <el-dropdown trigger="click" @command="handleUserCommand">
              <el-avatar
                :size="36"
                :src="user?.avatar || defaultAvatar"
                class="cursor-pointer"
              />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="articles">
                    <el-icon><Document /></el-icon>
                    我的文章
                  </el-dropdown-item>
                  <el-dropdown-item command="settings">
                    <el-icon><Setting /></el-icon>
                    设置
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="goToLogin" class="!hidden sm:!flex">
              登录
            </el-button>
          </template>

          <el-button
            class="!flex md:!hidden"
            :icon="isMobileMenuOpen ? Close : Menu"
            circle
            @click="isMobileMenuOpen = !isMobileMenuOpen"
          />
        </div>
      </div>
    </div>

    <transition name="el-zoom-in-top">
      <div
        v-show="isMobileMenuOpen"
        class="md:hidden bg-white dark:bg-gray-900 border-t border-gray-200 dark:border-gray-700"
      >
        <div class="container mx-auto px-4 py-4 space-y-4">
          <el-input
            v-model="searchQuery"
            placeholder="搜索文章..."
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <nav class="flex flex-col gap-3">
            <router-link
              v-for="item in navItems"
              :key="item.path"
              :to="item.path"
              class="text-gray-600 dark:text-gray-300 hover:text-blue-600 dark:hover:text-blue-400 transition-colors font-medium py-2"
              @click="isMobileMenuOpen = false"
            >
              {{ item.label }}
            </router-link>
          </nav>

          <template v-if="!isLoggedIn">
            <el-button type="primary" class="w-full" @click="goToLogin">
              登录
            </el-button>
          </template>
        </div>
      </div>
    </transition>
  </header>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Moon, Sunny, User, Document, Setting, SwitchButton, Menu, Close } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useTheme } from '@/composables/useTheme'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const { isDark, toggleTheme } = useTheme()
const userStore = useUserStore()

const searchQuery = ref('')
const isMobileMenuOpen = ref(false)

const navItems = [
  { label: '首页', path: '/' },
  { label: '文章', path: '/articles' },
  { label: '分类', path: '/categories' },
  { label: '标签', path: '/tags' },
  { label: '关于', path: '/about' },
]

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const isLoggedIn = computed(() => !!userStore.userInfo)
const user = computed(() => userStore.userInfo)

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    router.push({ path: '/search', query: { keyword: searchQuery.value } })
    isMobileMenuOpen.value = false
  }
}

const handleUserCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'articles':
      router.push('/my-articles')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/')
      break
  }
  isMobileMenuOpen.value = false
}

const goToLogin = () => {
  router.push('/login')
  isMobileMenuOpen.value = false
}
</script>

<style scoped>
.backdrop-bl-md {
  backdrop-filter: blur(12px);
}
</style>
