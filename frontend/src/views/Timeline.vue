<template>
  <div class="timeline-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div class="left">
            <span>时间轴</span>
            <el-select v-model="currentPatientId" placeholder="选择患者" style="width: 200px; margin-left: 20px" @change="handlePatientChange">
              <el-option
                v-for="p in patients"
                :key="p.id"
                :label="p.name"
                :value="p.id"
              />
            </el-select>
          </div>
          <div class="right">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              @change="loadEpisodes"
            />
          </div>
        </div>
      </template>
      
      <div class="timeline" v-loading="loading">
        <div v-if="episodes.length === 0" class="empty">
          <el-empty description="暂无记录" />
        </div>
        
        <div v-else class="timeline-list">
          <div
            v-for="item in episodes"
            :key="item.id"
            class="timeline-item"
          >
            <div class="timeline-time">
              <div class="date">{{ formatDate(item.episodeTime) }}</div>
              <div class="time">{{ formatTime(item.episodeTime) }}</div>
            </div>
            <div class="timeline-content">
              <div class="header">
                <el-tag :type="getRecorderType(item.recorderType).type">
                  {{ getRecorderType(item.recorderType).label }}
                </el-tag>
                <el-rate v-model="item.intensity" disabled :max="5" />
                <span class="duration">{{ item.duration }}</span>
              </div>
              
              <div class="tags-section" v-if="item.triggers?.length">
                <span class="label">诱因：</span>
                <el-tag v-for="t in item.triggers" :key="t" size="small" type="danger">{{ t }}</el-tag>
              </div>
              
              <div class="tags-section" v-if="item.emotionTypes?.length">
                <span class="label">情绪：</span>
                <el-tag v-for="t in item.emotionTypes" :key="t" size="small" type="warning">{{ t }}</el-tag>
              </div>
              
              <div class="tags-section" v-if="item.behaviors?.length">
                <span class="label">行为：</span>
                <el-tag v-for="t in item.behaviors" :key="t" size="small" type="info">{{ t }}</el-tag>
              </div>
              
              <div class="description" v-if="item.description">
                {{ item.description }}
              </div>
              
              <div class="actions">
                <el-button text type="primary" @click="editEpisode(item)">编辑</el-button>
                <el-button text type="danger" @click="deleteEpisodeItem(item)">删除</el-button>
              </div>
            </div>
          </div>
        </div>
        
        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="page"
            :page-size="size"
            :total="total"
            layout="prev, pager, next"
            @current-change="loadEpisodes"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPatients, getEpisodes, deleteEpisode } from '../api'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const patients = ref([])
const currentPatientId = ref(null)
const episodes = ref([])
const dateRange = ref(null)
const page = ref(1)
const size = ref(20)
const total = ref(0)

const loadPatients = async () => {
  try {
    patients.value = await getPatients()
    const savedPatientId = localStorage.getItem('currentPatientId')
    if (savedPatientId) {
      currentPatientId.value = parseInt(savedPatientId)
    } else if (patients.value.length > 0) {
      currentPatientId.value = patients.value[0].id
    }
    
    if (currentPatientId.value) {
      loadEpisodes()
    }
  } catch (e) {
    console.error(e)
  }
}

const loadEpisodes = async () => {
  if (!currentPatientId.value) return
  
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dayjs(dateRange.value[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(dateRange.value[1]).format('YYYY-MM-DD')
    }
    
    const res = await getEpisodes(currentPatientId.value, params)
    episodes.value = res.records
    total.value = res.total
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handlePatientChange = () => {
  localStorage.setItem('currentPatientId', currentPatientId.value)
  const patient = patients.value.find(p => p.id === currentPatientId.value)
  if (patient) {
    localStorage.setItem('currentPatientName', patient.name)
  }
  page.value = 1
  loadEpisodes()
}

const formatDate = (date) => dayjs(date).format('MM月DD日')
const formatTime = (date) => dayjs(date).format('HH:mm')

const getRecorderType = (type) => {
  return type === 'self'
    ? { label: '本人', type: 'success' }
    : { label: '伴侣/家人', type: 'primary' }
}

const editEpisode = (item) => {
  localStorage.setItem('currentPatientId', item.patientId)
  router.push(`/app/episode/edit/${item.id}`)
}

const deleteEpisodeItem = async (item) => {
  await ElMessageBox.confirm('确定删除该记录吗？', '提示', { type: 'warning' })
  try {
    await deleteEpisode(currentPatientId.value, item.id)
    ElMessage.success('删除成功')
    loadEpisodes()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadPatients()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.left {
  display: flex;
  align-items: center;
}

.timeline {
  min-height: 400px;
}

.empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
}

.timeline-list {
  padding: 20px 0;
}

.timeline-item {
  display: flex;
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
}

.timeline-item:last-child {
  border-bottom: none;
}

.timeline-time {
  width: 80px;
  text-align: center;
  padding-right: 20px;
  border-right: 2px solid #409eff;
}

.timeline-time .date {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.timeline-time .time {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.timeline-content {
  flex: 1;
  padding-left: 20px;
}

.timeline-content .header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
}

.timeline-content .duration {
  color: #909399;
  font-size: 14px;
}

.tags-section {
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px;
}

.tags-section .label {
  font-size: 14px;
  color: #606266;
  margin-right: 5px;
}

.description {
  margin-top: 10px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.actions {
  margin-top: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
