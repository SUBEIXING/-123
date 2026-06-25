<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { post, get } from '../../utils/axios'
import { useUserStore } from '../../store'
import * as echarts from 'echarts/core'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  LineChart,
  CanvasRenderer
])

const userStore = useUserStore()

const bodyDataForm = ref({
  height: 175,
  weight: 70,
  age: 25,
  heartRate: 75,
  bodyFatRate: 18,
  muscleMass: 55,
  waistCircumference: 80,
  hipCircumference: 90,
  chestCircumference: 95,
  boneMass: 3.5,
  basalMetabolicRate: 1600
})

const currentBMI = computed(() => {
  const heightInMeters = bodyDataForm.value.height / 100
  const bmi = bodyDataForm.value.weight / (heightInMeters * heightInMeters)
  return bmi.toFixed(1)
})

const bmiCategory = computed(() => {
  const bmi = parseFloat(currentBMI.value)
  if (bmi < 18.5) return '偏瘦'
  if (bmi < 24) return '正常'
  if (bmi < 28) return '超重'
  return '肥胖'
})

const bodyDataList = ref([])
const chartRef = ref(null)
let chartInstance = null
let resizeHandler = null
const showOtherData = ref(false)

const calculateHealthStatus = () => {
  ElMessage.success('健康状态计算完成')
}

const loadBodyData = async () => {
  try {
    const userId = userStore.userId
    if (!userId) {
      console.log('用户未登录，跳过加载身体数据')
      return
    }
    const response = await get(`/api/user/body-data/user/${userId}`, { _t: Date.now() })
    console.log('loadBodyData 原始响应:', JSON.stringify(response))
    console.log('loadBodyData response.data:', JSON.stringify(response?.data))

    const data = Array.isArray(response) ? response : (response?.data || [])
    console.log('loadBodyData 解析后data:', JSON.stringify(data))
    // 后端返回空时不覆盖本地已有数据
    if (Array.isArray(data) && data.length > 0) {
      bodyDataList.value = data
    }
    console.log('loadBodyData bodyDataList.value:', JSON.stringify(bodyDataList.value))

    if (bodyDataList.value.length > 0) {
      nextTick(() => { renderWeightChart() })
      const latestData = [...bodyDataList.value].sort((a, b) => {
        return new Date(b.createTime || 0).getTime() - new Date(a.createTime || 0).getTime()
      })[0]
      if (latestData) {
        bodyDataForm.value = {
          ...bodyDataForm.value,
          height: latestData.height || bodyDataForm.value.height,
          weight: latestData.weight || bodyDataForm.value.weight,
          bodyFatRate: latestData.bodyFatRate || bodyDataForm.value.bodyFatRate,
          muscleMass: latestData.muscleMass || bodyDataForm.value.muscleMass
        }
      }
    }
  } catch (error) {
    console.error('加载身体数据失败:', error)
    bodyDataList.value = []
  }
}

const submitBodyData = async () => {
  console.log('开始提交身体数据')
  try {
    const uid = parseInt(userStore.userId)
    if (!uid) {
      ElMessage.error('请先登录')
      return
    }

    const bodyData = {
      userId: uid,
      weight: Number(bodyDataForm.value.weight),
      height: Number(bodyDataForm.value.height),
      bodyFatRate: Number(bodyDataForm.value.bodyFatRate),
      muscleMass: Number(bodyDataForm.value.muscleMass)
    }

    console.log('提交数据:', bodyData)
    const result = await post('/api/user/body-data', bodyData)
    console.log('提交结果:', result)

    if (result && result.code === 200) {
      ElMessage.success('身体数据提交成功')
      // 直接插入本地列表，不依赖 GET 请求（避免布隆过滤器阻塞）
      const newRecord = {
        id: Date.now(),
        userId: uid,
        weight: Number(bodyDataForm.value.weight),
        height: Number(bodyDataForm.value.height),
        bodyFatRate: Number(bodyDataForm.value.bodyFatRate),
        muscleMass: Number(bodyDataForm.value.muscleMass),
        createTime: new Date().toISOString()
      }
      bodyDataList.value.unshift(newRecord)
      nextTick(() => { renderWeightChart() })
    } else {
      ElMessage.error('提交失败')
    }
  } catch (error) {
    console.error('提交身体数据失败:', error)
    ElMessage.error('提交失败：' + (error.message || '网络错误'))
  }
}

