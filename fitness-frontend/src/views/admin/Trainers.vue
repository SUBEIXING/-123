<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { get, put } from '../../utils/axios'

// 定义类型
interface Trainer {
  id: number;
  username: string;
  phone: string;
  email: string;
  specialization: string;
  experience: number;
  status: string;
  studentCount: number;
  createdAt: string;
  updatedAt: string;
}

// 教练列表原始数据
const allTrainers = ref<Trainer[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)

// 搜索条件
const searchForm = ref({
  username: '',
  phone: '',
  specialization: '',
  status: ''
})

// 对话框
const dialogVisible = ref(false)
const currentTrainer = ref<Trainer | null>(null)
const formTitle = ref('')

// 过滤后的列表
const filteredTrainers = computed(() => {
  let result = allTrainers.value
  if (searchForm.value.username) {
    result = result.filter(t => t.username && t.username.includes(searchForm.value.username))
  }
  if (searchForm.value.phone) {
    result = result.filter(t => t.phone && t.phone.includes(searchForm.value.phone))
  }
  if (searchForm.value.specialization) {
    result = result.filter(t => t.specialization && t.specialization.includes(searchForm.value.specialization))
  }
  if (searchForm.value.status) {
    const s = searchForm.value.status.toLowerCase()
    result = result.filter(t => t.status && t.status.toLowerCase() === s)
  }
  return result
})

const trainers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredTrainers.value.slice(start, start + pageSize.value)
})

const total = computed(() => filteredTrainers.value.length)

// 获取教练列表（从用户服务获取所有用户，客户端过滤 TRAINER）
const getTrainers = async () => {
  loading.value = true
  try {
    const response = await get('/api/user/admin/trainers')
    const raw = Array.isArray(response) ? response : (response.data || [])
    allTrainers.value = raw.map((u: any) => ({
      id: u.id,
      username: u.username || '',
      phone: u.phone || '',
      email: u.email || '',
      specialization: u.specialization || '',
      experience: u.experience || 0,
      status: (u.status || 'active').toLowerCase(),
      studentCount: u.studentCount || 0,
      createdAt: u.createTime || u.createdAt || '',
      updatedAt: u.updateTime || u.updatedAt || ''
    }))
  } catch (error) {
    console.error('获取教练列表失败:', error)
    ElMessage.error('获取教练列表失败')
  } finally {
    loading.value = false
  }
}

const searchTrainers = () => {
  currentPage.value = 1
}

const resetSearch = () => {
  searchForm.value = { username: '', phone: '', specialization: '', status: '' }
  currentPage.value = 1
}

const openTrainerDialog = (trainer: Trainer | null, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  currentTrainer.value = trainer ? { ...trainer } : null
}

const closeDialog = () => {
  dialogVisible.value = false
  currentTrainer.value = null
}

// 切换教练状态（调用真实 API）
const toggleTrainerStatus = async (newStatus: string, trainerId: number) => {
  try {
    const apiStatus = newStatus === 'active' ? 'ACTIVE' : 'INACTIVE'
    await put(`/api/user/admin/users/${trainerId}/status`, null, { params: { status: apiStatus } })
    ElMessage.success('教练状态已更新')
    await getTrainers()
  } catch (error: any) {
    console.error('更新教练状态失败:', error)
    ElMessage.error('更新教练状态失败')
    await getTrainers()
  }
}

onMounted(() => {
  getTrainers()
})
</script>

<template>
  <div class="trainers-container">
    <h2>教练管理</h2>

    <!-- 搜索区域 -->
    <div class="search-area" style="margin-bottom: 20px; padding: 15px; background-color: #f5f7fa; border-radius: 4px;">
      <el-form :inline="true" :model="searchForm" label-position="left">
        <el-form-item label="教练名称">
          <el-input v-model="searchForm.username" placeholder="请输入教练名称"></el-input>
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号码"></el-input>
        </el-form-item>
        <el-form-item label="专业领域">
          <el-input v-model="searchForm.specialization" placeholder="请输入专业领域"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value=""></el-option>
            <el-option label="激活" value="active"></el-option>
            <el-option label="未激活" value="inactive"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchTrainers">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 教练列表 -->
    <el-table :data="trainers" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="教练ID" width="80"></el-table-column>
      <el-table-column prop="username" label="教练名称" width="120"></el-table-column>
      <el-table-column prop="phone" label="手机号码" width="150"></el-table-column>
      <el-table-column prop="email" label="邮箱" width="200"></el-table-column>
      <el-table-column prop="specialization" label="专业领域" width="120"></el-table-column>
      <el-table-column prop="experience" label="从业经验" width="100">
        <template #default="scope">
          {{ scope.row.experience }} 年
        </template>
      </el-table-column>
      <el-table-column prop="studentCount" label="学员数量" width="100"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'">
            {{ scope.row.status === 'active' ? '激活' : '未激活' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openTrainerDialog(scope.row, '查看教练详情')">详情</el-button>
          <el-switch
            :model-value="scope.row.status === 'active'"
            active-text="激活"
            inactive-text="禁用"
            @change="toggleTrainerStatus($event ? 'active' : 'inactive', scope.row.id)"
          ></el-switch>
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
      <div v-if="currentTrainer" class="trainer-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="教练ID">{{ currentTrainer.id }}</el-descriptions-item>
          <el-descriptions-item label="教练名称">{{ currentTrainer.username }}</el-descriptions-item>
          <el-descriptions-item label="手机号码">{{ currentTrainer.phone || '--' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentTrainer.email || '--' }}</el-descriptions-item>
          <el-descriptions-item label="专业领域">{{ currentTrainer.specialization || '--' }}</el-descriptions-item>
          <el-descriptions-item label="从业经验">{{ currentTrainer.experience }} 年</el-descriptions-item>
          <el-descriptions-item label="学员数量">{{ currentTrainer.studentCount }} 人</el-descriptions-item>
          <el-descriptions-item label="教练状态">
            <el-tag
              :type="currentTrainer.status === 'active' ? 'success' : 'danger'"
              size="large"
            >
              {{ currentTrainer.status === 'active' ? '激活' : '未激活' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentTrainer.createdAt || '--' }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ currentTrainer.updatedAt || '--' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="closeDialog">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.trainers-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>
