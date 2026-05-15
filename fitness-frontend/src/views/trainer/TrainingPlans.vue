<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElTable, ElTableColumn, ElPagination, ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElDatePicker, ElTag, ElMessage } from 'element-plus'
import { get, post, put } from '@/utils/axios'

// 定义类型
interface TrainingPlan {
  id: number;
  planName: string;
  userId: number;
  planDescription: string;
  weekCount: number;
  status: string;
  createTime: string;
  updateTime: string;
  studentName?: string;
}

interface FormData {
  id: string;
  planName: string;
  userId: string;
  studentName: string;
  startDate: string;
  endDate: string;
  status: string;
  planDescription: string;
  weekCount: number;
  exercises: any[];
}

interface Student {
  id: number;
  username: string;
  phone: string;
}

// 当前教练信息
const currentTrainer = ref<any>(null)
// 学员列表
const students = ref<Student[]>([])

// 训练计划列表数据
const trainingPlans = ref<TrainingPlan[]>([])
// 加载状态
const loading = ref(false)
// 分页参数
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 搜索条件
const searchForm = ref({
  planName: '',
  studentId: '',
  status: ''
})

// 对话框相关
const dialogVisible = ref(false)
const currentPlan = ref<TrainingPlan | null>(null)
const formTitle = ref('')
const form = ref<FormData>({
  id: '',
  planName: '',
  studentId: '',
  studentName: '',
  startDate: '',
  endDate: '',
  status: 'active',
  description: '',
  exercises: []
})

// 查看计划对话框
const viewDialogVisible = ref(false)
const viewPlan = ref<TrainingPlan | null>(null)
const currentDay = ref(0)
const trainingRecords = ref<any[]>([])
const dailyExercises = ref<any[]>([])

// 获取当前教练信息
const getCurrentTrainer = async () => {
  try {
    const response = await get('/api/user/auth/current-user')
    if (response.data) {
      currentTrainer.value = response.data
    }
  } catch (error) {
    console.error('获取当前教练信息失败:', error)
    ElMessage.error('获取当前教练信息失败')
  }
}

// 获取学员列表
const getStudents = async () => {
  try {
    const response = await get('/api/user/auth/students')
    if (response.data) {
      students.value = response.data
    }
  } catch (error) {
    console.error('获取学员列表失败:', error)
    ElMessage.error('获取学员列表失败')
  }
}

