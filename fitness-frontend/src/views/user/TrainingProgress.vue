<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { get } from '../../utils/axios'
import { useUserStore } from '../../store'

const userStore = useUserStore()
const trainingProgress = ref<any>(null)
const trainingRecords = ref<any[]>([])
const loading = ref(false)

const loadTrainingProgress = async () => {
  try {
    loading.value = true
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    const response = await get(`/api/training/progress/user/${userId}`)
    trainingProgress.value = response.data || response
    console.log('训练进度数据:', trainingProgress.value)
  } catch (error: any) {
    console.error('获取训练进度失败:', error)
    trainingProgress.value = null
  } finally {
    loading.value = false
  }
}

const loadTrainingRecords = async () => {
  try {
    loading.value = true
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    const response = await get(`/api/training/record/user/${userId}`)
    trainingRecords.value = (response.data || response || []).slice(0, 10)
  } catch (error: any) {
    console.error('获取训练记录失败:', error)
  } finally {
    loading.value = false
  }
}

const progressPercentage = computed(() => {
  if (!trainingProgress.value) return 0
  return trainingProgress.value.progress || 0
})

const getWeekDay = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekDays[date.getDay()]
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const getIntensityType = (intensity: string) => {
  const types: Record<string, string> = {
    'LOW': '低强度',
    'MEDIUM': '中等强度',
    'HIGH': '高强度'
  }
  return types[intensity] || intensity
}

const getFeelingType = (feeling: string) => {
  const types: Record<string, string> = {
    'EASY': '轻松',
    'MODERATE': '适中',
    'DIFFICULT': '困难'
  }
  return types[feeling] || feeling
}

onMounted(() => {
  loadTrainingProgress()
  loadTrainingRecords()
})
</script>

