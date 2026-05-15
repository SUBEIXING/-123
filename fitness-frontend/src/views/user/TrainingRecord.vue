<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, ElIcon } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { post, get } from '../../utils/axios'

// 训练强度选项
const intensityOptions = [
  { label: '低', value: 'LOW' },
  { label: '中', value: 'MEDIUM' },
  { label: '高', value: 'HIGH' }
]

// 训练计划列表
const trainingPlanList = ref([])

// 选中的训练计划
const selectedPlan = ref(null)

// 训练记录表单
const trainingRecordForm = ref({
  userId: localStorage.getItem('userId') || 1,
  planId: null,
  exerciseDate: new Date().toISOString().split('T')[0],
  duration: 45,
  intensity: 'MEDIUM',
  completionRate: 100,
  notes: ''
})

// 训练记录列表
const trainingRecordList = ref([])

// 选中计划的详细训练记录
const planTrainingRecords = ref([])

// 训练计划详情（包含训练动作）
const planDetails = ref([])

// 是否显示计划详情页面
const showPlanDetails = ref(false)

// 训练项列表（解析自当天计划）
const exerciseItems = ref([])

// 训练项打卡数据
const exerciseCheckins = ref([])

// 训练完成情况分析
const completionAnalysis = ref('')

// 当天感悟
const dailyReflection = ref('')

// 运动不适
const exerciseDiscomfort = ref('')

// 千问API解答
const aiResponse = ref('')

// 对话历史
const chatHistory = ref([
  {
    role: 'system',
    content: '你是一位专业的健身教练和运动康复专家，擅长解答运动相关的问题，提供专业的建议和指导。'
  }
])

// 后续问题输入
const followUpQuestion = ref('')

// 加载状态
const isLoading = ref(false)

// 本地缓存
const aiCache = ref(new Map())

// 计算属性：获取当天的训练计划
const todayPlan = computed(() => {
  // 确保 selectedPlan 和 currentDay 存在
  if (!selectedPlan.value || selectedPlan.value.currentDay === undefined) {
    console.log('计算属性: selectedPlan 或 currentDay 不存在')
    return null
  }
  
  // 确保 planDetails 存在且不为空
  if (!planDetails.value || planDetails.value.length === 0) {
    console.log('计算属性: planDetails 为空')
    return null
  }
  
  const currentDay = selectedPlan.value.currentDay
  console.log('计算属性: 查找当天计划', currentDay)
  
  // 尝试将 planDetails 转换为普通数组
  const detailsArray = Array.from(planDetails.value)
  console.log('计算属性: 转换为普通数组后', detailsArray)
  
  // 使用普通数组的 find 方法
  const foundPlan = detailsArray.find(detail => {
    console.log('计算属性: 检查训练计划', {
      dayOfWeek: detail.dayOfWeek,
      currentDay: currentDay,
      match: detail.dayOfWeek === currentDay
    })
    return detail.dayOfWeek === currentDay
  })
  
  console.log('计算属性: 找到当天计划', foundPlan)
  return foundPlan
})

// 加载训练计划
const loadTrainingPlans = async () => {
  try {
    const userId = localStorage.getItem('userId') || 1
    const response = await get(`/api/training/plan/user/${userId}`)
    trainingRecordForm.value.userId = userId
    trainingPlanList.value = Array.isArray(response.data) ? response.data : []
    
    // 尝试加载上次选择的计划
    await loadLastSelectedPlan()
  } catch (error) {
    console.error('加载训练计划失败:', error)
    ElMessage.error('加载训练计划失败')
  }
}

// 加载上次选择的计划
const loadLastSelectedPlan = async () => {
  try {
    const lastPlanId = localStorage.getItem('lastSelectedPlanId')
    if (lastPlanId) {
      const lastPlan = trainingPlanList.value.find(plan => plan.id.toString() === lastPlanId)
      if (lastPlan) {
        await selectPlan(lastPlan)
      }
    }
  } catch (error) {
    console.error('加载上次选择的计划失败:', error)
  }
}

// 选择训练计划
const selectPlan = (plan) => {
  selectedPlan.value = plan
  trainingRecordForm.value.planId = plan.id
  
  // 保存选择的计划到本地存储
  localStorage.setItem('lastSelectedPlanId', plan.id.toString())
  
  ElMessage.success(`已选择训练计划: ${plan.planName}`)
  // 选择计划后直接显示详情
  viewPlanDetails(plan)
}

// 计算当前是星期几（1-7，1表示周一）
const calculateCurrentDay = (plan) => {
  const currentDate = new Date()
  // getDay() 返回 0-6，0 表示周日，所以需要调整为 1-7
  let dayOfWeek = currentDate.getDay()
  dayOfWeek = dayOfWeek === 0 ? 7 : dayOfWeek
  
  console.log('计算当前星期几:', {
    currentDate: currentDate.toISOString(),
    dayOfWeek: dayOfWeek
  })
  
  return dayOfWeek
}

