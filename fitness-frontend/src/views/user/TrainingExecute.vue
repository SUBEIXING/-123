<script setup lang="ts">
import { ref, onMounted, onUnmounted, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../../utils/axios'
import { Play, Pause, Refresh, Plus, Check, Timer, Calories, Award, List } from '@element-plus/icons-vue'
import { useUserStore } from '../../store'

// 初始化userStore
const userStore = useUserStore()

// 页面加载时检查用户信息
onMounted(async () => {
  // 检查userStore是否有用户信息
  if (!userStore.userInfo) {
    try {
      // 调用获取当前用户信息接口
      const response = await get('/api/user/auth/current-user')
      const userInfo = response.data
      if (userInfo) {
        userStore.setUserInfo(userInfo)
        userStore.setRole(userInfo.role)
        console.log('获取用户信息成功:', userInfo)
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }
  
  // 从路由参数获取计划ID
  const planId = new URLSearchParams(window.location.search).get('planId')
  if (planId) {
    await loadTrainingPlan(planId)
  }
})

// 训练计划信息
const trainingPlan = ref(null)
const planExercises = ref([])
const planId = ref(null)

// 计时器相关变量
const elapsedSeconds = ref(0)
const isRunning = ref(false)
const timerInterval = ref(null)
const targetDuration = ref(60 * 60) // 默认60分钟

// 动作相关变量
const currentExercises = ref([])
const completedCount = ref(0)
const totalCount = ref(0)

// 添加动作对话框
const addExerciseDialogVisible = ref(false)

// 新动作表单
const newExercise = reactive({
  name: '',
  sets: 3,
  reps: 10,
  weight: 0
})

// 计算训练时长（格式化）
const formattedTime = computed(() => {
  const hours = Math.floor(elapsedSeconds.value / 3600)
  const minutes = Math.floor((elapsedSeconds.value % 3600) / 60)
  const seconds = elapsedSeconds.value % 60
  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
})

// 计算进度百分比
const progressPercentage = computed(() => {
  return Math.min((elapsedSeconds.value / targetDuration.value) * 100, 100)
})

// 计算消耗卡路里
const caloriesBurned = computed(() => {
  // 简单计算：假设每分钟消耗10卡路里
  return Math.round(elapsedSeconds.value / 60 * 10)
})

// 加载训练计划
const loadTrainingPlan = async (id) => {
  try {
    console.log('加载训练计划:', id)
    const response = await get(`/api/training/plan/${id}/with-details`)
    console.log('训练计划详情:', response)
    
    trainingPlan.value = response.data.plan
    planId.value = id
    
    // 解析训练计划中的动作
    if (response.data.details && response.data.details.length > 0) {
      const exercises = []
      response.data.details.forEach(detail => {
        if (detail.exerciseContent) {
          const lines = detail.exerciseContent.split('\n')
          lines.forEach(line => {
            line = line.trim()
            if (line) {
              // 解析动作信息
              const match = line.match(/(.+?)\s*-\s*(\d+)组\s*x\s*(\d+)次\s*(?:\((\d+)kg\))?/)
              if (match) {
                exercises.push({
                  id: Date.now() + Math.random(),
                  name: match[1].trim(),
                  sets: parseInt(match[2]) || 3,
                  reps: parseInt(match[3]) || 10,
                  weight: parseInt(match[4]) || 0,
                  completed: false
                })
              } else {
                // 简单解析
                exercises.push({
                  id: Date.now() + Math.random(),
                  name: line.replace(/^-\s*/, '').trim(),
                  sets: 3,
                  reps: 10,
                  weight: 0,
                  completed: false
                })
              }
            }
          })
        }
      })
      currentExercises.value = exercises
      totalCount.value = exercises.length
      completedCount.value = 0
    }
  } catch (error) {
    console.error('加载训练计划失败:', error)
    ElMessage.error('加载训练计划失败')
  }
}

// 开始/暂停计时器
const toggleTimer = () => {
  if (isRunning.value) {
    // 暂停
    clearInterval(timerInterval.value)
    isRunning.value = false
  } else {
    // 开始
    timerInterval.value = setInterval(() => {
      elapsedSeconds.value++
      // 每10秒同步一次进度
      if (elapsedSeconds.value % 10 === 0) {
        syncProgress()
      }
    }, 1000)
    isRunning.value = true
  }
}

// 重置计时器
const resetTimer = () => {
  clearInterval(timerInterval.value)
  elapsedSeconds.value = 0
  isRunning.value = false
}

// 添加动作
const addExercise = () => {
  if (!newExercise.name.trim()) {
    ElMessage.warning('请输入动作名称')
    return
  }
  
  const exercise = {
    id: Date.now() + Math.random(),
    name: newExercise.name,
    sets: newExercise.sets,
    reps: newExercise.reps,
    weight: newExercise.weight,
    completed: false
  }
  
  currentExercises.value.push(exercise)
  totalCount.value++
  addExerciseDialogVisible.value = false
  
  // 重置表单
  newExercise.name = ''
  newExercise.sets = 3
  newExercise.reps = 10
  newExercise.weight = 0
  
  // 同步动作到后端
  syncExercise(exercise, 'ADD')
}

// 标记动作完成
const toggleExerciseComplete = (exercise) => {
  exercise.completed = !exercise.completed
  if (exercise.completed) {
    completedCount.value++
  } else {
    completedCount.value--
  }
  
  // 同步动作状态到后端
  syncExercise(exercise, exercise.completed ? 'COMPLETE' : 'UNCOMPLETE')
}

// 同步训练进度到后端
const syncProgress = async () => {
  if (!planId.value) return
  
  try {
    const data = {
      planId: planId.value,
      elapsedSeconds: elapsedSeconds.value,
      completedCount: completedCount.value,
      totalCount: totalCount.value,
      calories: caloriesBurned.value,
      timestamp: new Date().toISOString()
    }
    console.log('同步训练进度:', data)
    await post('/api/training/sync/progress', data)
  } catch (error) {
    console.error('同步训练进度失败:', error)
  }
}

// 同步动作更新到后端
const syncExercise = async (exercise, action) => {
  if (!planId.value) return
  
  try {
    const data = {
      planId: planId.value,
      exerciseId: exercise.id,
      action: action,
      timestamp: new Date().toISOString(),
      elapsedSeconds: elapsedSeconds.value
    }
    console.log('同步动作更新:', data)
    await post('/api/training/sync/exercise', data)
  } catch (error) {
    console.error('同步动作更新失败:', error)
  }
}

// 结束训练
const endTraining = async () => {
  try {
    await ElMessageBox.confirm('确定要结束训练吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 停止计时器
    clearInterval(timerInterval.value)
    isRunning.value = false
    
    // 最后一次同步进度
    await syncProgress()
    
    // 跳转到训练记录页面
    window.location.href = '/#/user/TrainingRecord'
    
    ElMessage.success('训练结束，数据已保存')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('结束训练失败:', error)
      ElMessage.error('结束训练失败')
    }
  }
}

// 组件卸载时清除计时器
onUnmounted(() => {
  if (timerInterval.value) {
    clearInterval(timerInterval.value)
  }
})
</script>

<template>
  <div class="training-execute-container">
    <div class="page-header">
      <h2 class="page-title">训练执行</h2>
      <el-button class="end-btn" @click="endTraining">结束训练</el-button>
    </div>
    
    <!-- 训练计时器 -->
    <div class="glass-card timer-card">
      <div class="timer-container">
        <div class="timer-display">{{ formattedTime }}</div>
        <div class="timer-controls">
          <el-button class="control-btn" :class="{ 'running': isRunning }" @click="toggleTimer">
            <el-icon v-if="!isRunning"><Play /></el-icon>
            <el-icon v-else><Pause /></el-icon>
            {{ isRunning ? '暂停' : '开始' }}
          </el-button>
          <el-button class="reset-btn" @click="resetTimer">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </div>
        <div class="progress-container">
          <el-progress 
            :percentage="progressPercentage" 
            :format="() => `${Math.floor(elapsedSeconds / 60)} / ${Math.floor(targetDuration / 60)} 分钟`"
            :color="{
              '0%': '#ff6b35',
              '50%': '#ff8c42',
              '100%': '#ffd23f'
            }"
            stroke-width="8"
          />
        </div>
      </div>
    </div>
    
    <!-- 训练摘要 -->
    <div class="glass-card summary-card">
      <div class="summary-grid">
        <div class="summary-item">
          <div class="summary-icon-wrapper">
            <el-icon class="summary-icon"><List /></el-icon>
          </div>
          <div class="summary-content">
            <div class="summary-value">{{ completedCount }}/{{ totalCount }}</div>
            <div class="summary-label">已完成动作</div>
          </div>
        </div>
        <div class="summary-item">
          <div class="summary-icon-wrapper">
            <el-icon class="summary-icon"><Timer /></el-icon>
          </div>
          <div class="summary-content">
            <div class="summary-value">{{ elapsedSeconds }}s</div>
            <div class="summary-label">训练时长</div>
          </div>
        </div>
        <div class="summary-item">
          <div class="summary-icon-wrapper">
            <el-icon class="summary-icon"><Calories /></el-icon>
          </div>
          <div class="summary-content">
            <div class="summary-value">{{ caloriesBurned }}</div>
            <div class="summary-label">消耗卡路里</div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 动作列表 -->
    <div class="glass-card exercises-card">
      <div class="card-header">
        <h3 class="section-title">训练动作</h3>
        <el-button class="add-btn" @click="addExerciseDialogVisible = true">
          <el-icon><Plus /></el-icon> 添加动作
        </el-button>
      </div>
      
      <div v-if="currentExercises.length > 0" class="exercises-list">
        <div 
          v-for="exercise in currentExercises" 
          :key="exercise.id" 
          class="exercise-item" 
          :class="{ 'completed': exercise.completed }"
        >
          <div class="exercise-info">
            <div class="exercise-name">{{ exercise.name }}</div>
            <div class="exercise-details">
              <span>{{ exercise.sets }}组 x {{ exercise.reps }}次</span>
              <span v-if="exercise.weight > 0">({{ exercise.weight }}kg)</span>
            </div>
          </div>
          <el-button 
            class="complete-btn"
            :class="{ 'completed-btn': exercise.completed }"
            size="small" 
            @click="toggleExerciseComplete(exercise)"
          >
            <el-icon v-if="exercise.completed"><Check /></el-icon>
            {{ exercise.completed ? '已完成' : '标记完成' }}
          </el-button>
        </div>
      </div>
      <div v-else class="empty-state">
        <el-icon class="empty-icon"><List /></el-icon>
        <p>暂无训练动作，请添加</p>
      </div>
    </div>
    
    <!-- 添加动作对话框 -->
    <el-dialog
      v-model="addExerciseDialogVisible"
      title="添加训练动作"
      width="500px"
      class="dark-dialog"
    >
      <el-form :model="newExercise" label-width="100px">
        <el-form-item label="动作名称" required>
          <el-input v-model="newExercise.name" placeholder="请输入动作名称"></el-input>
        </el-form-item>
        <el-form-item label="组数">
          <el-input-number v-model="newExercise.sets" :min="1" :max="20" :step="1"></el-input-number>
        </el-form-item>
        <el-form-item label="次数">
          <el-input-number v-model="newExercise.reps" :min="1" :max="100" :step="1"></el-input-number>
        </el-form-item>
        <el-form-item label="重量(kg)">
          <el-input-number v-model="newExercise.weight" :min="0" :max="500" :step="2.5"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addExerciseDialogVisible = false">取消</el-button>
          <el-button class="confirm-btn" @click="addExercise">添加</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.training-execute-container {
  padding: 20px;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
  margin: 0;
  text-shadow: 0 2px 10px rgba(255, 107, 53, 0.3);
}

.end-btn {
  background: linear-gradient(135deg, #ff4757 0%, #ff6b81 100%);
  border: none;
  color: white;
  padding: 10px 24px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.end-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(255, 71, 87, 0.4);
}

.glass-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  margin-bottom: 20px;
  padding: 24px;
  transition: all 0.3s ease;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.glass-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.4);
  border-color: rgba(255, 107, 53, 0.3);
}

.timer-card {
  text-align: center;
}

.timer-display {
  font-size: 56px;
  font-weight: 800;
  background: linear-gradient(135deg, #ff6b35 0%, #ffd23f 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 24px;
  font-family: 'Courier New', monospace;
  text-shadow: none;
}

.timer-controls {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 24px;
}

.control-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 12px 32px;
  border-radius: 10px;
  font-weight: 600;
  font-size: 16px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.3);
}

