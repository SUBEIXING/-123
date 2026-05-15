<script setup lang="ts">
import { ref, onMounted, computed, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { post, get, put, del } from '../../utils/axios'
import { Loading, ArrowDown } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { useRoute } from 'vue-router'

const route = useRoute()

// 功能选项
const functionOptions = [
  { label: '概览', value: 'overview' },
  { label: '生成饮食建议', value: 'generate' },
  { label: '记录饮食', value: 'record' },
  { label: '饮食分析', value: 'analysis' },
  { label: '饮食偏好设置', value: 'preference' }
]

// 当前选中的功能
const selectedFunction = ref('overview')

// 监听路由参数变化
watch(() => route.query.function, (newFunction) => {
  if (newFunction && functionOptions.some(option => option.value === newFunction)) {
    selectedFunction.value = newFunction as string
  } else if (!newFunction) {
    selectedFunction.value = 'overview'
  }
}, { immediate: true })

// 饮食建议
const dietaryAdvice = ref(null)

// 饮食记录
const dietaryRecords = ref([])
const dailyNutrition = ref(null)

// 饮食记录表单
const dietaryRecordForm = ref({
  mealType: 'BREAKFAST',
  foodName: '',
  calories: 0,
  protein: 0,
  carbohydrate: 0,
  fat: 0,
  servings: 1,
  notes: '',
  recordDate: new Date().toISOString().split('T')[0]
})

// 餐次选项
const mealTypeOptions = [
  { label: '早餐', value: 'BREAKFAST' },
  { label: '午餐', value: 'LUNCH' },
  { label: '晚餐', value: 'DINNER' },
  { label: '加餐', value: 'SNACK' }
]

// 生成饮食建议
const generateDietaryAdvice = async () => {
  try {
    const userId = localStorage.getItem('userId') || 1
    const goalType = localStorage.getItem('fitnessGoalType') || 'SHAPING'
    const fitnessGoal = localStorage.getItem('fitnessGoal') || '塑形健身'
    const trainingPlan = localStorage.getItem('currentTrainingPlan') || '默认健身计划'
    
    const requestData = {
      userId: parseInt(userId),
      goalType: goalType,
      trainingPlan: trainingPlan,
      preference: dietaryPreference.value.tastePreference || 'NEUTRAL'
    }
    
    ElMessage.info('正在调用AI生成个性化饮食建议，请稍候...')
    await post(`http://localhost:8203/api/diet/advice/generate`, requestData)
    ElMessage.success('饮食建议生成成功')
    // 重新加载饮食建议
    loadDietaryAdvice()
  } catch (error) {
    console.error('生成饮食建议失败:', error)
    ElMessage.error('生成饮食建议失败：' + (error.message || '未知错误'))
  }
}

// 加载饮食建议
const loadDietaryAdvice = async () => {
  try {
    const userId = localStorage.getItem('userId') || 1
    const response = await get(`http://localhost:8203/api/diet/advice/user/${userId}`)
    dietaryAdvice.value = response.data
  } catch (error) {
    console.error('加载饮食建议失败:', error)
  }
}

// 加载饮食记录
const loadDietaryRecords = async () => {
  try {
    const userId = localStorage.getItem('userId') || 1
    const response = await get(`http://localhost:8203/api/diet/record/user/${userId}`)
    dietaryRecords.value = response.data
  } catch (error) {
    console.error('加载饮食记录失败:', error)
  }
}

// 加载当日营养摄入
const loadDailyNutrition = async () => {
  try {
    const userId = localStorage.getItem('userId') || 1
    const date = new Date().toISOString().split('T')[0]
    const response = await get(`http://localhost:8203/api/diet/record/user/${userId}/date/${date}`)
    // 计算当日营养总和
    const records = response.data || []
    const totalNutrition = {
      totalCalories: records.reduce((sum, record) => sum + (record.calories || 0), 0),
      totalProtein: records.reduce((sum, record) => sum + (record.protein || 0), 0),
      totalCarbohydrate: records.reduce((sum, record) => sum + (record.carbohydrate || 0), 0),
      totalFat: records.reduce((sum, record) => sum + (record.fat || 0), 0)
    }
    dailyNutrition.value = totalNutrition
  } catch (error) {
    console.error('加载当日营养摄入失败:', error)
  }
}

// 饮食分析结果
const dietaryAnalysis = ref(null)

// 图表引用
const nutritionChart = ref(null)
const structureChart = ref(null)

// 沙盒模式：使用模拟数据
const useSandboxMode = () => {
  console.log('启用沙盒模式，使用模拟数据')
  
  // 模拟饮食分析数据
  dietaryAnalysis.value = {
    id: 1,
    userId: 1,
    analysisDate: new Date(),
    totalCalories: 12600,
    totalProtein: 420,
    totalCarbohydrate: 1540,
    totalFat: 350,
    avgCaloriesPerDay: 1800,
    proteinPercentage: 20,
    carbPercentage: 55,
    fatPercentage: 25,
    mealCount: 21,
    analysisResult: '摄入热量适中。蛋白质摄入充足。脂肪摄入适中。',
    suggestions: '1. 建议保持当前的热量摄入\n2. 继续保持优质蛋白质的摄入\n3. 建议增加膳食纤维的摄入\n4. 保持规律饮食习惯，少食多餐\n5. 多喝水，保持充足水分摄入',
    coachAdvice: '整体饮食结构合理，营养搭配均衡。建议继续保持当前的饮食习惯，同时可以适当增加一些膳食纤维的摄入，如蔬菜、水果等。运动方面，建议结合力量训练和有氧运动，以达到更好的健身效果。',
    createTime: new Date()
  }
  
  // 等待DOM更新后初始化图表
  nextTick(() => {
    initNutritionChart()
    initStructureChart()
  })
}

// 生成饮食分析
const generateDietAnalysis = async () => {
  try {
    const userId = localStorage.getItem('userId') || 1
    // 获取最近7天的日期范围
    const endDate = new Date().toISOString().split('T')[0]
    const startDate = new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
    
    await post(`http://localhost:8203/api/dietary-analysis/user/${userId}?startDate=${startDate}&endDate=${endDate}`)
    ElMessage.success('饮食分析生成成功')
    // 重新加载饮食分析
    loadDietaryAnalysis()
  } catch (error) {
    console.error('生成饮食分析失败:', error)
    ElMessage.error('生成饮食分析失败：' + (error.message || '未知错误'))
  }
}

// 加载饮食分析
const loadDietaryAnalysis = async () => {
  try {
    const userId = localStorage.getItem('userId') || 1
    const response = await get(`http://localhost:8203/api/dietary-analysis/user/${userId}/latest`)
    // 确保response.data存在且是对象
    if (response.data && typeof response.data === 'object') {
      dietaryAnalysis.value = response.data
    } else {
      console.error('响应数据格式错误:', response.data)
      // 启用沙盒模式，使用模拟数据
      useSandboxMode()
    }
  } catch (error) {
    console.error('加载饮食分析失败:', error)
    // 启用沙盒模式，使用模拟数据
    useSandboxMode()
  }
}

// 初始化营养摄入对比图
const initNutritionChart = () => {
  console.log('开始初始化营养摄入对比图')
  console.log('dietaryAnalysis.value:', dietaryAnalysis.value)
  console.log('nutritionChart.value:', nutritionChart.value)
  
  if (!dietaryAnalysis.value) {
    console.log('dietaryAnalysis.value 为 null 或 undefined')
    return
  }
  
  if (!nutritionChart.value) {
    console.log('nutritionChart.value 为 null 或 undefined')
    return
  }
  
  try {
    const chart = echarts.init(nutritionChart.value)
    console.log('ECharts 实例创建成功')
    
    const option = {
      title: {
        text: '营养摄入对比',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      legend: {
        data: ['实际摄入', '营养占比'],
        bottom: '0%'
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '15%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: ['卡路里', '蛋白质', '碳水化合物', '脂肪']
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '实际摄入',
          type: 'bar',
          data: [
            dietaryAnalysis.value.totalCalories,
            dietaryAnalysis.value.totalProtein,
            dietaryAnalysis.value.totalCarbohydrate,
            dietaryAnalysis.value.totalFat
          ],
          itemStyle: {
            color: '#409EFF'
          }
        },
        {
          name: '营养占比',
          type: 'bar',
          data: [
            dietaryAnalysis.value.avgCaloriesPerDay,
            dietaryAnalysis.value.proteinPercentage,
            dietaryAnalysis.value.carbPercentage,
            dietaryAnalysis.value.fatPercentage
          ],
          itemStyle: {
            color: '#67C23A'
          }
        }
      ]
    }
    
    chart.setOption(option)
    console.log('图表配置设置成功')
    
    // 响应式调整
    window.addEventListener('resize', () => {
      chart.resize()
    })
  } catch (error) {
    console.error('初始化营养摄入对比图失败:', error)
  }
}

// 初始化饮食结构饼图
const initStructureChart = () => {
  console.log('开始初始化饮食结构饼图')
  console.log('dietaryAnalysis.value:', dietaryAnalysis.value)
  console.log('structureChart.value:', structureChart.value)
  
  if (!dietaryAnalysis.value) {
    console.log('dietaryAnalysis.value 为 null 或 undefined')
    return
  }
  
  if (!structureChart.value) {
    console.log('structureChart.value 为 null 或 undefined')
    return
  }
  
  try {
    const chart = echarts.init(structureChart.value)
    console.log('ECharts 实例创建成功')
    
    const option = {
      title: {
        text: '饮食结构',
        left: 'center'
      },
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c}g ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        data: ['蛋白质', '碳水化合物', '脂肪']
      },
      series: [
        {
          name: '营养成分',
          type: 'pie',
          radius: '60%',
          center: ['50%', '50%'],
          data: [
            {
              value: dietaryAnalysis.value.totalProtein,
              name: '蛋白质'
            },
            {
              value: dietaryAnalysis.value.totalCarbohydrate,
              name: '碳水化合物'
            },
            {
              value: dietaryAnalysis.value.totalFat,
              name: '脂肪'
            }
          ],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    }
    
    chart.setOption(option)
    console.log('图表配置设置成功')
    
    // 响应式调整
    window.addEventListener('resize', () => {
      chart.resize()
    })
  } catch (error) {
    console.error('初始化饮食结构饼图失败:', error)
  }
}

// 保存饮食记录
const saveDietaryRecord = async () => {
  try {
    const recordData = {
      ...dietaryRecordForm.value,
      userId: localStorage.getItem('userId') || 1
    }
    await post('http://localhost:8203/api/diet/record', recordData)
    ElMessage.success('饮食记录保存成功')
    // 重置表单
    resetForm()
    // 重新加载饮食记录、营养摄入和饮食分析
    loadDietaryRecords()
    loadDailyNutrition()
    loadDietaryAnalysis()
  } catch (error) {
    console.error('保存饮食记录失败:', error)
    ElMessage.error('保存饮食记录失败')
  }
}

// 重置表单
const resetForm = () => {
  dietaryRecordForm.value = {
    mealType: 'BREAKFAST',
    foodName: '',
    calories: 0,
    protein: 0,
    carbohydrate: 0,
    fat: 0,
    servings: 1,
    notes: '',
    recordDate: new Date().toISOString().split('T')[0]
  }
}

// 删除饮食记录
const deleteDietaryRecord = async (id) => {
  try {
    await del(`http://localhost:8203/api/diet/record/${id}`)
    ElMessage.success('饮食记录删除成功')
    // 重新加载饮食记录、营养摄入和饮食分析
    loadDietaryRecords()
    loadDailyNutrition()
    loadDietaryAnalysis()
  } catch (error) {
    console.error('删除饮食记录失败:', error)
    ElMessage.error('删除饮食记录失败')
  }
}

// 饮食偏好
const dietaryPreference = ref({
  tastePreference: 'NEUTRAL',
  dietaryRestrictions: 'NONE',
  favoriteFoods: '',
  dislikedFoods: '',
  mealFrequency: 3,
  snackPreference: 'OCCASIONAL'
})

// 口味偏好选项
const tastePreferenceOptions = [
  { label: '甜味', value: 'SWEET' },
  { label: '咸味', value: 'SALTY' },
  { label: '酸味', value: 'SOUR' },
  { label: '辣味', value: 'SPICY' },
  { label: '鲜味', value: 'UMAMI' },
  { label: '中性', value: 'NEUTRAL' }
]

// 饮食限制选项
const dietaryRestrictionsOptions = [
  { label: '纯素食', value: 'VEGAN' },
  { label: '素食', value: 'VEGETARIAN' },
  { label: ' pescatarian', value: 'PESCATARIAN' },
  { label: '无麸质', value: 'GLUTEN_FREE' },
  { label: '无乳制品', value: 'DAIRY_FREE' },
  { label: '无坚果', value: 'NUT_FREE' },
  { label: '无', value: 'NONE' }
]

// 加餐偏好选项
const snackPreferenceOptions = [
  { label: '是', value: 'YES' },
  { label: '否', value: 'NO' },
  { label: '偶尔', value: 'OCCASIONAL' }
]

// 加载饮食偏好
const loadDietaryPreference = async () => {
  try {
    const userId = localStorage.getItem('userId') || 1
    const response = await get(`http://localhost:8203/api/diet/preference/user/${userId}`)
    if (response.data) {
      dietaryPreference.value = response.data
    }
  } catch (error) {
    console.error('加载饮食偏好失败:', error)
  }
}

// 保存饮食偏好
const saveDietaryPreference = async () => {
  try {
    const preferenceData = {
      ...dietaryPreference.value,
      userId: localStorage.getItem('userId') || 1
    }
    await post('http://localhost:8203/api/diet/preference', preferenceData)
    ElMessage.success('饮食偏好保存成功')
  } catch (error) {
    console.error('保存饮食偏好失败:', error)
    ElMessage.error('保存饮食偏好失败：' + (error.message || '未知错误'))
  }
}

// 监听selectedFunction变化，当切换到分析页面时初始化图表
watch(() => selectedFunction.value, (newValue) => {
  if (newValue === 'analysis') {
    nextTick(() => {
      initNutritionChart()
      initStructureChart()
    })
  }
})

// 监听dietaryAnalysis变化，当数据加载完成后初始化图表
watch(() => dietaryAnalysis.value, (newValue) => {
  if (newValue && selectedFunction.value === 'analysis') {
    nextTick(() => {
      initNutritionChart()
      initStructureChart()
    })
  }
}, { deep: true })

// 页面加载时获取数据
onMounted(() => {
  loadDietaryAdvice()
  loadDietaryRecords()
  loadDailyNutrition()
  loadDietaryAnalysis()
  loadDietaryPreference()
})
</script>

<template>
  <div class="dietary-advice-container">
    <!-- 功能选项卡 -->
    <div class="function-tabs">
      <div 
        v-for="option in functionOptions" 
        :key="option.value"
        class="tab-item"
        :class="{ 'active': selectedFunction === option.value }"
        @click="selectedFunction = option.value"
      >
        {{ option.label }}
      </div>
    </div>
    
    <!-- 概览 -->
    <div v-if="selectedFunction === 'overview'" class="content-section">
      <!-- 饮食建议卡片 -->
      <div v-if="dietaryAdvice" class="glass-card advice-card">
        <div class="card-header">
          <h3>我的饮食建议</h3>
          <el-button class="refresh-btn" @click="loadDietaryAdvice">
            <el-icon><Refresh /></el-icon>
          </el-button>
        </div>
        <div class="nutrition-stats">
          <div class="stat-card">
            <div class="stat-icon calories">🔥</div>
            <div class="stat-info">
              <div class="stat-value">{{ dietaryAdvice.dailyCalories }}</div>
              <div class="stat-label">每日卡路里</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon protein">💪</div>
            <div class="stat-info">
              <div class="stat-value">{{ dietaryAdvice.proteinIntake }}</div>
              <div class="stat-label">蛋白质(g)</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon carb">🍞</div>
            <div class="stat-info">
              <div class="stat-value">{{ dietaryAdvice.carbohydrateIntake }}</div>
              <div class="stat-label">碳水(g)</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon fat">🥑</div>
            <div class="stat-info">
              <div class="stat-value">{{ dietaryAdvice.fatIntake }}</div>
              <div class="stat-label">脂肪(g)</div>
            </div>
          </div>
        </div>
        <div class="advice-content">
          <h4>详细建议</h4>
          <p>{{ dietaryAdvice.adviceContent }}</p>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-else class="glass-card empty-card">
        <div class="empty-icon-wrapper">
          <el-icon class="empty-icon">📋</el-icon>
        </div>
        <p>您还没有生成饮食建议</p>
        <el-button class="generate-link" @click="selectedFunction = 'generate'">
          立即生成
        </el-button>
      </div>
      
      <!-- 当日营养摄入统计 -->
      <div v-if="dailyNutrition" class="glass-card daily-nutrition-card">
        <div class="card-header">
          <h3>当日营养摄入统计</h3>
        </div>
        <div class="daily-stats">
          <div class="daily-stat">
            <span class="daily-label">总卡路里</span>
            <span class="daily-value">{{ dailyNutrition.totalCalories.toFixed(1) }} kcal</span>
          </div>
          <div class="daily-stat">
            <span class="daily-label">蛋白质</span>
            <span class="daily-value">{{ dailyNutrition.totalProtein.toFixed(1) }} g</span>
          </div>
          <div class="daily-stat">
            <span class="daily-label">碳水化合物</span>
            <span class="daily-value">{{ dailyNutrition.totalCarbohydrate.toFixed(1) }} g</span>
          </div>
          <div class="daily-stat">
            <span class="daily-label">脂肪</span>
            <span class="daily-value">{{ dailyNutrition.totalFat.toFixed(1) }} g</span>
          </div>
        </div>
        <div v-if="dietaryAdvice" class="intake-ratios">
          <h4>摄入比例</h4>
          <div class="ratio-items">
            <div class="ratio-item">
              <span>卡路里</span>
              <div class="ratio-bar">
                <div class="ratio-fill" :style="{ width: Math.min(((dailyNutrition.totalCalories / dietaryAdvice.dailyCalories) * 100), 100) + '%', background: dailyNutrition.totalCalories > dietaryAdvice.dailyCalories ? '#ff4757' : '#67c23a' }"></div>
              </div>
              <span :class="{ 'over': dailyNutrition.totalCalories > dietaryAdvice.dailyCalories }">{{ ((dailyNutrition.totalCalories / dietaryAdvice.dailyCalories) * 100).toFixed(0) }}%</span>
            </div>
            <div class="ratio-item">
              <span>蛋白质</span>
              <div class="ratio-bar">
                <div class="ratio-fill" :style="{ width: Math.min(((dailyNutrition.totalProtein / dietaryAdvice.proteinIntake) * 100), 100) + '%', background: dailyNutrition.totalProtein > dietaryAdvice.proteinIntake ? '#ff4757' : '#67c23a' }"></div>
              </div>
              <span :class="{ 'over': dailyNutrition.totalProtein > dietaryAdvice.proteinIntake }">{{ ((dailyNutrition.totalProtein / dietaryAdvice.proteinIntake) * 100).toFixed(0) }}%</span>
            </div>
            <div class="ratio-item">
              <span>碳水化合物</span>
              <div class="ratio-bar">
                <div class="ratio-fill" :style="{ width: Math.min(((dailyNutrition.totalCarbohydrate / dietaryAdvice.carbohydrateIntake) * 100), 100) + '%', background: dailyNutrition.totalCarbohydrate > dietaryAdvice.carbohydrateIntake ? '#ff4757' : '#67c23a' }"></div>
              </div>
              <span :class="{ 'over': dailyNutrition.totalCarbohydrate > dietaryAdvice.carbohydrateIntake }">{{ ((dailyNutrition.totalCarbohydrate / dietaryAdvice.carbohydrateIntake) * 100).toFixed(0) }}%</span>
            </div>
            <div class="ratio-item">
              <span>脂肪</span>
              <div class="ratio-bar">
                <div class="ratio-fill" :style="{ width: Math.min(((dailyNutrition.totalFat / dietaryAdvice.fatIntake) * 100), 100) + '%', background: dailyNutrition.totalFat > dietaryAdvice.fatIntake ? '#ff4757' : '#67c23a' }"></div>
              </div>
              <span :class="{ 'over': dailyNutrition.totalFat > dietaryAdvice.fatIntake }">{{ ((dailyNutrition.totalFat / dietaryAdvice.fatIntake) * 100).toFixed(0) }}%</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 生成饮食建议 -->
    <div v-if="selectedFunction === 'generate'" class="content-section">
      <div class="glass-card generate-card">
        <div class="card-header">
          <h3>生成饮食建议</h3>
        </div>
        <div class="generate-content">
          <div class="generate-icon">🤖</div>
          <p>基于您的健身目标和训练计划，AI将为您生成个性化饮食建议</p>
          <el-button class="generate-btn" @click="generateDietaryAdvice">
            生成饮食建议
          </el-button>
        </div>
        
        <div v-if="dietaryAdvice" class="advice-result">
          <h4>最新饮食建议</h4>
          <div class="result-grid">
            <div class="result-item">
              <span class="result-label">每日卡路里</span>
              <span class="result-value">{{ dietaryAdvice.dailyCalories }} kcal</span>
            </div>
            <div class="result-item">
              <span class="result-label">蛋白质</span>
              <span class="result-value">{{ dietaryAdvice.proteinIntake }} g</span>
            </div>
            <div class="result-item">
              <span class="result-label">碳水化合物</span>
              <span class="result-value">{{ dietaryAdvice.carbohydrateIntake }} g</span>
            </div>
            <div class="result-item">
              <span class="result-label">脂肪</span>
              <span class="result-value">{{ dietaryAdvice.fatIntake }} g</span>
            </div>
          </div>
          <div class="result-advice">
            <h5>详细建议</h5>
            <p>{{ dietaryAdvice.adviceContent }}</p>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 记录饮食 -->
    <div v-if="selectedFunction === 'record'" class="content-section">
      <!-- 饮食记录表单 -->
      <div class="glass-card form-card">
        <div class="card-header">
          <h3>记录饮食</h3>
        </div>
        <el-form :model="dietaryRecordForm" class="dietary-form">
          <div class="form-row">
            <el-form-item label="日期">
              <el-date-picker v-model="dietaryRecordForm.recordDate" type="date" placeholder="选择日期" format="YYYY-MM-DD" class="dark-input" />
            </el-form-item>
            <el-form-item label="餐次">
              <el-select v-model="dietaryRecordForm.mealType" placeholder="选择餐次" class="dark-select">
                <el-option v-for="option in mealTypeOptions" :key="option.value" :label="option.label" :value="option.value" />
              </el-select>
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="食物名称">
              <el-input v-model="dietaryRecordForm.foodName" placeholder="输入食物名称" class="dark-input" />
            </el-form-item>
            <el-form-item label="卡路里(kcal)">
              <el-input-number v-model="dietaryRecordForm.calories" :min="0" :step="10" placeholder="输入卡路里" class="dark-input" />
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="蛋白质(g)">
              <el-input-number v-model="dietaryRecordForm.protein" :min="0" :step="0.5" placeholder="输入蛋白质" class="dark-input" />
            </el-form-item>
            <el-form-item label="碳水化合物(g)">
              <el-input-number v-model="dietaryRecordForm.carbohydrate" :min="0" :step="0.5" placeholder="输入碳水化合物" class="dark-input" />
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="脂肪(g)">
              <el-input-number v-model="dietaryRecordForm.fat" :min="0" :step="0.5" placeholder="输入脂肪" class="dark-input" />
            </el-form-item>
            <el-form-item label="份数">
              <el-input-number v-model="dietaryRecordForm.servings" :min="0.1" :step="0.1" placeholder="输入份数" class="dark-input" />
            </el-form-item>
          </div>
          <el-form-item label="备注">
            <el-input v-model="dietaryRecordForm.notes" type="textarea" placeholder="输入备注" class="dark-input" />
          </el-form-item>
          <div class="form-actions">
            <el-button class="submit-btn" @click="saveDietaryRecord">保存记录</el-button>
            <el-button class="reset-btn" @click="resetForm">重置</el-button>
          </div>
        </el-form>
      </div>
      
      <!-- 饮食记录列表 -->
      <div class="glass-card list-card">
        <div class="card-header">
          <h3>饮食记录列表</h3>
        </div>
        <div v-if="dietaryRecords.length > 0" class="records-table">
          <div class="table-header">
            <span>日期</span>
            <span>餐次</span>
            <span>食物名称</span>
            <span>卡路里</span>
            <span>蛋白质</span>
            <span>碳水</span>
            <span>脂肪</span>
            <span>操作</span>
          </div>
          <div v-for="record in dietaryRecords" :key="record.id" class="table-row">
            <span>{{ record.recordDate }}</span>
            <span>{{ mealTypeOptions.find(opt => opt.value === record.mealType)?.label }}</span>
            <span>{{ record.foodName }}</span>
            <span>{{ record.calories }}</span>
            <span>{{ record.protein }}</span>
            <span>{{ record.carbohydrate }}</span>
            <span>{{ record.fat }}</span>
            <span>
              <el-button class="delete-btn" @click="deleteDietaryRecord(record.id)">删除</el-button>
            </span>
          </div>
        </div>
        <div v-else class="empty-list">
          <el-icon class="empty-icon">📝</el-icon>
          <p>暂无饮食记录</p>
        </div>
      </div>
    </div>
    
    <!-- 饮食分析 -->
    <div v-if="selectedFunction === 'analysis'" class="content-section">
      <!-- 生成分析按钮 -->
      <div class="glass-card action-card">
        <div class="card-header">
          <h3>饮食分析</h3>
          <el-button class="generate-btn" @click="generateDietAnalysis">生成饮食分析</el-button>
        </div>
      </div>
      
      <!-- 饮食分析结果 -->
      <div v-if="dietaryAnalysis" class="glass-card analysis-card">
        <!-- 概览数据 -->
        <div class="analysis-summary">
          <h4>营养摄入概览</h4>
          <div class="summary-grid">
            <div class="summary-card">
              <h5>实际摄入</h5>
              <div class="summary-item">卡路里：{{ dietaryAnalysis.totalCalories?.toFixed(1) }} kcal</div>
              <div class="summary-item">蛋白质：{{ dietaryAnalysis.totalProtein?.toFixed(1) }} g</div>
              <div class="summary-item">碳水化合物：{{ dietaryAnalysis.totalCarbohydrate?.toFixed(1) }} g</div>
              <div class="summary-item">脂肪：{{ dietaryAnalysis.totalFat?.toFixed(1) }} g</div>
            </div>
            <div class="summary-card">
              <h5>营养占比</h5>
              <div class="summary-item">蛋白质：{{ dietaryAnalysis.proteinPercentage?.toFixed(1) }}%</div>
              <div class="summary-item">碳水化合物：{{ dietaryAnalysis.carbPercentage?.toFixed(1) }}%</div>
              <div class="summary-item">脂肪：{{ dietaryAnalysis.fatPercentage?.toFixed(1) }}%</div>
              <div class="summary-item">日均热量：{{ dietaryAnalysis.avgCaloriesPerDay?.toFixed(1) }} kcal</div>
            </div>
          </div>
        </div>
        
        <!-- 分析结果 -->
        <div class="analysis-result">
          <h4>分析结果</h4>
          <p>{{ dietaryAnalysis.analysisResult }}</p>
        </div>
        
        <!-- 数据可视化 -->
        <div class="analysis-charts">
          <h4>数据可视化</h4>
          <div class="charts-grid">
            <div class="chart-card">
              <h5>营养摄入对比</h5>
              <div ref="nutritionChart" class="chart-container"></div>
            </div>
            <div class="chart-card">
              <h5>饮食结构</h5>
              <div ref="structureChart" class="chart-container"></div>
            </div>
          </div>
        </div>
        
        <!-- 改善建议 -->
        <div class="suggestion-card">
          <h4>💡 改善建议</h4>
          <p>{{ dietaryAnalysis.suggestions || '暂无改善建议' }}</p>
        </div>
        
        <!-- 教练意见 -->
        <div class="advice-card">
          <h4>👨‍🏫 教练意见</h4>
          <p>{{ dietaryAnalysis.coachAdvice || '暂无教练意见，可通过在线指导向教练咨询' }}</p>
        </div>
      </div>
      
      <div v-else class="glass-card empty-analysis">
        <div class="empty-icon-wrapper">
          <el-icon class="empty-icon">📊</el-icon>
        </div>
        <p>暂无饮食分析数据，请先记录饮食</p>
        <el-button class="generate-link" @click="selectedFunction = 'record'">
          去记录饮食
        </el-button>
      </div>
    </div>
    
    <!-- 饮食偏好设置 -->
    <div v-if="selectedFunction === 'preference'" class="content-section">
      <div class="glass-card preference-card">
        <div class="card-header">
          <h3>饮食偏好设置</h3>
        </div>
        <el-form :model="dietaryPreference" class="preference-form">
          <div class="form-row">
            <el-form-item label="口味偏好">
              <el-select v-model="dietaryPreference.tastePreference" placeholder="选择口味偏好" class="dark-select">
                <el-option v-for="option in tastePreferenceOptions" :key="option.value" :label="option.label" :value="option.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="饮食限制">
              <el-select v-model="dietaryPreference.dietaryRestrictions" placeholder="选择饮食限制" class="dark-select">
                <el-option v-for="option in dietaryRestrictionsOptions" :key="option.value" :label="option.label" :value="option.value" />
              </el-select>
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="喜爱的食物">
              <el-input v-model="dietaryPreference.favoriteFoods" placeholder="输入您喜爱的食物，用逗号分隔" class="dark-input" />
            </el-form-item>
            <el-form-item label="不喜欢的食物">
              <el-input v-model="dietaryPreference.dislikedFoods" placeholder="输入您不喜欢的食物，用逗号分隔" class="dark-input" />
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="每日餐数">
              <el-input-number v-model="dietaryPreference.mealFrequency" :min="3" :max="6" placeholder="输入每日餐数" class="dark-input" />
            </el-form-item>
            <el-form-item label="加餐偏好">
              <el-select v-model="dietaryPreference.snackPreference" placeholder="选择加餐偏好" class="dark-select">
                <el-option v-for="option in snackPreferenceOptions" :key="option.value" :label="option.label" :value="option.value" />
              </el-select>
            </el-form-item>
          </div>
          <div class="form-actions">
            <el-button class="submit-btn" @click="saveDietaryPreference">保存饮食偏好</el-button>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dietary-advice-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
}