const renderWeightChart = () => {
  if (!chartRef.value) return
  
  if (resizeHandler) {
    window.removeEventListener('resize', resizeHandler)
    resizeHandler = null
  }
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
  
  chartInstance = echarts.init(chartRef.value)
  
  const validData = bodyDataList.value.filter(item => item.createTime)
  const sortedData = [...validData].sort((a, b) => {
    return new Date(a.createTime) - new Date(b.createTime)
  })
  
  if (sortedData.length === 0) {
    chartInstance.setOption({
      title: {
        text: '身体数据变化趋势',
        left: 'center',
        textStyle: { color: '#1A1A2E' }
      },
      grid: {
        left: '1%',
        right: '4%',
        bottom: '15%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: [],
        axisLabel: {
          rotate: 45,
          color: '#aaa'
        },
        axisLine: { lineStyle: { color: '#333' } }
      },
      yAxis: [
        {
          type: 'value',
          name: '体重 (kg)',
          min: 60,
          max: 80,
          position: 'left',
          axisLabel: { color: '#aaa' },
          nameTextStyle: { color: '#aaa' },
          axisLine: { lineStyle: { color: '#333' } },
          splitLine: { lineStyle: { color: '#333' } }
        },
        {
          type: 'value',
          name: '身高 (cm)',
          min: 160,
          max: 190,
          position: 'right',
          axisLabel: { color: '#aaa' },
          nameTextStyle: { color: '#aaa' },
          axisLine: { lineStyle: { color: '#333' } },
          splitLine: { lineStyle: { color: '#333' } }
        }
      ],
      series: [
        {
          name: '体重',
          type: 'line',
          data: [],
          smooth: true,
          symbol: 'circle',
          symbolSize: 8
        },
        {
          name: '身高',
          type: 'line',
          yAxisIndex: 1,
          data: [],
          smooth: true,
          symbol: 'circle',
          symbolSize: 8
        }
      ]
    })
    return
  }
  
  const dates = sortedData.map(item => {
    const date = new Date(item.createTime)
    return `${date.getMonth() + 1}/${date.getDate()}`
  })
  
  const weights = sortedData.map(item => item.weight || 0)
  const heights = sortedData.map(item => item.height || 0)
  
  const option = {
    title: {
      text: '身体数据变化趋势',
      left: 'center',
      textStyle: { color: '#1A1A2E' }
    },
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: 'rgba(0, 0, 0, 0.06)',
      textStyle: { color: '#fff' },
      formatter: function(params) {
        let result = params[0].name + '<br/>';
        params.forEach(param => {
          result += param.marker + ' ' + param.seriesName + ': ' + param.value + ' ' + (param.seriesName === '体重' ? 'kg' : 'cm') + '<br/>';
        });
        return result;
      }
    },
    legend: {
      data: ['体重', '身高'],
      bottom: 10,
      left: 'center',
      textStyle: { color: '#aaa' }
    },
    grid: {
      left: '1%',
      right: '4%',
      bottom: '15%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45,
        color: '#aaa'
      },
      axisLine: { lineStyle: { color: '#333' } }
    },
    yAxis: [
      {
        type: 'value',
        name: '体重 (kg)',
        min: Math.floor(Math.min(...weights) - 5),
        max: Math.ceil(Math.max(...weights) + 5),
        position: 'left',
        axisLabel: { color: '#aaa' },
        nameTextStyle: { color: '#aaa' },
        axisLine: { lineStyle: { color: '#333' } },
        splitLine: { lineStyle: { color: '#333' } }
      },
      {
        type: 'value',
        name: '身高 (cm)',
        min: Math.floor(Math.min(...heights) - 5),
        max: Math.ceil(Math.max(...heights) + 5),
        position: 'right',
        axisLabel: { color: '#aaa' },
        nameTextStyle: { color: '#aaa' },
        axisLine: { lineStyle: { color: '#333' } },
        splitLine: { lineStyle: { color: '#333' } }
      }
    ],
    series: [
      {
        name: '体重',
        data: weights,
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: {
          width: 2,
          color: '#7C6FF7'
        },
        itemStyle: {
          color: '#7C6FF7'
        }
      },
      {
        name: '身高',
        data: heights,
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        yAxisIndex: 1,
        lineStyle: {
          width: 2,
          color: '#00d9a5'
        },
        itemStyle: {
          color: '#00d9a5'
        }
      }
    ]
  }
  
  chartInstance.setOption(option)
  
  resizeHandler = () => {
    if (chartInstance) {
      chartInstance.resize()
    }
  }
  window.addEventListener('resize', resizeHandler)
}

