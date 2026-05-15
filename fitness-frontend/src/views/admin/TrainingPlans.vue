<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElTable, ElTableColumn, ElPagination, ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTag } from 'element-plus'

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
}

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
  target: '',
  difficulty: '',
  status: ''
})

// 对话框相关
const dialogVisible = ref(false)
const currentPlan = ref<TrainingPlan | null>(null)
const formTitle = ref('')

// 获取训练计划列表
const getTrainingPlans = () => {
  loading.value = true
  // 这里需要调用后端API获取训练计划列表
  // 暂时模拟数据
  setTimeout(() => {
    trainingPlans.value = [
      { id: 1, planName: '增肌训练计划', target: '增肌', duration: 30, difficulty: '中等', exerciseCount: 15, studentCount: 20, status: 'active', createdAt: '2024-01-01 10:00:00', updatedAt: '2024-01-01 10:00:00' },
      { id: 2, planName: '减脂训练计划', target: '减脂', duration: 45, difficulty: '简单', exerciseCount: 12, studentCount: 15, status: 'active', createdAt: '2024-01-02 10:00:00', updatedAt: '2024-01-02 10:00:00' },
      { id: 3, planName: '康复训练计划', target: '康复', duration: 60, difficulty: '简单', exerciseCount: 8, studentCount: 10, status: 'active', createdAt: '2024-01-03 10:00:00', updatedAt: '2024-01-03 10:00:00' },
      { id: 4, planName: '力量训练计划', target: '力量', duration: 45, difficulty: '困难', exerciseCount: 20, studentCount: 8, status: 'active', createdAt: '2024-01-04 10:00:00', updatedAt: '2024-01-04 10:00:00' }
    ]
    total.value = 4
    loading.value = false
  }, 500)
}

// 搜索训练计划
const searchTrainingPlans = () => {
  currentPage.value = 1
  getTrainingPlans()
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    planName: '',
    target: '',
    difficulty: '',
    status: ''
  }
  currentPage.value = 1
  getTrainingPlans()
}

// 打开训练计划详情对话框
const openPlanDialog = (plan: TrainingPlan | null, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  currentPlan.value = plan
}

// 关闭对话框
const closeDialog = () => {
  dialogVisible.value = false
  currentPlan.value = null
}

// 初始化加载数据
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
          <el-select v-model="searchForm.target" placeholder="请选择计划目标">
            <el-option label="全部" value=""></el-option>
            <el-option label="增肌" value="增肌"></el-option>
            <el-option label="减脂" value="减脂"></el-option>
            <el-option label="康复" value="康复"></el-option>
            <el-option label="力量" value="力量"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="难度等级">
          <el-select v-model="searchForm.difficulty" placeholder="请选择难度等级">
            <el-option label="全部" value=""></el-option>
            <el-option label="简单" value="简单"></el-option>
            <el-option label="中等" value="中等"></el-option>
            <el-option label="困难" value="困难"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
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
          <el-tag :type="scope.row.target === '增肌' ? 'warning' : scope.row.target === '减脂' ? 'success' : 'info'">
            {{ scope.row.target }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="duration" label="持续时间" width="120">
        <template #default="scope">
          {{ scope.row.duration }} 天
        </template>
      </el-table-column>
      <el-table-column prop="difficulty" label="难度等级" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.difficulty === '困难' ? 'danger' : scope.row.difficulty === '中等' ? 'warning' : 'success'">
            {{ scope.row.difficulty }}
          </el-tag>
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
      <el-table-column label="操作" width="200" fixed="right">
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
          <el-descriptions-item label="创建时间">{{ currentPlan.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ currentPlan.updatedAt }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeDialog">关闭</el-button>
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