<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElTable, ElTableColumn, ElPagination, ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTag, ElDescriptions, ElDescriptionsItem, ElDatePicker, ElInputNumber, ElCard, ElEmpty } from 'element-plus'
import { useUserStore } from '../../store'
import { get, post, put, del } from '../../utils/axios'

const userStore = useUserStore()

interface Student {
  id: number;
  username: string;
  phone: string;
  email: string;
  trainerId: number;
  role: string;
}

interface FormData {
  id: string;
  username: string;
  phone: string;
  email: string;
}

const students = ref<Student[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = ref({ username: '', phone: '' })

const dialogVisible = ref(false)
const currentStudent = ref<Student | null>(null)
const formTitle = ref('')
const form = ref<FormData>({ id: '', username: '', phone: '', email: '', status: '' })

// 身体数据对话框
const bodyDataVisible = ref(false)
const bodyDataList = ref<any[]>([])
const bodyDataLoading = ref(false)
const currentBodyDataStudent = ref<Student | null>(null)

// 饮食偏好对话框
const dietaryVisible = ref(false)
const dietaryPreference = ref<any>(null)
const dietaryAdvice = ref<any>(null)
const dietaryLoading = ref(false)
const currentDietaryStudent = ref<Student | null>(null)

// 饮食计划对话框
const nutritionPlanVisible = ref(false)
const nutritionPlans = ref<any[]>([])
const nutritionPlanLoading = ref(false)
const currentNutritionStudent = ref<Student | null>(null)
const planDetailVisible = ref(false)
const selectedPlan = ref<any>(null)
const planDetails = ref<any[]>([])
const createPlanVisible = ref(false)
const createPlanForm = ref({
  userId: 0, planName: '', planDescription: '', goalType: 'WEIGHT_LOSS',
  dailyCalories: 2000, proteinIntake: 120, carbohydrateIntake: 250, fatIntake: 60,
  startDate: '', endDate: '', status: 'ACTIVE'
})

const getStudents = async () => {
  loading.value = true
  try {
    const response = await get('/api/user/auth/students', {
      username: searchForm.value.username,
      phone: searchForm.value.phone
    })
    if (response.data) {
      students.value = response.data
      total.value = response.data.length
    }
    loading.value = false
  } catch (error) {
    console.error('获取学员列表失败:', error)
    ElMessage.error('获取学员列表失败')
    loading.value = false
  }
}

const searchStudents = () => { currentPage.value = 1; getStudents() }
const resetSearch = () => { searchForm.value = { username: '', phone: '', status: '' }; currentPage.value = 1; getStudents() }

const openStudentDialog = (student: Student | null, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  if (student) {
    currentStudent.value = student
    form.value = { ...student }
  } else {
    currentStudent.value = null
    form.value = { id: '', username: '', phone: '', email: '', status: 'active' }
  }
}

const closeDialog = () => {
  dialogVisible.value = false
  form.value = { id: '', username: '', phone: '', email: '' }
}

const saveStudent = async () => {
  if (!currentStudent.value) { ElMessage.warning('请选择一个学员'); return }
  try {
    await put('/api/user', { ...form.value, id: currentStudent.value.id })
    ElMessage.success('保存成功')
    closeDialog()
    getStudents()
  } catch (error) {
    console.error('保存学员信息失败:', error)
    ElMessage.error('保存学员信息失败')
  }
}

// ========== 身体数据 ==========
const openBodyData = (student: Student) => {
  currentBodyDataStudent.value = student
  bodyDataVisible.value = true
  loadBodyData(student.id)
}

const loadBodyData = async (userId: number) => {
  bodyDataLoading.value = true
  try {
    const response = await get(`/api/user/body-data/user/${userId}`)
    bodyDataList.value = response.data || []
  } catch (error) {
    console.error('获取身体数据失败:', error)
    bodyDataList.value = []
  } finally {
    bodyDataLoading.value = false
  }
}

const calcBMI = (data: any) => {
  if (!data.height || !data.weight) return '-'
  return (data.weight / ((data.height / 100) ** 2)).toFixed(1)
}

const getBMITag = (bmi: number) => {
  if (bmi < 18.5) return 'danger'
  if (bmi < 24) return 'success'
  if (bmi < 28) return 'warning'
  return 'danger'
}

const getBMIStatus = (bmi: number) => {
  if (bmi < 18.5) return '偏瘦'
  if (bmi < 24) return '正常'
  if (bmi < 28) return '偏胖'
  return '肥胖'
}

// ========== 饮食偏好与建议 ==========
const openDietary = (student: Student) => {
  currentDietaryStudent.value = student
  dietaryVisible.value = true
  loadDietaryData(student.id)
}

const loadDietaryData = async (userId: number) => {
  dietaryLoading.value = true
  try {
    const [prefRes, adviceRes] = await Promise.all([
      get(`/api/diet/preference/user/${userId}`),
      get(`/api/diet/advice/user/${userId}`)
    ])
    dietaryPreference.value = prefRes.data || null
    dietaryAdvice.value = adviceRes.data || null
  } catch (error) {
    console.error('获取饮食数据失败:', error)
  } finally {
    dietaryLoading.value = false
  }
}

const getGoalTypeName = (type: string) => {
  const map: Record<string, string> = { 'WEIGHT_LOSS': '减脂', 'MUSCLE_GAIN': '增肌', 'SHAPING': '塑形', 'MAINTENANCE': '维持' }
  return map[type] || type || '未设置'
}

// ========== 饮食计划管理 ==========
const openNutritionPlan = (student: Student) => {
  currentNutritionStudent.value = student
  nutritionPlanVisible.value = true
  planDetailVisible.value = false
  createPlanVisible.value = false
  loadNutritionPlans(student.id)
}

const loadNutritionPlans = async (userId: number) => {
  nutritionPlanLoading.value = true
  try {
    const response = await get(`/api/nutrition/plan/list/user/${userId}`)
    nutritionPlans.value = response.data || []
  } catch (error) {
    console.error('获取营养计划失败:', error)
    nutritionPlans.value = []
  } finally {
    nutritionPlanLoading.value = false
  }
}

const generateNutritionPlan = async (userId: number) => {
  try {
    await post('/api/nutrition/plan', { userId })
    ElMessage.success('营养计划生成成功')
    loadNutritionPlans(userId)
  } catch (error: any) {
    ElMessage.error('生成失败: ' + (error.message || '未知错误'))
  }
}

const viewPlanDetails = async (plan: any) => {
  selectedPlan.value = plan
  try {
    const response = await get(`/api/nutrition/plan/${plan.id}/details`)
    planDetails.value = response.data || []
    planDetailVisible.value = true
  } catch (error) {
    console.error('获取计划详情失败:', error)
    planDetails.value = []
    planDetailVisible.value = true
  }
}

const backToPlanList = () => {
  planDetailVisible.value = false
  createPlanVisible.value = false
}

const openCreatePlan = () => {
  createPlanForm.value = {
    userId: currentNutritionStudent.value?.id || 0,
    planName: '', planDescription: '', goalType: 'WEIGHT_LOSS',
    dailyCalories: 2000, proteinIntake: 120, carbohydrateIntake: 250, fatIntake: 60,
    startDate: '', endDate: '', status: 'ACTIVE'
  }
  createPlanVisible.value = true
}

const submitCreatePlan = async () => {
  if (!createPlanForm.value.planName) { ElMessage.warning('请输入计划名称'); return }
  try {
    await post('/api/nutrition/plan', createPlanForm.value)
    ElMessage.success('饮食计划发布成功')
    backToPlanList()
    loadNutritionPlans(currentNutritionStudent.value!.id)
  } catch (error: any) {
    ElMessage.error('创建失败: ' + (error.message || '未知错误'))
  }
}

const deletePlan = async (planId: number) => {
  try {
    await del(`/api/nutrition/plan/${planId}`)
    ElMessage.success('删除成功')
    loadNutritionPlans(currentNutritionStudent.value!.id)
  } catch (error: any) {
    ElMessage.error('删除失败: ' + (error.message || '未知错误'))
  }
}

const getMealTypeName = (type: string) => {
  const map: Record<string, string> = { 'BREAKFAST': '早餐', 'LUNCH': '午餐', 'DINNER': '晚餐', 'SNACK': '加餐' }
  return map[type] || type
}

const getDayName = (day: number) => {
  const days = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']
  return days[day] || `第${day}天`
}

onMounted(() => { getStudents() })
</script>

<template>
  <div class="students-container">
    <h2>学员管理</h2>

    <div class="search-area" style="margin-bottom: 20px; padding: 15px; background-color: #f5f7fa; border-radius: 4px;">
      <el-form :inline="true" :model="searchForm" label-position="left">
        <el-form-item label="学员名称">
          <el-input v-model="searchForm.username" placeholder="请输入学员名称"></el-input>
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchStudents">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="students" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="学员ID" width="80"></el-table-column>
      <el-table-column prop="username" label="学员名称" width="120"></el-table-column>
      <el-table-column prop="phone" label="手机号码" width="150"></el-table-column>
      <el-table-column prop="email" label="邮箱" width="180"></el-table-column>
      <el-table-column prop="role" label="角色" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.role === 'TRAINER' ? 'warning' : 'success'">
            {{ scope.row.role === 'TRAINER' ? '教练' : '学员' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="420" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openStudentDialog(scope.row, '查看学员详情')">详情</el-button>
          <el-button type="warning" size="small" @click="openStudentDialog(scope.row, '编辑学员信息')">编辑</el-button>
          <el-button type="success" size="small" @click="openBodyData(scope.row)">身体数据</el-button>
          <el-button type="info" size="small" @click="openDietary(scope.row)">饮食偏好</el-button>
          <el-button size="small" style="background:#7C6FF7;border-color:#7C6FF7;color:white" @click="openNutritionPlan(scope.row)">饮食计划</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination" style="margin-top: 20px; text-align: right;">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="getStudents"
        @current-change="getStudents"
      ></el-pagination>
    </div>

    <!-- 学员详情/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="formTitle" width="500px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px">
        <el-form-item label="学员ID"><el-input v-model="form.id" disabled></el-input></el-form-item>
        <el-form-item label="学员名称"><el-input v-model="form.username"></el-input></el-form-item>
        <el-form-item label="手机号码"><el-input v-model="form.phone"></el-input></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email"></el-input></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="saveStudent">保存</el-button>
      </template>
    </el-dialog>

    <!-- 身体数据对话框 -->
    <el-dialog v-model="bodyDataVisible" :title="(currentBodyDataStudent?.username || '学员') + ' - 身体数据'" width="900px" :close-on-click-modal="false">
      <el-table :data="bodyDataList" stripe v-loading="bodyDataLoading" max-height="400">
        <el-table-column prop="createTime" label="记录时间" width="160">
          <template #default="scope">{{ scope.row.createTime ? new Date(scope.row.createTime).toLocaleString('zh-CN') : '-' }}</template>
        </el-table-column>
        <el-table-column prop="height" label="身高(cm)" width="90"></el-table-column>
        <el-table-column prop="weight" label="体重(kg)" width="90"></el-table-column>
        <el-table-column label="BMI" width="100">
          <template #default="scope">
            <el-tag :type="getBMITag(Number(calcBMI(scope.row)))" size="small">
              {{ calcBMI(scope.row) }} {{ getBMIStatus(Number(calcBMI(scope.row))) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="bodyFatRate" label="体脂率(%)" width="90"></el-table-column>
        <el-table-column prop="muscleMass" label="肌肉量(kg)" width="90"></el-table-column>
        <el-table-column prop="waistCircumference" label="腰围(cm)" width="80"></el-table-column>
        <el-table-column prop="hipCircumference" label="臀围(cm)" width="80"></el-table-column>
        <el-table-column prop="heartRate" label="心率" width="70"></el-table-column>
      </el-table>
      <el-empty v-if="!bodyDataLoading && bodyDataList.length === 0" description="暂无身体数据记录" />
    </el-dialog>

    <!-- 饮食偏好与建议对话框 -->
    <el-dialog v-model="dietaryVisible" :title="(currentDietaryStudent?.username || '学员') + ' - 饮食偏好与建议'" width="700px" :close-on-click-modal="false">
      <div v-loading="dietaryLoading">
        <!-- 饮食偏好 -->
        <el-card shadow="never" style="margin-bottom: 16px;">
          <template #header><h4 style="margin:0;">饮食偏好</h4></template>
          <div v-if="dietaryPreference">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="口味偏好">{{ dietaryPreference.tastePreference || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="饮食限制">{{ dietaryPreference.dietaryRestrictions || '无' }}</el-descriptions-item>
              <el-descriptions-item label="喜爱食物">{{ dietaryPreference.favoriteFoods || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="不喜爱食物">{{ dietaryPreference.dislikedFoods || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="餐次频率">{{ dietaryPreference.mealFrequency || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="零食偏好">{{ dietaryPreference.snackPreference || '未设置' }}</el-descriptions-item>
            </el-descriptions>
          </div>
          <el-empty v-else description="学员未设置饮食偏好" :image-size="60" />
        </el-card>

        <!-- 饮食建议 -->
        <el-card shadow="never">
          <template #header><h4 style="margin:0;">最新饮食建议</h4></template>
          <div v-if="dietaryAdvice">
            <el-descriptions :column="2" border style="margin-bottom: 12px;">
              <el-descriptions-item label="健身目标">{{ getGoalTypeName(dietaryAdvice.goalType) }}</el-descriptions-item>
              <el-descriptions-item label="每日热量">{{ dietaryAdvice.dailyCalories || 0 }} kcal</el-descriptions-item>
              <el-descriptions-item label="蛋白质">{{ dietaryAdvice.proteinIntake || 0 }} g</el-descriptions-item>
              <el-descriptions-item label="碳水化合物">{{ dietaryAdvice.carbohydrateIntake || 0 }} g</el-descriptions-item>
              <el-descriptions-item label="脂肪">{{ dietaryAdvice.fatIntake || 0 }} g</el-descriptions-item>
              <el-descriptions-item label="生成时间">{{ dietaryAdvice.createTime ? new Date(dietaryAdvice.createTime).toLocaleString('zh-CN') : '-' }}</el-descriptions-item>
            </el-descriptions>
            <div style="background:#f5f7fa;padding:12px;border-radius:8px;white-space:pre-wrap;line-height:1.8;">{{ dietaryAdvice.adviceContent || '暂无建议内容' }}</div>
          </div>
          <el-empty v-else description="暂无饮食建议" :image-size="60" />
        </el-card>
      </div>
    </el-dialog>

    <!-- 饮食计划管理对话框 -->
    <el-dialog v-model="nutritionPlanVisible" :title="(currentNutritionStudent?.username || '学员') + ' - 饮食计划管理'" width="900px" :close-on-click-modal="false">
      <!-- 计划列表视图 -->
      <div v-if="!planDetailVisible && !createPlanVisible">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;">
          <span style="color:#666;">共 {{ nutritionPlans.length }} 个计划</span>
          <div style="display:flex;gap:8px;">
            <el-button type="primary" size="small" @click="generateNutritionPlan(currentNutritionStudent!.id)">自动生成计划</el-button>
            <el-button type="success" size="small" @click="openCreatePlan">手动创建计划</el-button>
          </div>
        </div>

        <div v-loading="nutritionPlanLoading">
          <div v-if="nutritionPlans.length > 0">
            <div v-for="plan in nutritionPlans" :key="plan.id" style="display:flex;justify-content:space-between;align-items:center;padding:14px 16px;margin-bottom:10px;background:#f8f9fa;border-radius:10px;border:1px solid #e9ecef;">
              <div style="flex:1;">
                <div style="display:flex;align-items:center;gap:10px;margin-bottom:6px;">
                  <strong style="font-size:15px;">{{ plan.planName }}</strong>
                  <el-tag :type="plan.status === 'ACTIVE' ? 'success' : 'info'" size="small">{{ plan.status === 'ACTIVE' ? '进行中' : '已结束' }}</el-tag>
                  <el-tag size="small" type="warning">{{ getGoalTypeName(plan.goalType) }}</el-tag>
                </div>
                <div style="display:flex;gap:20px;font-size:13px;color:#666;">
                  <span>🔥 {{ plan.dailyCalories }} kcal/天</span>
                  <span>💪 蛋白质 {{ plan.proteinIntake }}g</span>
                  <span>🍞 碳水 {{ plan.carbohydrateIntake }}g</span>
                  <span>🥑 脂肪 {{ plan.fatIntake }}g</span>
                  <span>📅 {{ plan.startDate }} ~ {{ plan.endDate }}</span>
                </div>
              </div>
              <div style="display:flex;gap:6px;">
                <el-button size="small" type="primary" @click="viewPlanDetails(plan)">查看详情</el-button>
                <el-button size="small" type="danger" @click="deletePlan(plan.id)">删除</el-button>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无饮食计划">
            <el-button type="primary" @click="generateNutritionPlan(currentNutritionStudent!.id)">自动生成一份</el-button>
          </el-empty>
        </div>
      </div>

      <!-- 计划详情视图 -->
      <div v-if="planDetailVisible">
        <div style="margin-bottom:12px;">
          <el-button size="small" @click="backToPlanList">← 返回列表</el-button>
        </div>
        <div v-if="selectedPlan">
          <el-descriptions :column="3" border style="margin-bottom:16px;">
            <el-descriptions-item label="计划名称">{{ selectedPlan.planName }}</el-descriptions-item>
            <el-descriptions-item label="目标类型">{{ getGoalTypeName(selectedPlan.goalType) }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="selectedPlan.status === 'ACTIVE' ? 'success' : 'info'" size="small">{{ selectedPlan.status === 'ACTIVE' ? '进行中' : '已结束' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="每日热量">{{ selectedPlan.dailyCalories }} kcal</el-descriptions-item>
            <el-descriptions-item label="蛋白质">{{ selectedPlan.proteinIntake }}g</el-descriptions-item>
            <el-descriptions-item label="碳水化合物">{{ selectedPlan.carbohydrateIntake }}g</el-descriptions-item>
            <el-descriptions-item label="脂肪">{{ selectedPlan.fatIntake }}g</el-descriptions-item>
            <el-descriptions-item label="开始日期">{{ selectedPlan.startDate }}</el-descriptions-item>
            <el-descriptions-item label="结束日期">{{ selectedPlan.endDate }}</el-descriptions-item>
          </el-descriptions>

          <!-- 按天分组显示餐单 -->
          <h4 style="margin:16px 0 12px;">每日饮食安排</h4>
          <div v-if="planDetails.length > 0">
            <div v-for="day in 7" :key="day" style="margin-bottom:16px;">
              <h5 style="margin:0 0 8px;color:#7C6FF7;">{{ getDayName(day) }}</h5>
              <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:8px;">
                <div v-for="detail in planDetails.filter(d => d.dayOfWeek === day)" :key="detail.id"
                  style="background:#f8f9fa;border-radius:8px;padding:10px;border:1px solid #e9ecef;">
                  <div style="font-weight:600;color:#7C6FF7;margin-bottom:4px;">{{ getMealTypeName(detail.mealType) }}</div>
                  <div style="font-size:13px;color:#666;">{{ detail.calories }} kcal</div>
                  <div style="font-size:12px;color:#999;margin-top:4px;">
                    <span style="color:#409eff;">蛋白{{ detail.protein?.toFixed(0) }}g</span>
                    <span style="color:#67c23a;margin-left:6px;">碳水{{ detail.carbohydrate?.toFixed(0) }}g</span>
                    <span style="color:#faad14;margin-left:6px;">脂肪{{ detail.fat?.toFixed(0) }}g</span>
                  </div>
                  <div style="font-size:12px;color:#666;margin-top:6px;">💡 {{ detail.foodSuggestions || '暂无建议' }}</div>
                </div>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无详细餐单" />
        </div>
      </div>

      <!-- 手动创建计划视图 -->
      <div v-if="createPlanVisible">
        <div style="margin-bottom:12px;">
          <el-button size="small" @click="backToPlanList">← 返回列表</el-button>
        </div>
        <h4 style="margin:0 0 16px;">创建饮食计划</h4>
        <el-form :model="createPlanForm" label-width="110px">
          <el-form-item label="计划名称" required>
            <el-input v-model="createPlanForm.planName" placeholder="例如：减脂饮食计划"></el-input>
          </el-form-item>
          <el-form-item label="计划描述">
            <el-input v-model="createPlanForm.planDescription" type="textarea" :rows="2" placeholder="可选描述"></el-input>
          </el-form-item>
          <el-form-item label="目标类型">
            <el-select v-model="createPlanForm.goalType">
              <el-option label="减脂" value="WEIGHT_LOSS"></el-option>
              <el-option label="增肌" value="MUSCLE_GAIN"></el-option>
              <el-option label="塑形" value="SHAPING"></el-option>
              <el-option label="维持" value="MAINTENANCE"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="每日热量(kcal)">
            <el-input-number v-model="createPlanForm.dailyCalories" :min="500" :max="5000" :step="50"></el-input-number>
          </el-form-item>
          <el-form-item label="蛋白质(g)">
            <el-input-number v-model="createPlanForm.proteinIntake" :min="0" :max="500" :step="5"></el-input-number>
          </el-form-item>
          <el-form-item label="碳水化合物(g)">
            <el-input-number v-model="createPlanForm.carbohydrateIntake" :min="0" :max="800" :step="5"></el-input-number>
          </el-form-item>
          <el-form-item label="脂肪(g)">
            <el-input-number v-model="createPlanForm.fatIntake" :min="0" :max="200" :step="5"></el-input-number>
          </el-form-item>
          <el-form-item label="开始日期">
            <el-date-picker v-model="createPlanForm.startDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD"></el-date-picker>
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker v-model="createPlanForm.endDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD"></el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitCreatePlan">发布计划</el-button>
            <el-button @click="backToPlanList">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.students-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>
