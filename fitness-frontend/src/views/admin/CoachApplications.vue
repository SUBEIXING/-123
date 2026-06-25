<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { get, put } from '../../utils/axios'

// 定义类型
interface User {
  id: number;
  username: string;
  phone: string;
  email: string;
  role: string;
  coachApplicationStatus: string;
  coachApplicationTime: string;
  coachApplicationReason: string;
  createTime: string;
}

// 教练申请列表数据
const applications = ref<User[]>([])
// 加载状态
const loading = ref(false)
// 分页参数
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 搜索条件
const searchForm = ref({
  username: '',
  status: ''
})

// 对话框相关
const dialogVisible = ref(false)
const currentApplication = ref<User | null>(null)
const formTitle = ref('')

// 获取教练申请列表
const getApplications = async () => {
  loading.value = true
  try {
    const params = searchForm.value.status ? { status: searchForm.value.status } : {}
    const response = await get('/api/user/admin/coach-applications', params)
    const raw = response.data || response
    // 过滤出有教练申请记录的用户
    applications.value = (Array.isArray(raw) ? raw : (raw.data || [])).filter((app: any) => app.coachApplicationStatus)
    total.value = applications.value.length
  } catch (error) {
    console.error('获取教练申请列表失败:', error)
    ElMessage.error('获取教练申请列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索教练申请
const searchApplications = () => {
  currentPage.value = 1
  getApplications()
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    username: '',
    status: ''
  }
  currentPage.value = 1
  getApplications()
}

// 打开申请详情对话框
const openApplicationDialog = (app: User | null, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  currentApplication.value = app
}

// 关闭对话框
const closeDialog = () => {
  dialogVisible.value = false
  currentApplication.value = null
}

// 处理教练申请
const processApplication = async (status: string) => {
  if (!currentApplication.value) return
  
  try {
    await put(`/api/user/admin/coach-applications/${currentApplication.value.id}`, {}, { params: { status } })
    ElMessage.success(`教练申请已${status === 'APPROVED' ? '批准' : '拒绝'}`)
    closeDialog()
    getApplications() // 刷新列表
  } catch (error) {
    console.error('处理教练申请失败:', error)
    ElMessage.error('处理教练申请失败')
  }
}

// 初始化加载数据
onMounted(() => {
  getApplications()
})
</script>

<template>
  <div class="applications-container">
    <h2>教练申请管理</h2>
    
    <!-- 搜索区域 -->
    <div class="search-area" style="margin-bottom: 20px; padding: 15px; background-color: #f5f7fa; border-radius: 4px;">
      <el-form :inline="true" :model="searchForm" label-position="left">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="申请状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value=""></el-option>
            <el-option label="待审核" value="PENDING"></el-option>
            <el-option label="已批准" value="APPROVED"></el-option>
            <el-option label="已拒绝" value="REJECTED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchApplications">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 申请列表 -->
    <el-table :data="applications" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="用户ID" width="80"></el-table-column>
      <el-table-column prop="username" label="用户名" width="120"></el-table-column>
      <el-table-column prop="phone" label="手机号码" width="150"></el-table-column>
      <el-table-column prop="email" label="邮箱" width="200"></el-table-column>
      <el-table-column prop="coachApplicationStatus" label="申请状态" width="120">
        <template #default="scope">
          <el-tag 
            :type="scope.row.coachApplicationStatus === 'PENDING' ? 'info' : 
                  scope.row.coachApplicationStatus === 'APPROVED' ? 'success' : 'danger'"
          >
            {{ scope.row.coachApplicationStatus === 'PENDING' ? '待审核' : 
               scope.row.coachApplicationStatus === 'APPROVED' ? '已批准' : '已拒绝' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="coachApplicationTime" label="申请时间" width="180"></el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="180"></el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openApplicationDialog(scope.row, '查看申请详情')">详情</el-button>
          <el-button 
            type="success" 
            size="small" 
            @click="processApplication('APPROVED')" 
            v-if="scope.row.coachApplicationStatus === 'PENDING'"
          >
            批准
          </el-button>
          <el-button 
            type="danger" 
            size="small" 
            @click="processApplication('REJECTED')" 
            v-if="scope.row.coachApplicationStatus === 'PENDING'"
          >
            拒绝
          </el-button>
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
        @size-change="getApplications"
        @current-change="getApplications"
      ></el-pagination>
    </div>
    
    <!-- 申请详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="formTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <div v-if="currentApplication" class="application-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户ID">{{ currentApplication.id }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ currentApplication.username }}</el-descriptions-item>
          <el-descriptions-item label="手机号码">{{ currentApplication.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentApplication.email }}</el-descriptions-item>
          <el-descriptions-item label="当前角色">
            <el-tag :type="currentApplication.role === 'TRAINER' ? 'warning' : 'success'">
              {{ currentApplication.role === 'TRAINER' ? '教练' : '普通用户' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="申请状态">
            <el-tag 
              :type="currentApplication.coachApplicationStatus === 'PENDING' ? 'info' : 
                    currentApplication.coachApplicationStatus === 'APPROVED' ? 'success' : 'danger'"
              size="large"
            >
              {{ currentApplication.coachApplicationStatus === 'PENDING' ? '待审核' : 
                 currentApplication.coachApplicationStatus === 'APPROVED' ? '已批准' : '已拒绝' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ currentApplication.coachApplicationTime }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ currentApplication.createTime }}</el-descriptions-item>
          <el-descriptions-item label="申请理由">
            <div style="word-break: break-word;">{{ currentApplication.coachApplicationReason }}</div>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeDialog">关闭</el-button>
          <el-button 
            type="success" 
            @click="processApplication('APPROVED')" 
            v-if="currentApplication && currentApplication.coachApplicationStatus === 'PENDING'"
          >
            批准
          </el-button>
          <el-button 
            type="danger" 
            @click="processApplication('REJECTED')" 
            v-if="currentApplication && currentApplication.coachApplicationStatus === 'PENDING'"
          >
            拒绝
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
/* 教练申请管理页面样式 */
</style>
