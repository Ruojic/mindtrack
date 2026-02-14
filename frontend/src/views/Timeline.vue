<template>
  <div class="timeline-page page-container">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">时间轴</h1>
        <p class="page-subtitle">查看发作记录历史</p>
      </div>
    </div>
    
    <div class="filter-bar">
      <el-select 
        v-model="currentPatientId" 
        placeholder="选择患者" 
        class="filter-select"
        @change="handlePatientChange"
      >
        <el-option
          v-for="p in patients"
          :key="p.id"
          :label="p.name"
          :value="p.id"
        />
      </el-select>
      
      <div class="date-range-wrapper">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          class="date-range-picker"
          :teleported="true"
          @change="loadEpisodes"
        />
      </div>
    </div>
    
    <div class="timeline-content" v-loading="loading">
      <div v-if="episodes.length === 0" class="empty-state">
        <el-icon class="empty-state-icon" :size="48"><Clock /></el-icon>
        <p class="empty-state-text">暂无发作记录</p>
        <el-button type="primary" @click="$router.push('/app/episode/new')" style="margin-top: 16px">
          记录第一次发作
        </el-button>
      </div>
      
      <div v-else class="episode-list">
        <div
          v-for="item in episodes"
          :key="item.id"
          class="episode-card"
        >
          <div class="episode-time">
            <div class="time-date">{{ formatDate(item.episodeTime) }}</div>
            <div class="time-clock">{{ formatTime(item.episodeTime) }}</div>
          </div>
          
          <div class="episode-main">
            <div class="episode-header">
              <div class="episode-meta">
                <el-tag 
                  :type="item.recorderType === 'self' ? 'success' : 'primary'" 
                  size="small"
                >
                  {{ item.recorderType === 'self' ? '本人' : '伴侣/家人' }}
                </el-tag>
                <span class="duration-badge">{{ item.duration }}</span>
              </div>
              
              <div class="intensity-display">
                <span class="intensity-label">强度</span>
                <span class="intensity-value">{{ item.intensity }}</span>
              </div>
            </div>
            
            <div class="episode-tags" v-if="item.triggers?.length">
              <span class="tag-label">诱因</span>
              <div class="tag-list">
                <el-tag 
                  v-for="t in item.triggers" 
                  :key="t.id" 
                  size="small" 
                  type="danger"
                  effect="light"
                >
                  {{ t.name }}
                </el-tag>
              </div>
            </div>
            
            <div class="episode-tags" v-if="item.emotions?.length">
              <span class="tag-label">情绪</span>
              <div class="tag-list">
                <el-tag 
                  v-for="t in item.emotions" 
                  :key="t.id" 
                  size="small" 
                  type="warning"
                  effect="light"
                >
                  {{ t.name }}
                </el-tag>
              </div>
            </div>
            
            <div class="episode-tags" v-if="item.behaviors?.length">
              <span class="tag-label">行为</span>
              <div class="tag-list">
                <el-tag 
                  v-for="t in item.behaviors" 
                  :key="t.id" 
                  size="small" 
                  type="info"
                  effect="light"
                >
                  {{ t.name }}
                </el-tag>
              </div>
            </div>
            
            <div class="episode-desc" v-if="item.description">
              {{ item.description }}
            </div>
            
            <div class="episode-actions">
              <el-button text type="primary" size="small" @click="editEpisode(item)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button text type="danger" size="small" @click="deleteEpisodeItem(item)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
      
      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="prev, pager, next"
          background
          @current-change="loadEpisodes"
        />
      </div>
    </div>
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
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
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

const editEpisode = (item) => {
  localStorage.setItem('currentPatientId', item.patientId)
  router.push(`/app/episode/edit/${item.id}`)
}

const deleteEpisodeItem = async (item) => {
  await ElMessageBox.confirm('确定删除该记录吗？', '确认删除', { type: 'warning' })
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
.timeline-page {
  max-width: var(--layout-content-max-width);
}

.page-header {
  margin-bottom: var(--spacing-lg);
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-md);
  background: var(--bg-container);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-secondary);
}

.filter-select {
  width: 180px;
}

.date-range-wrapper {
  flex: 1;
  min-width: 200px;
  max-width: 320px;
}

.date-range-picker {
  width: 100%;
}

@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
  }
  
  .filter-select,
  .date-range-wrapper {
    width: 100%;
    max-width: none;
  }
}

.timeline-content {
  min-height: 400px;
}

.episode-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.episode-card {
  display: flex;
  gap: var(--spacing-lg);
  background: var(--bg-container);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-secondary);
  padding: var(--spacing-lg);
  transition: box-shadow 0.2s;
}

.episode-card:hover {
  box-shadow: var(--shadow-md);
}

@media (max-width: 768px) {
  .episode-card {
    flex-direction: column;
    gap: var(--spacing-md);
  }
}

.episode-time {
  flex-shrink: 0;
  width: 80px;
  text-align: center;
  padding: var(--spacing-sm) 0;
}

@media (max-width: 768px) {
  .episode-time {
    width: 100%;
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    text-align: left;
  }
}

.time-date {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--text-primary);
}

.time-clock {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin-top: var(--spacing-xs);
}

.episode-main {
  flex: 1;
  min-width: 0;
}

.episode-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-md);
}

.episode-meta {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.duration-badge {
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
  padding: 2px 8px;
  background: var(--border-color-secondary);
  border-radius: var(--radius-sm);
}

.intensity-display {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.intensity-label {
  font-size: var(--font-size-xs);
  color: var(--text-tertiary);
}

.intensity-value {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--primary-color);
}

.episode-tags {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-sm);
}

.tag-label {
  font-size: var(--font-size-xs);
  color: var(--text-tertiary);
  flex-shrink: 0;
  width: 32px;
  padding-top: 3px;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-xs);
}

.episode-desc {
  margin-top: var(--spacing-md);
  padding: var(--spacing-md);
  background: rgba(0, 0, 0, 0.02);
  border-radius: var(--radius-sm);
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  line-height: 1.6;
}

.episode-actions {
  display: flex;
  gap: var(--spacing-sm);
  margin-top: var(--spacing-md);
  padding-top: var(--spacing-md);
  border-top: 1px solid var(--border-color-secondary);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: var(--spacing-xl);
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
