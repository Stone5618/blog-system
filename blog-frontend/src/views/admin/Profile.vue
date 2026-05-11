<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="profile-card">
          <div class="profile-avatar">
            <el-avatar :size="120" :src="userStore.user?.avatar">
              {{ userStore.user?.nickname?.[0] || userStore.user?.username?.[0] }}
            </el-avatar>
            <el-button type="primary" text @click="showAvatarDialog = true">
              <el-icon><component :is="Upload" /></el-icon>
              修改头像
            </el-button>
          </div>
          <div class="profile-info">
            <h3>{{ userStore.user?.nickname || userStore.user?.username }}</h3>
            <p class="role-badge">
              <el-tag :type="userStore.user?.role === 'admin' ? 'danger' : 'success'" size="small">
                {{ userStore.user?.role === 'admin' ? '管理员' : '用户' }}
              </el-tag>
            </p>
            <p class="bio">{{ userStore.user?.bio || '暂无个人简介' }}</p>
          </div>
          <el-divider />
          <div class="profile-stats">
            <div class="stat-item">
              <span class="stat-value">128</span>
              <span class="stat-label">文章</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">892</span>
              <span class="stat-label">评论</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">3.2k</span>
              <span class="stat-label">获赞</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="hover">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本设置" name="basic">
              <el-form
                ref="profileFormRef"
                :model="profileForm"
                :rules="profileRules"
                label-width="100px"
                class="profile-form"
              >
                <el-form-item label="用户名">
                  <el-input v-model="profileForm.username" disabled />
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="个人简介" prop="bio">
                  <el-input
                    v-model="profileForm.bio"
                    type="textarea"
                    placeholder="请输入个人简介"
                    :rows="4"
                    maxlength="200"
                    show-word-limit
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleSaveProfile">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="修改密码" name="password">
              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="120px"
                class="password-form"
              >
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    placeholder="请输入当前密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="账号绑定" name="bind">
              <div class="bind-list">
                <div class="bind-item">
                  <div class="bind-info">
                    <el-icon :size="24" class="bind-icon bind-icon-github">
                      <component :is="House" />
                    </el-icon>
                    <div class="bind-detail">
                      <span class="bind-name">GitHub</span>
                      <span class="bind-status">未绑定</span>
                    </div>
                  </div>
                  <el-button type="primary" size="small">绑定</el-button>
                </div>

                <div class="bind-item">
                  <div class="bind-info">
                    <el-icon :size="24" class="bind-icon bind-icon-gitee">
                      <component :is="House" />
                    </el-icon>
                    <div class="bind-detail">
                      <span class="bind-name">Gitee</span>
                      <span class="bind-status binded">已绑定</span>
                    </div>
                  </div>
                  <el-button type="info" size="small" disabled>已绑定</el-button>
                </div>

                <div class="bind-item">
                  <div class="bind-info">
                    <el-icon :size="24" class="bind-icon bind-icon-wechat">
                      <component :is="ChatDotRound" />
                    </el-icon>
                    <div class="bind-detail">
                      <span class="bind-name">微信</span>
                      <span class="bind-status">未绑定</span>
                    </div>
                  </div>
                  <el-button type="primary" size="small">绑定</el-button>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="消息通知" name="notification">
              <div class="notification-settings">
                <div class="setting-item">
                  <div class="setting-info">
                    <span class="setting-title">评论通知</span>
                    <span class="setting-desc">当有人评论我的文章时，发送通知</span>
                  </div>
                  <el-switch v-model="notifications.comment" />
                </div>

                <div class="setting-item">
                  <div class="setting-info">
                    <span class="setting-title">回复通知</span>
                    <span class="setting-desc">当有人回复我的评论时，发送通知</span>
                  </div>
                  <el-switch v-model="notifications.reply" />
                </div>

                <div class="setting-item">
                  <div class="setting-info">
                    <span class="setting-title">点赞通知</span>
                    <span class="setting-desc">当有人点赞我的文章时，发送通知</span>
                  </div>
                  <el-switch v-model="notifications.like" />
                </div>

                <div class="setting-item">
                  <div class="setting-info">
                    <span class="setting-title">系统通知</span>
                    <span class="setting-desc">接收系统重要公告和更新通知</span>
                  </div>
                  <el-switch v-model="notifications.system" />
                </div>

                <div class="setting-item">
                  <el-button type="primary" @click="handleSaveNotifications">保存设置</el-button>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog
      v-model="showAvatarDialog"
      title="修改头像"
      width="400px"
    >
      <div class="avatar-uploader">
        <el-avatar :size="120" :src="avatarPreview || userStore.user?.avatar">
          {{ userStore.user?.nickname?.[0] || userStore.user?.username?.[0] }}
        </el-avatar>
        <input
          ref="avatarInputRef"
          type="file"
          accept="image/*"
          style="display: none"
          @change="handleAvatarChange"
        />
        <el-button type="primary" class="upload-btn" @click="avatarInputRef?.click()">
          <el-icon><component :is="Upload" /></el-icon>
          选择图片
        </el-button>
        <p class="upload-tip">支持 JPG、PNG 格式，建议图片尺寸 200x200</p>
      </div>
      <template #footer>
        <el-button @click="showAvatarDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateAvatar">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, House, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