// 解析训练内容，拆分为具体的训练项
const parseExerciseContent = (content) => {
  if (!content) return []
  
  const items = []
  const lines = content.split('\n')
  
  lines.forEach((line, index) => {
    line = line.trim()
    if (line) {
      // 过滤掉非训练动作的行，只保留真正的训练动作
      // 训练动作通常以数字开头，或者包含训练量信息
      const isExerciseLine = line.match(/^\d+\.\s/) || // 以数字开头，如 "1. 慢跑或快走: 5分钟"
                            line.includes('分钟') || // 包含时间信息
                            line.includes('次') || // 包含次数信息
                            line.includes('组') || // 包含组数信息
                            line.includes('秒') // 包含秒数信息
      
      // 过滤掉标题行和阶段名称行
      const isTitleLine = line.match(/^\[.*\]$/) || // 以方括号包围的标题，如 "[周一] 训练计划"
                         line.includes('训练目标') || // 包含训练目标的行
                         line.includes('热身阶段') || // 包含阶段名称的行
                         line.includes('主要训练阶段') ||
                         line.includes('拉伸放松阶段') ||
                         line.includes('今日训练')
      
      if (isExerciseLine && !isTitleLine) {
        // 尝试从训练内容中提取目标训练量
        let targetAmount = 0
        const timeMatch = line.match(/(\d+)分钟/)
        const repMatch = line.match(/(\d+)次/)
        const setMatch = line.match(/(\d+)组/)
        const secondMatch = line.match(/(\d+)秒/)
        
        if (timeMatch) {
          targetAmount = parseInt(timeMatch[1])
        } else if (repMatch) {
          targetAmount = parseInt(repMatch[1])
        } else if (setMatch) {
          targetAmount = parseInt(setMatch[1])
        } else if (secondMatch) {
          targetAmount = parseInt(secondMatch[1])
        }
        
        items.push({
          id: items.length + 1, // 使用items的长度作为id，确保id是连续的
          content: line,
          targetAmount: targetAmount,
          actualAmount: 0,
          completionRate: 0
        })
      }
    }
  })
  
  return items
}

// 可配置的训练项数组，后续可以直接修改此数组来增删项目
const standardExerciseItems = [
  // 热身阶段
  {
    id: 1,
    content: '慢跑或快走：5分钟',
    targetAmount: 5,
    unit: '分钟'
  },
  {
    id: 2,
    content: '动态拉伸：手臂绕环：10次',
    targetAmount: 10,
    unit: '次'
  },
  {
    id: 3,
    content: '动态拉伸：腿部摆动：10次/侧',
    targetAmount: 10,
    unit: '次'
  },
  {
    id: 4,
    content: '动态拉伸：髋关节旋转：10次',
    targetAmount: 10,
    unit: '次'
  },
  {
    id: 5,
    content: '动态拉伸：肩部绕环：10次',
    targetAmount: 10,
    unit: '次'
  },
  
  // 主要训练阶段
  {
    id: 6,
    content: '热身组练习：3组 × 12次',
    targetAmount: 3,
    unit: '组'
  },
  {
    id: 7,
    content: '复合动作训练：4组 × 10次',
    targetAmount: 4,
    unit: '组'
  },
  {
    id: 8,
    content: '核心训练：3组 × 15次',
    targetAmount: 3,
    unit: '组'
  },
  {
    id: 9,
    content: '有氧训练：20分钟',
    targetAmount: 20,
    unit: '分钟'
  },
  
  // 拉伸放松阶段
  {
    id: 10,
    content: '胸部拉伸：30秒/侧',
    targetAmount: 30,
    unit: '秒'
  },
  {
    id: 11,
    content: '背部拉伸：30秒/侧',
    targetAmount: 30,
    unit: '秒'
  },
  {
    id: 12,
    content: '腿部拉伸：30秒/侧',
    targetAmount: 30,
    unit: '秒'
  },
  {
    id: 13,
    content: '肩部拉伸：30秒/侧',
    targetAmount: 30,
    unit: '秒'
  },
  
  // 今日总结
  {
    id: 14,
    content: '训练时长：60-75分钟',
    targetAmount: 60,
    unit: '分钟'
  }
]

// 初始化训练项和打卡数据
const initExerciseItems = (plan) => {
  // 使用可配置的训练项数组
  exerciseItems.value = standardExerciseItems
  // 初始化打卡数据
  exerciseCheckins.value = standardExerciseItems.map(item => ({
    exerciseId: item.id,
    content: item.content,
    targetAmount: item.targetAmount,
    actualAmount: 0,
    completionRate: 0,
    unit: item.unit
  }))
  
  console.log('初始化训练项:', exerciseItems.value)
  console.log('初始化打卡数据:', exerciseCheckins.value)
}

// 根据训练内容获取单位
const getUnit = (content, index) => {
  // 优先使用训练项中指定的unit字段
  if (exerciseCheckins.value[index] && exerciseCheckins.value[index].unit) {
    return exerciseCheckins.value[index].unit
  }
  
  // 否则使用原来的逻辑
  if (content.includes('分钟')) return '分钟'
  if (content.includes('次')) return '次'
  if (content.includes('组')) return '组'
  if (content.includes('秒')) return '秒'
  return '单位'
}

// 计算单个训练项的完成率
const calculateCompletionRate = (index) => {
  const checkin = exerciseCheckins.value[index]
  if (!checkin || checkin.targetAmount === 0) {
    checkin.completionRate = 0
    return
  }
  
  const rate = Math.min(Math.round((checkin.actualAmount / checkin.targetAmount) * 100), 100)
  checkin.completionRate = rate
  
  // 分析整体完成情况
  analyzeCompletion()
}

