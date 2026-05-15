<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '../../utils/axios'

const userStore = ref<any>(null)
import { useUserStore } from '../../store'
const userStoreInstance = useUserStore()

const nutritionPlans = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const selectedPlan = ref<any>(null)
const planDetails = ref<any[]>([])

const generateNutritionPlan = async () => {
  try {
    loading.value = true
    const userId = userStoreInstance.userInfo?.id
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    await post('/api/nutrition/plan', { userId })
    ElMessage.success('营养计划生成成功')
    await loadNutritionPlans()
  } catch (error: any) {
    ElMessage.error('生成营养计划失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const loadNutritionPlans = async () => {
  try {
    loading.value = true
    const userId = userStoreInstance.userInfo?.id
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    const response = await get(`/api/nutrition/plan/list/user/${userId}`)
    if (response.data) {
      nutritionPlans.value = response.data
    }
  } catch (error: any) {
    ElMessage.error('获取营养计划失败: ' + (error.message || '未知错误'))
    nutritionPlans.value = []
  } finally {
    loading.value = false
  }
}

const viewPlanDetails = async (plan: any) => {
  try {
    selectedPlan.value = plan
    const response = await get(`/api/nutrition/plan/${plan.id}/details`)
    planDetails.value = response.data || []
    dialogVisible.value = true
  } catch (error: any) {
    ElMessage.error('获取计划详情失败: ' + (error.message || '未知错误'))
    dialogVisible.value = true
  }
}

const getMealTypeName = (mealType: string) => {
  const mealTypes: Record<string, string> = {
    'BREAKFAST': '早餐',
    'LUNCH': '午餐',
    'DINNER': '晚餐',
    'SNACK': '加餐'
  }
  return mealTypes[mealType] || mealType
}

const getGoalTypeName = (goalType: string) => {
  const goalTypes: Record<string, string> = {
    'WEIGHT_LOSS': '减脂',
    'MUSCLE_GAIN': '增肌',
    'SHAPING': '塑形',
    'MAINTENANCE': '维持'
  }
  return goalTypes[goalType] || goalType
}

onMounted(() => {
  userStore.value = userStoreInstance
  loadNutritionPlans()
})
</script>

<template>
  <div class="nutrition-plan-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2 class="page-title">营养计划</h2>
    </div>
    
    <!-- 主卡片 -->
    <div class="main-card">
      <div class="card-header">
        <h3>我的营养计划</h3>
        <el-button class="generate-btn" @click="generateNutritionPlan" :loading="loading">
          生成营养计划
        </el-button>
      </div>
      
      <!-- 空状态 -->
      <div v-if="nutritionPlans.length === 0" class="empty-state">
        <div class="empty-icon-wrapper">
          <el-icon class="empty-icon">🍎</el-icon>
        </div>
        <p>暂无营养计划</p>
        <el-button class="empty-btn" @click="generateNutritionPlan">
          立即生成
        </el-button>
      </div>
      
      <!-- 计划列表 -->
      <div v-else class="plan-list">
        <div 
          v-for="plan in nutritionPlans" 
          :key="plan.id" 
          class="plan-card"
        >
          <div class="plan-header">
            <div class="plan-info">
              <h4 class="plan-name">{{ plan.planName }}</h4>
              <span class="plan-date">{{ plan.startDate }} - {{ plan.endDate }}</span>
            </div>
            <el-tag class="status-tag" :class="{ 'active': plan.status === 'ACTIVE' }">
              {{ plan.status === 'ACTIVE' ? '进行中' : '已结束' }}
            </el-tag>
          </div>
          
          <div class="plan-stats">
            <div class="stat-item">
              <div class="stat-icon calories">🔥</div>
              <div class="stat-content">
                <div class="stat-value">{{ plan.dailyCalories }}</div>
                <div class="stat-label">千卡/天</div>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon protein">💪</div>
              <div class="stat-content">
                <div class="stat-value">{{ plan.proteinIntake?.toFixed(1) }}</div>
                <div class="stat-label">蛋白质(g)</div>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon carb">🍞</div>
              <div class="stat-content">
                <div class="stat-value">{{ plan.carbohydrateIntake?.toFixed(1) }}</div>
                <div class="stat-label">碳水(g)</div>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon fat">🥑</div>
              <div class="stat-content">
                <div class="stat-value">{{ plan.fatIntake?.toFixed(1) }}</div>
                <div class="stat-label">脂肪(g)</div>
              </div>
            </div>
          </div>
          
          <div class="goal-badge">
            <el-icon class="badge-icon">🎯</el-icon>
            <span>{{ getGoalTypeName(plan.goalType) }}</span>
          </div>
          
          <div class="plan-actions">
            <el-button class="detail-btn" @click="viewPlanDetails(plan)">
              查看详情
            </el-button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 详情对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      title="营养计划详情" 
      width="900px"
      class="detail-dialog"
    >
      <div v-if="selectedPlan" class="plan-details">
        <!-- 计划概览 -->
        <div class="detail-summary">
          <div class="summary-header">
            <h3>{{ selectedPlan.planName }}</h3>
            <el-tag class="detail-status" :class="{ 'active': selectedPlan.status === 'ACTIVE' }">
              {{ selectedPlan.status === 'ACTIVE' ? '进行中' : '已结束' }}
            </el-tag>
          </div>
          <div class="summary-grid">
            <div class="summary-item">
              <span class="summary-label">目标类型</span>
              <span class="summary-value">{{ getGoalTypeName(selectedPlan.goalType) }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">每日热量</span>
              <span class="summary-value">{{ selectedPlan.dailyCalories }} 千卡</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">蛋白质</span>
              <span class="summary-value">{{ selectedPlan.proteinIntake?.toFixed(1) }} 克</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">碳水化合物</span>
              <span class="summary-value">{{ selectedPlan.carbohydrateIntake?.toFixed(1) }} 克</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">脂肪</span>
              <span class="summary-value">{{ selectedPlan.fatIntake?.toFixed(1) }} 克</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">计划周期</span>
              <span class="summary-value">{{ selectedPlan.startDate }} - {{ selectedPlan.endDate }}</span>
            </div>
          </div>
        </div>
        
        <!-- 每日饮食安排 -->
        <div class="meal-section">
          <h4 class="section-title">
            <el-icon class="section-icon">🍽️</el-icon>
            每日饮食安排
          </h4>
          <div class="meal-timeline">
            <div 
              v-for="(detail, index) in planDetails" 
              :key="detail.id" 
              class="meal-item"
            >
              <div class="meal-timeline-dot">
                <span class="dot"></span>
                <div v-if="index < planDetails.length - 1" class="timeline-line"></div>
              </div>
              <div class="meal-content">
                <div class="meal-header">
                  <span class="meal-time">{{ getMealTypeName(detail.mealType) }}</span>
                  <span class="meal-calories">{{ detail.calories }} 千卡</span>
                </div>
                <h5 class="meal-name">{{ getMealTypeName(detail.mealType) }}</h5>
                <div class="meal-nutrition">
                  <span class="nutrition-tag protein">蛋白质 {{ detail.protein?.toFixed(1) }}g</span>
                  <span class="nutrition-tag carb">碳水 {{ detail.carbohydrate?.toFixed(1) }}g</span>
                  <span class="nutrition-tag fat">脂肪 {{ detail.fat?.toFixed(1) }}g</span>
                </div>
                <div class="meal-suggestion">
                  <el-icon class="suggestion-icon">💡</el-icon>
                  <span>{{ detail.foodSuggestions }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.nutrition-plan-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
  margin: 0;
  text-shadow: 0 2px 10px rgba(255, 107, 53, 0.3);
}

.main-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  padding: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.card-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.generate-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 10px 24px;
  border-radius: 10px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.3);
}

.generate-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4);
}

