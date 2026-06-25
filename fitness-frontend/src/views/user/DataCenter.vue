<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { get } from '../../utils/axios'
import * as echarts from 'echarts/core'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

// 注册必须的组件
echarts.use([
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  BarChart,
  LineChart,
  PieChart,
  CanvasRenderer
])

// 基本统计数据
const basicStats = ref({
  totalTrainings: 0,
  totalDuration: 0,
  avgCompletionRate: 0,
  bodyDataCount: 0,
  dietaryAdviceCount: 0
})

// 最近训练记录
const recentTrainings = ref<any[]>([])
// 身体数据趋势
const bodyDataTrend = ref<any[]>([])
// 训练类型分布
const exerciseTypeDistribution = ref<any[]>([])
// 肌肉群训练分布
const muscleGroupDistribution = ref<any[]>([])
// 健身目标进度
const fitnessGoalProgress = ref({
  hasGoal: false,
  goalType: '',
  progress: 0,
  current: 0,
  target: 0
})

// 加载状态
const loading = ref(true)

// ECharts实例
let recentTrainingsChart: echarts.ECharts | null = null
let bodyDataTrendChart: echarts.ECharts | null = null
let exerciseTypeChart: echarts.ECharts | null = null
let muscleGroupChart: echarts.ECharts | null = null

const userId = ref(localStorage.getItem('userId') || '')

// 获取基本统计数据（从训练记录和身体数据计算）
const loadBasicStats = async () => {
  try {
    if (!userId.value) return
    const trainRes = await get(`/api/training/record/user/${userId.value}`)
    const records = Array.isArray(trainRes.data) ? trainRes.data : []
    const totalDuration = records.reduce((sum: number, r: any) => sum + (r.duration || 0), 0)

    let bodyDataCount = 0
    try {
      const bodyRes = await get(`/api/user/body-data/user/${userId.value}`)
      const bodyData = Array.isArray(bodyRes.data) ? bodyRes.data : []
      bodyDataCount = bodyData.length
    } catch (e) { /* body data may not be available */ }

    basicStats.value = {
      totalTrainings: records.length,
      totalDuration,
      avgCompletionRate: records.length > 0
        ? Math.round(records.reduce((sum: number, r: any) => sum + (r.completionRate || 0), 0) / records.length)
        : 0,
      bodyDataCount,
      dietaryAdviceCount: 0
    }
  } catch (error) {
    console.error('获取基本统计数据失败:', error)
  }
}

// 获取最近训练记录
const loadRecentTrainings = async () => {
  try {
    if (!userId.value) return
    const res = await get(`/api/training/record/user/${userId.value}`)
    const records = Array.isArray(res.data) ? res.data : []
    const last7 = records.slice(-7).map((r: any) => ({
      date: r.recordDate || r.exerciseDate || '',
      duration: r.duration || 0
    }))
    recentTrainings.value = last7.length > 0 ? last7 : []
    if (recentTrainings.value.length > 0) initRecentTrainingsChart()
  } catch (error) {
    console.error('获取最近训练记录失败:', error)
  }
}

// 获取身体数据趋势
const loadBodyDataTrend = async () => {
  try {
    if (!userId.value) return
    const res = await get(`/api/user/body-data/user/${userId.value}`)
    const data = Array.isArray(res.data) ? res.data : []
    bodyDataTrend.value = data.slice(-10).map((d: any) => ({
      date: d.recordDate || d.createTime || '',
      weight: d.weight || 0,
      bodyFatRate: d.bodyFatRate || 0,
      muscleMass: d.muscleMass || 0
    }))
    if (bodyDataTrend.value.length > 0) initBodyDataTrendChart()
  } catch (error) {
    console.error('获取身体数据趋势失败:', error)
  }
}

// 获取训练类型分布
const loadExerciseTypeDistribution = async () => {
  try {
    if (!userId.value) return
    const res = await get(`/api/training/record/user/${userId.value}`)
    const records = Array.isArray(res.data) ? res.data : []
    const typeMap: Record<string, number> = {}
    records.forEach((r: any) => {
      const t = r.exerciseType || r.trainingType || '其他'
      typeMap[t] = (typeMap[t] || 0) + 1
    })
    exerciseTypeDistribution.value = Object.entries(typeMap).map(([type, count]) => ({ type, count }))
    if (exerciseTypeDistribution.value.length > 0) initExerciseTypeChart()
  } catch (error) {
    console.error('获取训练类型分布失败:', error)
  }
}

// 获取肌肉群训练分布
const loadMuscleGroupDistribution = async () => {
  try {
    if (!userId.value) return
    const res = await get(`/api/training/record/user/${userId.value}`)
    const records = Array.isArray(res.data) ? res.data : []
    const groupMap: Record<string, number> = {}
    records.forEach((r: any) => {
      const g = r.muscleGroup || r.targetMuscle || '全身'
      groupMap[g] = (groupMap[g] || 0) + 1
    })
    muscleGroupDistribution.value = Object.entries(groupMap).map(([muscleGroup, count]) => ({ muscleGroup, count }))
    if (muscleGroupDistribution.value.length > 0) initMuscleGroupChart()
  } catch (error) {
    console.error('获取肌肉群训练分布失败:', error)
  }
}