defineOptions({
  name: 'AdminProfile'
})

const userStore = useUserStore()

const activeTab = ref('basic')
const showAvatarDialog = ref(false)
const avatarPreview = ref<string | undefined>()
const avatarInputRef = ref<HTMLInputElement>()

const profileFormRef = ref()
const passwordFormRef = ref()

const profileForm = reactive({
  nickname: '',
  email: '',
  bio: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const notifications = reactive({
  comment: true,
  reply: true,
  like: false,
  system: true
})

const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const profileRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleSaveProfile = async () => {
  try {
    await profileFormRef.value?.validate()
    ElMessage.success('个人信息更新成功')
  } catch {
    ElMessage.error('请检查表单填写')
  }
}

const handleChangePassword = async () => {
  try {
    await passwordFormRef.value?.validate()
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch {
    ElMessage.error('请检查表单填写')
  }
}

const handleSaveNotifications = () => {
  ElMessage.success('通知设置已保存')
}

const handleAvatarChange = (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = (e) => {
      avatarPreview.value = e.target?.result as string
    }
    reader.readAsDataURL(file)
  }
}

const handleUpdateAvatar = () => {
  ElMessage.success('头像更新成功')
  showAvatarDialog.value = false
  avatarPreview.value = undefined
}

onMounted(() => {
  if (userStore.user) {
    profileForm.nickname = userStore.user.nickname || ''
    profileForm.email = userStore.user.email || ''
    profileForm.bio = userStore.user.bio || ''
  }
})
</script>

<style scoped>
.profile-page {
  width: 100%;
}

.profile-card {
  text-align: center;
}

.profile-avatar {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.profile-info h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #303133;
}

.role-badge {
  margin: 0 0 12px 0;
}

.bio {
  margin: 0;
  font-size: 14px;
  color: #909399;
  line-height: 1.5;
}

.profile-stats {
  display: flex;
  justify-content: space-around;
  padding: 16px 0;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 12px;
  color: #909399;
}

.profile-form,
.password-form {
  max-width: 500px;
  padding: 20px 0;
}

.bind-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.bind-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.bind-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bind-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.bind-icon-github {
  background: #333;
}

.bind-icon-gitee {
  background: #c71d23;
}

.bind-icon-wechat {
  background: #07c160;
}

.bind-detail {
  display: flex;
  flex-direction: column;
}

.bind-name {
  font-weight: 500;
  color: #303133;
}

.bind-status {
  font-size: 12px;
  color: #909399;
}

.bind-status.binded {
  color: #67c23a;
}

.notification-settings {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.setting-info {
  display: flex;
  flex-direction: column;
}

.setting-title {
  font-weight: 500;
  color: #303133;
}

.setting-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.avatar-uploader {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.upload-btn {
  margin-top: 8px;
}

.upload-tip {
  margin: 0;
  font-size: 12px;
  color: #909399;
}
</style>