.empty-state {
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

.empty-state p {
  color: rgba(255, 255, 255, 0.6);
  font-size: 16px;
  margin-bottom: 20px;
}

.empty-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 12px 32px;
  border-radius: 10px;
  font-weight: 600;
}

.plan-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.plan-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px;
  transition: all 0.3s ease;
}

.plan-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
  border-color: rgba(255, 107, 53, 0.3);
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.plan-info {
  flex: 1;
}

.plan-name {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 6px 0;
}

.plan-date {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.status-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.status-tag.active {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.plan-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.stat-item {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  padding: 12px;
  text-align: center;
}

.stat-icon {
  font-size: 20px;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 16px;
  font-weight: 700;
  color: #ffffff;
}

.stat-label {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 4px;
}

.goal-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 107, 53, 0.1);
  padding: 8px 14px;
  border-radius: 20px;
  margin-bottom: 16px;
  color: #ff6b35;
  font-size: 14px;
}

.badge-icon {
  font-size: 16px;
}

.plan-actions {
  text-align: right;
}

.detail-btn {
  background: rgba(255, 107, 53, 0.2);
  border: 1px solid rgba(255, 107, 53, 0.4);
  color: #ff6b35;
  padding: 8px 20px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.detail-btn:hover {
  background: rgba(255, 107, 53, 0.3);
}

/* 详情对话框样式 */
.detail-dialog :deep(.el-dialog) {
  background: rgba(26, 26, 46, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
}

.detail-dialog :deep(.el-dialog__title) {
  color: #ffffff;
  font-size: 20px;
  font-weight: 600;
}

.plan-details {
  padding: 10px;
}

.detail-summary {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 24px;
}

.summary-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.summary-header h3 {
  font-size: 22px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.detail-status {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.detail-status.active {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.summary-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

.summary-value {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
}

.meal-section {
  margin-top: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 20px 0;
}

.section-icon {
  font-size: 24px;
}

.meal-timeline {
  padding-left: 10px;
}

.meal-item {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
}

.meal-item:last-child {
  margin-bottom: 0;
}

.meal-timeline-dot {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 20px;
}

.dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  box-shadow: 0 0 10px rgba(255, 107, 53, 0.5);
}

.timeline-line {
  width: 2px;
  flex: 1;
  background: rgba(255, 255, 255, 0.1);
  margin-top: 8px;
}

.meal-content {
  flex: 1;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 14px;
  padding: 18px;
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.meal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.meal-time {
  font-size: 14px;
  font-weight: 600;
  color: #ff6b35;
}

.meal-calories {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  background: rgba(255, 107, 53, 0.1);
  padding: 4px 10px;
  border-radius: 10px;
}

.meal-name {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 12px 0;
}

.meal-nutrition {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
}

.nutrition-tag {
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 8px;
}

.nutrition-tag.protein {
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
}

.nutrition-tag.carb {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.nutrition-tag.fat {
  background: rgba(250, 173, 20, 0.2);
  color: #faad14;
}

.meal-suggestion {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.suggestion-icon {
  font-size: 16px;
  flex-shrink: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .plan-stats {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .summary-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .meal-timeline {
    padding-left: 0;
  }
  
  .meal-item {
    flex-direction: column;
  }
  
  .meal-timeline-dot {
    flex-direction: row;
    width: 100%;
    justify-content: flex-start;
  }
  
  .timeline-line {
    width: 100%;
    height: 2px;
    margin: 8px 0 0 8px;
    flex: none;
  }
}
</style>
