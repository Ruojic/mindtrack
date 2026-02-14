<template>
  <div class="analysis-page page-container">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">统计分析</h1>
        <p class="page-subtitle">发作记录数据分析</p>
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
          @change="loadAnalysis"
        />
      </div>
    </div>
    
    <div class="analysis-content" v-loading="loading">
      <div class="overview-cards">
        <div class="overview-card">
          <div class="overview-value">{{ analysis.totalCount || 0 }}</div>
          <div class="overview-label">总发作次数</div>
        </div>
        <div class="overview-card">
          <div class="overview-value">{{ analysis.avgIntensity?.toFixed(1) || '-' }}</div>
          <div class="overview-label">平均强度</div>
        </div>
        <div class="overview-card">
          <div class="overview-value">{{ analysis.monthlyCount || 0 }}</div>
          <div class="overview-label">本月发作</div>
        </div>
        <div class="overview-card">
          <div class="overview-value">{{ analysis.weeklyCount || 0 }}</div>
          <div class="overview-label">本周发作</div>
        </div>
      </div>
      
      <div class="chart-section">
        <div class="chart-card">
          <h3 class="chart-title">发作趋势</h3>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>
      </div>
      
      <div class="chart-section">
        <div class="chart-card">
          <h3 class="chart-title">诱因分布</h3>
          <div ref="triggerChartRef" class="chart-container"></div>
        </div>
        
        <div class="chart-card">
          <h3 class="chart-title">情绪分布</h3>
          <div ref="emotionChartRef" class="chart-container"></div>
        </div>
      </div>
      
      <div class="chart-section">
        <div class="chart-card full-width">
          <h3 class="chart-title">行为表现分布</h3>
          <div ref="behaviorChartRef" class="chart-container"></div>
        </div>
      </div>
      
      <div class="chart-section">
        <div class="chart-card">
          <h3 class="chart-title">强度分布</h3>
          <div ref="intensityChartRef" class="chart-container"></div>
        </div>
        
        <div class="chart-card">
          <h3 class="chart-title">持续时间分布</h3>
          <div ref="durationChartRef" class="chart-container"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { getPatients, getAnalysis } from '../api'
import * as echarts from 'echarts'

const loading = ref(false)
const patients = ref([])
const currentPatientId = ref(null)
const dateRange = ref(null)
const analysis = ref({})

const trendChartRef = ref(null)
const triggerChartRef = ref(null)
const emotionChartRef = ref(null)
const behaviorChartRef = ref(null)
const intensityChartRef = ref(null)
const durationChartRef = ref(null)

let trendChart = null
let triggerChart = null
let emotionChart = null
let behaviorChart = null
let intensityChart = null
let durationChart = null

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
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    analysis.value = await getAnalysis(currentPatientId.value, params)
    
    await nextTick()
    renderCharts()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handlePatientChange = () => {
  localStorage.setItem('currentPatientId', currentPatientId.value)
  loadAnalysis()
}

const renderCharts = () => {
  renderTrendChart()
  renderTriggerChart()
  renderEmotionChart()
  renderBehaviorChart()
  renderIntensityChart()
  renderDurationChart()
}

const renderTrendChart = () => {
  if (!trendChartRef.value) return
  
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  
  const data = analysis.value.trend || []
  
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(d => d.date),
      axisLine: { lineStyle: { color: '#e0e0e0' } },
      axisLabel: { color: '#666' }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#666' },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    series: [{
      type: 'line',
      data: data.map(d => d.count),
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { color: '#1890ff', width: 2 },
      itemStyle: { color: '#1890ff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
          { offset: 1, color: 'rgba(24, 144, 255, 0.05)' }
        ])
      }
    }]
  })
}

const renderTriggerChart = () => {
  if (!triggerChartRef.value) return
  
  if (!triggerChart) {
    triggerChart = echarts.init(triggerChartRef.value)
  }
  
  const data = analysis.value.triggerStats || []
  
  triggerChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}次 ({d}%)' },
    legend: { bottom: 0, left: 'center', itemWidth: 10, itemHeight: 10 },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: data.map((d, i) => ({
        name: d.name,
        value: d.count,
        itemStyle: { color: getColor(i, 'trigger') }
      }))
    }]
  })
}

const renderEmotionChart = () => {
  if (!emotionChartRef.value) return
  
  if (!emotionChart) {
    emotionChart = echarts.init(emotionChartRef.value)
  }
  
  const data = analysis.value.emotionStats || []
  
  emotionChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}次 ({d}%)' },
    legend: { bottom: 0, left: 'center', itemWidth: 10, itemHeight: 10 },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: data.map((d, i) => ({
        name: d.name,
        value: d.count,
        itemStyle: { color: getColor(i, 'emotion') }
      }))
    }]
  })
}

