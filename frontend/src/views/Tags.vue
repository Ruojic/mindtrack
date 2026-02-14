<template>
  <div class="tags-page page-container">
    <div class="page-header">
      <h1 class="page-title">标签管理</h1>
      <p class="page-subtitle">管理诱因、情绪、行为标签</p>
    </div>
    
    <el-tabs v-model="activeType" class="tag-tabs" @tab-change="handleTypeChange">
      <el-tab-pane label="诱因" name="TRIGGER">
        <div class="tab-description">记录发作的触发因素</div>
      </el-tab-pane>
      <el-tab-pane label="情绪" name="EMOTION">
        <div class="tab-description">发作时的情绪状态</div>
      </el-tab-pane>
      <el-tab-pane label="行为" name="BEHAVIOR">
        <div class="tab-description">发作时的行为表现</div>
      </el-tab-pane>
    </el-tabs>
    
    <div class="tag-section">
      <div class="section-header">
        <h3 class="section-title">系统标签</h3>
        <span class="section-hint">预置标签，不可修改</span>
      </div>
      <div class="tag-list" v-loading="loading">
        <div 
          v-for="tag in systemTags" 
          :key="tag.id" 
          class="tag-item is-system"
        >
          <span class="tag-name">{{ tag.name }}</span>
          <el-tag size="small" type="info">系统</el-tag>
        </div>
        <div v-if="systemTags.length === 0" class="empty-hint">暂无系统标签</div>
      </div>
    </div>
    
    <div class="tag-section">
      <div class="section-header">
        <h3 class="section-title">自定义标签</h3>
        <el-button type="primary" size="small" @click="showAddDialog">
          <el-icon><Plus /></el-icon>
          添加标签
        </el-button>
      </div>
      <div class="tag-list">
        <div 
          v-for="tag in customTags" 
          :key="tag.id" 
          class="tag-item"
        >
          <span class="tag-name">{{ tag.name }}</span>
          <div class="tag-actions">
            <el-button text type="primary" size="small" @click="showEditDialog(tag)">
              编辑
            </el-button>
            <el-button text type="danger" size="small" @click="handleDelete(tag)">
              删除
            </el-button>
          </div>
        </div>
        <div v-if="customTags.length === 0" class="empty-hint">暂无自定义标签，点击上方按钮添加</div>
      </div>
    </div>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑标签' : '添加标签'"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入标签名称" maxlength="20" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ isEdit ? '保存' : '添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTags, createTag, updateTag, deleteTag } from '../api'

const loading = ref(false)
const submitting = ref(false)
const activeType = ref('TRIGGER')
const allTags = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)

const form = reactive({
  name: ''
})

const rules = {
  name: [{ required: true, message: '请输入标签名称', trigger: 'blur' }]
}

const currentPatientId = computed(() => {
  const id = localStorage.getItem('currentPatientId')
  return id ? parseInt(id) : null
})

const systemTags = computed(() => {
  return allTags.value.filter(tag => tag.isSystem)
})

const customTags = computed(() => {
  return allTags.value.filter(tag => !tag.isSystem)
})

const loadTags = async () => {
  if (!currentPatientId.value) {
    ElMessage.warning('请先选择患者')
    return
  }
  
  loading.value = true
  try {
    allTags.value = await getTags(currentPatientId.value, activeType.value)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleTypeChange = () => {
  loadTags()
}

const showAddDialog = () => {
  isEdit.value = false
  editId.value = null
  form.name = ''
  dialogVisible.value = true
}

const showEditDialog = (tag) => {
  isEdit.value = true
  editId.value = tag.id
  form.name = tag.name
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateTag(editId.value, form.name)
      ElMessage.success('保存成功')
    } else {
      await createTag({
        patientId: currentPatientId.value,
        type: activeType.value,
        name: form.name
      })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadTags()
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (tag) => {
  await ElMessageBox.confirm('确定删除该标签吗？已使用该标签的记录将失去此标签信息。', '确认删除', {
    type: 'warning'
  })
  try {
    await deleteTag(tag.id)
    ElMessage.success('删除成功')
    loadTags()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadTags()
})
</script>

<style scoped>
.tags-page {
  max-width: var(--layout-content-max-width);
}

.tag-tabs {
  margin-bottom: var(--spacing-lg);
}

.tab-description {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  padding: var(--spacing-sm) 0;
}

.tag-section {
  background: var(--bg-container);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-secondary);
  margin-bottom: var(--spacing-lg);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--border-color-secondary);
}

.section-title {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.section-hint {
  font-size: var(--font-size-xs);
  color: var(--text-tertiary);
}

.tag-list {
  padding: var(--spacing-md) var(--spacing-lg);
  min-height: 60px;
}

.tag-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-sm) 0;
  border-bottom: 1px solid var(--border-color-secondary);
}

.tag-item:last-child {
  border-bottom: none;
}

.tag-item.is-system {
  opacity: 0.8;
}

.tag-name {
  font-size: var(--font-size-sm);
  color: var(--text-primary);
}

.tag-actions {
  display: flex;
  gap: var(--spacing-xs);
}

.empty-hint {
  text-align: center;
  padding: var(--spacing-md);
  color: var(--text-tertiary);
  font-size: var(--font-size-sm);
}
</style>
