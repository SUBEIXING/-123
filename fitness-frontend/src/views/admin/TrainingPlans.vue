<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { get } from '../../utils/axios'

// 定义类型
interface TrainingPlan {
  id: number;
  planName: string;
  target: string;
  duration: number;
  difficulty: string;
  exerciseCount: number;
  studentCount: number;
  status: string;
  createdAt: string;
  updatedAt: string;
  userId?: number;
}

// 训练计划原始数据
const allPlans = ref<TrainingPlan[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)

// 搜索条件
const searchForm = ref({
  planName: '',
  target: '',
  difficulty: '',
  status: ''
})

// 对话框
const dialogVisible = ref(false)
const currentPlan = ref<TrainingPlan | null>(null)
const formTitle = ref('')

// 过滤
const filteredPlans = computed(() => {
  let result = allPlans.value
  if (searchForm.value.planName) {
    result = result.filter(p => p.planName && p.planName.includes(searchForm.value.planName))
  }
  if (searchForm.value.target) {
    result = result.filter(p => p.target === searchForm.value.target)
  }
  if (searchForm.value.difficulty) {
    result = result.filter(p => p.difficulty === searchForm.value.difficulty)
  }
  if (searchForm.value.status) {
    const s = searchForm.value.status.toLowerCase()
    result = result.filter(p => p.status && p.status.toLowerCase() === s)
  }
  return result
})

const trainingPlans = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredPlans.value.slice(start, start + pageSize.value)
})

const total = computed(() => filteredPlans.value.length)

// 获取所有用户的训练计划
const getTrainingPlans = async () => {
  loading.value = true
  try {
    // 先获取所有用户
    const usersResp = await get('/api/user/admin/users')
    const pageData = usersResp.data || usersResp
    const users = Array.isArray(pageData) ? pageData : (pageData.data || [])

    // 并行获取每个用户的训练计划
    const planPromises = users.map((u: any) =>
      get(`/api/training/plan/user/${u.id}`).then(resp => {
        const plans = Array.isArray(resp) ? resp : (resp?.data || resp?.records || [])
        return plans.map((p: any) => ({
          id: p.id,
          planName: p.planName || p.name || '未命名计划',
          target: p.target || p.goal || '综合',
          duration: p.duration || p.weekCount || 0,
          difficulty: p.difficulty || '中等',
          exerciseCount: p.exerciseCount || (p.details ? p.details.length : 0),
          studentCount: p.studentCount || 0,
          status: (p.status || 'active').toLowerCase(),
          createdAt: p.createdAt || p.createTime || '',
          updatedAt: p.updatedAt || p.updateTime || '',
          userId: p.userId || u.id
        }))
      }).catch(() => [])
    )

    const results = await Promise.all(planPromises)
    allPlans.value = results.flat()
  } catch (error) {
    console.error('获取训练计划失败:', error)
    ElMessage.error('获取训练计划失败')
  } finally {
    loading.value = false
  }
}

const searchTrainingPlans = () => { currentPage.value = 1 }

const resetSearch = () => {
  searchForm.value = { planName: '', target: '', difficulty: '', status: '' }
  currentPage.value = 1
}

const openPlanDialog = (plan: TrainingPlan | null, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  currentPlan.value = plan ? { ...plan } : null
}

const closeDialog = () => {
  dialogVisible.value = false
  currentPlan.value = null
}

// 难度标签颜色
const getDifficultyType = (d: string) => {
  if (d === '困难' || d === 'hard') return 'danger'
  if (d === '中等' || d === 'medium') return 'warning'
  return 'success'
}

const getTargetType = (t: string) => {
  if (t === '增肌' || t === 'muscle') return 'warning'
  if (t === '减脂' || t === 'fatloss') return 'success'
  return 'info'
}

onMounted(() => {
  getTrainingPlans()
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
        <el-form-item label="计划目标">
          <el-select v-model="searchForm.target" placeholder="请选择">
            <el-option label="全部" value=""></el-option>
            <el-option label="增肌" value="增肌"></el-option>
            <el-option label="减脂" value="减脂"></el-option>
            <el-option label="康复" value="康复"></el-option>
            <el-option label="力量" value="力量"></el-option>
            <el-option label="综合" value="综合"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="searchForm.difficulty" placeholder="请选择">
            <el-option label="全部" value=""></el-option>
            <el-option label="简单" value="简单"></el-option>
            <el-option label="中等" value="中等"></el-option>
            <el-option label="困难" value="困难"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择">
            <el-option label="全部" value=""></el-option>
            <el-option label="激活" value="active"></el-option>
            <el-option label="已停用" value="inactive"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchTrainingPlans">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 训练计划列表 -->
    <el-table :data="trainingPlans" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="计划ID" width="80"></el-table-column>
      <el-table-column prop="planName" label="计划名称" width="180"></el-table-column>
      <el-table-column prop="target" label="计划目标" width="100">
        <template #default="scope">
          <el-tag :type="getTargetType(scope.row.target)" size="small">{{ scope.row.target }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="duration" label="持续时间" width="120">
        <template #default="scope">{{ scope.row.duration }} 天</template>
      </el-table-column>
      <el-table-column prop="difficulty" label="难度" width="100">
        <template #default="scope">
          <el-tag :type="getDifficultyType(scope.row.difficulty)" size="small">{{ scope.row.difficulty }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="exerciseCount" label="训练项目数" width="120"></el-table-column>
      <el-table-column prop="studentCount" label="使用人数" width="100"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'">
            {{ scope.row.status === 'active' ? '激活' : '已停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openPlanDialog(scope.row, '查看训练计划详情')">详情</el-button>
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
      ></el-pagination>
    </div>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="formTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <div v-if="currentPlan" class="plan-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="计划ID">{{ currentPlan.id }}</el-descriptions-item>
          <el-descriptions-item label="计划名称">{{ currentPlan.planName }}</el-descriptions-item>
          <el-descriptions-item label="计划目标">{{ currentPlan.target }}</el-descriptions-item>
          <el-descriptions-item label="持续时间">{{ currentPlan.duration }} 天</el-descriptions-item>
          <el-descriptions-item label="难度等级">{{ currentPlan.difficulty }}</el-descriptions-item>
          <el-descriptions-item label="训练项目数">{{ currentPlan.exerciseCount }} 个</el-descriptions-item>
          <el-descriptions-item label="使用人数">{{ currentPlan.studentCount }} 人</el-descriptions-item>
          <el-descriptions-item label="计划状态">
            <el-tag
              :type="currentPlan.status === 'active' ? 'success' : 'danger'"
              size="large"
            >
              {{ currentPlan.status === 'active' ? '激活' : '已停用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentPlan.createdAt || '--' }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ currentPlan.updatedAt || '--' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="closeDialog">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.training-plans-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>
