<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-card">
        <div class="login-header">
          <h1 class="login-title">欢迎回来</h1>
          <p class="login-subtitle">登录到博客，开始探索技术的世界</p>
        </div>

        <el-form
          ref="formRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          @submit.prevent="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="用户名或邮箱"
              size="large"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="密码"
              size="large"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
            <el-link type="primary" :underline="false">忘记密码？</el-link>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="login-button"
              native-type="submit"
              @click="handleLogin"
            >
              登录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-footer">
          <span class="footer-text">还没有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/register')">
            立即注册
          </el-link>
        </div>

        <el-divider>
          <span class="divider-text">或</span>
        </el-divider>

        <div class="social-login">
          <el-button size="large" class="social-button github" @click="loginWithLink">
            <el-icon :size="20"><Link /></el-icon>
            GitHub
          </el-button>
          <el-button size="large" class="social-button google" @click="loginWithGoogle">
            Google
          </el-button>
        </div>
      </div>

      <div class="login-decoration">
        <div class="decoration-content">
          <h2 class="decoration-title">探索更多精彩内容</h2>
          <p class="decoration-text">
            加入我们，获取最新技术文章、项目实战经验和行业见解
          </p>
          <div class="decoration-stats">
            <div class="stat-item">
              <span class="stat-number">42</span>
              <span class="stat-label">技术文章</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">1.2k</span>
              <span class="stat-label">活跃用户</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">500+</span>
              <span class="stat-label">每日访问</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Link } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名或邮箱', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    loading.value = true

    const result = await userStore.login(loginForm)

    if (result.success) {
      ElMessage.success('登录成功！')
      const redirect = router.currentRoute.value.query.redirect as string
      router.push(redirect || '/')
    } else {
      ElMessage.error(result.message || '登录失败')
    }
  } catch (error) {
    console.error('表单验证失败:', error)
  } finally {
    loading.value = false
  }
}

const loginWithLink = () => {
  ElMessage.info('GitHub 登录功能开发中')
}

const loginWithGoogle = () => {
  ElMessage.info('Google 登录功能开发中')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

.login-container {
  display: flex;
  max-width: 1000px;
  width: 100%;
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-card {
  flex: 1;
  padding: 3rem;
}

.login-header {
  text-align: center;
  margin-bottom: 2.5rem;
}

.login-title {
  font-size: 2rem;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 0.5rem;
}

.login-subtitle {
  font-size: 0.9375rem;
  color: var(--color-text-secondary);
}

.login-form {
  max-width: 350px;
  margin: 0 auto;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 1rem;
  font-weight: 600;
}

.login-footer {
  text-align: center;
  margin-top: 1.5rem;
}

.footer-text {
  color: var(--color-text-secondary);
}

.el-divider {
  margin: 2rem 0;
}

.divider-text {
  color: var(--color-text-secondary);
  font-size: 0.875rem;
}

.social-login {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.social-button {
  flex: 1;
  height: 44px;
  font-weight: 500;
}

.social-button.github {
  background-color: #24292e;
  color: white;
  border-color: #24292e;
}

.social-button.github:hover {
  background-color: #3b4248;
}

.social-button.google {
  background-color: white;
  color: #757575;
  border-color: #ddd;
}

.social-button.google:hover {
  background-color: #f5f5f5;
}

.login-decoration {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 3rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.decoration-content {
  text-align: center;
  max-width: 300px;
}

.decoration-title {
  font-size: 1.75rem;
  font-weight: 700;
  margin-bottom: 1rem;
  color: white;
}

.decoration-text {
  font-size: 1rem;
  opacity: 0.9;
  line-height: 1.6;
  margin-bottom: 2rem;
}

.decoration-stats {
  display: flex;
  justify-content: space-around;
  gap: 1rem;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-number {
  font-size: 2rem;
  font-weight: 700;
  color: white;
}

.stat-label {
  font-size: 0.875rem;
  opacity: 0.8;
}

@media (max-width: 768px) {
  .login-page {
    padding: 1rem;
  }

  .login-container {
    flex-direction: column;
  }

  .login-decoration {
    display: none;
  }

  .login-card {
    padding: 2rem 1.5rem;
  }

  .login-form {
    max-width: none;
  }

  .social-login {
    flex-direction: column;
  }
}
</style>
