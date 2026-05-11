<template>
  <div class="article-edit">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑文章' : '新建文章' }}</span>
          <div class="header-actions">
            <el-button @click="handleSaveDraft">保存草稿</el-button>
            <el-button type="primary" @click="handlePublish">发布文章</el-button>
          </div>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        class="article-form"
      >
        <el-row :gutter="20">
          <el-col :span="16">
            <el-form-item label="文章标题" prop="title">
              <el-input
                v-model="form.title"
                placeholder="请输入文章标题"
                size="large"
                maxlength="100"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="文章摘要" prop="summary">
              <el-input
                v-model="form.summary"
                type="textarea"
                placeholder="请输入文章摘要（可选）"
                :rows="3"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="文章内容" prop="content">
              <div class="editor-container">
                <div class="editor-toolbar">
                  <el-button-group>
                    <el-button @click="insertFormat('**', '**')"><b>B</b></el-button>
                    <el-button @click="insertFormat('*', '*')"><i>I</i></el-button>
                    <el-button @click="insertFormat('`', '`')"><code>`</code></el-button>
                    <el-button @click="insertFormat('\n```\n', '\n```')">代码块</el-button>
                    <el-button @click="insertFormat('[', '](url)')">链接</el-button>
                    <el-button @click="insertFormat('![alt](', ')')">图片</el-button>
                  </el-button-group>
                  <el-button-group>
                    <el-button @click="insertFormat('# ', '')">H1</el-button>
                    <el-button @click="insertFormat('## ', '')">H2</el-button>
                    <el-button @click="insertFormat('## ', '')">H3</el-button>
                  </el-button-group>
                  <el-button-group>
                    <el-button @click="insertFormat('- ', '')">列表</el-button>
                    <el-button @click="insertFormat('1. ', '')">有序列表</el-button>
                    <el-button @click="insertFormat('> ', '')">引用</el-button>
                  </el-button-group>
                </div>
                <el-input
                  ref="textareaRef"
                  v-model="form.content"
                  type="textarea"
                  placeholder="使用 Markdown 编写文章内容..."
                  :rows="20"
                  class="content-editor"
                />
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="封面图片">
              <div class="cover-uploader" @click="triggerUpload">
                <img v-if="form.coverImage" :src="form.coverImage" class="cover-preview" />
                <div v-else class="cover-placeholder">
                  <el-icon :size="48"><component :is="Plus" /></el-icon>
                  <span>点击上传封面</span>
                </div>
                <input
                  ref="fileInputRef"
                  type="file"
                  accept="image/*"
                  style="display: none"
                  @change="handleFileChange"
                />
              </div>
              <el-button v-if="form.coverImage" type="danger" text @click="removeCover">
                删除封面
              </el-button>
            </el-form-item>

            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
                <el-option
                  v-for="cat in categories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="标签">
              <el-select
                v-model="form.tagIds"
                multiple
                placeholder="选择标签"
                style="width: 100%"
              >
                <el-option
                  v-for="tag in tags"
                  :key="tag.id"
                  :label="tag.name"
                  :value="tag.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="文章状态">
              <el-radio-group v-model="form.status">
                <el-radio value="draft">草稿</el-radio>
                <el-radio value="published">发布</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="发布时间">
              <el-date-picker
                v-model="form.publishedAt"
                type="datetime"
                placeholder="选择发布时间"
                style="width: 100%"
              />
            </el-form-item>

            <el-divider>SEO 设置</el-divider>

            <el-form-item label="SEO 关键词">
              <el-input
                v-model="form.keywords"
                placeholder="用逗号分隔关键词"
              />
            </el-form-item>

            <el-form-item label="SEO 描述">
              <el-input
                v-model="form.seoDescription"
                type="textarea"
                placeholder="用于搜索引擎优化的描述"
                :rows="3"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <div class="preview-panel">
      <el-card shadow="hover">
        <template #header>
          <div class="card-header">
            <span>预览</span>
            <el-switch v-model="showPreview" />
          </div>
        </template>
        <div v-if="showPreview" class="preview-content">
          <h1 class="preview-title">{{ form.title || '文章标题' }}</h1>
          <div class="preview-meta">
            <span>分类：{{ selectedCategoryName }}</span>
            <span>标签：{{ selectedTagsText }}</span>
          </div>
          <div class="preview-cover" v-if="form.coverImage">
            <img :src="form.coverImage" alt="封面" />
          </div>
          <div class="preview-body">
            <p class="text-gray-500">Markdown 内容预览区域</p>
            <pre>{{ form.content || '文章内容...' }}</pre>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

defineOptions({
  name: 'AdminArticleEdit'
})

const route = useRoute()
const router = useRouter()
const formRef = ref()
const textareaRef = ref()
const fileInputRef = ref()

const isEdit = computed(() => !!route.params.id)
const showPreview = ref(false)

const categories = ref([
  { id: 1, name: '前端' },
  { id: 2, name: '后端' },
  { id: 3, name: 'DevOps' },
  { id: 4, name: '数据库' }
])

const tags = ref([
  { id: 1, name: 'Vue3', color: '#42b883' },
  { id: 2, name: 'TypeScript', color: '#3178c6' },
  { id: 3, name: 'Node.js', color: '#339933' },
  { id: 4, name: 'React', color: '#61dafb' },
  { id: 5, name: 'Python', color: '#3776ab' }
])

const form = reactive({
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  categoryId: undefined as number | undefined,
  tagIds: [] as number[],
  status: 'draft' as 'draft' | 'published',
  publishedAt: null as Date | null,
  keywords: '',
  seoDescription: ''
})

const rules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' }
  ]
}

const selectedCategoryName = computed(() => {
  const cat = categories.value.find(c => c.id === form.categoryId)
  return cat?.name || '未选择'
})

const selectedTagsText = computed(() => {
  const selected = tags.value.filter(t => form.tagIds.includes(t.id))
  return selected.length ? selected.map(t => t.name).join(', ') : '未选择'
})

const triggerUpload = () => {
  fileInputRef.value?.click()
}

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = (e) => {
      form.coverImage = e.target?.result as string
    }
    reader.readAsDataURL(file)
  }
}

const removeCover = () => {
  form.coverImage = ''
}

const insertFormat = (before: string, after: string) => {
  const textarea = textareaRef.value?.textarea
  if (textarea) {
    const start = textarea.selectionStart
    const end = textarea.selectionEnd
    const text = form.content
    const selectedText = text.substring(start, end)
    form.content = text.substring(0, start) + before + selectedText + after + text.substring(end)
  }
}

const handleSaveDraft = async () => {
  try {
    await formRef.value?.validate()
    form.status = 'draft'
    ElMessage.success('草稿保存成功')
  } catch {
    ElMessage.error('请检查表单填写')
  }
}

const handlePublish = async () => {
  try {
    await formRef.value?.validate()
    form.status = 'published'
    ElMessage.success('文章发布成功')
    router.push('/admin/articles')
  } catch {
    ElMessage.error('请检查表单填写')
  }
}

const fetchArticle = async () => {
  if (route.params.id) {
    form.title = 'Vue3 组合式 API 完全指南'
    form.summary = '深入理解 Vue3 组合式 API 的使用方法和最佳实践'
    form.content = '# Vue3 组合式 API\n\n这是文章内容...'
    form.coverImage = 'https://picsum.photos/800/400?random=1'
    form.categoryId = 1
    form.tagIds = [1, 2]
    form.status = 'published'
  }
}

onMounted(() => {
  if (isEdit.value) {
    fetchArticle()
  }
})
</script>

<style scoped>
.article-edit {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.article-form {
  padding: 20px 0;
}

.editor-container {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.editor-toolbar {
  padding: 12px;
  background: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.content-editor :deep(.el-textarea__inner) {
  border: none;
  resize: none;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
}

.cover-uploader {
  width: 100%;
  height: 180px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}

.cover-uploader:hover {
  border-color: #409eff;
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  gap: 8px;
}

.preview-panel {
  margin-top: 20px;
}

.preview-content {
  padding: 20px;
}

.preview-title {
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #303133;
}

.preview-meta {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 14px;
  margin-bottom: 20px;
}

.preview-cover {
  width: 100%;
  height: 300px;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.preview-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-body {
  line-height: 1.8;
}

.preview-body pre {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
  white-space: pre-wrap;
  word-wrap: break-word;
}
</style>