// 获取训练计划列表
const getTrainingPlans = async () => {
  if (!currentTrainer.value) {
    await getCurrentTrainer()
  }
  
  loading.value = true
  try {
    const response = await get(`/api/training/plan/trainer/${currentTrainer.value.id}`)
    if (response.data) {
      // 为每个训练计划添加学员名称
      const plans = response.data
      for (const plan of plans) {
        const student = students.value.find(s => s.id === plan.userId)
        plan.studentName = student ? student.username : '未知学员'
        // 默认为非当前计划
        plan.isCurrent = false
      }
      
      // 获取每个学员的当前计划
      const studentIds = [...new Set(plans.map(plan => plan.userId))]
      for (const userId of studentIds) {
        try {
          const currentPlanResponse = await get(`/api/training/plan/user/${userId}/current`)
          if (currentPlanResponse.data) {
            const currentPlanId = currentPlanResponse.data.id
            // 标记当前计划
            const plan = plans.find(p => p.id === currentPlanId)
            if (plan) {
              plan.isCurrent = true
            }
          }
        } catch (error) {
          console.error(`获取学员 ${userId} 的当前计划失败:`, error)
        }
      }
      
      // 只显示当前计划
      const currentPlans = plans.filter(plan => plan.isCurrent)
      trainingPlans.value = currentPlans
      total.value = currentPlans.length
    }
  } catch (error) {
    console.error('获取训练计划列表失败:', error)
    ElMessage.error('获取训练计划列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索训练计划
const searchTrainingPlans = async () => {
  if (!currentTrainer.value) {
    await getCurrentTrainer()
  }
  
  currentPage.value = 1
  loading.value = true
  try {
    const response = await get(`/api/training/plan/trainer/${currentTrainer.value.id}/search`, {
      keyword: searchForm.value.planName
    })
    if (response.data) {
      // 为每个训练计划添加学员名称
      const plans = response.data
      for (const plan of plans) {
        const student = students.value.find(s => s.id === plan.userId)
        plan.studentName = student ? student.username : '未知学员'
        // 默认为非当前计划
        plan.isCurrent = false
      }
      
      // 获取每个学员的当前计划
      const studentIds = [...new Set(plans.map(plan => plan.userId))]
      for (const userId of studentIds) {
        try {
          const currentPlanResponse = await get(`/api/training/plan/user/${userId}/current`)
          if (currentPlanResponse.data) {
            const currentPlanId = currentPlanResponse.data.id
            // 标记当前计划
            const plan = plans.find(p => p.id === currentPlanId)
            if (plan) {
              plan.isCurrent = true
            }
          }
        } catch (error) {
          console.error(`获取学员 ${userId} 的当前计划失败:`, error)
        }
      }
      
      // 只显示当前计划
      const currentPlans = plans.filter(plan => plan.isCurrent)
      trainingPlans.value = currentPlans
      total.value = currentPlans.length
    }
  } catch (error) {
    console.error('搜索训练计划失败:', error)
    ElMessage.error('搜索训练计划失败')
  } finally {
    loading.value = false
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    planName: '',
    studentId: '',
    status: ''
  }
  currentPage.value = 1
  getTrainingPlans()
}

// 打开训练计划对话框
const openPlanDialog = (plan: TrainingPlan | null, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  if (plan) {
    currentPlan.value = plan
    form.value = { 
      id: plan.id.toString(),
      planName: plan.planName,
      userId: plan.userId.toString(),
      studentName: plan.studentName || '',
      startDate: '',
      endDate: '',
      status: plan.status,
      planDescription: plan.planDescription,
      weekCount: plan.weekCount,
      exercises: []
    }
  } else {
    currentPlan.value = null
    form.value = {
      id: '',
      planName: '',
      userId: '',
      studentName: '',
      startDate: '',
      endDate: '',
      status: 'ACTIVE',
      planDescription: '',
      weekCount: 4,
      exercises: []
    }
  }
}

// 关闭对话框
const closeDialog = () => {
  dialogVisible.value = false
  form.value = {
    id: '',
    planName: '',
    userId: '',
    studentName: '',
    startDate: '',
    endDate: '',
    status: '',
    planDescription: '',
    weekCount: 4,
    exercises: []
  }
}

// 保存训练计划
const saveTrainingPlan = async () => {
  try {
    if (form.value.id) {
      // 更新训练计划
      await put('/api/training/plan', {
        id: form.value.id,
        planName: form.value.planName,
        planDescription: form.value.planDescription,
        userId: form.value.userId,
        weekCount: form.value.weekCount,
        status: form.value.status
      })
    } else {
      // 新建训练计划
      await post('/api/training/plan', {
        planName: form.value.planName,
        planDescription: form.value.planDescription,
        userId: form.value.userId,
        weekCount: form.value.weekCount,
        status: form.value.status
      })
    }
    ElMessage.success('保存成功')
    closeDialog()
    getTrainingPlans()
  } catch (error) {
    console.error('保存训练计划失败:', error)
    ElMessage.error('保存训练计划失败')
  }
}

// 打开查看计划对话框
const openViewDialog = async (plan: TrainingPlan) => {
  viewPlan.value = plan
  viewDialogVisible.value = true
  // 确保学员列表已加载
  if (students.value.length === 0) {
    await getStudents()
  }
  // 获取训练计划详情
  await getPlanDetails(plan.id)
  // 获取训练记录
  await getTrainingRecords(plan.id, plan.userId)
}

// 关闭查看计划对话框
const closeViewDialog = () => {
  viewDialogVisible.value = false
  viewPlan.value = null
  currentDay.value = 0
  trainingRecords.value = []
  dailyExercises.value = []
}

// 获取训练计划详情
const getPlanDetails = async (planId: number) => {
  try {
    const response = await get(`/api/training/plan/${planId}`)
    if (response.data) {
      viewPlan.value = response.data
      // 设置学员名称
      if (viewPlan.value.userId) {
        const student = students.value.find(s => s.id === viewPlan.value.userId)
        if (student) {
          viewPlan.value.studentName = student.username
        }
      }
      // 计算当前天数
      if (viewPlan.value.startDate) {
        const startDate = new Date(viewPlan.value.startDate)
        const today = new Date()
        const diffTime = Math.abs(today.getTime() - startDate.getTime())
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
        currentDay.value = diffDays
      } else {
        // 如果没有开始日期，设置为1天
        currentDay.value = 1
      }
    }
  } catch (error) {
    console.error('获取训练计划详情失败:', error)
    ElMessage.error('获取训练计划详情失败')
  }
}

// 获取训练记录
const getTrainingRecords = async (planId: number, userId: number) => {
  try {
    console.log('调用getTrainingRecords - planId:', planId, 'userId:', userId)
    const response = await get(`/api/training/record/user/${userId}`)
    console.log('获取训练记录响应:', response)
    if (response.data) {
      console.log('训练记录数据:', response.data)
      // 直接使用所有训练记录，不进行过滤
      console.log('所有训练记录:', response.data)
      trainingRecords.value = response.data
    }
  } catch (error) {
    console.error('获取训练记录失败:', error)
    ElMessage.error('获取训练记录失败')
  }
}

// 获取当天训练内容
const getDailyExercises = (day: number) => {
  if (!viewPlan.value || !viewPlan.value.exercises) {
    return []
  }
  // 这里需要根据实际的训练计划结构来获取当天的训练内容
  // 假设训练计划的exercises字段是一个数组，每个元素包含day字段
  return viewPlan.value.exercises.filter((exercise: any) => exercise.day === day)
}

// 初始化加载数据
onMounted(async () => {
  await getCurrentTrainer()
  await getStudents()
  await getTrainingPlans()
})
</script>

<template>
  <div class="training-plans-container">
    <h2>训练计划管理</h2>
    
    <!-- 搜索区域 -->
    <div class="search-area" style="margin-bottom: 20px; padding: 15px; background-color: #f5f7fa; border-radius: 4px;">
      <el-form :inline="true" :model="searchForm" label-position="left">
        <el-form-item label="计划名称">
          <el-input v-model="searchForm.planName" placeholder="请输入计划名称"></el-input>
        </el-form-item>
        <el-form-item label="学员ID">
          <el-input v-model="searchForm.studentId" placeholder="请输入学员ID"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value=""></el-option>
            <el-option label="进行中" value="active"></el-option>
            <el-option label="已完成" value="completed"></el-option>
            <el-option label="已暂停" value="paused"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchTrainingPlans">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="openPlanDialog(null, '新建训练计划')">新建计划</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 训练计划列表 -->
    <el-table :data="trainingPlans" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="计划ID" width="80"></el-table-column>
      <el-table-column prop="planName" label="计划名称" width="150"></el-table-column>
      <el-table-column prop="userId" label="学员ID" width="100"></el-table-column>
      <el-table-column prop="studentName" label="学员名称" width="120"></el-table-column>
      <el-table-column prop="createTime" label="创建日期" width="150">
        <template #default="scope">
          {{ new Date(scope.row.createTime).toLocaleDateString() }}
        </template>
      </el-table-column>
      <el-table-column prop="weekCount" label="训练周期(周)" width="120"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag 
            :type="scope.row.status === 'ACTIVE' ? 'success' : scope.row.status === 'COMPLETED' ? 'info' : 'warning'"
          >
            {{ scope.row.status === 'ACTIVE' ? '进行中' : scope.row.status === 'COMPLETED' ? '已完成' : '已暂停' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isCurrent" label="当前计划" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.isCurrent" type="primary">是</el-tag>
          <el-tag v-else type="info">否</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openViewDialog(scope.row)">查看</el-button>
          <el-button type="warning" size="small" @click="openPlanDialog(scope.row, '编辑训练计划')">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination" style="margin-top: 20px; text-align: right;">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="getTrainingPlans"
        @current-change="getTrainingPlans"
      ></el-pagination>
    </div>
    
    <!-- 训练计划详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="formTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="120px">
        <el-form-item label="计划ID">
          <el-input v-model="form.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="计划名称">
          <el-input v-model="form.planName" placeholder="请输入计划名称"></el-input>
        </el-form-item>
        <el-form-item label="学员">
          <el-select v-model="form.userId" placeholder="请选择学员">
            <el-option 
              v-for="student in students" 
              :key="student.id" 
              :label="student.username" 
              :value="student.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="训练周期">
          <el-input v-model="form.weekCount" type="number" placeholder="请输入训练周期(周)"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="进行中" value="ACTIVE"></el-option>
            <el-option label="已完成" value="COMPLETED"></el-option>
            <el-option label="已暂停" value="PAUSED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="计划描述">
          <el-textarea
            v-model="form.planDescription"
            placeholder="请输入计划描述"
            rows="4"
          ></el-textarea>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeDialog">取消</el-button>
          <el-button type="primary" @click="saveTrainingPlan">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 查看计划对话框 -->
    <el-dialog title="训练计划详情" v-model="viewDialogVisible" width="800px">
      <div v-if="viewPlan" style="padding: 20px 0">
        <div style="margin-bottom: 20px">
          <h3 style="margin: 0 0 10px 0; color: #333">{{ viewPlan.planName }}</h3>
          <p style="margin: 5px 0; color: #666; font-size: 14px;">学员: {{ viewPlan.studentName }}</p>
          <p style="margin: 5px 0; color: #666; font-size: 14px;">训练周期: {{ viewPlan.weekCount }} 周</p>
          <p style="margin: 5px 0; color: #666; font-size: 14px;">状态: {{ viewPlan.status === 'ACTIVE' ? '进行中' : viewPlan.status === 'COMPLETED' ? '已完成' : '已暂停' }}</p>
          <p style="margin: 5px 0; color: #666; font-size: 14px;">当前进度: 第 {{ currentDay }} 天</p>
          <p style="margin: 5px 0; color: #666; font-size: 14px;">计划描述: {{ viewPlan.planDescription || '暂无描述' }}</p>
        </div>
        
        <div style="margin-bottom: 20px">
          <h4 style="margin: 0 0 15px 0; color: #333;">当天训练内容</h4>
          <div v-if="getDailyExercises(currentDay).length > 0">
            <el-table :data="getDailyExercises(currentDay)" style="width: 100%" border>
              <el-table-column prop="content" label="训练内容"></el-table-column>
              <el-table-column prop="targetAmount" label="目标量"></el-table-column>
              <el-table-column prop="unit" label="单位"></el-table-column>
            </el-table>
          </div>
          <div v-else style="text-align: center; padding: 20px; color: #999;">
            当天暂无训练内容
          </div>
        </div>
        
        <div>
          <h4 style="margin: 0 0 15px 0; color: #333;">训练记录</h4>
          <div v-if="trainingRecords.length > 0">
            <el-table :data="trainingRecords" style="width: 100%" border>
              <el-table-column prop="recordDate" label="训练日期" width="120"></el-table-column>
              <el-table-column prop="duration" label="训练时长(分钟)" width="120"></el-table-column>
              <el-table-column prop="completionRate" label="完成率(%)" width="100"></el-table-column>
              <el-table-column prop="notes" label="备注"></el-table-column>
            </el-table>
          </div>
          <div v-else style="text-align: center; padding: 20px; color: #999;">
            暂无训练记录
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeViewDialog">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
/* 训练计划管理页面样式 */
.training-plans-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>