<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-decoration">
        <div class="decoration-content">
          <h2 class="decoration-title">加入我们的社区</h2>
          <p class="decoration-text">
            创建账户，解锁更多功能，收藏喜欢的文章，参与讨论，与技术爱好者一起成长
          </p>
          <div class="decoration-features">
            <div class="feature-item">
              <el-icon :size="24"><Document /></el-icon>
              <span>阅读优质技术文章</span>
            </div>
            <div class="feature-item">
              <el-icon :size="24"><Star /></el-icon>
              <span>收藏和分享内容</span>
            </div>
            <div class="feature-item">
              <el-icon :size="24"><ChatDotRound /></el-icon>
              <span>参与评论讨论</span>
            </div>
          </div>
        </div>
      </div>

      <div class="register-card">
        <div class="register-header">
          <h1 class="register-title">创建账户</h1>
          <p class="register-subtitle">开始你的技术之旅</p>
        </div>

        <el-form
          ref="formRef"
          :model="registerForm"
          :rules="rules"
          class="register-form"
          @submit.prevent="handleRegister"
        >
          <el-form-item prop="username">
            <el-input
              v-model="registerForm.username"
              placeholder="用户名"
              size="large"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="nickname">
            <el-input
              v-model="registerForm.nickname"
              placeholder="昵称（可选）"
              size="large"
              :prefix-icon="UserFilled"
            />
          </el-form-item>

          <el-form-item prop="email">
            <el-input
              v-model="registerForm.email"
              placeholder="邮箱"
              size="large"
              :prefix-icon="Message"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="密码"
              size="large"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="确认密码"
              size="large"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-checkbox v-model="agreeTerms">
              我已阅读并同意 <el-link type="primary" :underline="false">服务条款</el-link> 和 <el-link type="primary" :underline="false">隐私政策</el-link>
            </el-checkbox>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              :disabled="!agreeTerms"
              class="register-button"
              native-type="submit"
              @click="handleRegister"
            >
              注册
            </el-button>
          </el-form-item>
        </el-form>

        <div class="register-footer">
          <span class="footer-text">已有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/login')">
            立即登录
          </el-link>
        </div>

        <el-divider>
          <span class="divider-text">或</span>
        </el-divider>

        <div class="social-register">
          <el-button size="large" class="social-button github" @click="registerWithLink">
            <el-icon :size="20"><Link /></el-icon>
            GitHub
          </el-button>
          <el-button size="large" class="social-button google" @click="registerWithGoogle">
            Google
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { 
  User, 
  UserFilled,
  Lock, 
  Message,
  Link, 
  ChromeFilled,
  Document,
  Star,
  ChatDotRound
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const agreeTerms = ref(false)

const registerForm = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    loading.value = true

    const result = await userStore.register({
      username: registerForm.username,
      email: registerForm.email,
      password: registerForm.password,
      nickname: registerForm.nickname || undefined
    })

    if (result.success) {
      ElMessage.success('注册成功！')
      router.push('/')
    } else {
      ElMessage.error(result.message || '注册失败')
    }
  } catch (error) {
    console.error('表单验证失败:', error)
  } finally {
    loading.value = false
  }
}

const registerWithLink = () => {
  ElMessage.info('GitHub 注册功能开发中')
}

const registerWithGoogle = () => {
  ElMessage.info('Google 注册功能开发中')
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

.register-container {
  display: flex;
  max-width: 1000px;
  width: 100%;
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.register-card {
  flex: 1;
  padding: 3rem;
}

.register-header {
  text-align: center;
  margin-bottom: 2.5rem;
}

.register-title {
  font-size: 2rem;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 0.5rem;
}

.register-subtitle {
  font-size: 0.9375rem;
  color: var(--color-text-secondary);
}

.register-form {
  max-width: 350px;
  margin: 0 auto;
}

.register-button {
  width: 100%;
  height: 48px;
  font-size: 1rem;
  font-weight: 600;
}

.register-footer {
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

.social-register {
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

.register-decoration {
  flex: 1;
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  color: white;
  padding: 3rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.decoration-content {
  text-align: center;
  max-width: 350px;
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

.decoration-features {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  backdrop-filter: blur(10px);
  transition: background-color 0.3s ease;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.15);
}

.feature-item span {
  font-weight: 500;
}

@media (max-width: 768px) {
  .register-page {
    padding: 1rem;
  }

  .register-container {
    flex-direction: column;
  }

  .register-decoration {
    display: none;
  }

  .register-card {
    padding: 2rem 1.5rem;
  }

  .register-form {
    max-width: none;
  }

  .social-register {
    flex-direction: column;
  }
}
</style>
