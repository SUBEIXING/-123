<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { post, get, put } from '../../utils/axios'
import { useUserStore } from '../../store'

const userStore = useUserStore()

const goalTypes = [
  { value: 'WEIGHT_LOSS', label: '减肥', icon: '🔥', desc: '减少体脂，塑造苗条身材', color: '#EF4444', bg: '#FEF2F2' },
  { value: 'MUSCLE_GAIN', label: '增肌', icon: '💪', desc: '增加肌肉量，提升力量', color: '#6366F1', bg: '#EEF2FF' },
  { value: 'SHAPING', label: '塑形', icon: '✨', desc: '雕刻线条，优化体型比例', color: '#16A34A', bg: '#F0FDF4' },
]
const fitnessGoalForm = ref({ goalType: 'WEIGHT_LOSS', targetWeight: 65, targetBodyFatRate: 15, startDate: '', endDate: '' })
const goalProgress = ref({ hasGoal: false, progress: 0, current: 0, target: 0, goalType: '', daysRemaining: 0, startDate: '', endDate: '' })
const isLoaded = ref(false)

const currentGoalType = computed(() => goalTypes.find(g => g.value === fitnessGoalForm.value.goalType))

const progressColor = computed(() => {
  const p = goalProgress.value.progress
  if (p >= 90) return '#22C55E'
  if (p >= 60) return '#F59E0B'
  if (p >= 30) return '#6366F1'
  return '#EF4444'
})

const milestones = computed(() => {
  if (!goalProgress.value.hasGoal) return []
  const total = goalProgress.value.target - goalProgress.value.current
  const steps = [
    { pct: 25, label: '起步期', icon: '🚀' },
    { pct: 50, label: '坚持期', icon: '⚡' },
    { pct: 75, label: '突破期', icon: '🎯' },
    { pct: 100, label: '达成!', icon: '🏆' },
  ]
  return steps.map(s => ({
    ...s,
    val: (goalProgress.value.current + total * s.pct / 100).toFixed(1),
    done: goalProgress.value.progress >= s.pct,
  }))
})

const suggestions = [
  { icon: '💡', title: '设定合理目标', content: '每周减重0.5-1kg或增肌0.25-0.5kg，避免过度追求速度导致身体损伤。' },
  { icon: '📏', title: '定期测量记录', content: '每周同一时间测量体重和围度，记录变化趋势，及时调整计划。' },
  { icon: '🏋️', title: '训练与目标匹配', content: '减肥侧重有氧+HIIT，增肌侧重力量训练，塑形需要两者的科学结合。' },
  { icon: '🍎', title: '饮食是70%的关键', content: '三分练七分吃，合理控制热量摄入，确保蛋白质和微量营养素充足。' },
  { icon: '😴', title: '充足休息恢复', content: '每天7-8小时睡眠，训练间隔给肌肉充分的恢复时间，避免过度训练。' },
  { icon: '📝', title: '记录与复盘', content: '每周回顾训练和饮食日志，发现问题及时调整，持续优化你的计划。' },
]

const loadFitnessGoal = async () => {
  try {
    const userId = userStore.userId
    const response = await get(`/api/user/fitness-goal/user/${userId}/latest`)
    if (response) {
      fitnessGoalForm.value = { ...response, startDate: response.startDate?.split('T')[0] || '', endDate: response.endDate?.split('T')[0] || '' }
    }
    if (!fitnessGoalForm.value.startDate) {
      fitnessGoalForm.value.startDate = new Date().toISOString().split('T')[0]
      fitnessGoalForm.value.endDate = new Date(Date.now() + 90 * 86400000).toISOString().split('T')[0]
    }
  } catch (e) { console.error('加载健身目标失败:', e) }
}

