<template>
  <div class="tag-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>标签管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><component :is="Plus" /></el-icon>
            添加标签
          </el-button>
        </div>
      </template>

      <div class="tag-list">
        <el-row :gutter="20">
          <el-col
            v-for="tag in tags"
            :key="tag.id"
            :span="6"
            class="tag-col"
          >
            <div class="tag-card" :style="{ borderColor: tag.color }">
              <div class="tag-header">
                <el-tag
                  :color="tag.color"
                  effect="dark"
                  size="large"
                >
                  {{ tag.name }}
                </el-tag>
                <div class="tag-actions">
                  <el-button link type="primary" @click="handleEdit(tag)">
                    <el-icon><component :is="Edit" /></el-icon>
                  </el-button>
                  <el-button link type="danger" @click="handleDelete(tag)">
                    <el-icon><component :is="Delete" /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="tag-info">
                <p class="tag-slug">{{ tag.slug }}</p>
                <p class="tag-count">{{ tag.articleCount }} 篇文章</p>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑标签' : '添加标签'"
      width="500px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="Slug" prop="slug">
          <el-input v-model="form.slug" placeholder="请输入 URL Slug">
            <template #append>
              <el-button @click="generateSlug">生成</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="标签颜色" prop="color">
          <div class="color-picker">
            <div
              v-for="c in presetColors"
              :key="c"
              class="color-option"
              :class="{ active: form.color === c }"
              :style="{ backgroundColor: c }"
              @click="form.color = c"
            />
            <el-color-picker v-model="form.color" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Edit,
  Delete
} from '@element-plus/icons-vue'

defineOptions({
  name: 'AdminTagManage'
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const editingId = ref<number | null>(null)

const presetColors = [
  '#409eff',
  '#67c23a',
  '#e6a23c',
  '#f56c6c',
  '#909399',
  '#9c27b0',
  '#00bcd4',
  '#ff5722',
  '#3f51b5',
  '#009688'
]

const form = reactive({
  name: '',
  slug: '',
  color: '#409eff'
})

const rules = {
  name: [
    { required: true, message: '请输入标签名称', trigger: 'blur' }
  ],
  slug: [
    { required: true, message: '请输入 Slug', trigger: 'blur' },
    { pattern: /^[a-z0-9-]+$/, message: 'Slug 只能包含小写字母、数字和连字符', trigger: 'blur' }
  ]
}

const tags = ref([
  { id: 1, name: 'Vue3', slug: 'vue3', color: '#42b883', articleCount: 25 },
  { id: 2, name: 'TypeScript', slug: 'typescript', color: '#3178c6', articleCount: 20 },
  { id: 3, name: 'Node.js', slug: 'nodejs', color: '#339933', articleCount: 18 },
  { id: 4, name: 'React', slug: 'react', color: '#61dafb', articleCount: 15 },
  { id: 5, name: 'Python', slug: 'python', color: '#3776ab', articleCount: 12 },
  { id: 6, name: 'Go', slug: 'go', color: '#00add8', articleCount: 10 },
  { id: 7, name: 'Docker', slug: 'docker', color: '#2496ed', articleCount: 8 },
  { id: 8, name: 'Kubernetes', slug: 'kubernetes', color: '#326ce5', articleCount: 6 },
  { id: 9, name: 'Redis', slug: 'redis', color: '#dc382d', articleCount: 7 },
  { id: 10, name: 'PostgreSQL', slug: 'postgresql', color: '#336791', articleCount: 5 },
  { id: 11, name: 'GraphQL', slug: 'graphql', color: '#e10098', articleCount: 4 },
  { id: 12, name: 'Rust', slug: 'rust', color: '#dea584', articleCount: 3 }
])

const generateSlug = () => {
  form.slug = form.name
    .toLowerCase()
    .replace(/[^a-z0-9\u4e00-\u9fa5]/g, '-')
    .replace(/-+/g, '-')
    .replace(/^-|-$/g, '')
}

const handleAdd = () => {
  isEdit.value = false
  editingId.value = null
  form.name = ''
  form.slug = ''
  form.color = '#409eff'
  dialogVisible.value = true
}

const handleEdit = (tag: any) => {
  isEdit.value = true
  editingId.value = tag.id
  form.name = tag.name
  form.slug = tag.slug
  form.color = tag.color
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    if (isEdit.value) {
      const index = tags.value.findIndex(t => t.id === editingId.value)
      if (index !== -1) {
        tags.value[index] = {
          ...tags.value[index],
          name: form.name,
          slug: form.slug,
          color: form.color
        }
      }
      ElMessage.success('标签更新成功')
    } else {
      tags.value.push({
        id: Date.now(),
        name: form.name,
        slug: form.slug,
        color: form.color,
        articleCount: 0
      })
      ElMessage.success('标签添加成功')
    }
    dialogVisible.value = false
  } catch {
    ElMessage.error('请检查表单填写')
  }
}

const handleDelete = async (tag: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除标签「${tag.name}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const index = tags.value.findIndex(t => t.id === tag.id)
    if (index !== -1) {
      tags.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  } catch {
    // 取消操作
  }
}

onMounted(() => {})
</script>

<style scoped>
.tag-manage {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tag-list {
  padding: 10px 0;
}

.tag-col {
  margin-bottom: 20px;
}

.tag-card {
  padding: 16px;
  background: #fff;
  border: 2px solid;
  border-radius: 8px;
  transition: transform 0.3s, box-shadow 0.3s;
}

.tag-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.tag-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.tag-actions {
  display: flex;
  gap: 8px;
}

.tag-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.tag-slug {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.tag-count {
  margin: 0;
  font-size: 14px;
  color: #606266;
}

.color-picker {
  display: flex;
  gap: 8px;
  align-items: center;
}

.color-option {
  width: 32px;
  height: 32px;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.2s;
}

.color-option:hover {
  transform: scale(1.1);
}

.color-option.active {
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.3);
}
</style>