const renderBehaviorChart = () => {
  if (!behaviorChartRef.value) return
  
  if (!behaviorChart) {
    behaviorChart = echarts.init(behaviorChartRef.value)
  }
  
  const data = analysis.value.behaviorStats || []
  
  behaviorChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(d => d.name),
      axisLine: { lineStyle: { color: '#e0e0e0' } },
      axisLabel: { color: '#666', rotate: data.length > 6 ? 30 : 0 }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#666' },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    series: [{
      type: 'bar',
      data: data.map((d, i) => ({
        value: d.count,
        itemStyle: { color: getColor(i, 'behavior'), borderRadius: [4, 4, 0, 0] }
      })),
      barWidth: '50%'
    }]
  })
}

const renderIntensityChart = () => {
  if (!intensityChartRef.value) return
  
  if (!intensityChart) {
    intensityChart = echarts.init(intensityChartRef.value)
  }
  
  const data = analysis.value.intensityDistribution || []
  
  intensityChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1级', '2级', '3级', '4级', '5级'],
      axisLine: { lineStyle: { color: '#e0e0e0' } },
      axisLabel: { color: '#666' }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#666' },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    series: [{
      type: 'bar',
      data: data.map((d, i) => ({
        value: d.count,
        itemStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: getIntensityColor(i + 1) },
            { offset: 1, color: getIntensityColor(i + 1, 0.6) }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      })),
      barWidth: '40%'
    }]
  })
}

const renderDurationChart = () => {
  if (!durationChartRef.value) return
  
  if (!durationChart) {
    durationChart = echarts.init(durationChartRef.value)
  }
  
  const data = analysis.value.durationDistribution || []
  
  durationChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}次 ({d}%)' },
    legend: { bottom: 0, left: 'center', itemWidth: 10, itemHeight: 10 },
    series: [{
      type: 'pie',
      radius: '60%',
      center: ['50%', '45%'],
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      data: data.map((d, i) => ({
        name: d.name,
        value: d.count,
        itemStyle: { color: getColor(i, 'duration') }
      }))
    }]
  })
}

const getColor = (index, type) => {
  const colors = {
    trigger: ['#ff4d4f', '#ff7a45', '#ffa940', '#ffc53d', '#ffec3d', '#bae637', '#73d13d'],
    emotion: ['#faad14', '#fa8c16', '#fa541c', '#eb2f96', '#f759ab', '#722ed1', '#13c2c2'],
    behavior: ['#1890ff', '#2f54eb', '#597ef7', '#85a5ff', '#adc6ff', '#722ed1', '#9254de'],
    duration: ['#1890ff', '#52c41a', '#faad14', '#eb2f96', '#722ed1']
  }
  const palette = colors[type] || colors.trigger
  return palette[index % palette.length]
}

const getIntensityColor = (level, opacity = 1) => {
  const colors = [
    `rgba(82, 196, 26, ${opacity})`,
    `rgba(135, 208, 104, ${opacity})`,
    `rgba(250, 173, 20, ${opacity})`,
    `rgba(255, 109, 53, ${opacity})`,
    `rgba(255, 77, 79, ${opacity})`
  ]
  return colors[level - 1] || colors[2]
}

const handleResize = () => {
  trendChart?.resize()
  triggerChart?.resize()
  emotionChart?.resize()
  behaviorChart?.resize()
  intensityChart?.resize()
  durationChart?.resize()
}

onMounted(() => {
  loadPatients()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  triggerChart?.dispose()
  emotionChart?.dispose()
  behaviorChart?.dispose()
  intensityChart?.dispose()
  durationChart?.dispose()
})
</script>

<style scoped>
.analysis-page {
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

.overview-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
}

@media (max-width: 768px) {
  .overview-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

.overview-card {
  background: var(--bg-container);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-secondary);
  padding: var(--spacing-lg);
  text-align: center;
}

.overview-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
  line-height: 1.2;
}

.overview-label {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin-top: var(--spacing-xs);
}

.chart-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-md);
}

@media (max-width: 768px) {
  .chart-section {
    grid-template-columns: 1fr;
  }
}

.chart-card {
  background: var(--bg-container);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-secondary);
  padding: var(--spacing-lg);
}

.chart-card.full-width {
  grid-column: 1 / -1;
}

.chart-title {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
}

.chart-container {
  height: 280px;
}

@media (max-width: 768px) {
  .chart-container {
    height: 240px;
  }
}
</style>