// 分析整体完成情况
const analyzeCompletion = () => {
  if (exerciseCheckins.value.length === 0) {
    completionAnalysis.value = ''
    return
  }
  
  const totalTarget = exerciseCheckins.value.reduce((sum, item) => sum + item.targetAmount, 0)
  const totalActual = exerciseCheckins.value.reduce((sum, item) => sum + item.actualAmount, 0)
  const overallRate = totalTarget > 0 ? Math.round((totalActual / totalTarget) * 100) : 0
  
  let analysis = `您今天共完成了 ${totalActual} / ${totalTarget} 单位的训练，整体完成率为 ${overallRate}%。`
  
  if (overallRate >= 100) {
    analysis += ' 太棒了！您完成了所有训练目标，继续保持！'
  } else if (overallRate >= 80) {
    analysis += ' 很好！您完成了大部分训练目标，表现不错。'
  } else if (overallRate >= 60) {
    analysis += ' 不错！您完成了超过一半的训练目标，继续努力。'
  } else {
    analysis += ' 再接再厉！您还有很大的提升空间，加油！'
  }
  
  // 分析各个训练项的完成情况
  const completedItems = exerciseCheckins.value.filter(item => item.completionRate >= 100).length
  const partiallyCompletedItems = exerciseCheckins.value.filter(item => item.completionRate > 0 && item.completionRate < 100).length
  const uncompletedItems = exerciseCheckins.value.filter(item => item.completionRate === 0).length
  
  if (completedItems > 0) {
    analysis += ` 您完成了 ${completedItems} 个训练项的全部目标。`
  }
  if (partiallyCompletedItems > 0) {
    analysis += ` 您部分完成了 ${partiallyCompletedItems} 个训练项。`
  }
  if (uncompletedItems > 0) {
    analysis += ` 您还有 ${uncompletedItems} 个训练项未开始。`
  }
  
  completionAnalysis.value = analysis
  console.log('完成情况分析:', analysis)
}

// 获取当天的训练计划
const getTodayPlan = () => {
  // 确保 selectedPlan 和 currentDay 存在
  if (!selectedPlan.value || selectedPlan.value.currentDay === undefined) {
    console.log('无法获取当天计划: selectedPlan 或 currentDay 不存在')
    console.log('selectedPlan:', selectedPlan.value)
    return null
  }
  
  // 确保 planDetails 存在且不为空
  if (!planDetails.value || planDetails.value.length === 0) {
    console.log('无法获取当天计划: planDetails 为空')
    console.log('planDetails:', planDetails.value)
    return null
  }
  
  const currentDay = selectedPlan.value.currentDay
  console.log('查找当天计划:', {
    currentDay: currentDay,
    planDetailsLength: planDetails.value.length
  })
  
  // 尝试将 planDetails 转换为普通数组
  const detailsArray = Array.from(planDetails.value)
  console.log('转换为普通数组后:', detailsArray)
  
  // 使用普通数组的 find 方法
  const todayPlan = detailsArray.find(detail => {
    console.log('检查训练计划:', {
      dayOfWeek: detail.dayOfWeek,
      currentDay: currentDay,
      match: detail.dayOfWeek === currentDay
    })
    return detail.dayOfWeek === currentDay
  })
  
  if (todayPlan) {
    console.log('找到当天计划:', todayPlan)
    return todayPlan
  }
  
  console.log('未找到当天计划')
  return null
}



// 查看计划详情
const viewPlanDetails = async (plan) => {
  // 计算当前是第几天
  const currentDay = calculateCurrentDay(plan)
  console.log('计算当前星期几:', currentDay)
  
  // 先设置选中的计划
  selectedPlan.value = plan
  // 确保 currentDay 被正确设置
  selectedPlan.value.currentDay = currentDay
  
  trainingRecordForm.value.planId = plan.id
  showPlanDetails.value = true
  
  try {
    // 加载该计划的训练记录
    console.log('开始加载训练记录，计划ID:', plan.id)
    const recordsResponse = await get(`/api/training/record/user/${trainingRecordForm.value.userId}`)
    // 筛选出当前计划的训练记录
    planTrainingRecords.value = Array.isArray(recordsResponse.data) ? recordsResponse.data.filter(record => record.planId === plan.id) : []
    console.log('训练记录API返回:', recordsResponse)
    console.log('筛选后当前计划的训练记录:', planTrainingRecords.value)
    
    // 加载该计划的详细信息（包含训练动作）
    console.log('开始加载计划详情，计划ID:', plan.id)
    try {
      const planDetailsResponse = await get(`/api/training/plan/${plan.id}/with-details`)
      console.log('计划详情API返回:', planDetailsResponse)
      
      // 检查返回数据结构
      if (planDetailsResponse && planDetailsResponse.data) {
        planDetails.value = planDetailsResponse.data.details || []
        console.log('计划详情列表:', planDetails.value)
        console.log('计划详情长度:', planDetails.value.length)
        
        // 打印每个计划详情的 dayOfWeek
        planDetails.value.forEach((detail, index) => {
          console.log(`计划详情 ${index}: dayOfWeek = ${detail.dayOfWeek}`)
        })
      } else {
        console.error('计划详情API返回空数据')
        planDetails.value = []
      }
    } catch (error) {
      console.error('加载计划详情API失败:', error)
      planDetails.value = []
    }
    
    console.log('当前选中的计划:', selectedPlan.value)
    
    // 尝试获取当天计划
    const todayPlan = getTodayPlan()
    console.log('尝试获取当天计划:', todayPlan)
    
    // 初始化训练项和打卡数据
    if (todayPlan) {
      initExerciseItems(todayPlan)
    } else {
      exerciseItems.value = []
      exerciseCheckins.value = []
    }
  } catch (error) {
    console.error('加载计划详情失败:', error)
    ElMessage.error('加载计划详情失败')
  }
}

// 返回计划选择页面
const backToPlanSelection = () => {
  showPlanDetails.value = false
  selectedPlan.value = null
  trainingRecordForm.value.planId = null
  planTrainingRecords.value = []
  planDetails.value = []
  // 清除本地存储的选择状态
  localStorage.removeItem('lastSelectedPlanId')
}