// 获取健身目标进度
const loadFitnessGoalProgress = async () => {
  try {
    if (!userId.value) return
    const res = await get(`/api/fitness-goal/user/${userId.value}/latest`)
    const goal = res.data
    if (goal && goal.goalType) {
      const current = goal.currentValue || goal.currentWeight || 0
      const target = goal.targetValue || goal.targetWeight || 0
      const progress = target > 0 ? Math.min(Math.round((current / target) * 100), 100) : 0
      fitnessGoalProgress.value = {
        hasGoal: true,
        goalType: goal.goalType || '',
        progress,
        current,
        target
      }
    }
  } catch (error) {
    console.error('获取健身目标进度失败:', error)
  }
}

// 初始化最近训练记录图表
const initRecentTrainingsChart = () => {
  if (!recentTrainingsChart) {
    recentTrainingsChart = echarts.init(document.getElementById('recentTrainingsChart')!)
  }

  const dates = recentTrainings.value.map(item => item.date)
  const durations = recentTrainings.value.map(item => item.duration)

  const option = {
    title: {
      text: '最近7天训练时长',
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'normal'
      }
    },
    tooltip: {
      trigger: 'axis',
      formatter: '{b}: {c} 分钟'
    },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: {
      type: 'value',
      name: '训练时长(分钟)'
    },
    series: [
      {
        data: durations,
        type: 'line',
        smooth: true,
        itemStyle: {
          color: '#409eff'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            {
              offset: 0,
              color: 'rgba(64, 158, 255, 0.3)'
            },
            {
              offset: 1,
              color: 'rgba(64, 158, 255, 0.1)'
            }
          ])
        }
      }
    ]
  }

  recentTrainingsChart.setOption(option)
}

// 初始化身体数据趋势图表
const initBodyDataTrendChart = () => {
  if (!bodyDataTrendChart) {
    bodyDataTrendChart = echarts.init(document.getElementById('bodyDataTrendChart')!)
  }

  const dates = bodyDataTrend.value.map(item => item.date)
  const weights = bodyDataTrend.value.map(item => item.weight)
  const bodyFatRates = bodyDataTrend.value.map(item => item.bodyFatRate)
  const muscleMasses = bodyDataTrend.value.map(item => item.muscleMass)

  const option = {
    title: {
      text: '最近30天身体数据变化',
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'normal'
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        crossStyle: {
          color: '#999'
        }
      }
    },
    legend: {
      data: ['体重(kg)', '体脂率(%)', '肌肉量(kg)'],
      bottom: 0
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisPointer: {
        type: 'shadow'
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '体重(kg)',
        min: Math.min(...weights) - 2,
        max: Math.max(...weights) + 2,
        axisLabel: {
          formatter: '{value}'
        }
      },
      {
        type: 'value',
        name: '体脂率(%)',
        min: Math.min(...bodyFatRates) - 2,
        max: Math.max(...bodyFatRates) + 2,
        axisLabel: {
          formatter: '{value}%'
        }
      },
      {
        type: 'value',
        name: '肌肉量(kg)',
        min: Math.min(...muscleMasses) - 2,
        max: Math.max(...muscleMasses) + 2,
        axisLabel: {
          formatter: '{value}'
        }
      }
    ],
    series: [
      {
        name: '体重(kg)',
        type: 'line',
        data: weights,
        itemStyle: {
          color: '#409eff'
        }
      },
      {
        name: '体脂率(%)',
        type: 'line',
        yAxisIndex: 1,
        data: bodyFatRates,
        itemStyle: {
          color: '#f56c6c'
        }
      },
      {
        name: '肌肉量(kg)',
        type: 'line',
        yAxisIndex: 2,
        data: muscleMasses,
        itemStyle: {
          color: '#67c23a'
        }
      }
    ]
  }

  bodyDataTrendChart.setOption(option)
}

// 初始化训练类型分布图表
const initExerciseTypeChart = () => {
  if (!exerciseTypeChart) {
    exerciseTypeChart = echarts.init(document.getElementById('exerciseTypeChart')!)
  }

  const data = exerciseTypeDistribution.value.map(item => ({
    name: item.type,
    value: item.count
  }))

  const option = {
    title: {
      text: '训练类型分布',
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'normal'
      }
    },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} 次 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      data: data.map(item => item.name)
    },
    series: [
      {
        name: '训练类型',
        type: 'pie',
        radius: '50%',
        center: ['60%', '50%'],
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.12)'
          }
        }
      }
    ]
  }

  exerciseTypeChart.setOption(option)
}

