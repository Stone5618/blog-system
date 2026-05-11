<template>
  <div class="about-page">
    <!-- Hero Section -->
    <section class="hero-section">
      <div class="container">
        <div class="hero-content">
          <el-avatar :size="160" class="hero-avatar" src="/avatar.jpg">
            <el-icon :size="80"><User /></el-icon>
          </el-avatar>
          <h1 class="hero-title">你好，我是博主</h1>
          <p class="hero-subtitle">全栈开发者 | 技术写作者 | 终身学习者</p>
          <div class="social-links">
            <a href="https://github.com" target="_blank" class="social-link">
              <el-icon :size="24"><Link /></el-icon>
            </a>
            <a href="https://掘金.com" target="_blank" class="social-link">
              <el-icon :size="24"><OfficeBuilding /></el-icon>
            </a>
            <a href="mailto:example@email.com" class="social-link">
              <el-icon :size="24"><Message /></el-icon>
            </a>
          </div>
        </div>
      </div>
    </section>

    <!-- About Me Section -->
    <section class="about-section">
      <div class="container">
        <div class="section-card">
          <h2 class="section-title">
            <el-icon><User /></el-icon>
            关于我
          </h2>
          <div class="about-content">
            <p>
              你好！我是一名热爱技术的全栈开发者，专注于 Web 前端和后端开发。从事前端开发工作已经超过 5 年，
              对 Vue、React、Node.js 等技术栈有深入的研究和实践经验。
            </p>
            <p>
              除了工作，我也热衷于分享技术知识，希望通过博客帮助更多的开发者成长。我相信技术改变世界，
              也相信分享促进进步。在工作之余，我会持续更新博客，记录学习心得和项目经验。
            </p>
            <p>
              我的技术栈包括但不限于：Vue3、React、TypeScript、Node.js、Python、Go 等。
              如果你有任何问题或想法，欢迎通过各种方式与我交流！
            </p>
          </div>
        </div>
      </div>
    </section>

    <!-- Skills Section -->
    <section class="skills-section">
      <div class="container">
        <h2 class="section-title">
          <el-icon><Tools /></el-icon>
          技术栈
        </h2>
        <div class="skills-grid">
          <div v-for="skill in skills" :key="skill.category" class="skill-category">
            <h3 class="skill-category-title">{{ skill.category }}</h3>
            <div class="skill-tags">
              <el-tag
                v-for="item in skill.items"
                :key="item.name"
                :type="item.level === 'expert' ? 'danger' : item.level === 'advanced' ? 'warning' : 'info'"
                size="large"
                effect="dark"
                class="skill-tag"
              >
                {{ item.name }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="skills-bars">
          <h3 class="subsection-title">熟练度</h3>
          <div class="skill-bar-item" v-for="skill in skillBars" :key="skill.name">
            <div class="skill-info">
              <span class="skill-name">{{ skill.name }}</span>
              <span class="skill-percentage">{{ skill.percentage }}%</span>
            </div>
            <el-progress 
              :percentage="skill.percentage" 
              :color="skill.color"
              :show-text="false"
              :stroke-width="12"
            />
          </div>
        </div>
      </div>
    </section>

    <!-- Statistics Section -->
    <section class="stats-section">
      <div class="container">
        <div class="stats-grid">
          <div class="stat-card">
            <el-icon :size="48" class="stat-icon"><Document /></el-icon>
            <div class="stat-value">{{ stats.articles }}</div>
            <div class="stat-label">文章</div>
          </div>
          <div class="stat-card">
            <el-icon :size="48" class="stat-icon"><View /></el-icon>
            <div class="stat-value">{{ stats.views }}</div>
            <div class="stat-label">阅读</div>
          </div>
          <div class="stat-card">
            <el-icon :size="48" class="stat-icon"><Star /></el-icon>
            <div class="stat-value">{{ stats.likes }}</div>
            <div class="stat-label">获赞</div>
          </div>
          <div class="stat-card">
            <el-icon :size="48" class="stat-icon"><ChatDotRound /></el-icon>
            <div class="stat-value">{{ stats.comments }}</div>
            <div class="stat-label">评论</div>
          </div>
        </div>
      </div>
    </section>

    <!-- Timeline Section -->
    <section class="timeline-section">
      <div class="container">
        <h2 class="section-title">
          <el-icon><Calendar /></el-icon>
          时间线
        </h2>
        <div class="timeline">
          <div v-for="(event, index) in timeline" :key="index" class="timeline-item">
            <div class="timeline-marker"></div>
            <div class="timeline-content">
              <div class="timeline-date">{{ event.date }}</div>
              <h3 class="timeline-title">{{ event.title }}</h3>
              <p class="timeline-description">{{ event.description }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Contact Section -->
    <section class="contact-section">
      <div class="container">
        <h2 class="section-title">
          <el-icon><Message /></el-icon>
          联系我
        </h2>
        <div class="contact-content">
          <div class="contact-info">
            <div class="contact-item">
              <el-icon :size="24"><Message /></el-icon>
              <div class="contact-details">
                <div class="contact-label">邮箱</div>
                <div class="contact-value">example@email.com</div>
              </div>
            </div>
            <div class="contact-item">
              <el-icon :size="24"><Location /></el-icon>
              <div class="contact-details">
                <div class="contact-label">所在地</div>
                <div class="contact-value">中国 · 北京</div>
              </div>
            </div>
            <div class="contact-item">
              <el-icon :size="24"><Clock /></el-icon>
              <div class="contact-details">
                <div class="contact-label">响应时间</div>
                <div class="contact-value">24 小时内</div>
              </div>
            </div>
          </div>
          
          <div class="contact-form">
            <el-form :model="contactForm" label-position="top">
              <el-form-item label="姓名">
                <el-input v-model="contactForm.name" placeholder="请输入您的姓名" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="contactForm.email" placeholder="请输入您的邮箱" />
              </el-form-item>
              <el-form-item label="主题">
                <el-input v-model="contactForm.subject" placeholder="请输入主题" />
              </el-form-item>
              <el-form-item label="内容">
                <el-input
                  v-model="contactForm.message"
                  type="textarea"
                  :rows="5"
                  placeholder="请输入您想说的话..."
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" size="large" @click="submitContact" :loading="submitting">
                  发送消息
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { 
  User, 
  Link, 
  OfficeBuilding, 
  Message, 
  Tools, 
  Document, 
  View, 
  Star, 
  ChatDotRound,
  Calendar,
  Location,
  Clock
} from '@element-plus/icons-vue'

const submitting = ref(false)

const contactForm = reactive({
  name: '',
  email: '',
  subject: '',
  message: ''
})

const skills = ref([
  {
    category: '前端',
    items: [
      { name: 'Vue3', level: 'expert' },
      { name: 'React', level: 'advanced' },
      { name: 'TypeScript', level: 'expert' },
      { name: 'JavaScript', level: 'expert' },
      { name: 'CSS/SCSS', level: 'advanced' },
      { name: 'Tailwind CSS', level: 'advanced' }
    ]
  },
  {
    category: '后端',
    items: [
      { name: 'Node.js', level: 'expert' },
      { name: 'Python', level: 'advanced' },
      { name: 'Go', level: 'intermediate' },
      { name: 'Express', level: 'advanced' },
      { name: 'NestJS', level: 'advanced' }
    ]
  },
  {
    category: '数据库',
    items: [
      { name: 'MySQL', level: 'advanced' },
      { name: 'PostgreSQL', level: 'intermediate' },
      { name: 'MongoDB', level: 'advanced' },
      { name: 'Redis', level: 'advanced' }
    ]
  },
  {
    category: '工具',
    items: [
      { name: 'Git', level: 'expert' },
      { name: 'Docker', level: 'advanced' },
      { name: 'Linux', level: 'advanced' },
      { name: 'Nginx', level: 'intermediate' }
    ]
  }
])

const skillBars = ref([
  { name: 'Vue3 / React', percentage: 95, color: '#42b983' },
  { name: 'TypeScript', percentage: 90, color: '#3178c6' },
  { name: 'Node.js', percentage: 88, color: '#339933' },
  { name: 'Python', percentage: 75, color: '#3776ab' },
  { name: 'Database', percentage: 82, color: '#f7df1e' }
])

const stats = ref({
  articles: 42,
  views: '12.5k',
  likes: '1.2k',
  comments: '500+'
})

const timeline = ref([
  {
    date: '2024 - 至今',
    title: '技术博主',
    description: '开始撰写技术博客，分享前端开发经验和技术见解，帮助更多开发者成长。'
  },
  {
    date: '2022 - 至今',
    title: '高级前端工程师',
    description: '在知名互联网公司担任高级前端工程师，负责核心业务系统的前端架构设计。'
  },
  {
    date: '2020 - 2022',
    title: '前端开发工程师',
    description: '开始深入学习 Vue3 和 TypeScript，参与多个大型前端项目的开发。'
  },
  {
    date: '2018 - 2020',
    title: 'Web 开发工程师',
    description: '从事前端开发工作，主要使用 Vue2 和 React 技术栈。'
  },
  {
    date: '2018',
    title: '大学毕业',
    description: '计算机科学专业毕业，开始职业生涯。'
  }
])

const submitContact = async () => {
  if (!contactForm.name || !contactForm.email || !contactForm.message) {
    ElMessage.warning('请填写必填项')
    return
  }

  submitting.value = true
  setTimeout(() => {
    ElMessage.success('消息发送成功！')
    contactForm.name = ''
    contactForm.email = ''
    contactForm.subject = ''
    contactForm.message = ''
    submitting.value = false
  }, 1500)
}
</script>

<style scoped>
.about-page {
  min-height: 100vh;
  background-color: var(--color-bg-primary);
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 5rem 0;
  text-align: center;
}

.hero-content {
  max-width: 800px;
  margin: 0 auto;
}

.hero-avatar {
  margin-bottom: 2rem;
  border: 4px solid white;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.hero-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
  color: white;
}

.hero-subtitle {
  font-size: 1.25rem;
  opacity: 0.9;
  margin-bottom: 2rem;
}

.social-links {
  display: flex;
  justify-content: center;
  gap: 1.5rem;
}

.social-link {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  color: white;
  transition: all 0.3s ease;
}

.social-link:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-4px);
}