// 加载训练记录
const loadTrainingRecords = async () => {
  try {
    const userId = localStorage.getItem('userId') || 1
    const response = await get(`/api/training/record/user/${userId}`)
    trainingRecordList.value = Array.isArray(response.data) ? response.data : []
  } catch (error) {
    console.error('加载训练记录失败:', error)
    ElMessage.error('加载训练记录失败')
  }
}

// 获取AI解答
const getAIResponse = async () => {
  if (!exerciseDiscomfort.value) {
    ElMessage.warning('请先输入运动不适信息')
    return
  }
  
  // 构建用户问题
  const userQuestion = `用户在运动过程中遇到了以下不适：${exerciseDiscomfort.value}，请给出专业的分析和建议。`
  
  // 检查缓存
  const cacheKey = `discomfort:${exerciseDiscomfort.value}`
  if (aiCache.value.has(cacheKey)) {
    const cachedResponse = aiCache.value.get(cacheKey)
    // 添加用户问题到对话历史
    chatHistory.value.push({
      role: 'user',
      content: userQuestion
    })
    // 添加AI回答到对话历史
    chatHistory.value.push({
      role: 'assistant',
      content: cachedResponse
    })
    aiResponse.value = cachedResponse
    ElMessage.success('从缓存获取AI解答成功')
    return
  }
  
  try {
    isLoading.value = true
    
    // 添加用户问题到对话历史
    chatHistory.value.push({
      role: 'user',
      content: userQuestion
    })
    
    // 调用后端AI代理接口
    const url = '/ai/chat'
    
    // 使用AbortController来支持取消请求
    const controller = new AbortController()
    const timeoutId = setTimeout(() => controller.abort(), 30000) // 30秒超时
    
    const response = await fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      signal: controller.signal,
      body: JSON.stringify({
        model: 'ep-20260330170806-48n6j',
        messages: chatHistory.value,
        temperature: 0.2, // 进一步降低temperature，加快响应速度
        max_tokens: 1000  // 保持较长的回答长度
      })
    })
    
    clearTimeout(timeoutId)
    
    if (!response.ok) {
      throw new Error(`API请求失败: ${response.status}`)
    }
    
    const data = await response.json()
    // 处理千问API的返回格式
    const aiResponseContent = data.output?.text || data.choices[0]?.message?.content || '抱歉，未能获取到解答。'
    
    // 缓存回答
    aiCache.value.set(cacheKey, aiResponseContent)
    
    // 添加AI回答到对话历史
    chatHistory.value.push({
      role: 'assistant',
      content: aiResponseContent
    })
    
    aiResponse.value = aiResponseContent
    ElMessage.success('获取AI解答成功')
  } catch (error) {
    if (error.name === 'AbortError') {
      ElMessage.error('AI请求超时，请重试')
    } else {
      console.error('获取AI解答失败:', error)
      ElMessage.error('获取AI解答失败: ' + (error.message || '未知错误'))
      
      // 失败时使用模拟数据作为备用
      const fallbackResponse = `根据您描述的"${exerciseDiscomfort.value}"，这可能是由于运动强度过大或姿势不正确导致的。建议您：\n1. 适当降低训练强度\n2. 确保动作姿势正确\n3. 运动前充分热身\n4. 运动后进行拉伸\n如果不适持续，建议咨询专业医生。`
      
      // 缓存备用回答
      aiCache.value.set(cacheKey, fallbackResponse)
      
      // 添加备用回答到对话历史
      chatHistory.value.push({
        role: 'assistant',
        content: fallbackResponse
      })
      
      aiResponse.value = fallbackResponse
    }
  } finally {
    isLoading.value = false
  }
}

// 请求防抖定时器
let debounceTimer = null

// 发送后续问题
const sendFollowUpQuestion = async () => {
  if (!followUpQuestion.value) {
    ElMessage.warning('请输入问题')
    return
  }
  
  // 清除之前的定时器
  if (debounceTimer) {
    clearTimeout(debounceTimer)
  }
  
  // 添加防抖，避免用户快速连续发送请求
  debounceTimer = setTimeout(async () => {
    // 检查缓存
    const cacheKey = `followup:${followUpQuestion.value}:${chatHistory.value.slice(-2).map(msg => msg.content).join(':')}`
    if (aiCache.value.has(cacheKey)) {
      const cachedResponse = aiCache.value.get(cacheKey)
      // 添加用户问题到对话历史
      chatHistory.value.push({
        role: 'user',
        content: followUpQuestion.value
      })
      // 添加AI回答到对话历史
      chatHistory.value.push({
        role: 'assistant',
        content: cachedResponse
      })
      aiResponse.value = cachedResponse
      followUpQuestion.value = ''
      ElMessage.success('从缓存获取AI解答成功')
      return
    }
    
    try {
      isLoading.value = true
      
      // 添加用户问题到对话历史
      chatHistory.value.push({
        role: 'user',
        content: followUpQuestion.value
      })
      
      // 调用后端AI代理接口
      const url = '/ai/chat'
      
      // 使用AbortController来支持取消请求
      const controller = new AbortController()
      const timeoutId = setTimeout(() => controller.abort(), 30000) // 30秒超时
      
      const response = await fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        signal: controller.signal,
        body: JSON.stringify({
          model: 'ep-20260330170806-48n6j',
          messages: chatHistory.value,
          temperature: 0.2, // 进一步降低temperature，加快响应速度
          max_tokens: 1000  // 保持较长的回答长度
        })
      })
      
      clearTimeout(timeoutId)
      
      if (!response.ok) {
        throw new Error(`API请求失败: ${response.status}`)
      }
      
      const data = await response.json()
      // 处理千问API的返回格式
      const aiResponseContent = data.output?.text || data.choices[0]?.message?.content || '抱歉，未能获取到解答。'
      
      // 缓存回答
      aiCache.value.set(cacheKey, aiResponseContent)
      
      // 添加AI回答到对话历史
      chatHistory.value.push({
        role: 'assistant',
        content: aiResponseContent
      })
      
      aiResponse.value = aiResponseContent
      followUpQuestion.value = ''
      ElMessage.success('获取AI解答成功')
    } catch (error) {
      if (error.name === 'AbortError') {
        ElMessage.error('AI请求超时，请重试')
      } else {
        console.error('获取AI解答失败:', error)
        ElMessage.error('获取AI解答失败: ' + (error.message || '未知错误'))
      }
    } finally {
      isLoading.value = false
    }
  }, 300) // 300毫秒防抖
}