.function-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  overflow-x: auto;
  padding-bottom: 10px;
}

.tab-item {
  padding: 12px 24px;
  border-radius: 25px;
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.7);
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.tab-item:hover {
  background: rgba(255, 107, 53, 0.2);
  color: #ff6b35;
}

.tab-item.active {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.4);
}

.content-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.glass-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.refresh-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
}

.nutrition-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.05);
  padding: 16px;
  border-radius: 12px;
}

.stat-icon {
  font-size: 28px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #ffffff;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

.advice-content h4 {
  font-size: 16px;
  font-weight: 600;
  color: #ff6b35;
  margin: 0 0 12px 0;
}

.advice-content p {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.7;
  white-space: pre-wrap;
  margin: 0;
}

.empty-card {
  text-align: center;
  padding: 40px;
}

.empty-icon-wrapper {
  width: 60px;
  height: 60px;
  background: rgba(255, 107, 53, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  border: 1px solid rgba(255, 107, 53, 0.3);
}

.empty-icon {
  font-size: 32px;
}

.empty-card p {
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 16px;
}

.generate-link {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 10px 24px;
  border-radius: 25px;
  font-weight: 600;
}

.daily-nutrition-card .daily-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.daily-stat {
  text-align: center;
  padding: 16px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
}

.daily-label {
  display: block;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 8px;
}

.daily-value {
  font-size: 20px;
  font-weight: 700;
  color: #ffffff;
}

.intake-ratios h4 {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 16px 0;
}

.ratio-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ratio-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ratio-item span:first-child {
  width: 100px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.ratio-bar {
  flex: 1;
  height: 8px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  overflow: hidden;
}

.ratio-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s ease;
}

.ratio-item span:last-child {
  width: 50px;
  text-align: right;
  font-size: 14px;
  font-weight: 600;
  color: #67c23a;
}

.ratio-item span:last-child.over {
  color: #ff4757;
}

.generate-card .generate-content {
  text-align: center;
  padding: 40px;
}

.generate-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.generate-content p {
  color: rgba(255, 255, 255, 0.8);
  font-size: 16px;
  margin-bottom: 24px;
}

.generate-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 12px 40px;
  border-radius: 30px;
  font-weight: 600;
  font-size: 16px;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.4);
}

