<template>
  <div class="patients-page page-container">
    <div class="page-header">
      <h1 class="page-title">患者管理</h1>
      <p class="page-subtitle">管理患者信息，选择当前关注的患者</p>
    </div>
    
    <div class="toolbar">
      <el-button type="primary" @click="showDialog()">
        <el-icon><Plus /></el-icon>
        添加患者
      </el-button>
    </div>
    
    <div class="patient-list" v-loading="loading">
      <div v-if="patients.length === 0" class="empty-state">
        <el-icon class="empty-state-icon" :size="48"><User /></el-icon>
        <p class="empty-state-text">暂无患者信息</p>
        <el-button type="primary" @click="showDialog()" style="margin-top: 16px">
          添加第一位患者
        </el-button>
      </div>
      
      <div v-else class="patient-grid">
        <div
          v-for="patient in patients"
          :key="patient.id"
          class="patient-card"
          :class="{ 'is-selected': patient.id === currentPatientId }"
        >
          <div class="patient-avatar">
            {{ patient.name?.charAt(0)?.toUpperCase() }}
          </div>
          
          <div class="patient-info">
            <div class="patient-name">{{ patient.name }}</div>
            <div class="patient-meta">
              <span v-if="patient.diagnosis" class="meta-item">
                <el-icon><Document /></el-icon>
                {{ patient.diagnosis }}
              </span>
              <span v-if="patient.gender" class="meta-item">
                <el-icon><User /></el-icon>
                {{ patient.gender === 1 ? '男' : patient.gender === 2 ? '女' : '未知' }}
              </span>
            </div>
            <div v-if="patient.notes" class="patient-notes">{{ patient.notes }}</div>
          </div>
          
          <div class="patient-actions">
            <el-button
              v-if="patient.id !== currentPatientId"
              type="primary"
              size="small"
              @click="selectPatient(patient)"
            >
              选择
            </el-button>
            <el-tag v-else type="success" size="small">当前</el-tag>
            <el-button text size="small" @click="showDialog(patient)">编辑</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(patient)">删除</el-button>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑患者' : '添加患者'"
      width="480px"
      :close-on-click-modal="false"
      class="patient-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入患者姓名" />
        </el-form-item>
        
        <el-form-item label="诊断类型" prop="diagnosis">
          <el-input v-model="form.diagnosis" placeholder="如：抑郁症、双相情感障碍等" />
        </el-form-item>
        
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker
            v-model="form.birthDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
            :teleported="true"
          />
        </el-form-item>
        
        <el-form-item label="备注" prop="notes">
          <el-input
            v-model="form.notes"
            type="textarea"
            :rows="3"
            placeholder="可选的备注信息"
          />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPatients, createPatient, updatePatient, deletePatient } from '../api'

const loading = ref(false)
const submitting = ref(false)
const patients = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const currentPatientId = ref(null)

const form = reactive({
  name: '',
  diagnosis: '',
  gender: 1,
  birthDate: null,
  notes: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const loadPatients = async () => {
  loading.value = true
  try {
    patients.value = await getPatients()
    const savedId = localStorage.getItem('currentPatientId')
    if (savedId) {
      currentPatientId.value = parseInt(savedId)
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showDialog = (row = null) => {
  isEdit.value = !!row
  editId.value = row?.id || null
  
  if (row) {
    form.name = row.name
    form.diagnosis = row.diagnosis
    form.gender = row.gender || 1
    form.birthDate = row.birthDate
    form.notes = row.notes
  } else {
    form.name = ''
    form.diagnosis = ''
    form.gender = 1
    form.birthDate = null
    form.notes = ''
  }
  
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePatient(editId.value, form)
      ElMessage.success('保存成功')
    } else {
      await createPatient(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadPatients()
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定删除该患者吗？删除后无法恢复。', '确认删除', {
    type: 'warning'
  })
  try {
    await deletePatient(row.id)
    ElMessage.success('删除成功')
    if (row.id === currentPatientId.value) {
      localStorage.removeItem('currentPatientId')
      localStorage.removeItem('currentPatientName')
      currentPatientId.value = null
    }
    loadPatients()
  } catch (e) {
    console.error(e)
  }
}

const selectPatient = (patient) => {
  localStorage.setItem('currentPatientId', patient.id)
  localStorage.setItem('currentPatientName', patient.name)
  currentPatientId.value = patient.id
  ElMessage.success(`已选择患者：${patient.name}`)
}

onMounted(() => {
  loadPatients()
})
</script>

<style scoped>
.patients-page {
  max-width: var(--layout-content-max-width);
}

.toolbar {
  margin-bottom: var(--spacing-lg);
}

.patient-list {
  min-height: 300px;
}

.patient-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: var(--spacing-md);
}

@media (max-width: 768px) {
  .patient-grid {
    grid-template-columns: 1fr;
  }
}

.patient-card {
  background: var(--bg-container);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-secondary);
  padding: var(--spacing-lg);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
  transition: all 0.2s;
}

.patient-card:hover {
  box-shadow: var(--shadow-md);
}

.patient-card.is-selected {
  border-color: var(--primary-color);
  background: rgba(22, 119, 255, 0.02);
}

.patient-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: var(--primary-color);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 600;
  flex-shrink: 0;
}

.patient-info {
  flex: 1;
}

.patient-name {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-xs);
}

.patient-meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-xs);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.patient-notes {
  font-size: var(--font-size-sm);
  color: var(--text-tertiary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.patient-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding-top: var(--spacing-sm);
  border-top: 1px solid var(--border-color-secondary);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-xxl);
  color: var(--text-tertiary);
}

.empty-state-icon {
  margin-bottom: var(--spacing-md);
}

.empty-state-text {
  font-size: var(--font-size-base);
}
</style>
