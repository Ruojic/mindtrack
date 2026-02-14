<template>
  <div class="episode-form-page page-container">
    <div class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h1 class="page-title">{{ isEdit ? '编辑发作记录' : '记录发作' }}</h1>
    </div>
    
    <el-form 
      :model="form" 
      :rules="rules" 
      ref="formRef"
      label-position="top"
      v-loading="loading"
    >
      <div class="form-card">
        <div class="form-section">
          <h3 class="form-section-title">基本信息</h3>
          
          <div class="form-row">
            <el-form-item label="患者" prop="patientId" class="form-item">
              <el-select v-model="form.patientId" placeholder="选择患者" style="width: 100%">
                <el-option
                  v-for="p in patients"
                  :key="p.id"
                  :label="p.name"
                  :value="p.id"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item label="记录人" prop="recorderType" class="form-item">
              <el-radio-group v-model="form.recorderType">
                <el-radio
                  v-for="item in enums.recorderTypes"
                  :key="item.value"
                  :value="item.value"
                >
                  {{ item.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="发作时间" prop="episodeTime" class="form-item">
              <el-date-picker
                v-model="form.episodeTime"
                type="datetime"
                placeholder="选择时间"
                style="width: 100%"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
                :teleported="true"
              />
            </el-form-item>
            
            <el-form-item label="持续时间" prop="duration" class="form-item">
              <el-radio-group v-model="form.duration" class="duration-group">
                <el-radio-button
                  v-for="item in enums.durations"
                  :key="item"
                  :value="item"
                >
                  {{ item }}
                </el-radio-button>
              </el-radio-group>
            </el-form-item>
          </div>
        </div>
        
        <div class="form-section">
          <h3 class="form-section-title">发作强度</h3>
          
          <el-form-item prop="intensity">
            <div class="intensity-selector">
              <el-rate 
                v-model="form.intensity" 
                :max="5" 
                :texts="['轻微', '轻度', '中度', '重度', '严重']"
                show-text
              />
            </div>
          </el-form-item>
        </div>
        
        <div class="form-section">
          <h3 class="form-section-title">发作特征</h3>
          
          <el-form-item label="诱因" prop="triggerIds">
            <el-checkbox-group v-model="form.triggerIds" class="checkbox-grid">
              <el-checkbox
                v-for="tag in triggerTags"
                :key="tag.id"
                :value="tag.id"
                border
              >
                {{ tag.name }}
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          
          <el-form-item label="情绪类型" prop="emotionIds">
            <el-checkbox-group v-model="form.emotionIds" class="checkbox-grid">
              <el-checkbox
                v-for="tag in emotionTags"
                :key="tag.id"
                :value="tag.id"
                border
              >
                {{ tag.name }}
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          
          <el-form-item label="行为表现" prop="behaviorIds">
            <el-checkbox-group v-model="form.behaviorIds" class="checkbox-grid">
              <el-checkbox
                v-for="tag in behaviorTags"
                :key="tag.id"
                :value="tag.id"
                border
              >
                {{ tag.name }}
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>
        </div>
        
        <div class="form-section">
          <h3 class="form-section-title">详细描述</h3>
          
          <el-form-item prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              placeholder="描述发作的简要经过、背景、感受等..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </div>
      </div>
      
      <div class="form-actions">
        <el-button @click="$router.back()">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ isEdit ? '保存修改' : '提交记录' }}
        </el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getEnums, getPatients, getTags, getEpisode, createEpisode, updateEpisode } from '../api'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => !!route.params.id)
const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const patients = ref([])
const triggerTags = ref([])
const emotionTags = ref([])
const behaviorTags = ref([])

const enums = reactive({
  durations: [],
  recorderTypes: []
})

const form = reactive({
  patientId: null,
  recorderType: 'self',
  episodeTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
  intensity: 3,
  duration: '10-30min',
  triggerIds: [],
  emotionIds: [],
  behaviorIds: [],
  description: ''
})

