<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../../utils/axios'
import { Plus, MagicStick, Timer, Delete, Download } from '@element-plus/icons-vue'
import { useUserStore } from '../../store'

const userStore = useUserStore()

onMounted(async () => {
  if (!userStore.userInfo) {
    try {
      const response = await get('/api/user/auth/current-user')
      const userInfo = response.data
      if (userInfo) {
        userStore.setUserInfo(userInfo)
        userStore.setRole(userInfo.role)
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }
  await loadTrainingPlans()
})

const trainingPlanList = ref([])
const currentPlan = ref(null)
const planDetails = ref([])
const customPlanDialogVisible = ref(false)
const customPlanForm = reactive({
  planName: '',
  planDescription: '',
  weekCount: 4
})
const customPlanDetails = ref([
  { dayOfWeek: 1, exercises: [{ name: '', sets: 3, reps: 10, weight: 0, restTime: 60 }] }
])
const editingPlanId = ref(null)
const isEditMode = ref(false)
const detailDialogVisible = ref(false)

const weekDays = [
  { label: '周一', value: 1 },
  { label: '周二', value: 2 },
  { label: '周三', value: 3 },
  { label: '周四', value: 4 },
  { label: '周五', value: 5 },
  { label: '周六', value: 6 },
  { label: '周日', value: 7 }
]

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const multipleSelection = ref([])
const showSelection = ref(false)

const handleSelectionChange = (val) => {
  multipleSelection.value = val
}

const toggleSelectionBoxes = () => {
  if (showSelection.value) {
    showSelection.value = false
    multipleSelection.value = []
  } else {
    showSelection.value = true
  }
}

const searchPlans = async () => {
  try {
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    const response = await get(`/api/training/plan/search?userId=${userId}&keyword=${encodeURIComponent(searchKeyword.value)}`)
    const allTrainingPlans = Array.isArray(response.data) ? response.data : []
    total.value = allTrainingPlans.length
    currentPage.value = 1
    const startIndex = (currentPage.value - 1) * pageSize.value
    const endIndex = startIndex + pageSize.value
    trainingPlanList.value = allTrainingPlans.slice(startIndex, endIndex)
  } catch (error) {
    console.error('搜索训练计划失败:', error)
    ElMessage.error('搜索训练计划失败')
  }
}

const batchDeletePlans = async () => {
  if (multipleSelection.value.length === 0) {
    ElMessage.warning('请选择要删除的训练计划')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${multipleSelection.value.length} 个训练计划吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const planIds = multipleSelection.value.map(plan => plan.id)
    await post('/api/training/plan/batch-delete', planIds)
    ElMessage.success('批量删除训练计划成功')
    multipleSelection.value = []
    showSelection.value = false
    loadTrainingPlans()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除训练计划失败:', error)
      const errorMessage = error.response?.data || error.message || '批量删除训练计划失败'
      ElMessage.error(errorMessage)
    }
  }
}

const exportPlan = async (plan) => {
  try {
    const response = await get(`/api/training/plan/export/${plan.id}`, {
      responseType: 'blob'
    })
    
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `${plan.planName}.txt`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('训练计划导出成功')
  } catch (error) {
    console.error('导出训练计划失败:', error)
    ElMessage.error('导出训练计划失败')
  }
}

const formatStatus = (row) => {
  if (row.status === 'ACTIVE') return '进行中'
  if (row.status === 'COMPLETED') return '已完成'
  return '已暂停'
}

const allTrainingPlans = ref([])

const loadTrainingPlans = async () => {
  try {
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    const response = await get(`/api/training/plan/user/${userId}`)
    allTrainingPlans.value = Array.isArray(response.data) ? response.data : []
    total.value = allTrainingPlans.value.length
    const startIndex = (currentPage.value - 1) * pageSize.value
    const endIndex = startIndex + pageSize.value
    trainingPlanList.value = allTrainingPlans.value.slice(startIndex, endIndex)
  } catch (error) {
    console.error('加载训练计划失败:', error)
    ElMessage.error('加载训练计划失败')
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadTrainingPlans()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadTrainingPlans()
}

const loadPlanDetails = async (planId) => {
  try {
    const response = await get(`/api/training/plan/${planId}/with-details`)
    const data = response.data || {}
    currentPlan.value = data.plan || null
    planDetails.value = data.details || []
  } catch (error) {
    console.error('加载训练计划详情失败:', error)
    ElMessage.error('加载训练计划详情失败')
  }
}

const generatePersonalizedPlan = async () => {
  try {
    await ElMessageBox.confirm('确定要生成个性化训练计划吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    let userId = userStore.userInfo?.id
    if (!userId) {
      try {
        const userInfo = await get('/api/user/auth/current-user')
        if (userInfo) {
          userStore.setUserInfo(userInfo)
          userStore.setRole(userInfo.role)
          userId = userInfo.id
        } else {
          ElMessage.error('无法获取用户信息')
          return
        }
      } catch (userError) {
        console.error('获取用户信息失败:', userError)
        ElMessage.error('无法获取用户信息')
        return
      }
    }
    
    try {
      await get(`/api/user/fitness-goal/user/${userId}/latest`)
    } catch (goalError) {
      ElMessage.warning('请先设置健身目标')
      return
    }
    
    const response = await post(`/api/training/plan/generate-personalized/${userId}`)
    ElMessage.success('个性化训练计划生成成功')
    
    currentPage.value = 1
    await loadTrainingPlans()
    
    if (allTrainingPlans.value.length > 0) {
      const sortedPlans = [...allTrainingPlans.value].sort((a, b) => {
        return new Date(b.createTime) - new Date(a.createTime)
      })
      const newPlan = sortedPlans[0]
      if (newPlan) {
        viewPlanDetails(newPlan)
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('生成个性化训练计划失败:', error)
      const errorMessage = error.response?.data || error.message || '生成个性化训练计划失败'
      ElMessage.error(errorMessage)
    }
  }
}

const openCustomPlanDialog = () => {
  editingPlanId.value = null
  isEditMode.value = false
  customPlanForm.planName = ''
  customPlanForm.planDescription = ''
  customPlanForm.weekCount = 4
  customPlanDetails.value = [
    { dayOfWeek: 1, exercises: [{ name: '', sets: 3, reps: 10, weight: 0, restTime: 60 }] }
  ]
  customPlanDialogVisible.value = true
}

const handleDialogClose = () => {
  editingPlanId.value = null
  isEditMode.value = false
}

const handleDetailDialogClose = () => {
  detailDialogVisible.value = false
}

const addTrainingDay = () => {
  const usedDays = customPlanDetails.value.map(d => d.dayOfWeek)
  const availableDay = weekDays.find(d => !usedDays.includes(d.value))
  if (availableDay) {
    customPlanDetails.value.push({
      dayOfWeek: availableDay.value,
      exercises: [{ name: '', sets: 3, reps: 10, weight: 0, restTime: 60 }]
    })
  } else {
    ElMessage.warning('已经添加了所有星期的训练')
  }
}

const removeTrainingDay = (index) => {
  customPlanDetails.value.splice(index, 1)
}

const addExercise = (dayIndex) => {
  customPlanDetails.value[dayIndex].exercises.push({
    name: '',
    sets: 3,
    reps: 10,
    weight: 0,
    restTime: 60
  })
}

const removeExercise = (dayIndex, exerciseIndex) => {
  customPlanDetails.value[dayIndex].exercises.splice(exerciseIndex, 1)
}

const submitCustomPlan = async () => {
  try {
    if (!customPlanForm.planName.trim()) {
      ElMessage.warning('请输入计划名称')
      return
    }
    
    if (customPlanDetails.value.length === 0) {
      ElMessage.warning('请至少添加一个训练日')
      return
    }
    
    for (let i = 0; i < customPlanDetails.value.length; i++) {
      const day = customPlanDetails.value[i]
      if (!day.exercises || day.exercises.length === 0) {
        ElMessage.warning(`第${i + 1}个训练日没有添加动作`)
        return
      }
      for (let j = 0; j < day.exercises.length; j++) {
        if (!day.exercises[j].name.trim()) {
          ElMessage.warning(`第${i + 1}个训练日的第${j + 1}个动作没有填写名称`)
          return
        }
      }
    }
    
    const requestData = {
      trainingPlan: {
        planName: customPlanForm.planName,
        planDescription: customPlanForm.planDescription,
        weekCount: customPlanForm.weekCount
      },
      details: customPlanDetails.value.map(day => ({
        dayOfWeek: day.dayOfWeek,
        duration: day.exercises.reduce((sum, ex) => sum + (ex.restTime || 0) + 60, 0),
        exercises: day.exercises
      }))
    }
    
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    requestData.trainingPlan.userId = parseInt(userId)
    await post('/api/training/plan/custom', requestData)
    ElMessage.success('自定义训练计划创建成功')
    customPlanDialogVisible.value = false
    loadTrainingPlans()
  } catch (error) {
    console.error('创建自定义训练计划失败:', error)
    const errorMessage = error.response?.data || error.message || '创建自定义训练计划失败'
    ElMessage.error(errorMessage)
  }
}

const viewPlanDetails = (plan) => {
  loadPlanDetails(plan.id)
  detailDialogVisible.value = true
}

const editPlan = (plan) => {
  isEditMode.value = true
  editingPlanId.value = plan.id
  customPlanForm.planName = plan.planName
  customPlanForm.planDescription = plan.planDescription || ''
  customPlanForm.weekCount = plan.weekCount
  loadPlanDetailsForEdit(plan.id)
}

const loadPlanDetailsForEdit = async (planId) => {
  try {
    const response = await get(`/api/training/plan/${planId}/with-details`)
    
    if (response && response.details && response.details.length > 0) {
      customPlanDetails.value = response.details.map(detail => {
        const exercises = parseExerciseContent(detail.exerciseContent)
        return {
          dayOfWeek: detail.dayOfWeek,
          exercises: exercises.length > 0 ? exercises : [{ name: '', sets: 3, reps: 10, weight: 0, restTime: 60 }]
        }
      })
    } else {
      customPlanDetails.value = [
        { dayOfWeek: 1, exercises: [{ name: '', sets: 3, reps: 10, weight: 0, restTime: 60 }] }
      ]
    }
    
    editingPlanId.value = planId
    customPlanDialogVisible.value = true
  } catch (error) {
    console.error('加载计划详情失败:', error)
    ElMessage.error('加载计划详情失败')
  }
}

const parseExerciseContent = (content) => {
  if (!content) return []
  
  const exercises = []
  const lines = content.split('\n')
  
  lines.forEach(line => {
    line = line.trim()
    if (line) {
      const match1 = line.match(/(.+?)\s*\((\d+)组\s*x\s*(\d+)次\)/)
      if (match1) {
        exercises.push({
          name: match1[1].trim(),
          sets: parseInt(match1[2]) || 3,
          reps: parseInt(match1[3]) || 10,
          weight: 0,
          restTime: 60
        })
      } else {
        const match2 = line.match(/(.+?)\s*-\s*(\d+)组\s*x\s*(\d+)次\s*(?:\((\d+)kg\))?\s*休息(\d+)秒/)
        if (match2) {
          exercises.push({
            name: match2[1].trim(),
            sets: parseInt(match2[2]) || 3,
            reps: parseInt(match2[3]) || 10,
            weight: parseInt(match2[4]) || 0,
            restTime: parseInt(match2[5]) || 60
          })
        } else {
          exercises.push({
            name: line.replace(/^-\s*/, '').trim(),
            sets: 3,
            reps: 10,
            weight: 0,
            restTime: 60
          })
        }
      }
    }
  })
  
  return exercises
}

const deletePlan = async (plan) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除训练计划 "${plan.planName}" 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await post(`/api/training/plan/delete/${plan.id}`)
    ElMessage.success('训练计划删除成功')
    
    if (currentPlan.value && currentPlan.value.id === plan.id) {
      currentPlan.value = null
      planDetails.value = []
      detailDialogVisible.value = false
    }
    
    loadTrainingPlans()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除训练计划失败:', error)
      const errorMessage = error.response?.data || error.message || '删除训练计划失败'
      ElMessage.error(errorMessage)
    }
  }
}

const submitEditPlan = async () => {
  try {
    if (!customPlanForm.planName.trim()) {
      ElMessage.warning('请输入计划名称')
      return
    }
    
    if (customPlanDetails.value.length === 0) {
      ElMessage.warning('请至少添加一个训练日')
      return
    }
    
    for (let i = 0; i < customPlanDetails.value.length; i++) {
      const day = customPlanDetails.value[i]
      if (!day.exercises || day.exercises.length === 0) {
        ElMessage.warning(`第${i + 1}个训练日没有添加动作`)
        return
      }
      for (let j = 0; j < day.exercises.length; j++) {
        if (!day.exercises[j].name.trim()) {
          ElMessage.warning(`第${i + 1}个训练日的第${j + 1}个动作没有填写名称`)
          return
        }
      }
    }
    
    const requestData = {
      trainingPlan: {
        planName: customPlanForm.planName,
        planDescription: customPlanForm.planDescription,
        weekCount: customPlanForm.weekCount
      },
      details: customPlanDetails.value.map(day => ({
        dayOfWeek: day.dayOfWeek,
        duration: day.exercises.reduce((sum, ex) => sum + (ex.restTime || 0) + 60, 0),
        exercises: day.exercises
      }))
    }
    
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    requestData.trainingPlan.userId = parseInt(userId)
    await post(`/api/training/plan/update/${editingPlanId.value}`, requestData)
    ElMessage.success('训练计划更新成功')
    customPlanDialogVisible.value = false
    editingPlanId.value = null
    loadTrainingPlans()
    
    if (currentPlan.value && currentPlan.value.id === editingPlanId.value) {
      loadPlanDetails(editingPlanId.value)
    }
  } catch (error) {
    console.error('更新训练计划失败:', error)
    const errorMessage = error.response?.data || error.message || '更新训练计划失败'
    ElMessage.error(errorMessage)
  }
}

const startTraining = (plan) => {
  window.location.href = `/user/training-execute?planId=${plan.id}`
}

onMounted(() => {
  loadTrainingPlans()
})
</script>

<template>
  <div class="training-plan-page">
    <div class="page-header fade-in-up">
      <h2 class="page-title">训练计划</h2>
      <p class="page-subtitle">管理和执行您的训练计划</p>
      <div class="header-buttons">
        <button class="btn-primary" @click="openCustomPlanDialog">
          <i class="el-icon-plus"></i> 创建自定义计划
        </button>
        <button class="btn-secondary" @click="generatePersonalizedPlan">
          <i class="el-icon-magic"></i> 生成个性化计划
        </button>
        <button class="btn-danger" @click="toggleSelectionBoxes">
          <i class="el-icon-delete"></i> {{ showSelection ? '取消' : '批量删除' }}
        </button>
      </div>
    </div>

    <div class="plan-list-card glass fade-in-up delay-1">
      <div class="card-header">
        <h3 class="section-title">我的训练计划</h3>
        <div class="search-container">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索计划名称或描述"
            class="search-input"
            clearable
            @keyup.enter="searchPlans"
          >
            <template #append>
              <button class="search-btn" @click="searchPlans">
                <i class="el-icon-search"></i>
              </button>
            </template>
          </el-input>
          <button class="reset-btn" @click="loadTrainingPlans">重置</button>
          <button class="delete-selected" v-if="showSelection && multipleSelection.length > 0" @click="batchDeletePlans">
            确认删除 ({{ multipleSelection.length }})
          </button>
        </div>
      </div>

      <el-table 
        v-if="trainingPlanList.length > 0"
        :data="trainingPlanList" 
        class="plan-table"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" v-if="showSelection"></el-table-column>
        <el-table-column prop="planName" label="计划名称" min-width="150"></el-table-column>
        <el-table-column prop="planDescription" label="计划描述" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="weekCount" label="周数" width="80" align="center"></el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <span class="status-tag" :class="scope.row.status.toLowerCase()">
              {{ formatStatus(scope.row) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="scope">
            <button class="action-btn action-view" @click="viewPlanDetails(scope.row)">查看</button>
            <button class="action-btn action-export" @click="exportPlan(scope.row)">
              <i class="el-icon-download"></i> 导出
            </button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无训练计划，请创建或生成"></el-empty>

      <div class="pagination-container" v-if="trainingPlanList.length > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="detailDialogVisible"
      :title="currentPlan?.planName + ' - 详情'"
      width="800px"
      class="custom-dialog"
      @close="handleDetailDialogClose"
    >
      <div v-if="currentPlan" class="plan-detail-content">
        <div class="plan-info">
          <div class="info-item">
            <span class="info-label">计划描述：</span>
            <span class="info-value">{{ currentPlan.planDescription || '暂无描述' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">周数：</span>
            <span class="info-value">{{ currentPlan.weekCount }} 周</span>
          </div>
          <div class="info-item">
            <span class="info-label">状态：</span>
            <span class="status-tag" :class="currentPlan.status.toLowerCase()">
              {{ currentPlan.status === 'ACTIVE' ? '进行中' : currentPlan.status === 'COMPLETED' ? '已完成' : '已暂停' }}
            </span>
          </div>
        </div>
        
        <h4 class="sub-title">每周训练安排</h4>
        <div class="training-timeline">
          <div
            v-for="(detail, index) in planDetails"
            :key="detail.id || index"
            class="timeline-item"
          >
            <div class="timeline-dot">
              <span class="day-number">{{ detail.dayOfWeek }}</span>
              <span class="day-label">第{{ detail.dayOfWeek }}天</span>
            </div>
            <div class="timeline-content">
              <div v-if="detail.todayMainExercise" class="main-exercise">
                <span class="label">主要训练：</span>
                <span class="value">{{ detail.todayMainExercise }}</span>
              </div>
              <div class="exercise-content" style="white-space: pre-wrap;">{{ detail.exerciseContent }}</div>
              <div class="detail-info">
                <span class="duration">
                  <i class="el-icon-clock"></i> 预计时长：{{ detail.duration }} 分钟
                </span>
                <span v-if="detail.caloriesBurned" class="calories">
                  <i class="el-icon-flame"></i> 消耗热量：{{ detail.caloriesBurned }} 千卡
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <button class="btn-cancel" @click="detailDialogVisible = false">关闭</button>
          <button class="btn-primary" @click="startTraining(currentPlan)">开始训练</button>
          <button class="btn-edit" @click="editPlan(currentPlan)">编辑</button>
          <button class="btn-delete" @click="deletePlan(currentPlan)">删除</button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="customPlanDialogVisible"
      :title="editingPlanId ? '编辑训练计划' : '创建自定义训练计划'"
      width="800px"
      class="custom-dialog"
      @close="handleDialogClose"
    >
      <div class="custom-plan-content">
        <el-form :model="customPlanForm" label-width="100px" class="custom-plan-form">
          <el-form-item label="计划名称" required>
            <el-input v-model="customPlanForm.planName" placeholder="请输入计划名称" maxlength="50" show-word-limit></el-input>
          </el-form-item>
          <el-form-item label="计划描述">
            <el-input 
              v-model="customPlanForm.planDescription" 
              type="textarea" 
              :rows="2"
              placeholder="请输入计划描述（可选）"
              maxlength="200"
              show-word-limit
            ></el-input>
          </el-form-item>
          <el-form-item label="计划周数">
            <el-input-number v-model="customPlanForm.weekCount" :min="1" :max="52" :step="1"></el-input-number>
          </el-form-item>
        </el-form>
        
        <div class="training-days-section">
          <div class="section-header">
            <h4>训练日安排</h4>
            <button class="add-day-btn" @click="addTrainingDay" :disabled="customPlanDetails.length >= 7">
              <i class="el-icon-plus"></i> 添加训练日
            </button>
          </div>
          
          <div v-for="(day, dayIndex) in customPlanDetails" :key="dayIndex" class="training-day-card">
            <div class="day-header">
              <el-select v-model="day.dayOfWeek" placeholder="选择星期" class="day-select">
                <el-option 
                  v-for="weekDay in weekDays" 
                  :key="weekDay.value" 
                  :label="weekDay.label" 
                  :value="weekDay.value"
                  :disabled="customPlanDetails.some(d => d !== day && d.dayOfWeek === weekDay.value)"
                ></el-option>
              </el-select>
              <button class="remove-day-btn" @click="removeTrainingDay(dayIndex)">
                <i class="el-icon-delete"></i>
              </button>
            </div>
            
            <div class="exercises-list">
              <div v-for="(exercise, exIndex) in day.exercises" :key="exIndex" class="exercise-item">
                <el-input v-model="exercise.name" placeholder="动作名称" class="exercise-name"></el-input>
                <el-input-number v-model="exercise.sets" :min="1" :max="20" :step="1" class="exercise-input"></el-input-number>
                <span class="unit">组</span>
                <el-input-number v-model="exercise.reps" :min="1" :max="100" :step="1" class="exercise-input"></el-input-number>
                <span class="unit">次</span>
                <el-input-number v-model="exercise.weight" :min="0" :max="500" :step="2.5" class="exercise-input"></el-input-number>
                <span class="unit">kg</span>
                <el-input-number v-model="exercise.restTime" :min="0" :max="600" :step="15" class="exercise-input"></el-input-number>
                <span class="unit">秒休息</span>
                <button class="remove-exercise-btn" @click="removeExercise(dayIndex, exIndex)">
                  <i class="el-icon-minus"></i>
                </button>
              </div>
              <button class="add-exercise-btn" @click="addExercise(dayIndex)">
                <i class="el-icon-plus"></i> 添加动作
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <button class="btn-cancel" @click="customPlanDialogVisible = false">取消</button>
          <button class="btn-primary" @click="editingPlanId ? submitEditPlan() : submitCustomPlan()">
            {{ editingPlanId ? '保存修改' : '创建计划' }}
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.training-plan-page {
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
  margin-bottom: 20px;
}

.header-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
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
  box-shadow: 0 0 25px rgba(255, 107, 53, 0.5);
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

.btn-danger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: rgba(255, 71, 87, 0.1);
  border: 2px solid rgba(255, 71, 87, 0.5);
  border-radius: 10px;
  color: #ff4757;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-danger:hover {
  background: #ff4757;
  color: white;
  transform: translateY(-2px);
}

.plan-list-card {
  padding: 24px;
  border-radius: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 16px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.search-container {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.search-input {
  width: 300px;
  background: var(--background-glass);
  border: 1px solid var(--border-color);
  border-radius: 10px;
}

:deep(.el-input__wrapper) {
  background: transparent !important;
  border: 1px solid var(--border-color);
  border-radius: 10px;
}

.search-btn {
  background: var(--primary-color);
  border: none;
  color: white;
  padding: 8px 16px;
  border-radius: 0 10px 10px 0;
  cursor: pointer;
}

.reset-btn {
  padding: 8px 16px;
  background: transparent;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.3s ease;
}

.reset-btn:hover {
  background: var(--background-glass);
}

.delete-selected {
  padding: 8px 16px;
  background: #ff4757;
  border: none;
  border-radius: 8px;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.delete-selected:hover {
  transform: translateY(-2px);
}

.plan-table {
  margin-top: 16px;
}

:deep(.el-table) {
  background: transparent;
}

:deep(.el-table__header-wrapper) {
  background: rgba(255, 107, 53, 0.1);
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
  background: rgba(255, 107, 53, 0.05);
}

.status-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.status-tag.active {
  background: rgba(0, 217, 165, 0.15);
  color: var(--success-color);
}

.status-tag.completed {
  background: rgba(108, 92, 231, 0.15);
  color: var(--info-color);
}

.status-tag.paused {
  background: rgba(255, 217, 100, 0.15);
  color: var(--warning-color);
}

.action-btn {
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  margin-right: 8px;
}

.action-view {
  background: rgba(255, 107, 53, 0.1);
  color: var(--primary-color);
}

.action-view:hover {
  background: var(--primary-color);
  color: white;
}

.action-export {
  background: rgba(108, 92, 231, 0.1);
  color: var(--info-color);
}

.action-export:hover {
  background: var(--info-color);
  color: white;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

:deep(.el-pagination) {
  color: var(--text-secondary);
}

:deep(.el-pagination button) {
  background: transparent;
  border: 1px solid var(--border-color);
  color: var(--text-secondary);
}

:deep(.el-pagination .el-pager li.is-active) {
  background: var(--primary-color);
  color: white;
}

.custom-dialog {
  background: var(--background-secondary);
  border: 1px solid var(--border-color);
  border-radius: 20px;
}

:deep(.el-dialog__header) {
  background: var(--background-secondary);
  border-bottom: 1px solid var(--border-color);
}

:deep(.el-dialog__title) {
  color: var(--text-primary);
  font-weight: 700;
}

.plan-detail-content {
  padding: 16px 0;
}

.plan-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 24px;
  padding: 16px;
  background: var(--background-glass);
  border-radius: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-label {
  font-weight: 600;
  color: var(--text-secondary);
}

.info-value {
  color: var(--text-primary);
}

.sub-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 16px;
  color: var(--text-primary);
}

.training-timeline {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.timeline-item {
  display: flex;
  gap: 16px;
}

.timeline-dot {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 50px;
  height: 50px;
  background: var(--gradient-primary);
  border-radius: 50%;
  flex-shrink: 0;
}

.day-number {
  font-size: 16px;
  font-weight: 800;
  color: white;
}

.day-label {
  font-size: 8px;
  color: rgba(255, 255, 255, 0.8);
}

.timeline-content {
  flex: 1;
  background: var(--background-glass);
  padding: 16px;
  border-radius: 12px;
}

.main-exercise {
  margin-bottom: 12px;
  color: var(--success-color);
  font-weight: 500;
}

.exercise-content {
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 12px;
}

.detail-info {
  display: flex;
  gap: 20px;
  font-size: 13px;
}

.duration {
  color: var(--primary-color);
}

.calories {
  color: #ff4757;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.btn-cancel {
  padding: 10px 20px;
  background: transparent;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-cancel:hover {
  background: var(--background-glass);
}

.btn-edit {
  padding: 10px 20px;
  background: rgba(108, 92, 231, 0.1);
  border: 1px solid var(--info-color);
  border-radius: 8px;
  color: var(--info-color);
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-edit:hover {
  background: var(--info-color);
  color: white;
}

.btn-delete {
  padding: 10px 20px;
  background: rgba(255, 71, 87, 0.1);
  border: 1px solid #ff4757;
  border-radius: 8px;
  color: #ff4757;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-delete:hover {
  background: #ff4757;
  color: white;
}

.custom-plan-content {
  max-height: 600px;
  overflow-y: auto;
}

.custom-plan-form {
  margin-bottom: 24px;
}

:deep(.custom-plan-form .el-input__wrapper),
:deep(.custom-plan-form .el-textarea__inner) {
  background: var(--background-glass);
  border: 1px solid var(--border-color);
  border-radius: 10px;
}

.training-days-section {
  border-top: 1px solid var(--border-color);
  padding-top: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h4 {
  margin: 0;
  font-size: 16px;
  color: var(--text-primary);
}

.add-day-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: var(--primary-color);
  border: none;
  border-radius: 8px;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.add-day-btn:hover:not(:disabled) {
  transform: translateY(-2px);
}

.add-day-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.training-day-card {
  background: var(--background-glass);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.day-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.day-select {
  width: 120px;
  background: var(--background-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
}

:deep(.day-select .el-select__wrapper) {
  background: transparent !important;
}

.remove-day-btn {
  padding: 6px;
  background: rgba(255, 71, 87, 0.1);
  border: 1px solid #ff4757;
  border-radius: 50%;
  color: #ff4757;
  cursor: pointer;
  transition: all 0.3s ease;
}

.remove-day-btn:hover {
  background: #ff4757;
  color: white;
}

.exercises-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.exercise-item {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.exercise-name {
  width: 150px;
  background: var(--background-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
}

.exercise-input {
  width: 80px;
}

:deep(.exercise-input .el-input-number__wrapper) {
  background: var(--background-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
}

.unit {
  color: var(--text-muted);
  font-size: 13px;
}

.remove-exercise-btn {
  padding: 4px;
  background: rgba(255, 71, 87, 0.1);
  border: 1px solid #ff4757;
  border-radius: 50%;
  color: #ff4757;
  cursor: pointer;
  transition: all 0.3s ease;
}

.remove-exercise-btn:hover {
  background: #ff4757;
  color: white;
}

.add-exercise-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: rgba(255, 107, 53, 0.1);
  border: 1px solid var(--primary-color);
  border-radius: 8px;
  color: var(--primary-color);
  cursor: pointer;
  transition: all 0.3s ease;
  align-self: flex-start;
}

.add-exercise-btn:hover {
  background: var(--primary-color);
  color: white;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .search-input {
    width: 100%;
  }
  
  .exercise-item {
    flex-direction: column;
    align-items: stretch;
  }
  
  .exercise-name,
  .exercise-input {
    width: 100%;
  }
  
  .dialog-footer {
    flex-wrap: wrap;
  }
  
  .dialog-footer button {
    flex: 1;
    min-width: 100px;
  }
}
</style>