// 提交训练记录
const submitTrainingRecord = async (isCheckIn = false) => {
  if (!trainingRecordForm.value.planId) {
    ElMessage.warning('请先选择训练计划')
    return false
  }
  
  try {
    // 计算整体完成率（基于所有训练项的平均完成率）
    const totalCompletionRate = exerciseCheckins.value.length > 0
      ? Math.round(exerciseCheckins.value.reduce((sum, item) => sum + item.completionRate, 0) / exerciseCheckins.value.length)
      : 0
    
    // 构建训练记录数据（只包含后端支持的字段）
    const recordData = {
      userId: trainingRecordForm.value.userId,
      planId: trainingRecordForm.value.planId,
      recordDate: trainingRecordForm.value.exerciseDate,
      duration: trainingRecordForm.value.duration,
      completionRate: totalCompletionRate,
      notes: buildNotesWithExtraInfo()
    }
    
    console.log('提交的训练记录数据:', recordData)
    
    const response = await post('/api/training/record', recordData)
    
    if (isCheckIn) {
      ElMessage.success('打卡完成训练成功！')
    } else {
      ElMessage.success('训练记录提交成功')
    }
    
    // 重新加载计划训练记录
    if (selectedPlan.value) {
      const recordsResponse = await get(`/api/training/record/user/${trainingRecordForm.value.userId}`)
      // 筛选出当前计划的训练记录
      planTrainingRecords.value = Array.isArray(recordsResponse.data) ? recordsResponse.data.filter(record => record.planId === selectedPlan.value.id) : []
      console.log('重新加载后当前计划的训练记录:', planTrainingRecords.value)
    }
    
    // 重置表单，但保持计划选择
    const currentUserId = localStorage.getItem('userId') || 1
    trainingRecordForm.value = {
      userId: currentUserId,
      planId: selectedPlan.value?.id,
      exerciseDate: new Date().toISOString().split('T')[0],
      duration: 45,
      intensity: 'MEDIUM',
      completionRate: 100,
      notes: ''
    }
    
    // 重置其他数据
    exerciseItems.value = standardExerciseItems
    exerciseCheckins.value = standardExerciseItems.map(item => ({
      exerciseId: item.id,
      content: item.content,
      targetAmount: item.targetAmount,
      actualAmount: 0,
      completionRate: 0,
      unit: item.unit
    }))
    dailyReflection.value = ''
    exerciseDiscomfort.value = ''
    aiResponse.value = ''
    completionAnalysis.value = ''
    
    return response
  } catch (error) {
    console.error('提交训练记录失败:', error)
    ElMessage.error('提交训练记录失败: ' + (error.message || '未知错误'))
    return false
  }
}

// 打卡完成训练
const submitAndCheckIn = async () => {
  try {
    // 确保所有训练项都有完成率
    if (exerciseCheckins.value.length > 0) {
      const allCompleted = exerciseCheckins.value.every(item => item.completionRate > 0)
      if (!allCompleted) {
        ElMessage.warning('请先完成所有训练项的打卡')
        return
      }
    }
    
    // 提交训练记录并打卡
    const record = await submitTrainingRecord(true)
    
    if (record) {
      // 可以在这里添加额外的打卡逻辑
      console.log('打卡成功，记录ID:', record.id)
    }
  } catch (error) {
    console.error('打卡失败:', error)
    ElMessage.error('打卡失败: ' + (error.message || '未知错误'))
  }
}

// 构建包含额外信息的notes
const buildNotesWithExtraInfo = () => {
  let notes = trainingRecordForm.value.notes || ''
  
  // 添加训练项打卡信息
  if (exerciseCheckins.value.length > 0) {
    notes += '\n\n【训练项打卡】'
    exerciseCheckins.value.forEach((item, index) => {
      notes += `\n${index + 1}. ${item.content} - 完成率: ${item.completionRate}%`
    })
  }
  
  // 添加当天感悟
  if (dailyReflection.value) {
    notes += `\n\n【当天感悟】\n${dailyReflection.value}`
  }
  
  // 添加运动不适
  if (exerciseDiscomfort.value) {
    notes += `\n\n【运动不适】\n${exerciseDiscomfort.value}`
  }
  
  // 添加AI解答
  if (aiResponse.value) {
    notes += `\n\n【AI解答】\n${aiResponse.value}`
  }
  
  return notes.trim()
}