.control-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(255, 107, 53, 0.5);
}

.control-btn.running {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  box-shadow: 0 4px 15px rgba(103, 194, 58, 0.3);
}

.control-btn.running:hover {
  box-shadow: 0 8px 25px rgba(103, 194, 58, 0.5);
}

.reset-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
  padding: 12px 32px;
  border-radius: 10px;
  font-weight: 600;
  font-size: 16px;
  transition: all 0.3s ease;
}

.reset-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

.progress-container {
  margin-top: 16px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  transition: all 0.3s ease;
}

.summary-item:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 107, 53, 0.2);
}

.summary-icon-wrapper {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.2) 0%, rgba(255, 210, 63, 0.2) 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.summary-icon {
  font-size: 28px;
  color: #ff6b35;
}

.summary-content {
  flex: 1;
}

.summary-value {
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
}

.summary-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.add-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 10px 20px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.4);
}

.exercises-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.exercise-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  transition: all 0.3s ease;
}

.exercise-item:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 107, 53, 0.2);
}

.exercise-item.completed {
  background: rgba(103, 194, 58, 0.1);
  border-color: rgba(103, 194, 58, 0.3);
}

.exercise-info {
  flex: 1;
}

.exercise-name {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 6px;
}

.exercise-details {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.complete-btn {
  background: rgba(255, 107, 53, 0.2);
  border: 1px solid rgba(255, 107, 53, 0.4);
  color: #ff6b35;
  padding: 8px 20px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.complete-btn:hover {
  background: rgba(255, 107, 53, 0.3);
}

.complete-btn.completed-btn {
  background: rgba(103, 194, 58, 0.2);
  border-color: rgba(103, 194, 58, 0.4);
  color: #67c23a;
}

.complete-btn.completed-btn:hover {
  background: rgba(103, 194, 58, 0.3);
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: rgba(255, 255, 255, 0.5);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  margin: 0;
  font-size: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.confirm-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  border-radius: 8px;
}

.confirm-btn:hover {
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.4);
}

/* 深色对话框样式 */
.dark-dialog :deep(.el-dialog) {
  background: rgba(26, 26, 46, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.dark-dialog :deep(.el-dialog__title) {
  color: #ffffff;
}

.dark-dialog :deep(.el-input__inner) {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #ffffff;
}

.dark-dialog :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.5);
}

.dark-dialog :deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.8);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .timer-display {
    font-size: 40px;
  }
  
  .summary-grid {
    grid-template-columns: 1fr;
  }
  
  .exercise-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .exercise-item .complete-btn {
    align-self: flex-end;
  }
  
  .timer-controls {
    flex-direction: column;
    align-items: center;
  }
  
  .control-btn, .reset-btn {
    width: 100%;
    max-width: 200px;
  }
}
</style>