const rules = {
  patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
  episodeTime: [{ required: true, message: '请选择发作时间', trigger: 'change' }],
  intensity: [{ required: true, message: '请选择发作强度', trigger: 'change' }],
  duration: [{ required: true, message: '请选择持续时间', trigger: 'change' }]
}

const loadEnums = async () => {
  try {
    const res = await getEnums()
    Object.assign(enums, res)
  } catch (e) {
    console.error(e)
  }
}

const loadPatients = async () => {
  try {
    patients.value = await getPatients()
    const currentPatientId = localStorage.getItem('currentPatientId')
    if (currentPatientId && !isEdit.value) {
      form.patientId = parseInt(currentPatientId)
    } else if (patients.value.length > 0 && !form.patientId) {
      form.patientId = patients.value[0].id
    }
    
    if (form.patientId) {
      await loadTags(form.patientId)
    }
  } catch (e) {
    console.error(e)
  }
}

const loadTags = async (patientId) => {
  try {
    const [triggers, emotions, behaviors] = await Promise.all([
      getTags(patientId, 'TRIGGER'),
      getTags(patientId, 'EMOTION'),
      getTags(patientId, 'BEHAVIOR')
    ])
    triggerTags.value = triggers
    emotionTags.value = emotions
    behaviorTags.value = behaviors
  } catch (e) {
    console.error(e)
  }
}

const loadEpisode = async () => {
  if (!isEdit.value) return
  
  loading.value = true
  try {
    const patientId = localStorage.getItem('currentPatientId')
    const res = await getEpisode(patientId, route.params.id)
    form.patientId = res.patientId
    form.recorderType = res.recorderType
    form.episodeTime = dayjs(res.episodeTime).format('YYYY-MM-DD HH:mm:ss')
    form.intensity = res.intensity
    form.duration = res.duration
    form.triggerIds = res.triggers?.map(t => t.id) || []
    form.emotionIds = res.emotions?.map(t => t.id) || []
    form.behaviorIds = res.behaviors?.map(t => t.id) || []
    form.description = res.description
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    const data = {
      recorderType: form.recorderType,
      episodeTime: form.episodeTime,
      intensity: form.intensity,
      duration: form.duration,
      triggerIds: form.triggerIds,
      emotionIds: form.emotionIds,
      behaviorIds: form.behaviorIds,
      description: form.description
    }
    
    if (isEdit.value) {
      await updateEpisode(form.patientId, route.params.id, data)
      ElMessage.success('保存成功')
    } else {
      await createEpisode(form.patientId, data)
      ElMessage.success('记录成功')
    }
    
    router.push('/app/timeline')
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadEnums(), loadPatients()])
  await loadEpisode()
})
</script>

<style scoped>
.episode-form-page {
  max-width: 800px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
}

.form-card {
  background: var(--bg-container);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-secondary);
  box-shadow: var(--shadow-sm);
}

.form-section {
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-color-secondary);
}

.form-section:last-child {
  border-bottom: none;
}

.form-section-title {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-lg);
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
  }
}

.form-item {
  margin-bottom: 0;
}

.duration-group {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-sm);
}

.intensity-selector {
  padding: var(--spacing-md) 0;
}

.intensity-selector :deep(.el-rate) {
  height: auto;
}

.intensity-selector :deep(.el-rate__icon) {
  font-size: 28px;
}

.intensity-selector :deep(.el-rate__text) {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.checkbox-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: var(--spacing-sm);
}

@media (max-width: 768px) {
  .checkbox-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

.checkbox-grid :deep(.el-checkbox) {
  margin-right: 0;
  margin-bottom: 0;
}

.checkbox-grid :deep(.el-checkbox.is-bordered) {
  padding: var(--spacing-sm) var(--spacing-md);
  border-radius: var(--radius-sm);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-md);
  margin-top: var(--spacing-lg);
  padding-top: var(--spacing-lg);
}
</style>
