<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { post, get, put } from '../../utils/axios'
import { useUserStore } from '../../store'

const userStore = useUserStore()

const goalTypeOptions = [
  { label: '减肥', value: 'WEIGHT_LOSS' },
  { label: '增肌', value: 'MUSCLE_GAIN' },
  { label: '塑形', value: 'SHAPING' }
]

const isLoaded = ref(false)

const fitnessGoalForm = ref({
  goalType: 'WEIGHT_LOSS',
  targetWeight: 65,
  targetBodyFatRate: 15,
  startDate: new Date().toISOString().split('T')[0],
  endDate: new Date(new Date().setMonth(new Date().getMonth() + 3)).toISOString().split('T')[0]
})

const goalProgress = ref({
  hasGoal: false,
  progress: 0,
  current: 0,
  target: 0,
  goalType: '',
  daysRemaining: 0,
  startDate: '',
  endDate: ''
})

const progressItems = computed(() => {
  return [
    { label: '目标类型', value: goalTypeText.value },
    { label: '当前值', value: `${goalProgress.value.current.toFixed(1)}${goalProgress.value.goalType === 'WEIGHT_LOSS' ? ' kg' : '%'}` },
    { label: '目标值', value: `${goalProgress.value.target.toFixed(1)}${goalProgress.value.goalType === 'WEIGHT_LOSS' ? ' kg' : '%'}` },
    { label: '剩余天数', value: `${goalProgress.value.daysRemaining} 天` }
  ]
})

const suggestions = ref([
  { icon: '💡', title: '设置合理的目标', content: '建议每周减重0.5-1kg，或增肌0.25-0.5kg，避免过度追求速度。' },
  { icon: '📏', title: '定期测量', content: '建议每周测量一次身体数据，及时调整目标和训练计划。' },
  { icon: '🏋️', title: '结合训练', content: '根据目标类型选择合适的训练计划，如减肥选择有氧运动，增肌选择力量训练。' },
  { icon: '🍎', title: '饮食配合', content: '合理控制饮食，确保摄入足够的营养，支持训练和目标达成。' },
  { icon: '⏰', title: '保持耐心', content: '健身是一个长期过程，坚持训练和健康的生活方式是成功的关键。' }
])

const goalTypeText = computed(() => {
  const option = goalTypeOptions.find(opt => opt.value === goalProgress.value.goalType)
  return option ? option.label : ''
})

const progressColor = computed(() => {
  const progress = goalProgress.value.progress
  if (progress >= 90) return '#00d9a5'
  if (progress >= 60) return '#ffd93d'
  return '#ff6b35'
})

const loadFitnessGoal = async () => {
  try {
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    const response = await get(`/api/user/fitness-goal/user/${userId}/latest`)
    const data = response
    if (data) {
      fitnessGoalForm.value = {
        ...data,
        startDate: data.startDate ? data.startDate.split('T')[0] : '',
        endDate: data.endDate ? data.endDate.split('T')[0] : ''
      }
    }
  } catch (error) {
    console.error('加载健身目标失败:', error)
  }
}

const loadGoalProgress = async () => {
  try {
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    const response = await get(`/api/user/fitness-goal/user/${userId}/latest`)
    const data = response
    if (data) {
      goalProgress.value = {
        hasGoal: true,
        progress: 30,
        current: 70,
        target: data.targetWeight || 65,
        goalType: data.goalType || 'WEIGHT_LOSS',
        daysRemaining: 60,
        startDate: data.startDate || '',
        endDate: data.endDate || ''
      }
    }
  } catch (error) {
    console.error('加载目标进度失败:', error)
  }
}

