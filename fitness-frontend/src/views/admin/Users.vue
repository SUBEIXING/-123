<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElTable, ElTableColumn, ElPagination, ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTag, ElSwitch } from 'element-plus'
import { get, put } from '../../utils/axios'

// 定义类型
interface User {
  id: number;
  username: string;
  phone: string;
  email: string;
  role: string;
  status: string;
  createdAt: string;
  updatedAt: string;
}

// 用户列表数据
const users = ref<User[]>([])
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
  role: '',
  status: ''
})

// 对话框相关
const dialogVisible = ref(false)
const currentUser = ref<User | null>(null)
const formTitle = ref('')

// 获取用户列表
const getUsers = async () => {
  loading.value = true
  try {
    const response = await get('/admin/users')
    users.value = response
    total.value = response.length
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索用户
const searchUsers = () => {
  currentPage.value = 1
  getUsers()
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    username: '',
    phone: '',
    role: '',
    status: ''
  }
  currentPage.value = 1
  getUsers()
}

// 打开用户详情对话框
const openUserDialog = (user: User | null, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  currentUser.value = user
}

// 关闭对话框
const closeDialog = () => {
  dialogVisible.value = false
  currentUser.value = null
}

// 切换用户状态
const toggleUserStatus = (user: User) => {
  // 这里需要调用后端API更新用户状态
  ElMessage.success('用户状态已更新')
  user.status = user.status === 'active' ? 'inactive' : 'active'
}

// 更新用户角色
const updateUserRole = async () => {
  if (!currentUser.value) return
  
  try {
    await put(`/admin/users/${currentUser.value.id}/role`, { role: currentUser.value.role })
    ElMessage.success('角色更新成功')
    closeDialog()
    getUsers() // 刷新用户列表
  } catch (error) {
    console.error('更新角色失败:', error)
    ElMessage.error('更新角色失败')
  }
}

// 初始化加载数据
onMounted(() => {
  getUsers()
})
</script>

<template>
  <div class="users-container">
    <h2>用户管理</h2>
    
    <!-- 搜索区域 -->
    <div class="search-area" style="margin-bottom: 20px; padding: 15px; background-color: #f5f7fa; border-radius: 4px;">
      <el-form :inline="true" :model="searchForm" label-position="left">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号码"></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="请选择角色">
            <el-option label="全部" value=""></el-option>
            <el-option label="普通用户" value="USER"></el-option>
            <el-option label="教练" value="TRAINER"></el-option>
            <el-option label="管理员" value="ADMIN"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value=""></el-option>
            <el-option label="激活" value="active"></el-option>
            <el-option label="未激活" value="inactive"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchUsers">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 用户列表 -->
    <el-table :data="users" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="用户ID" width="80"></el-table-column>
      <el-table-column prop="username" label="用户名" width="120"></el-table-column>
      <el-table-column prop="phone" label="手机号码" width="150"></el-table-column>
      <el-table-column prop="email" label="邮箱" width="200"></el-table-column>
      <el-table-column prop="role" label="角色" width="100">
        <template #default="scope">
          <el-tag 
            :type="scope.row.role === 'ADMIN' ? 'danger' : scope.row.role === 'TRAINER' ? 'warning' : 'success'"
          >
            {{ scope.row.role === 'ADMIN' ? '管理员' : scope.row.role === 'TRAINER' ? '教练' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'">
            {{ scope.row.status === 'active' ? '激活' : '未激活' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180"></el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openUserDialog(scope.row, '查看用户详情')">详情</el-button>
          <el-switch
            v-model="scope.row.status"
            :active-value="'active'"
            :inactive-value="'inactive'"
            @change="toggleUserStatus(scope.row)"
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
        @size-change="getUsers"
        @current-change="getUsers"
      ></el-pagination>
    </div>
    
    <!-- 用户详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="formTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <div v-if="currentUser" class="user-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户ID">{{ currentUser.id }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ currentUser.username }}</el-descriptions-item>
          <el-descriptions-item label="手机号码">{{ currentUser.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentUser.email }}</el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag 
              :type="currentUser.role === 'ADMIN' ? 'danger' : currentUser.role === 'TRAINER' ? 'warning' : 'success'"
              size="large"
            >
              {{ currentUser.role === 'ADMIN' ? '管理员' : currentUser.role === 'TRAINER' ? '教练' : '普通用户' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户状态">
            <el-tag 
              :type="currentUser.status === 'active' ? 'success' : 'danger'"
              size="large"
            >
              {{ currentUser.status === 'active' ? '激活' : '未激活' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentUser.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ currentUser.updatedAt }}</el-descriptions-item>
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
/* 用户管理页面样式 */
.users-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>