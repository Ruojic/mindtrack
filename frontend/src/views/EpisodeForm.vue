<template>
  <div class="episode-form-page">
    <el-card>
      <template #header>
        <span>{{ isEdit ? '编辑发作记录' : '记录发作' }}</span>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="患者" prop="patientId">
          <el-select v-model="form.patientId" placeholder="选择患者" style="width: 100%">
            <el-option
              v-for="p in patients"
              :key="p.id"
              :label="p.name"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="记录人" prop="recorderType">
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
        
        <el-form-item label="发作时间" prop="episodeTime">
          <el-date-picker
            v-model="form.episodeTime"
            type="datetime"
            placeholder="选择时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="发作强度" prop="intensity">
          <el-rate v-model="form.intensity" :max="5" show-score />
        </el-form-item>
        
        <el-form-item label="持续时间" prop="duration">
          <el-radio-group v-model="form.duration">
            <el-radio
              v-for="item in enums.durations"
              :key="item"
              :value="item"
            >
              {{ item }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="诱因" prop="triggers">
          <el-checkbox-group v-model="form.triggers">
            <el-checkbox
              v-for="item in enums.triggers"
              :key="item"
              :value="item"
            >
              {{ item }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="情绪类型" prop="emotionTypes">
          <el-checkbox-group v-model="form.emotionTypes">
            <el-checkbox
              v-for="item in enums.emotionTypes"
              :key="item"
              :value="item"
            >
              {{ item }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="行为表现" prop="behaviors">
          <el-checkbox-group v-model="form.behaviors">
            <el-checkbox
              v-for="item in enums.behaviors"
              :key="item"
              :value="item"
            >
              {{ item }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="简要经过" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="描述发作的简要经过..."
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '更新' : '提交' }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getEnums, getPatients, getEpisode, createEpisode, updateEpisode } from '../api'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => !!route.params.id)
const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const patients = ref([])

const enums = reactive({
  durations: [],
  triggers: [],
  emotionTypes: [],
  behaviors: [],
  recorderTypes: []
})

const form = reactive({
  patientId: null,
  recorderType: 'self',
  episodeTime: new Date(),
  intensity: 3,
  duration: '10-30min',
  triggers: [],
  emotionTypes: [],
  behaviors: [],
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
    form.episodeTime = res.episodeTime
    form.intensity = res.intensity
    form.duration = res.duration
    form.triggers = res.triggers || []
    form.emotionTypes = res.emotionTypes || []
    form.behaviors = res.behaviors || []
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
      episodeTime: dayjs(form.episodeTime).format('YYYY-MM-DD HH:mm:ss'),
      intensity: form.intensity,
      duration: form.duration,
      triggers: form.triggers,
      emotionTypes: form.emotionTypes,
      behaviors: form.behaviors,
      description: form.description
    }
    
    if (isEdit.value) {
      await updateEpisode(form.patientId, route.params.id, data)
      ElMessage.success('更新成功')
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
  margin: 0 auto;
}
</style>