// 打卡训练记录
const checkInTrainingRecord = async (record) => {
  try {
    // 显示打卡对话框
    const { value } = await ElMessageBox.prompt(
      '请输入训练感悟:',
      '打卡训练',
      {
        inputPlaceholder: '分享你的训练感受...',
        confirmButtonText: '提交',
        cancelButtonText: '取消',
        inputType: 'textarea'
      }
    )
    
    // 打卡功能暂未实现，直接显示成功消息
    ElMessage.success('打卡成功！')
    // 重新加载计划训练记录
    if (selectedPlan.value) {
      const response = await get(`/api/training/record/user/${trainingRecordForm.value.userId}`)
      // 筛选出当前计划的训练记录
      planTrainingRecords.value = Array.isArray(response.data) ? response.data.filter(record => record.planId === selectedPlan.value.id) : []
      console.log('打卡后重新加载的当前计划训练记录:', planTrainingRecords.value)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('打卡失败:', error)
      ElMessage.error('打卡失败')
    }
  }
}

// 计算属性：总训练时长
const totalDuration = computed(() => {
  return trainingRecordList.value.reduce((sum, item) => sum + (item.duration || 0), 0)
})

// 计算属性：平均完成率
const avgCompletionRate = computed(() => {
  if (trainingRecordList.value.length === 0) return 0
  return Math.round(trainingRecordList.value.reduce((sum, item) => sum + (item.completionRate || 0), 0) / trainingRecordList.value.length)
})

// 格式化日期
const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN', { 
    month: '2-digit', 
    day: '2-digit', 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}

// 页面加载时获取数据
onMounted(() => {
  loadTrainingPlans()
  loadTrainingRecords()
})
</script>