const saveFitnessGoal = async () => {
  try {
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    
    const formatDate = (dateStr: string) => {
      if (!dateStr) return null
      const date = new Date(dateStr)
      return date.toISOString()
    }
    
    const goalData = {
      ...fitnessGoalForm.value,
      userId: parseInt(userId),
      startDate: formatDate(fitnessGoalForm.value.startDate),
      endDate: formatDate(fitnessGoalForm.value.endDate)
    }
    
    const existingGoalResponse = await get(`/api/user/fitness-goal/user/${userId}/latest`)
    const existingGoal = existingGoalResponse
    let response
    if (existingGoal) {
      goalData.id = existingGoal.id
      response = await put('/api/user/fitness-goal', goalData)
    } else {
      response = await post('/api/user/fitness-goal', goalData)
    }
    
    ElMessage.success('健身目标保存成功')
    await loadGoalProgress()
    await loadFitnessGoal()
  } catch (error) {
    console.error('保存健身目标失败:', error)
    ElMessage.error('保存健身目标失败: ' + (error.response?.data || error.message))
  }
}

onMounted(() => {
  loadFitnessGoal()
  loadGoalProgress()
  setTimeout(() => {
    isLoaded.value = true
  }, 100)
})
</script>

<template>
  <div class="fitness-goal-page">
    <div class="page-header fade-in-up">
      <h2 class="page-title">健身目标</h2>
      <p class="page-subtitle">设定并追踪您的健身目标</p>
    </div>

    <div class="goal-content">
      <div v-if="goalProgress.hasGoal" class="progress-card glass-strong fade-in-up delay-1">
        <div class="card-header">
          <h3 class="section-title">目标进度</h3>
          <div class="progress-ring">
            <svg class="progress-svg" viewBox="0 0 100 100">
              <circle
                class="progress-bg"
                cx="50"
                cy="50"
                r="45"
              />
              <circle
                class="progress-bar"
                cx="50"
                cy="50"
                r="45"
                :style="{
                  stroke: progressColor,
                  strokeDasharray: `${goalProgress.progress * 2.83} 283`,
                  transition: 'stroke-dasharray 1.5s ease-out'
                }"
              />
              <text class="progress-text" x="50" y="50">{{ goalProgress.progress }}%</text>
            </svg>
          </div>
        </div>
        
        <div class="progress-info">
          <div 
            v-for="(item, index) in progressItems" 
            :key="index" 
            class="progress-item"
            :style="{ animationDelay: `${index * 0.1}s` }"
          >
            <span class="progress-label">{{ item.label }}</span>
            <span class="progress-value">{{ item.value }}</span>
          </div>
        </div>
      </div>

      <div class="goal-card glass fade-in-up delay-2">
        <h3 class="section-title">设置健身目标</h3>
        <div class="goal-form">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">目标类型</label>
              <el-select 
                v-model="fitnessGoalForm.goalType" 
                placeholder="请选择目标类型" 
                class="custom-select"
              >
                <el-option
                  v-for="option in goalTypeOptions"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                ></el-option>
              </el-select>
            </div>
            
            <div class="form-group">
              <label class="form-label">目标体重 (kg)</label>
              <el-input-number 
                v-model="fitnessGoalForm.targetWeight" 
                :min="30" 
                :max="200" 
                :step="0.1" 
                class="custom-input"
              ></el-input-number>
            </div>
            
            <div class="form-group">
              <label class="form-label">目标体脂率 (%)</label>
              <el-input-number 
                v-model="fitnessGoalForm.targetBodyFatRate" 
                :min="5" 
                :max="50" 
                :step="0.1" 
                class="custom-input"
              ></el-input-number>
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">开始日期</label>
              <el-date-picker
                v-model="fitnessGoalForm.startDate"
                type="date"
                placeholder="选择开始日期"
                format="YYYY-MM-DD"
                class="custom-date"
              ></el-date-picker>
            </div>
            
            <div class="form-group">
              <label class="form-label">结束日期</label>
              <el-date-picker
                v-model="fitnessGoalForm.endDate"
                type="date"
                placeholder="选择结束日期"
                format="YYYY-MM-DD"
                class="custom-date"
              ></el-date-picker>
            </div>
          </div>
          
          <div class="form-actions">
            <button class="btn-primary" @click="saveFitnessGoal">
              <i class="el-icon-save"></i>
              保存目标
            </button>
          </div>
        </div>
      </div>

      <div class="suggestion-card glass fade-in-up delay-3">
        <h3 class="section-title">目标建议</h3>
        <div class="suggestion-grid">
          <div 
            v-for="(suggestion, index) in suggestions" 
            :key="index" 
            class="suggestion-item"
            :style="{ animationDelay: `${index * 0.15}s` }"
          >
            <div class="suggestion-icon">{{ suggestion.icon }}</div>
            <div class="suggestion-content">
              <h4 class="suggestion-title">{{ suggestion.title }}</h4>
              <p class="suggestion-desc">{{ suggestion.content }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.fitness-goal-page {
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

.goal-content {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
}

.progress-card {
  padding: 32px;
  border-radius: 20px;
  grid-column: 1 / -1;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.progress-ring {
  width: 120px;
  height: 120px;
}

.progress-svg {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.progress-bg {
  fill: none;
  stroke: rgba(255, 255, 255, 0.1);
  stroke-width: 8;
}

.progress-bar {
  fill: none;
  stroke-width: 8;
  stroke-linecap: round;
  filter: drop-shadow(0 0 8px currentColor);
}

.progress-text {
  fill: var(--text-primary);
  font-size: 18px;
  font-weight: 700;
  text-anchor: middle;
  dominant-baseline: middle;
  transform: rotate(90deg);
}

.progress-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 16px;
}

.progress-item {
  display: flex;
  justify-content: space-between;
  padding: 16px;
  background: var(--background-glass);
  border-radius: 12px;
  animation: slideInUp 0.6s ease-out forwards;
  opacity: 0;
}

.progress-label {
  color: var(--text-secondary);
  font-weight: 500;
}

.progress-value {
  color: var(--text-primary);
  font-weight: 700;
}

.goal-card {
  padding: 24px;
  border-radius: 20px;
}

.goal-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.form-group {
  flex: 1;
  min-width: 200px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-weight: 600;
  font-size: 13px;
  color: var(--text-secondary);
}

.custom-select,
.custom-input,
.custom-date {
  background: var(--background-glass);
  border: 1px solid var(--border-color);
  border-radius: 10px;
}

:deep(.el-select__wrapper),
:deep(.el-input-number__wrapper),
:deep(.el-date-editor) {
  background: transparent !important;
  border: 1px solid var(--border-color);
  border-radius: 10px;
}

:deep(.el-select-dropdown) {
  background: var(--background-secondary);
  border: 1px solid var(--border-color);
}

:deep(.el-picker-panel) {
  background: var(--background-secondary);
  border: 1px solid var(--border-color);
}

.form-actions {
  display: flex;
  justify-content: flex-start;
}

.btn-primary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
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
  box-shadow: 0 0 25px rgba(255, 107, 53, 0.5);
}

.suggestion-card {
  padding: 24px;
  border-radius: 20px;
  grid-column: 1 / -1;
}

.suggestion-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 16px;
}

.suggestion-item {
  display: flex;
  gap: 16px;
  padding: 20px;
  background: var(--background-glass);
  border-radius: 12px;
  animation: slideInUp 0.6s ease-out forwards;
  opacity: 0;
  transition: all 0.3s ease;
}

.suggestion-item:hover {
  background: rgba(255, 107, 53, 0.1);
  transform: translateY(-4px);
}

.suggestion-icon {
  font-size: 28px;
  flex-shrink: 0;
}

.suggestion-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.suggestion-title {
  font-size: 15px;
  font-weight: 600;
  margin: 0;
  color: var(--text-primary);
}

.suggestion-desc {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0;
  line-height: 1.5;
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .goal-content {
    grid-template-columns: 1fr;
  }
  
  .card-header {
    flex-direction: column;
    align-items: center;
    gap: 16px;
  }
  
  .progress-info {
    grid-template-columns: 1fr;
  }
  
  .form-row {
    flex-direction: column;
  }
  
  .form-group {
    min-width: 100%;
  }
  
  .suggestion-grid {
    grid-template-columns: 1fr;
  }
}
</style>