watch(bodyDataList, () => {
  nextTick(() => {
    renderWeightChart()
  })
}, { deep: true })

onMounted(() => {
  loadBodyData()
})

onUnmounted(() => {
  if (resizeHandler) {
    window.removeEventListener('resize', resizeHandler)
    resizeHandler = null
  }
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})
</script>

<template>
  <div class="body-data-page">
    <div class="page-header fade-in-up">
      <h2 class="page-title">身体数据</h2>
      <p class="page-subtitle">记录和追踪您的身体指标变化</p>
    </div>

    <div class="main-content">
      <div class="data-section glass-strong fade-in-up delay-1">
        <div class="input-section">
          <h3 class="section-title">录入身体数据</h3>
          
          <div class="health-form">
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">身高 (cm)</label>
                <el-input-number 
                  v-model="bodyDataForm.height" 
                  :min="100" 
                  :max="250" 
                  :step="0.1"
                  class="custom-input"
                ></el-input-number>
              </div>
              
              <div class="form-group">
                <label class="form-label">体重 (kg)</label>
                <el-input-number 
                  v-model="bodyDataForm.weight" 
                  :min="30" 
                  :max="200" 
                  :step="0.1"
                  class="custom-input"
                ></el-input-number>
              </div>
              
              <div class="form-group">
                <label class="form-label">年龄</label>
                <el-input-number 
                  v-model="bodyDataForm.age" 
                  :min="1" 
                  :max="120" 
                  :step="1"
                  class="custom-input"
                ></el-input-number>
              </div>
            </div>
            
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">心率 (bpm)</label>
                <el-input-number 
                  v-model="bodyDataForm.heartRate" 
                  :min="40" 
                  :max="200" 
                  :step="1"
                  class="custom-input"
                ></el-input-number>
              </div>
            </div>
            
            <div class="form-actions">
              <button class="btn-primary" @click="calculateHealthStatus">
                <i class="el-icon-calculator"></i>
                计算健康状态
              </button>
              <button class="btn-secondary" @click="submitBodyData">
                <i class="el-icon-check"></i>
                提交数据
              </button>
            </div>
          </div>
          
          <div class="other-data" v-if="showOtherData">
            <h4 class="sub-section-title">其他身体数据</h4>
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">体脂率 (%)</label>
                <el-input-number 
                  v-model="bodyDataForm.bodyFatRate" 
                  :min="5" 
                  :max="50" 
                  :step="0.1"
                  class="custom-input"
                ></el-input-number>
              </div>
              
              <div class="form-group">
                <label class="form-label">肌肉量 (kg)</label>
                <el-input-number 
                  v-model="bodyDataForm.muscleMass" 
                  :min="20" 
                  :max="150" 
                  :step="0.1"
                  class="custom-input"
                ></el-input-number>
              </div>
              
              <div class="form-group">
                <label class="form-label">腰围 (cm)</label>
                <el-input-number 
                  v-model="bodyDataForm.waistCircumference" 
                  :min="50" 
                  :max="150" 
                  :step="0.5"
                  class="custom-input"
                ></el-input-number>
              </div>
            </div>
            
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">臀围 (cm)</label>
                <el-input-number 
                  v-model="bodyDataForm.hipCircumference" 
                  :min="60" 
                  :max="160" 
                  :step="0.5"
                  class="custom-input"
                ></el-input-number>
              </div>
              
              <div class="form-group">
                <label class="form-label">胸围 (cm)</label>
                <el-input-number 
                  v-model="bodyDataForm.chestCircumference" 
                  :min="60" 
                  :max="160" 
                  :step="0.5"
                  class="custom-input"
                ></el-input-number>
              </div>
            </div>
            
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">骨量 (kg)</label>
                <el-input-number 
                  v-model="bodyDataForm.boneMass" 
                  :min="1" 
                  :max="10" 
                  :step="0.1"
                  class="custom-input"
                ></el-input-number>
              </div>
              
              <div class="form-group">
                <label class="form-label">基础代谢率 (kcal)</label>
                <el-input-number 
                  v-model="bodyDataForm.basalMetabolicRate" 
                  :min="800" 
                  :max="3000" 
                  :step="50"
                  class="custom-input"
                ></el-input-number>
              </div>
            </div>
          </div>
          
          <button 
            class="toggle-btn"
            @click="showOtherData = !showOtherData"
          >
            {{ showOtherData ? '收起其他数据' : '展开其他数据' }}
            <i :class="showOtherData ? 'el-icon-chevron-up' : 'el-icon-chevron-down'"></i>
          </button>
        </div>
        
        <div class="chart-section">
          <div ref="chartRef" class="chart-container"></div>
          
          <div class="bmi-card">
            <h4 class="bmi-title">健康状态</h4>
            <div class="bmi-value">{{ currentBMI }}</div>
            <div class="bmi-category" :class="bmiCategory.toLowerCase()">{{ bmiCategory }}</div>
            <div class="bmi-formula">
              BMI计算公式：体重(kg) / 身高(m)²
            </div>
          </div>
        </div>
      </div>

      <div class="history-section glass fade-in-up delay-2">
        <h3 class="section-title">历史身体数据</h3>
        <el-table :data="bodyDataList" class="history-table">
          <el-table-column prop="height" label="身高(cm)" width="100"></el-table-column>
          <el-table-column prop="weight" label="体重(kg)" width="100"></el-table-column>
          <el-table-column prop="age" label="年龄" width="80"></el-table-column>
          <el-table-column prop="heartRate" label="心率(bpm)" width="100"></el-table-column>
          <el-table-column prop="bodyFatRate" label="体脂率(%)" width="100"></el-table-column>
          <el-table-column prop="muscleMass" label="肌肉量(kg)" width="100"></el-table-column>
          <el-table-column prop="waistCircumference" label="腰围(cm)" width="100"></el-table-column>
          <el-table-column prop="hipCircumference" label="臀围(cm)" width="100"></el-table-column>
          <el-table-column prop="chestCircumference" label="胸围(cm)" width="100"></el-table-column>
          <el-table-column prop="boneMass" label="骨量(kg)" width="100"></el-table-column>
          <el-table-column prop="basalMetabolicRate" label="基础代谢率(kcal)" width="120"></el-table-column>
          <el-table-column prop="createTime" label="记录时间" min-width="150"></el-table-column>
        </el-table>
        <el-empty v-if="bodyDataList.length === 0" description="暂无身体数据记录"></el-empty>
      </div>
    </div>
  </div>
