<template>
  <div class="category-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><component :is="Plus" /></el-icon>
            添加分类
          </el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="categories"
        row-key="id"
        class="category-table"
      >
        <el-table-column prop="sort" label="排序" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="info">{{ row.sort }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="分类名称" min-width="150">
          <template #default="{ row }">
            <div class="category-name">
              <el-icon :size="20" :style="{ color: row.color }">
                <component :is="Folder" />
              </el-icon>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="slug" label="Slug" width="150">
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.slug }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="articleCount" label="文章数" width="100" align="center">
          <template #default="{ row }">
            <el-badge :value="row.articleCount" :max="99" type="primary" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row, $index }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><component :is="Edit" /></el-icon>
            </el-button>
            <el-button link type="warning" @click="handleMoveUp($index)" :disabled="$index === 0">
              <el-icon><component :is="Top" /></el-icon>
            </el-button>
            <el-button link type="warning" @click="handleMoveDown($index)" :disabled="$index === categories.length - 1">
              <el-icon><component :is="Bottom" /></el-icon>
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><component :is="Delete" /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '添加分类'"
      width="500px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="Slug" prop="slug">
          <el-input v-model="form.slug" placeholder="请输入 URL Slug">
            <template #append>
              <el-button @click="generateSlug">生成</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入分类描述"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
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
  Delete,
  Folder,
  Top,
  Bottom
} from '@element-plus/icons-vue'

defineOptions({
  name: 'AdminCategoryManage'
})

const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const editingId = ref<number | null>(null)

const form = reactive({
  name: '',
  slug: '',
  description: '',
  sort: 0
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ],
  slug: [
    { required: true, message: '请输入 Slug', trigger: 'blur' },
    { pattern: /^[a-z0-9-]+$/, message: 'Slug 只能包含小写字母、数字和连字符', trigger: 'blur' }
  ]
}

const categories = ref([
  {
    id: 1,
    name: '前端',
    slug: 'frontend',
    description: '前端技术相关文章',
    sort: 1,
    color: '#409eff',
    articleCount: 45
  },
  {
    id: 2,
    name: '后端',
    slug: 'backend',
    description: '后端技术相关文章',
    sort: 2,
    color: '#67c23a',
    articleCount: 38
  },
  {
    id: 3,
    name: 'DevOps',
    slug: 'devops',
    description: 'DevOps 相关技术文章',
    sort: 3,
    color: '#e6a23c',
    articleCount: 22
  },
  {
    id: 4,
    name: '数据库',
    slug: 'database',
    description: '数据库相关技术文章',
    sort: 4,
    color: '#f56c6c',
    articleCount: 18
  },
  {
    id: 5,
    name: '人工智能',
    slug: 'ai',
    description: 'AI 和机器学习相关文章',
    sort: 5,
    color: '#9c27b0',
    articleCount: 15
  }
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
  form.description = ''
  form.sort = categories.value.length + 1
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  editingId.value = row.id
  form.name = row.name
  form.slug = row.slug
  form.description = row.description
  form.sort = row.sort
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    if (isEdit.value) {
      const index = categories.value.findIndex(c => c.id === editingId.value)
      if (index !== -1) {
        categories.value[index] = {
          ...categories.value[index],
          ...form
        }
      }
      ElMessage.success('分类更新成功')
    } else {
      categories.value.push({
        id: Date.now(),
        ...form,
        articleCount: 0
      })
      ElMessage.success('分类添加成功')
    }
    dialogVisible.value = false
  } catch {
    ElMessage.error('请检查表单填写')
  }
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除分类「${row.name}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const index = categories.value.findIndex(c => c.id === row.id)
    if (index !== -1) {
      categories.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  } catch {
    // 取消操作
  }
}

const handleMoveUp = (index: number) => {
  const temp = categories.value[index]
  categories.value[index] = categories.value[index - 1]
  categories.value[index - 1] = temp
  updateSort()
  ElMessage.success('上移成功')
}

const handleMoveDown = (index: number) => {
  const temp = categories.value[index]
  categories.value[index] = categories.value[index + 1]
  categories.value[index + 1] = temp
  updateSort()
  ElMessage.success('下移成功')
}

const updateSort = () => {
  categories.value.forEach((cat, index) => {
    cat.sort = index + 1
  })
}

onMounted(() => {
  loading.value = false
})
</script>

<style scoped>
.category-manage {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-table {
  width: 100%;
}

.category-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}
</style>
