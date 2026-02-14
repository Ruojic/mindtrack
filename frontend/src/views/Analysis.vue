<template>
  <div class="analysis-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div class="left">
            <span>统计分析</span>
            <el-select v-model="currentPatientId" placeholder="选择患者" style="width: 200px; margin-left: 20px" @change="loadAnalysis">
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
              @change="loadAnalysis"
            />
          </div>
        </div>
      </template>
      
      <div class="stats-summary" v-loading="loading">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-statistic title="总发作次数" :value="analysis.totalEpisodes" />
          </el-col>
          <el-col :span="8">
            <el-statistic title="平均强度" :value="analysis.avgIntensity" :precision="1" />
          </el-col>
        </el-row>
      </div>
    </el-card>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>发作时间分布（按小时）</span>
          </template>
          <div ref="hourlyChart" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>强度分布</span>
          </template>
          <div ref="intensityChart" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>诱因统计 Top 10</span>
          </template>
          <div class="stat-list">
            <div v-for="(item, index) in analysis.triggerStats" :key="index" class="stat-item">
              <span class="name">{{ item.name }}</span>
              <el-progress :percentage="item.percentage" :stroke-width="15" />
              <span class="count">{{ item.count }}次 ({{ item.percentage }}%)</span>
            </div>
            <el-empty v-if="!analysis.triggerStats?.length" description="暂无数据" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>情绪类型统计</span>
          </template>
          <div class="stat-list">
            <div v-for="(item, index) in analysis.emotionStats" :key="index" class="stat-item">
              <span class="name">{{ item.name }}</span>
              <el-progress :percentage="item.percentage" :stroke-width="15" color="#e6a23c" />
              <span class="count">{{ item.count }}次 ({{ item.percentage }}%)</span>
            </div>
            <el-empty v-if="!analysis.emotionStats?.length" description="暂无数据" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>行为表现统计</span>
          </template>
          <div class="stat-list">
            <div v-for="(item, index) in analysis.behaviorStats" :key="index" class="stat-item">
              <span class="name">{{ item.name }}</span>
              <el-progress :percentage="item.percentage" :stroke-width="15" color="#909399" />
              <span class="count">{{ item.count }}次 ({{ item.percentage }}%)</span>
            </div>
            <el-empty v-if="!analysis.behaviorStats?.length" description="暂无数据" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getPatients, getAnalysis } from '../api'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const loading = ref(false)
const patients = ref([])
const currentPatientId = ref(null)
const dateRange = ref(null)
const hourlyChart = ref(null)
const intensityChart = ref(null)

const analysis = reactive({
  totalEpisodes: 0,
  avgIntensity: 0,
  hourlyDistribution: [],
  triggerStats: [],
  emotionStats: [],
  behaviorStats: [],
  intensityDistribution: []
})

let hourlyChartInstance = null
let intensityChartInstance = null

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
      loadAnalysis()
    }
  } catch (e) {
    console.error(e)
  }
}

const loadAnalysis = async () => {
  if (!currentPatientId.value) return
  
  loading.value = true
  try {
    const params = {}
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dayjs(dateRange.value[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(dateRange.value[1]).format('YYYY-MM-DD')
    }
    
    const res = await getAnalysis(currentPatientId.value, params)
    Object.assign(analysis, res)
    
    await nextTick()
    renderCharts()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const renderCharts = () => {
  renderHourlyChart()
  renderIntensityChart()
}

const renderHourlyChart = () => {
  if (!hourlyChart.value) return
  
  if (!hourlyChartInstance) {
    hourlyChartInstance = echarts.init(hourlyChart.value)
  }
  
  const hours = analysis.hourlyDistribution.map(item => item.name + '时')
  const counts = analysis.hourlyDistribution.map(item => item.count)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    xAxis: {
      type: 'category',
      data: hours,
      axisLabel: { interval: 2 }
    },
    yAxis: {
      type: 'value'
    },
    series: [{
      data: counts,
      type: 'bar',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409eff' },
          { offset: 1, color: '#79bbff' }
        ])
      }
    }]
  }
  
  hourlyChartInstance.setOption(option)
}

const renderIntensityChart = () => {
  if (!intensityChart.value) return
  
  if (!intensityChartInstance) {
    intensityChartInstance = echarts.init(intensityChart.value)
  }
  
  const data = analysis.intensityDistribution.map(item => ({
    name: item.name + '级',
    value: item.count
  }))
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}次 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [{
      type: 'pie',
      radius: '60%',
      center: ['60%', '50%'],
      data: data,
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      },
      itemStyle: {
        color: function(params) {
          const colors = ['#67c23a', '#95d475', '#e6a23c', '#eebe77', '#f56c6c']
          return colors[params.dataIndex] || '#409eff'
        }
      }
    }]
  }
  
  intensityChartInstance.setOption(option)
}

onMounted(() => {
  loadPatients()
  
  window.addEventListener('resize', () => {
    hourlyChartInstance?.resize()
    intensityChartInstance?.resize()
  })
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

.stats-summary {
  padding: 20px 0;
}

.stat-list {
  max-height: 350px;
  overflow-y: auto;
}

.stat-item {
  margin-bottom: 15px;
}

.stat-item .name {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
  color: #303133;
}

.stat-item .count {
  display: block;
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}
</style>