</template>

<style scoped>
.body-data-page {
  min-height: 100%;
  padding-bottom: 40px;
}

.page-header {
  margin-bottom: 32px;
}

.page-title {
  font-size: 28px;
  font-weight: 800;
  margin: 0 0 8px 0;
}

.page-subtitle {
  color: var(--text-secondary);
  font-size: 14px;
}

.main-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.data-section {
  padding: 32px;
  border-radius: 20px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 32px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 20px 0;
  color: var(--text-primary);
}

.sub-section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-secondary);
  margin: 20px 0 16px 0;
}

.input-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.health-form {
  background: var(--background-glass);
  padding: 24px;
  border-radius: 16px;
}

.form-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.form-group {
  flex: 1;
  min-width: 150px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-weight: 600;
  font-size: 13px;
  color: var(--text-secondary);
}

.custom-input {
  background: var(--background-secondary);
  border: 1px solid var(--border-color);
  border-radius: 10px;
}

:deep(.el-input-number__wrapper) {
  background: transparent !important;
  border: 1px solid var(--border-color);
  border-radius: 10px;
}

:deep(.el-input-number__input) {
  color: var(--text-primary);
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 20px;
  justify-content: flex-start;
}

.btn-primary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: var(--gradient-primary);
  border: none;
  border-radius: 10px;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: var(--shadow-glow);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 0 25px rgba(124, 111, 247, 0.5);
}

