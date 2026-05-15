<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElTable, ElTableColumn, ElPagination, ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTag, ElSwitch } from 'element-plus'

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

// 教练列表数据
const trainers = ref<Trainer[]>([])
// 加载状态
const loading = ref(false)
// 分页参数
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 搜索条件
const searchForm = ref({
  username: '',
  phone: '',
  specialization: '',
  status: ''
})

// 对话框相关
const dialogVisible = ref(false)
const currentTrainer = ref<Trainer | null>(null)
const formTitle = ref('')

// 获取教练列表
const getTrainers = () => {
  loading.value = true
  // 这里需要调用后端API获取教练列表
  // 暂时模拟数据
  setTimeout(() => {
    trainers.value = [
      { id: 1, username: '教练1', phone: '13800138003', email: 'trainer1@example.com', specialization: '增肌', experience: 5, status: 'active', studentCount: 20, createdAt: '2024-01-03 10:00:00', updatedAt: '2024-01-03 10:00:00' },
      { id: 2, username: '教练2', phone: '13800138004', email: 'trainer2@example.com', specialization: '减脂', experience: 3, status: 'active', studentCount: 15, createdAt: '2024-01-04 10:00:00', updatedAt: '2024-01-04 10:00:00' },
      { id: 3, username: '教练3', phone: '13800138005', email: 'trainer3@example.com', specialization: '康复', experience: 7, status: 'active', studentCount: 10, createdAt: '2024-01-05 10:00:00', updatedAt: '2024-01-05 10:00:00' }
    ]
    total.value = 3
    loading.value = false
  }, 500)
}

// 搜索教练
const searchTrainers = () => {
  currentPage.value = 1
  getTrainers()
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    username: '',
    phone: '',
    specialization: '',
    status: ''
  }
  currentPage.value = 1
  getTrainers()
}

// 打开教练详情对话框
const openTrainerDialog = (trainer: Trainer | null, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  currentTrainer.value = trainer
}

// 关闭对话框
const closeDialog = () => {
  dialogVisible.value = false
  currentTrainer.value = null
}

// 切换教练状态
const toggleTrainerStatus = (trainer: Trainer) => {
  // 这里需要调用后端API更新教练状态
  ElMessage.success('教练状态已更新')
  trainer.status = trainer.status === 'active' ? 'inactive' : 'active'
}

// 初始化加载数据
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
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openTrainerDialog(scope.row, '查看教练详情')">详情</el-button>
          <el-switch
            v-model="scope.row.status"
            :active-value="'active'"
            :inactive-value="'inactive'"
            @change="toggleTrainerStatus(scope.row)"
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
        @size-change="getTrainers"
        @current-change="getTrainers"
      ></el-pagination>
    </div>
    
    <!-- 教练详情对话框 -->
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
          <el-descriptions-item label="手机号码">{{ currentTrainer.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentTrainer.email }}</el-descriptions-item>
          <el-descriptions-item label="专业领域">{{ currentTrainer.specialization }}</el-descriptions-item>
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
          <el-descriptions-item label="创建时间">{{ currentTrainer.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ currentTrainer.updatedAt }}</el-descriptions-item>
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
/* 教练管理页面样式 */
.trainers-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>