.about-section,
.skills-section,
.timeline-section,
.contact-section {
  padding: 4rem 0;
}

.section-card {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  max-width: 900px;
  margin: 0 auto;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 2rem;
  font-weight: 700;
  margin-bottom: 2rem;
  color: var(--color-text-primary);
}

.about-content {
  line-height: 2;
  color: var(--color-text-secondary);
  font-size: 1rem;
}

.about-content p {
  margin-bottom: 1.5rem;
  text-indent: 2em;
}

.about-content p:last-child {
  margin-bottom: 0;
}

.skills-section {
  background: var(--color-bg-secondary);
}

.skills-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 2rem;
  margin-bottom: 3rem;
}

.skill-category {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.skill-category-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 1rem;
  color: var(--color-text-primary);
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.skill-tag {
  cursor: default;
}

.skills-bars {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  max-width: 900px;
  margin: 0 auto;
}

.subsection-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
  color: var(--color-text-primary);
}

.skill-bar-item {
  margin-bottom: 1.5rem;
}

.skill-bar-item:last-child {
  margin-bottom: 0;
}

.skill-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.5rem;
}

.skill-name {
  font-weight: 500;
  color: var(--color-text-primary);
}

.skill-percentage {
  color: var(--color-text-secondary);
}

.stats-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 4rem 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 2rem;
  max-width: 1000px;
  margin: 0 auto;
}