<template>
  <div class="training-record-container">
    <!-- 计划选择页面 -->
    <div v-if="!showPlanDetails">
      <!-- 页面头部 -->
      <div class="page-header">
        <h2 class="page-title">训练记录</h2>
      </div>
      
      <!-- 计划选择卡片 -->
      <div class="glass-card plan-select-card">
        <div class="card-header">
          <h3>选择训练计划</h3>
        </div>
        
        <div v-if="trainingPlanList.length === 0" class="empty-state">
          <div class="empty-icon-wrapper">
            <el-icon class="empty-icon">📋</el-icon>
          </div>
          <p>暂无训练计划，请先创建训练计划</p>
        </div>
        
        <div v-else class="plans-grid">
          <div
            v-for="plan in trainingPlanList"
            :key="plan.id"
            class="plan-card"
            :class="{ 'selected': selectedPlan && selectedPlan.id === plan.id }"
            @click="viewPlanDetails(plan)"
          >
            <div class="plan-header">
              <h4>{{ plan.planName }}</h4>
              <span class="plan-status" :class="plan.status.toLowerCase()">
                {{ plan.status === 'ACTIVE' ? '进行中' : '已完成' }}
              </span>
            </div>
            <p class="plan-description">{{ plan.planDescription || '暂无描述' }}</p>
            <div class="plan-meta">
              <span>周期: {{ plan.weekCount }} 周</span>
            </div>
            <div class="plan-actions">
              <button class="action-btn select-btn" @click.stop="selectPlan(plan)">选择</button>
              <button class="action-btn detail-btn" @click.stop="viewPlanDetails(plan)">详情</button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 训练统计卡片 -->
      <div class="stats-grid">
        <div class="stat-card days-card">
          <div class="stat-icon">📅</div>
          <div class="stat-value">{{ trainingRecordList.length }}</div>
          <div class="stat-label">总训练天数</div>
        </div>
        <div class="stat-card duration-card">
          <div class="stat-icon">⏱️</div>
          <div class="stat-value">{{ totalDuration }}</div>
          <div class="stat-label">总训练时长(分钟)</div>
        </div>
        <div class="stat-card rate-card">
          <div class="stat-icon">✅</div>
          <div class="stat-value">{{ avgCompletionRate }}%</div>
          <div class="stat-label">平均完成率</div>
        </div>
      </div>
    </div>
    
    <!-- 计划详情页面 -->
    <div v-else>
      <!-- 返回按钮和标题 -->
      <div class="page-header">
        <div class="back-btn-wrapper">
          <el-button class="back-btn" @click="backToPlanSelection">
            <el-icon><ArrowLeft /></el-icon>
            返回计划选择
          </el-button>
        </div>
        <h2 class="page-title">{{ selectedPlan?.planName }} - 训练详情</h2>
      </div>
      
      <!-- 训练动作列表 -->
      <div class="glass-card exercise-card">
        <div class="card-header">
          <h3>今日训练计划</h3>
          <div v-if="todayPlan" class="day-badge">第 {{ selectedPlan?.currentDay }} 天</div>
        </div>
        
        <div v-if="planDetails.length === 0" class="empty-state">
          <div class="empty-icon-wrapper">
            <el-icon class="empty-icon">🏋️</el-icon>
          </div>
          <p>暂无训练动作信息</p>
        </div>
        
        <div v-else>
          <div v-if="!todayPlan" class="empty-state">
            <div class="empty-icon-wrapper">
              <el-icon class="empty-icon">📅</el-icon>
            </div>
            <p>今日无训练计划</p>
          </div>
          
          <div v-else>
            <!-- 训练项列表 -->
            <div class="exercises-list">
              <div 
                v-for="(item, index) in exerciseItems" 
                :key="item.id"
                class="exercise-item"
              >
                <div class="exercise-header">
                  <h4>{{ item.content }}</h4>
                  <span class="completion-badge" :class="{ completed: exerciseCheckins[index]?.completionRate >= 100 }">
                    {{ exerciseCheckins[index]?.completionRate || 0 }}%
                  </span>
                </div>
                
                <!-- 训练量输入 -->
                <div class="exercise-inputs">
                  <div class="input-group">
                    <label>目标</label>
                    <span>{{ exerciseCheckins[index]?.targetAmount || 0 }} {{ getUnit(item.content, index) }}</span>
                  </div>
                  <div class="input-group">
                    <label>实际</label>
                    <el-input-number 
                      v-model="exerciseCheckins[index].actualAmount" 
                      :min="0" 
                      :max="exerciseCheckins[index]?.targetAmount * 2 || 100" 
                      @change="calculateCompletionRate(index)"
                      class="dark-input"
                    ></el-input-number>
                  </div>
                </div>
                
                <!-- 完成率滑块 -->
                <div class="exercise-slider">
                  <div class="slider-header">
                    <span>完成率</span>
                    <span>{{ exerciseCheckins[index]?.completionRate || 0 }}%</span>
                  </div>
                  <div class="slider-track">
                    <div 
                      class="slider-fill" 
                      :style="{ width: (exerciseCheckins[index]?.completionRate || 0) + '%' }"
                    ></div>
                    <input 
                      type="range" 
                      min="0" 
                      max="100" 
                      v-model="exerciseCheckins[index].completionRate"
                      class="slider-input"
                      @input="(e) => { exerciseCheckins[index].completionRate = parseInt((e.target as HTMLInputElement).value); calculateCompletionRate(index); }"
                    />
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 完成情况分析 -->
            <div v-if="completionAnalysis" class="analysis-card">
              <div class="analysis-header">
                <el-icon class="analysis-icon">💬</el-icon>
                <h4>完成情况分析</h4>
              </div>
              <p>{{ completionAnalysis }}</p>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 录入训练记录 -->
      <div class="glass-card record-card">
        <div class="card-header">
          <h3>录入训练记录</h3>
        </div>
        
        <div class="record-form">
          <div class="form-row">
            <div class="form-group">
              <label>训练计划</label>
              <div class="form-value">{{ selectedPlan?.planName }}</div>
            </div>
            <div class="form-group">
              <label>训练日期</label>
              <el-date-picker
                v-model="trainingRecordForm.exerciseDate"
                type="date"
                placeholder="选择训练日期"
                format="YYYY-MM-DD"
                class="dark-input"
              ></el-date-picker>
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>训练时长(分钟)</label>
              <el-input-number v-model="trainingRecordForm.duration" :min="10" :max="300" :step="5" class="dark-input"></el-input-number>
            </div>
            <div class="form-group">
              <label>训练强度</label>
              <el-select v-model="trainingRecordForm.intensity" placeholder="请选择训练强度" class="dark-select">
                <el-option v-for="option in intensityOptions" :key="option.value" :label="option.label" :value="option.value"></el-option>
              </el-select>
            </div>
          </div>
          
          <div class="form-group">
            <label>训练笔记</label>
            <el-input v-model="trainingRecordForm.notes" type="textarea" placeholder="请输入训练笔记" class="dark-input"></el-input>
          </div>
          
          <div class="form-group">
            <label>当天感悟</label>
            <el-input v-model="dailyReflection" type="textarea" placeholder="分享你今天的训练感悟..." :rows="3" class="dark-input"></el-input>
          </div>
          
          <div class="form-group">
            <label>运动不适</label>
            <el-input v-model="exerciseDiscomfort" type="textarea" placeholder="记录你在运动过程中的不适..." :rows="3" class="dark-input"></el-input>
          </div>
          
          <!-- AI解答 -->
          <div v-if="aiResponse" class="ai-response">
            <div class="response-header">
              <el-icon class="response-icon">🤖</el-icon>
              <h4>AI解答</h4>
            </div>
            <p>{{ aiResponse }}</p>
            
            <!-- 后续问题 -->
            <div class="follow-up">
              <el-input v-model="followUpQuestion" type="textarea" placeholder="输入您的后续问题..." :rows="2" class="dark-input"></el-input>
              <el-button class="send-btn" @click="sendFollowUpQuestion" :disabled="!followUpQuestion || isLoading">
                {{ isLoading ? '发送中...' : '发送问题' }}
              </el-button>
            </div>
          </div>
          
          <!-- 操作按钮 -->
          <div class="form-actions">
            <el-button class="submit-btn" @click="submitTrainingRecord">提交记录</el-button>
            <el-button class="checkin-btn" @click="submitAndCheckIn">打卡完成训练</el-button>
            <el-button 
              v-if="exerciseDiscomfort && !aiResponse && !isLoading" 
              class="ai-btn" 
              @click="getAIResponse"
            >
              获取AI解答
            </el-button>
            <el-button v-else-if="isLoading" class="loading-btn" disabled>
              <el-icon><Loading /></el-icon> 处理中...
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 训练记录历史 -->
      <div class="glass-card history-card">
        <div class="card-header">
          <h3>训练记录历史</h3>
        </div>
        
        <div v-if="planTrainingRecords.length === 0" class="empty-state">
          <div class="empty-icon-wrapper">
            <el-icon class="empty-icon">📝</el-icon>
          </div>
          <p>该计划暂无训练记录，快去添加吧！</p>
        </div>
        
        <div v-else class="history-table">
          <div class="table-header">
            <span>训练日期</span>
            <span>训练时长</span>
            <span>训练强度</span>
            <span>完成率</span>
            <span>训练笔记</span>
            <span>记录时间</span>
            <span>操作</span>
          </div>
          <div 
            v-for="record in planTrainingRecords" 
            :key="record.id" 
            class="table-row"
          >
            <span>{{ record.exerciseDate }}</span>
            <span>{{ record.duration }} 分钟</span>
            <span class="intensity-tag">{{ record.intensity === 'LOW' ? '低' : record.intensity === 'MEDIUM' ? '中' : '高' }}</span>
            <span class="rate-tag">{{ record.completionRate }}%</span>
            <span class="notes">{{ record.notes || '-' }}</span>
            <span>{{ formatDate(record.createTime) }}</span>
            <span>
              <el-button class="history-btn" @click="checkInTrainingRecord(record)">打卡</el-button>
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.training-record-container {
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

.back-btn-wrapper {
  display: flex;
  gap: 10px;
}

.back-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
  padding: 10px 20px;
  border-radius: 10px;
  font-weight: 600;
}