.btn-secondary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: transparent;
  border: 2px solid var(--primary-color);
  border-radius: 10px;
  color: var(--primary-color);
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-secondary:hover {
  background: var(--primary-color);
  color: white;
  transform: translateY(-2px);
}

.other-data {
  background: var(--background-glass);
  padding: 20px;
  border-radius: 16px;
  border-left: 3px solid var(--primary-color);
}

.toggle-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 0;
  background: transparent;
  border: none;
  color: var(--primary-color);
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.toggle-btn:hover {
  color: var(--hover-color);
  transform: translateX(4px);
}

.chart-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.chart-container {
  width: 100%;
  height: 350px;
  background: var(--background-glass);
  border-radius: 16px;
  padding: 20px;
}

.bmi-card {
  background: var(--gradient-primary);
  color: white;
  padding: 24px;
  border-radius: 16px;
  text-align: center;
  box-shadow: var(--shadow-glow);
}

.bmi-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  opacity: 0.9;
}

.bmi-value {
  font-size: 42px;
  font-weight: 800;
  margin-bottom: 8px;
}

.bmi-category {
  font-size: 18px;
  margin-bottom: 16px;
  font-weight: 600;
}

.bmi-category.normal {
  color: rgba(255, 255, 255, 0.9);
}

.bmi-category.偏瘦,
.bmi-category.超重 {
  color: rgba(255, 217, 100, 0.9);
}

.bmi-category.肥胖 {
  color: rgba(255, 71, 87, 0.9);
}

.bmi-formula {
  font-size: 12px;
  opacity: 0.8;
}

.history-section {
  padding: 24px;
  border-radius: 20px;
}

.history-table {
  margin-top: 16px;
}

:deep(.history-table .el-table__body-wrapper),
:deep(.history-table .el-table__header-wrapper) {
  overflow-x: auto;
}

.history-section {
  overflow: hidden;
}

:deep(.el-table) {
  background: transparent;
}

:deep(.el-table__header-wrapper) {
  background: rgba(124, 111, 247, 0.1);
}

:deep(.el-table th) {
  color: var(--primary-color);
  font-weight: 600;
  background: transparent;
}

:deep(.el-table td) {
  color: var(--text-secondary);
  border-bottom: 1px solid var(--border-color);
}

:deep(.el-table tr:hover) {
  background: rgba(124, 111, 247, 0.05);
}

:deep(.el-empty__description) { color: #9CA3AF; }
:deep(.el-empty__image) { opacity: 0.6; }

:deep(.el-empty) {
  color: var(--text-muted);
}

@media (max-width: 768px) {
  .data-section {
    grid-template-columns: 1fr;
    padding: 20px;
  }
  
  .form-row {
    flex-direction: column;
  }
  
  .form-group {
    min-width: 100%;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .btn-primary,
  .btn-secondary {
    width: 100%;
    justify-content: center;
  }
  
  .chart-container {
    height: 280px;
  }
}
</style>