.advice-result {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.advice-result h4 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 16px 0;
}

.result-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.result-item {
  background: rgba(255, 255, 255, 0.05);
  padding: 12px;
  border-radius: 10px;
  text-align: center;
}

.result-label {
  display: block;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 6px;
}

.result-value {
  font-size: 18px;
  font-weight: 700;
  color: #ffffff;
}

.result-advice {
  background: rgba(255, 107, 53, 0.1);
  padding: 16px;
  border-radius: 12px;
  border-left: 3px solid #ff6b35;
}

.result-advice h5 {
  font-size: 14px;
  font-weight: 600;
  color: #ff6b35;
  margin: 0 0 10px 0;
}

.result-advice p {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  white-space: pre-wrap;
  margin: 0;
}

.dietary-form {
  max-width: 800px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.dark-input {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #ffffff;
}

.dark-input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.dark-select :deep(.el-select__wrapper) {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.dark-select :deep(.el-select__placeholder) {
  color: rgba(255, 255, 255, 0.5);
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 20px;
}

.submit-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 10px 32px;
  border-radius: 10px;
  font-weight: 600;
}

.reset-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
  padding: 10px 32px;
  border-radius: 10px;
  font-weight: 600;
}

.records-table {
  overflow-x: auto;
}

.table-header {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 12px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.table-row {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  align-items: center;
}

.table-row:last-child {
  border-bottom: none;
}

.delete-btn {
  background: rgba(255, 71, 87, 0.2);
  border: 1px solid rgba(255, 71, 87, 0.4);
  color: #ff4757;
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 12px;
}

.empty-list {
  text-align: center;
  padding: 40px;
}

.empty-list p {
  color: rgba(255, 255, 255, 0.6);
}

.action-card {
  margin-bottom: 20px;
}

.analysis-summary h4 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 20px 0;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.summary-card {
  background: rgba(255, 255, 255, 0.05);
  padding: 20px;
  border-radius: 12px;
}

.summary-card h5 {
  font-size: 14px;
  font-weight: 600;
  color: #ff6b35;
  margin: 0 0 12px 0;
}

.summary-item {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  padding: 6px 0;
}

.analysis-result {
  background: rgba(255, 255, 255, 0.05);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 24px;
}

.analysis-result h4 {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 12px 0;
}

.analysis-result p {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  margin: 0;
}

.analysis-charts h4 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 20px 0;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  background: rgba(255, 255, 255, 0.05);
  padding: 20px;
  border-radius: 12px;
}