.glass-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  margin-bottom: 20px;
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

.day-badge {
  padding: 6px 16px;
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.2) 0%, rgba(255, 210, 63, 0.2) 100%);
  border: 1px solid rgba(255, 107, 53, 0.3);
  border-radius: 20px;
  color: #ff6b35;
  font-weight: 600;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 40px 20px;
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
  border: 2px solid rgba(255, 107, 53, 0.3);
}

.empty-icon {
  font-size: 32px;
}

.empty-state p {
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
}

/* 计划选择卡片 */
.plans-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.plan-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.plan-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
  border-color: rgba(255, 107, 53, 0.3);
}

.plan-card.selected {
  border-color: #ff6b35;
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.1) 0%, rgba(255, 210, 63, 0.05) 100%);
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.plan-header h4 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.plan-status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.plan-status.active {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.plan-description {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  margin: 0 0 12px 0;
}

.plan-meta {
  color: rgba(255, 255, 255, 0.5);
  font-size: 13px;
  margin-bottom: 16px;
}

.plan-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  flex: 1;
  padding: 8px 16px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 13px;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.select-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  color: white;
}

.detail-btn {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px;
  text-align: center;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
}

.stat-icon {
  font-size: 28px;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 6px;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

/* 训练项列表 */
.exercises-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.exercise-item {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 14px;
  padding: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.exercise-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.exercise-header h4 {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.completion-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  background: rgba(255, 107, 53, 0.2);
  color: #ff6b35;
}

.completion-badge.completed {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.exercise-inputs {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 16px;
}

.input-group {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 14px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
}

.input-group label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.input-group span {
  font-size: 14px;
  font-weight: 600;
  color: #ffffff;
}

.dark-input {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #ffffff;
  border-radius: 8px;
}

.dark-input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.exercise-slider {
  margin-top: 16px;
}

.slider-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.slider-track {
  position: relative;
  height: 8px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
}

.slider-fill {
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  background: linear-gradient(90deg, #ff6b35 0%, #ffd23f 100%);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.slider-input {
  position: absolute;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
  z-index: 1;
}

/* 完成分析卡片 */
.analysis-card {
  margin-top: 24px;
  padding: 20px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 14px;
  border-left: 4px solid #409eff;
}

.analysis-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.analysis-icon {
  font-size: 20px;
}

.analysis-header h4 {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
  margin: 0;
}

.analysis-card p {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  margin: 0;
}

/* 记录表单 */
.record-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.8);
}

.form-value {
  padding: 12px 14px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 10px;
  color: #ffffff;
  font-weight: 600;
}

.dark-select :deep(.el-select__wrapper) {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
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
  padding: 12px 32px;
  border-radius: 10px;
  font-weight: 600;
}

.checkin-btn {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
  color: white;
  padding: 12px 32px;
  border-radius: 10px;
  font-weight: 600;
}

.ai-btn {
  background: rgba(64, 158, 255, 0.2);
  border: 1px solid rgba(64, 158, 255, 0.4);
  color: #409eff;
  padding: 12px 32px;
  border-radius: 10px;
  font-weight: 600;
}

.loading-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.5);
  padding: 12px 32px;
  border-radius: 10px;
}

/* AI响应 */
.ai-response {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 14px;
  padding: 20px;
  margin-top: 20px;
}

.response-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.response-icon {
  font-size: 20px;
}

.response-header h4 {
  font-size: 16px;
  font-weight: 600;
  color: #ff6b35;
  margin: 0;
}

.ai-response p {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  margin: 0;
}

.follow-up {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}

.follow-up .dark-input {
  flex: 1;
}

.send-btn {
  background: rgba(64, 158, 255, 0.2);
  border: 1px solid rgba(64, 158, 255, 0.4);
  color: #409eff;
  padding: 0 24px;
  border-radius: 10px;
  font-weight: 600;
}

/* 历史记录表格 */
.history-table {
  overflow-x: auto;
}

.table-header {
  display: grid;
  grid-template-columns: 120px 100px 100px 100px 1fr 150px 80px;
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
  grid-template-columns: 120px 100px 100px 100px 1fr 150px 80px;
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

.rate-tag {
  font-weight: 600;
  color: #67c23a;
}

.notes {
  color: rgba(255, 255, 255, 0.6);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-btn {
  background: rgba(103, 194, 58, 0.2);
  border: 1px solid rgba(103, 194, 58, 0.4);
  color: #67c23a;
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .plans-grid {
    grid-template-columns: 1fr;
  }
  
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .exercise-inputs {
    grid-template-columns: 1fr;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .form-actions {
    flex-wrap: wrap;
  }
  
  .follow-up {
    flex-direction: column;
  }
  
  .table-header, .table-row {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .table-header span:nth-child(n+5), .table-row span:nth-child(n+5) {
    display: none;
  }
}
</style>