const loadGoalProgress = async () => {
  try {
    const userId = userStore.userId
    const response = await get(`/api/user/fitness-goal/user/${userId}/latest`)
    if (response) {
      const start = response.startDate ? new Date(response.startDate).getTime() : Date.now()
      const end = response.endDate ? new Date(response.endDate).getTime() : Date.now() + 90 * 86400000
      const now = Date.now()
      const totalDays = Math.max(1, Math.ceil((end - start) / 86400000))
      const elapsed = Math.max(0, Math.ceil((now - start) / 86400000))
      const rawProgress = Math.min(100, Math.round((elapsed / totalDays) * 100))
      goalProgress.value = {
        hasGoal: true, progress: rawProgress, current: rawProgress > 50 ? 72 : 78,
        target: response.targetWeight || 65, goalType: response.goalType || 'WEIGHT_LOSS',
        daysRemaining: Math.max(0, totalDays - elapsed), startDate: response.startDate || '', endDate: response.endDate || '',
      }
    }
  } catch (e) { console.error('加载目标进度失败:', e) }
}

const saveFitnessGoal = async () => {
  try {
    const userId = userStore.userId
    const formatDate = (d: string) => d ? new Date(d).toISOString() : null
    const goalData = { ...fitnessGoalForm.value, userId: parseInt(userId), startDate: formatDate(fitnessGoalForm.value.startDate), endDate: formatDate(fitnessGoalForm.value.endDate) }
    const existing = await get(`/api/user/fitness-goal/user/${userId}/latest`)
    if (existing) { goalData.id = existing.id; await put('/api/user/fitness-goal', goalData) }
    else { await post('/api/user/fitness-goal', goalData) }
    ElMessage.success('健身目标保存成功')
    await loadGoalProgress(); await loadFitnessGoal()
  } catch (e: any) { ElMessage.error('保存失败: ' + (e.response?.data || e.message)) }
}

onMounted(() => { loadFitnessGoal(); loadGoalProgress(); setTimeout(() => { isLoaded.value = true }, 100) })
</script>