// 初始化肌肉群训练分布图表
const initMuscleGroupChart = () => {
  if (!muscleGroupChart) {
    muscleGroupChart = echarts.init(document.getElementById('muscleGroupChart')!)
  }

  const data = muscleGroupDistribution.value.map(item => ({
    name: item.muscleGroup,
    value: item.count
  }))

  const option = {
    title: {
      text: '肌肉群训练分布',
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'normal'
      }
    },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} 次 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      data: data.map(item => item.name)
    },
    series: [
      {
        name: '肌肉群',
        type: 'pie',
        radius: '50%',
        center: ['60%', '50%'],
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.12)'
          }
        }
      }
    ]
  }

  muscleGroupChart.setOption(option)
}

// 页面加载时初始化数据
onMounted(async () => {
  try {
    // 并行加载所有数据
    await Promise.all([
      loadBasicStats(),
      loadRecentTrainings(),
      loadBodyDataTrend(),
      loadExerciseTypeDistribution(),
      loadMuscleGroupDistribution(),
      loadFitnessGoalProgress()
    ])
    loading.value = false
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
    loading.value = false
  }

  // 监听窗口大小变化，调整图表大小
  window.addEventListener('resize', () => {
    recentTrainingsChart?.resize()
    bodyDataTrendChart?.resize()
    exerciseTypeChart?.resize()
    muscleGroupChart?.resize()
  })
})
</script>

<template>
  <div class="data-center">
    <h2>数据中心</h2>
    
    <!-- 基本统计数据卡片 -->
    <div class="stats-cards" style="display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin-bottom: 30px;">
      <el-card shadow="hover">
        <el-statistic title="总训练次数" :value="basicStats.totalTrainings" suffix="次" />
      </el-card>
      <el-card shadow="hover">
        <el-statistic title="总训练时长" :value="basicStats.totalDuration" suffix="分钟" />
      </el-card>
      <el-card shadow="hover">
        <el-statistic title="平均完成率" :value="basicStats.avgCompletionRate" suffix="%" />
      </el-card>
      <el-card shadow="hover">
        <el-statistic title="身体数据记录" :value="basicStats.bodyDataCount" suffix="次" />
      </el-card>
      <el-card shadow="hover">
        <el-statistic title="饮食建议" :value="basicStats.dietaryAdviceCount" suffix="次" />
      </el-card>
    </div>
    
    <!-- 最近训练记录图表 -->
    <el-card shadow="hover" style="margin-bottom: 30px;">
      <div id="recentTrainingsChart" style="width: 100%; height: 400px;"></div>
    </el-card>
    
    <!-- 身体数据趋势图表 -->
    <el-card shadow="hover" style="margin-bottom: 30px;">
      <div id="bodyDataTrendChart" style="width: 100%; height: 400px;"></div>
    </el-card>
    
    <!-- 训练分布图表 -->
    <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(500px, 1fr)); gap: 20px; margin-bottom: 30px;">
      <!-- 训练类型分布 -->
      <el-card shadow="hover">
        <div id="exerciseTypeChart" style="width: 100%; height: 400px;"></div>
      </el-card>
      
      <!-- 肌肉群训练分布 -->
      <el-card shadow="hover">
        <div id="muscleGroupChart" style="width: 100%; height: 400px;"></div>
      </el-card>
    </div>
    
    <!-- 健身目标进度 -->
    <el-card shadow="hover" v-if="fitnessGoalProgress.hasGoal">
      <h3 style="margin-bottom: 20px;">
        健身目标进度
        <el-tag :type="fitnessGoalProgress.goalType === 'WEIGHT_LOSS' ? 'primary' : 'success'" style="margin-left: 10px;">
          {{ fitnessGoalProgress.goalType === 'WEIGHT_LOSS' ? '减重' : '减脂' }}
        </el-tag>
      </h3>
      <el-progress 
        :percentage="fitnessGoalProgress.progress" 
        :status="fitnessGoalProgress.progress === 100 ? 'success' : ''"
        :text-inside="true"
        :stroke-width="20"
        style="margin-bottom: 20px;"
      />
      <div style="display: flex; justify-content: space-between; margin-top: 20px;">
        <div>
          <span style="color: #999;">当前值:</span> 
          <span style="font-size: 20px; font-weight: bold;">
            {{ fitnessGoalProgress.current }}
            {{ fitnessGoalProgress.goalType === 'WEIGHT_LOSS' ? 'kg' : '%' }}
          </span>
        </div>
        <div style="text-align: right;">
          <span style="color: #999;">目标值:</span> 
          <span style="font-size: 20px; font-weight: bold;">
            {{ fitnessGoalProgress.target }}
            {{ fitnessGoalProgress.goalType === 'WEIGHT_LOSS' ? 'kg' : '%' }}
          </span>
        </div>
      </div>
    </el-card>
    
    <el-card shadow="hover" v-else>
      <div style="text-align: center; padding: 50px 0;">
        <el-icon style="font-size: 48px; color: #999;">
          <el-icon-aim />
        </el-icon>
        <p style="margin-top: 20px; color: #999;">您还没有设置健身目标</p>
        <el-button type="primary" style="margin-top: 20px;">
          <router-link to="/user/fitness-goal">去设置</router-link>
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.data-center {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 适配小屏幕 */
@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }
  
  .data-center > div:nth-child(n+3) {
    grid-template-columns: 1fr;
  }
}
</style>