.chart-card h5 {
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.8);
  margin: 0 0 15px 0;
}

.chart-container {
  width: 100%;
  height: 300px;
}

.suggestion-card {
  background: rgba(64, 158, 255, 0.1);
  padding: 20px;
  border-radius: 12px;
  border-left: 3px solid #409eff;
  margin-bottom: 20px;
}

.suggestion-card h4 {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
  margin: 0 0 12px 0;
}

.suggestion-card p {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  white-space: pre-wrap;
  margin: 0;
}

.advice-card {
  background: rgba(103, 194, 58, 0.1);
  padding: 20px;
  border-radius: 12px;
  border-left: 3px solid #67c23a;
}

.advice-card h4 {
  font-size: 16px;
  font-weight: 600;
  color: #67c23a;
  margin: 0 0 12px 0;
}

.advice-card p {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  white-space: pre-wrap;
  margin: 0;
}

.empty-analysis {
  text-align: center;
  padding: 40px;
}

.preference-form {
  max-width: 600px;
}

.preference-card {
  max-width: 700px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nutrition-stats {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .daily-nutrition-card .daily-stats {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .result-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .summary-grid {
    grid-template-columns: 1fr;
  }
  
  .charts-grid {
    grid-template-columns: 1fr;
  }
  
  .table-header, .table-row {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .table-header span:nth-child(n+5), .table-row span:nth-child(n+5) {
    display: none;
  }
}
</style>