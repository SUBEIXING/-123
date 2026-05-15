<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '../../utils/axios'
import { useUserStore } from '../../store'
import { ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const feedbackList = ref<any[]>([])
const trainingPlans = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({
  planId: null as number | null,
  difficultyScore: 3,
  effectivenessScore: 3,
  feeling: 'MODERATE',
  suggestions: ''
})

const loadFeedbackList = async () => {
  try {
    loading.value = true
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    const response = await get(`http://localhost:8301/feedback/user/${userId}`)
    feedbackList.value = response.data || response || []
  } catch (error: any) {
    console.error('获取反馈列表失败:', error)
  } finally {
    loading.value = false
  }
}

const loadTrainingPlans = async () => {
  try {
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    if (!userId) return
    
    const response = await get(`http://localhost:8301/plan/user/${userId}`)
    trainingPlans.value = response.data || response || []
  } catch (error: any) {
    console.error('获取训练计划失败:', error)
  }
}

const submitFeedback = async () => {
  if (!form.value.planId) {
    ElMessage.warning('请选择训练计划')
    return
  }
  
  try {
    loading.value = true
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    const feedbackData = {
      userId,
      planId: form.value.planId,
      difficultyScore: form.value.difficultyScore,
      effectivenessScore: form.value.effectivenessScore,
      feeling: form.value.feeling,
      suggestions: form.value.suggestions
    }
    
    await post('http://localhost:8301/feedback', feedbackData)
    ElMessage.success('反馈提交成功')
    dialogVisible.value = false
    await loadFeedbackList()
    resetForm()
  } catch (error: any) {
    ElMessage.error('提交反馈失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.value = {
    planId: null,
    difficultyScore: 3,
    effectivenessScore: 3,
    feeling: 'MODERATE',
    suggestions: ''
  }
}

const openFeedbackDialog = () => {
  resetForm()
  loadTrainingPlans()
  dialogVisible.value = true
}

const getFeelingName = (feeling: string) => {
  const feelings: Record<string, string> = {
    'EASY': '轻松',
    'MODERATE': '适中',
    'DIFFICULT': '困难'
  }
  return feelings[feeling] || feeling
}

const getScoreLabel = (score: number) => {
  if (score <= 2) return '较易'
  if (score <= 3) return '适中'
  return '较难'
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return dateStr
}

onMounted(() => {
  loadFeedbackList()
})
</script>

<template>
  <div class="training-feedback-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>训练反馈</span>
          <el-button type="primary" @click="openFeedbackDialog">
            提交反馈
          </el-button>
        </div>
      </template>
      
      <el-skeleton v-if="loading" :rows="5" animated />
      
      <div v-else class="feedback-content">
        <el-empty v-if="feedbackList.length === 0" description="暂无反馈记录">
          <el-button type="primary" @click="openFeedbackDialog">
            提交反馈
          </el-button>
        </el-empty>
        
        <el-timeline v-else>
          <el-timeline-item 
            v-for="feedback in feedbackList" 
            :key="feedback.id" 
            :timestamp="formatDate(feedback.feedbackDate)"
            placement="top"
          >
            <el-card shadow="hover">
              <template #header>
                <div class="feedback-header">
                  <span>训练反馈</span>
                  <el-tag :type="feedback.feeling === 'EASY' ? 'success' : feedback.feeling === 'DIFFICULT' ? 'danger' : 'warning'">
                    {{ getFeelingName(feedback.feeling) }}
                  </el-tag>
                </div>
              </template>
              
              <div class="feedback-content-item">
                <div class="score-item">
                  <span class="score-label">训练难度评分:</span>
                  <el-rate
                    v-model="feedback.difficultyScore"
                    disabled
                    :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
                  />
                  <span class="score-text">{{ getScoreLabel(feedback.difficultyScore) }}</span>
                </div>
                
                <div class="score-item">
                  <span class="score-label">训练效果评分:</span>
                  <el-rate
                    v-model="feedback.effectivenessScore"
                    disabled
                    :colors="['#99A9BF', '#F7BA2A', '#67C23A']"
                  />
                  <span class="score-text">{{ getScoreLabel(feedback.effectivenessScore) }}</span>
                </div>
                
                <div v-if="feedback.suggestions" class="suggestions">
                  <span class="score-label">建议:</span>
                  <p>{{ feedback.suggestions }}</p>
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>
    
    <el-dialog v-model="dialogVisible" title="提交训练反馈" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="选择训练计划">
          <el-select v-model="form.planId" placeholder="请选择训练计划" style="width: 100%;">
            <el-option 
              v-for="plan in trainingPlans" 
              :key="plan.id" 
              :label="plan.planName" 
              :value="plan.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="训练难度">
          <div class="rate-container">
            <el-rate
              v-model="form.difficultyScore"
              :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
            />
            <span class="rate-text">{{ getScoreLabel(form.difficultyScore) }}</span>
          </div>
          <div class="rate-hint">1-2分：较易，3分：适中，4-5分：较难</div>
        </el-form-item>
        
        <el-form-item label="训练效果">
          <div class="rate-container">
            <el-rate
              v-model="form.effectivenessScore"
              :colors="['#99A9BF', '#F7BA2A', '#67C23A']"
            />
            <span class="rate-text">{{ getScoreLabel(form.effectivenessScore) }}</span>
          </div>
          <div class="rate-hint">1-2分：效果不佳，3分：效果一般，4-5分：效果显著</div>
        </el-form-item>
        
        <el-form-item label="训练感受">
          <el-radio-group v-model="form.feeling">
            <el-radio label="EASY">轻松</el-radio>
            <el-radio label="MODERATE">适中</el-radio>
            <el-radio label="DIFFICULT">困难</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="建议">
          <el-input
            v-model="form.suggestions"
            type="textarea"
            :rows="4"
            placeholder="请输入您的建议..."
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitFeedback" :loading="loading">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.training-feedback-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.feedback-content {
  padding: 10px 0;
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.feedback-content-item {
  padding: 10px 0;
}

.score-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.score-label {
  font-weight: 500;
  color: var(--accent-color);
  min-width: 100px;
}

.score-text {
  color: #909399;
  font-size: 14px;
}

.suggestions {
  margin-top: 15px;
}

.suggestions p {
  margin: 5px 0 0;
  color: var(--accent-color);
  line-height: 1.6;
}

.rate-container {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rate-text {
  color: var(--accent-color);
  font-size: 14px;
}

.rate-hint {
  margin-top: 5px;
  color: #909399;
  font-size: 12px;
}
</style>