.stat-card {
  text-align: center;
  padding: 2rem;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  backdrop-filter: blur(10px);
}

.stat-icon {
  margin-bottom: 1rem;
  opacity: 0.9;
}

.stat-value {
  font-size: 3rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.stat-label {
  font-size: 1rem;
  opacity: 0.9;
}

.timeline {
  max-width: 900px;
  margin: 0 auto;
  position: relative;
  padding-left: 2rem;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 2px;
  background: var(--color-primary);
}

.timeline-item {
  position: relative;
  margin-bottom: 3rem;
}

.timeline-item:last-child {
  margin-bottom: 0;
}

.timeline-marker {
  position: absolute;
  left: -2.25rem;
  top: 0;
  width: 12px;
  height: 12px;
  background: var(--color-primary);
  border-radius: 50%;
  border: 3px solid white;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.4);
}

.timeline-content {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.timeline-date {
  font-size: 0.875rem;
  color: var(--color-primary);
  font-weight: 600;
  margin-bottom: 0.5rem;
}

.timeline-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: var(--color-text-primary);
}

.timeline-description {
  color: var(--color-text-secondary);
  line-height: 1.6;
}

.contact-section {
  background: var(--color-bg-secondary);
}

.contact-content {
  max-width: 1000px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 2rem;
}

.contact-info {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.contact-item {
  display: flex;
  gap: 1rem;
  align-items: flex-start;
}

.contact-item .el-icon {
  color: var(--color-primary);
  margin-top: 0.25rem;
}

.contact-details {
  flex: 1;
}

.contact-label {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
  margin-bottom: 0.25rem;
}

.contact-value {
  font-weight: 500;
  color: var(--color-text-primary);
}

.contact-form {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 1.75rem;
  }

  .hero-subtitle {
    font-size: 1rem;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .stat-value {
    font-size: 2rem;
  }

  .contact-content {
    grid-template-columns: 1fr;
  }

  .skills-grid {
    grid-template-columns: 1fr;
  }

  .timeline {
    padding-left: 1.5rem;
  }
}
</style>