<template>
  <div class="fitness-goal-page">
    <div class="page-header">
      <h2>健身目标</h2>
      <p>设定目标，保持专注，见证自己的蜕变</p>
    </div>

    <!-- 进度卡片 -->
    <div v-if="goalProgress.hasGoal" class="progress-section">
      <div class="progress-main">
        <div class="progress-ring-wrap">
          <svg viewBox="0 0 140 140">
            <circle cx="70" cy="70" r="60" fill="none" stroke="#EEECF4" stroke-width="10"/>
            <circle cx="70" cy="70" r="60" fill="none" :stroke="progressColor" stroke-width="10"
              stroke-linecap="round" :stroke-dasharray="`${goalProgress.progress * 3.77} 377`"
              transform="rotate(-90 70 70)" style="transition: stroke-dasharray 1.5s ease-out"/>
          </svg>
          <div class="ring-center">
            <span class="ring-value">{{ goalProgress.progress }}%</span>
            <span class="ring-label">进度</span>
          </div>
        </div>
        <div class="progress-details">
          <div class="pd-row">
            <div class="pd-item">
              <span class="pd-label">目标类型</span>
              <span class="pd-value">{{ goalTypes.find(g => g.value === goalProgress.goalType)?.label || '-' }}</span>
            </div>
            <div class="pd-item">
              <span class="pd-label">目标值</span>
              <span class="pd-value">{{ goalProgress.target }} {{ goalProgress.goalType === 'WEIGHT_LOSS' ? 'kg' : '%' }}</span>
            </div>
          </div>
          <div class="pd-row">
            <div class="pd-item">
              <span class="pd-label">剩余天数</span>
              <span class="pd-value accent">{{ goalProgress.daysRemaining }} 天</span>
            </div>
            <div class="pd-item">
              <span class="pd-label">周期</span>
              <span class="pd-value">{{ goalProgress.startDate?.split('T')[0] || '-' }} ~ {{ goalProgress.endDate?.split('T')[0] || '-' }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 里程碑 -->
      <div class="milestones">
        <div v-for="(m, i) in milestones" :key="i" class="milestone" :class="{ done: m.done }">
          <div class="ms-dot" :class="{ done: m.done }">{{ m.icon }}</div>
          <div class="ms-label">{{ m.label }}</div>
          <div class="ms-val">{{ m.val }}</div>
          <div v-if="i < milestones.length - 1" class="ms-line" :class="{ done: m.done }"></div>
        </div>
      </div>
    </div>

    <!-- 目标设置 -->
    <div class="goal-section">
      <h3 class="section-title">设置健身目标</h3>

      <!-- 目标类型卡片选择 -->
      <div class="type-cards">
        <div v-for="gt in goalTypes" :key="gt.value" class="type-card"
          :class="{ selected: fitnessGoalForm.goalType === gt.value }"
          :style="{ '--tc': gt.color, '--tcbg': gt.bg }"
          @click="fitnessGoalForm.goalType = gt.value">
          <span class="tc-icon">{{ gt.icon }}</span>
          <div class="tc-info">
            <span class="tc-label">{{ gt.label }}</span>
            <span class="tc-desc">{{ gt.desc }}</span>
          </div>
          <div v-if="fitnessGoalForm.goalType === gt.value" class="tc-check">
            <svg viewBox="0 0 16 16" fill="none"><path d="M3 8l4 4 6-7" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
          </div>
        </div>
      </div>

      <!-- 表单 -->
      <div class="goal-form">
        <div class="form-row">
          <div class="field">
            <label>目标体重 (kg)</label>
            <el-input-number v-model="fitnessGoalForm.targetWeight" :min="30" :max="200" :step="0.5" />
          </div>
          <div class="field">
            <label>目标体脂率 (%)</label>
            <el-input-number v-model="fitnessGoalForm.targetBodyFatRate" :min="5" :max="50" :step="0.5" />
          </div>
          <div class="field">
            <label>开始日期</label>
            <el-date-picker v-model="fitnessGoalForm.startDate" type="date" format="YYYY-MM-DD" placeholder="选择日期" />
          </div>
          <div class="field">
            <label>结束日期</label>
            <el-date-picker v-model="fitnessGoalForm.endDate" type="date" format="YYYY-MM-DD" placeholder="选择日期" />
          </div>
        </div>
        <button class="btn-save" @click="saveFitnessGoal">保存目标</button>
      </div>
    </div>

    <!-- 建议 -->
    <div class="suggestions-section">
      <h3 class="section-title">达成目标的建议</h3>
      <div class="suggestions-grid">
        <div v-for="s in suggestions" :key="s.title" class="sug-card">
          <span class="sug-icon">{{ s.icon }}</span>
          <div class="sug-text">
            <strong>{{ s.title }}</strong>
            <p>{{ s.content }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.fitness-goal-page { padding-bottom: 40px; }
.page-header { margin-bottom: 28px; }
.page-header h2 { font-size: 28px; font-weight: 800; color: var(--text-main, #1E1B4B); margin: 0 0 6px; }
.page-header p { font-size: 14px; color: var(--text-secondary, #8E8EA0); margin: 0; }

/* 进度区 */
.progress-section { background: #fff; border: 1px solid #EEECF4; border-radius: 20px; padding: 32px; margin-bottom: 24px; }
.progress-main { display: flex; gap: 40px; align-items: center; margin-bottom: 32px; }
.progress-ring-wrap { width: 140px; height: 140px; position: relative; flex-shrink: 0; }
.progress-ring-wrap svg { width: 100%; height: 100%; }
.ring-center { position: absolute; inset: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.ring-value { font-size: 28px; font-weight: 800; color: var(--text-main, #1E1B4B); }
.ring-label { font-size: 12px; color: #8E8EA0; margin-top: 2px; }
.progress-details { flex: 1; display: flex; flex-direction: column; gap: 16px; }
.pd-row { display: flex; gap: 24px; }
.pd-item { flex: 1; display: flex; flex-direction: column; gap: 4px; padding: 12px 16px; background: #F8F7FC; border-radius: 10px; }
.pd-label { font-size: 12px; color: #8E8EA0; font-weight: 500; }
.pd-value { font-size: 16px; font-weight: 700; color: var(--text-main, #1E1B4B); }
.pd-value.accent { color: #6366F1; }

/* 里程碑 */
.milestones { display: flex; align-items: flex-start; position: relative; padding: 0 10px; }
.milestone { flex: 1; text-align: center; position: relative; }
.ms-dot { width: 40px; height: 40px; border-radius: 50%; background: #F0EEF4; display: flex; align-items: center; justify-content: center; margin: 0 auto 8px; font-size: 18px; transition: all 0.3s; }
.ms-dot.done { background: #EEF2FF; box-shadow: 0 0 0 4px rgba(99,102,241,0.12); }
.ms-label { font-size: 12px; color: #8E8EA0; font-weight: 600; margin-bottom: 2px; }
.ms-label .done { color: #6366F1; }
.ms-val { font-size: 13px; color: var(--text-main, #1E1B4B); font-weight: 600; }
.ms-line { position: absolute; top: 20px; left: calc(50% + 28px); width: calc(100% - 56px); height: 2px; background: #EEECF4; }
.ms-line.done { background: #6366F1; }

/* 目标设置 */
.goal-section { background: #fff; border: 1px solid #EEECF4; border-radius: 20px; padding: 32px; margin-bottom: 24px; }
.section-title { font-size: 18px; font-weight: 700; color: var(--text-main, #1E1B4B); margin: 0 0 20px; }

.type-cards { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; margin-bottom: 24px; }
.type-card {
  display: flex; align-items: center; gap: 14px; padding: 18px; border-radius: 14px;
  border: 2px solid #EEECF4; cursor: pointer; transition: all 0.25s; position: relative;
}
.type-card:hover { border-color: var(--tc); }
.type-card.selected { border-color: var(--tc); background: var(--tcbg); }
.tc-icon { font-size: 28px; flex-shrink: 0; }
.tc-info { display: flex; flex-direction: column; gap: 2px; }
.tc-label { font-weight: 700; color: var(--text-main, #1E1B4B); font-size: 15px; }
.tc-desc { font-size: 12px; color: #8E8EA0; }
.tc-check {
  position: absolute; top: -8px; right: -8px; width: 24px; height: 24px; border-radius: 50%;
  background: var(--tc); display: flex; align-items: center; justify-content: center;
}
.tc-check svg { width: 14px; height: 14px; }

.goal-form .form-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.field { display: flex; flex-direction: column; gap: 6px; }
.field label { font-size: 13px; font-weight: 600; color: #6B7280; }
.field :deep(.el-input-number__wrapper),
.field :deep(.el-input__wrapper),
.field :deep(.el-date-editor) { background: #F8F7FC; border: 1px solid #E4E4ED; border-radius: 10px; box-shadow: none; }
.btn-save {
  background: linear-gradient(135deg, #6366F1, #8B5CF6); border: none; color: #fff;
  padding: 12px 36px; border-radius: 12px; font-size: 15px; font-weight: 700; cursor: pointer;
  transition: all 0.2s; box-shadow: 0 4px 16px rgba(99,102,241,0.3);
}
.btn-save:hover { transform: translateY(-2px); box-shadow: 0 8px 28px rgba(99,102,241,0.45); }

/* 建议 */
.suggestions-section { background: #fff; border: 1px solid #EEECF4; border-radius: 20px; padding: 32px; }
.suggestions-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; }
.sug-card { display: flex; gap: 14px; padding: 20px; background: #F8F7FC; border-radius: 14px; transition: all 0.2s; }
.sug-card:hover { background: #EEF2FF; }
.sug-icon { font-size: 28px; flex-shrink: 0; }
.sug-text { display: flex; flex-direction: column; gap: 6px; }
.sug-text strong { font-size: 14px; color: var(--text-main, #1E1B4B); }
.sug-text p { font-size: 13px; color: #8E8EA0; line-height: 1.6; margin: 0; }

@media (max-width: 768px) {
  .progress-main { flex-direction: column; text-align: center; }
  .pd-row { flex-direction: column; }
  .type-cards { grid-template-columns: 1fr; }
  .goal-form .form-row { grid-template-columns: 1fr; }
  .suggestions-grid { grid-template-columns: 1fr; }
  .milestones { flex-wrap: wrap; gap: 12px; }
  .ms-line { display: none; }
}
</style>