<template>
  <div class="training-progress-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2 class="page-title">训练进度</h2>
      <el-button class="refresh-btn" @click="loadTrainingProgress" :loading="loading">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>
    
    <!-- 骨架屏 -->
    <div v-if="loading" class="skeleton-container">
      <div class="glass-card skeleton-card">
        <div class="skeleton-header"></div>
        <div class="skeleton-grid">
          <div class="skeleton-item"></div>
          <div class="skeleton-item"></div>
          <div class="skeleton-item"></div>
        </div>
        <div class="skeleton-card"></div>
      </div>
    </div>
    
    <!-- 空状态 -->
    <div v-else-if="!trainingProgress" class="empty-container">
      <div class="glass-card empty-card">
        <div class="empty-icon-wrapper">
          <el-icon class="empty-icon">📊</el-icon>
        </div>
        <p>暂无训练进度数据</p>
        <el-button class="refresh-btn" @click="loadTrainingProgress">
          刷新
        </el-button>
      </div>
    </div>
    
    <!-- 主内容 -->
    <div v-else class="progress-content">
      <!-- 统计卡片 -->
      <div class="stats-grid">
        <!-- 总体进度 -->
        <div class="stat-card progress-card">
          <div class="card-header">
            <h3>总体进度</h3>
            <el-icon class="card-icon">🎯</el-icon>
          </div>
          <div class="progress-circle-wrapper">
            <div class="progress-circle">
              <svg class="circle-svg" viewBox="0 0 100 100">
                <circle class="circle-bg" cx="50" cy="50" r="42" />
                <circle 
                  class="circle-fill" 
                  cx="50" cy="50" r="42" 
                  :style="{ strokeDasharray: `${progressPercentage * 2.64} 264` }"
                />
              </svg>
              <div class="circle-text">
                <div class="circle-value">{{ progressPercentage }}%</div>
              </div>
            </div>
          </div>
          <div class="progress-details">
            <span>已完成 <strong>{{ trainingProgress.completedDays }}</strong> 天</span>
            <span>总计划 <strong>{{ trainingProgress.totalDays }}</strong> 天</span>
          </div>
        </div>
        
        <!-- 连续训练 -->
        <div class="stat-card streak-card">
          <div class="card-header">
            <h3>连续训练</h3>
            <el-icon class="card-icon">🔥</el-icon>
          </div>
          <div class="stat-value-container">
            <div class="stat-value">{{ trainingProgress.consecutiveDays || 0 }}</div>
            <div class="stat-label">连续天数</div>
          </div>
          <div class="streak-bar">
            <div 
              class="streak-fill" 
              :style="{ width: Math.min(((trainingProgress.consecutiveDays || 0) / 30) * 100, 100) + '%' }"
            ></div>
          </div>
          <div class="last-training">
            最近训练: {{ trainingProgress.lastTrainingDate || '暂无' }}
          </div>
        </div>
        
        <!-- 训练统计 -->
        <div class="stat-card stats-card">
          <div class="card-header">
            <h3>训练统计</h3>
            <el-icon class="card-icon">📈</el-icon>
          </div>
          <div class="stat-value-container">
            <div class="stat-value">{{ trainingRecords.length }}</div>
            <div class="stat-label">最近训练次数</div>
          </div>
          <div class="completion-rate">
            <div class="rate-label">完成率</div>
            <div class="rate-value">{{ trainingProgress.completionRate || 0 }}%</div>
          </div>
        </div>
      </div>
      
      <!-- 训练记录表格 -->
      <div class="glass-card records-card">
        <div class="card-header">
          <h3>最近训练记录</h3>
        </div>
        
        <div v-if="trainingRecords.length === 0" class="empty-records">
          <el-icon class="empty-icon">🏃</el-icon>
          <p>暂无训练记录</p>
        </div>
        
        <div v-else class="records-table">
          <div class="table-header">
            <span>日期</span>
            <span>训练类型</span>
            <span>时长(分钟)</span>
            <span>强度</span>
            <span>消耗热量</span>
            <span>训练感受</span>
            <span>备注</span>
          </div>
          <div 
            v-for="record in trainingRecords" 
            :key="record.id" 
            class="table-row"
          >
            <span>{{ formatDate(record.recordDate) }} {{ getWeekDay(record.recordDate) }}</span>
            <span>{{ record.trainingType || '综合训练' }}</span>
            <span>{{ record.duration }}</span>
            <span class="intensity-tag" :class="record.intensity?.toLowerCase()">
              {{ getIntensityType(record.intensity) }}
            </span>
            <span>{{ record.caloriesBurned || 0 }} 千卡</span>
            <span class="feeling-tag">{{ getFeelingType(record.feeling) }}</span>
            <span class="notes">{{ record.notes || '-' }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.training-progress-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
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

.refresh-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
  padding: 10px 20px;
  border-radius: 10px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.refresh-btn:hover {
  background: rgba(255, 255, 255, 0.2);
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

/* 骨架屏 */
.skeleton-container {
  padding: 20px 0;
}

.skeleton-card {
  height: 200px;
  background: linear-gradient(90deg, rgba(255,255,255,0.05) 25%, rgba(255,255,255,0.1) 50%, rgba(255,255,255,0.05) 75%);
  background-size: 200% 100%;
  animation: skeleton 1.5s infinite;
}

.skeleton-header {
  height: 30px;
  width: 200px;
  background: rgba(255,255,255,0.1);
  border-radius: 8px;
  margin-bottom: 20px;
}

.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.skeleton-item {
  height: 150px;
  background: rgba(255,255,255,0.1);
  border-radius: 12px;
}

@keyframes skeleton {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* 空状态 */
.empty-container {
  padding: 40px;
}

.empty-card {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon-wrapper {
  width: 80px;
  height: 80px;
  background: rgba(255, 107, 53, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  border: 2px solid rgba(255, 107, 53, 0.3);
}

.empty-icon {
  font-size: 40px;
}

.empty-card p {
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 20px;
}

/* 统计卡片网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 24px;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
  border-color: rgba(255, 107, 53, 0.3);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
}

.card-icon {
  font-size: 20px;
}

/* 进度卡片 */
.progress-card {
  text-align: center;
}

.progress-circle-wrapper {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.progress-circle {
  position: relative;
  width: 140px;
  height: 140px;
}

.circle-svg {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.circle-bg {
  fill: none;
  stroke: rgba(255, 255, 255, 0.1);
  stroke-width: 8;
}

.circle-fill {
  fill: none;
  stroke: url(#progressGradient);
  stroke-width: 8;
  stroke-linecap: round;
  transition: stroke-dasharray 0.5s ease;
}

.circle-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.circle-value {
  font-size: 32px;
  font-weight: 700;
  background: linear-gradient(135deg, #ff6b35 0%, #ffd23f 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.progress-details {
  display: flex;
  justify-content: center;
  gap: 20px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.progress-details strong {
  color: #ffffff;
}

/* 连续训练卡片 */
.stat-value-container {
  text-align: center;
  margin-bottom: 20px;
}

.stat-value {
  font-size: 48px;
  font-weight: 700;
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 8px;
}

.streak-bar {
  height: 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 16px;
}

.streak-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff6b35 0%, #ffd23f 100%);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.last-training {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  text-align: center;
}

/* 统计卡片 */
.completion-rate {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
}

.rate-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.rate-value {
  font-size: 20px;
  font-weight: 700;
  color: #67c23a;
}

/* 记录卡片 */
.records-card {
  margin-top: 20px;
}

.empty-records {
  text-align: center;
  padding: 40px;
  color: rgba(255, 255, 255, 0.5);
}

.records-table {
  overflow-x: auto;
}

.table-header {
  display: grid;
  grid-template-columns: 120px 120px 100px 100px 100px 120px 1fr;
  gap: 12px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  margin-bottom: 8px;
}

.table-row {
  display: grid;
  grid-template-columns: 120px 120px 100px 100px 100px 120px 1fr;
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

.intensity-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  background: rgba(255, 107, 53, 0.2);
  color: #ff6b35;
  text-align: center;
}

.intensity-tag.medium {
  background: rgba(250, 173, 20, 0.2);
  color: #faad14;
}

.intensity-tag.high {
  background: rgba(255, 71, 87, 0.2);
  color: #ff4757;
}

.feeling-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.notes {
  color: rgba(255, 255, 255, 0.6);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .table-header, .table-row {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .table-header span:nth-child(n+5), .table-row span:nth-child(n+5) {
    display: none;
  }
  
  .progress-circle {
    width: 100px;
    height: 100px;
  }
  
  .circle-value {
    font-size: 24px;
  }
}
</style>
