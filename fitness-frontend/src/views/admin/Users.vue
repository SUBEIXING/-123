<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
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

// 用户列表数据（原始数据）
const allUsers = ref<User[]>([])
// 加载状态
const loading = ref(false)
// 分页参数
const currentPage = ref(1)
const pageSize = ref(10)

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
const editRole = ref('')
const formTitle = ref('')

// 过滤后的用户列表
const filteredUsers = computed(() => {
  let result = allUsers.value
  if (searchForm.value.username) {
    result = result.filter(u => u.username && u.username.includes(searchForm.value.username))
  }
  if (searchForm.value.phone) {
    result = result.filter(u => u.phone && u.phone.includes(searchForm.value.phone))
  }
  if (searchForm.value.role) {
    result = result.filter(u => u.role === searchForm.value.role)
  }
  if (searchForm.value.status) {
    const s = searchForm.value.status.toLowerCase()
    result = result.filter(u => u.status && u.status.toLowerCase() === s)
  }
  return result
})

// 分页后的用户列表
const users = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredUsers.value.slice(start, start + pageSize.value)
})

const total = computed(() => filteredUsers.value.length)

// 获取用户列表
const getUsers = async () => {
  loading.value = true
  try {
    const response = await get('/api/user/admin/users')
    // response = { code:200, data: { total, page, size, data: [...] } }
    const pageData = response.data || response
    allUsers.value = Array.isArray(pageData) ? pageData : (pageData.data || [])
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
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = { username: '', phone: '', role: '', status: '' }
  currentPage.value = 1
}

// 打开用户详情对话框
const openUserDialog = (user: User | null, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  if (user) {
    currentUser.value = { ...user }
    editRole.value = user.role
  } else {
    currentUser.value = null
    editRole.value = ''
  }
}

// 关闭对话框
const closeDialog = () => {
  dialogVisible.value = false
  currentUser.value = null
}

// 切换用户状态（调用后端API）
const toggleUserStatus = async (newStatus: string, userId: number) => {
  try {
    const apiStatus = newStatus === 'active' ? 'ACTIVE' : 'INACTIVE'
    await put(`/api/user/admin/users/${userId}/status`, null, { params: { status: apiStatus } })
    ElMessage.success('用户状态已更新')
    await getUsers()
  } catch (error: any) {
    console.error('更新用户状态失败:', error)
    ElMessage.error('更新用户状态失败')
    await getUsers() // 恢复显示
  }
}

// 更新用户角色（使用 query param 格式匹配后端 @RequestParam）
const updateUserRole = async () => {
  if (!currentUser.value) return
  try {
    await put(`/api/user/admin/users/${currentUser.value.id}/role`, null, {
      params: { role: editRole.value }
    })
    ElMessage.success('角色更新成功')
    closeDialog()
    await getUsers()
  } catch (error) {
    console.error('更新角色失败:', error)
    ElMessage.error('更新角色失败')
  }
}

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
          <el-tag :type="(scope.row.status || '').toLowerCase() === 'active' ? 'success' : 'danger'">
            {{ (scope.row.status || '').toLowerCase() === 'active' ? '激活' : '未激活' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180"></el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openUserDialog(scope.row, '查看用户详情')">详情</el-button>
          <el-switch
            :model-value="(scope.row.status || '').toLowerCase() === 'active'"
            active-text="激活"
            inactive-text="禁用"
            @change="toggleUserStatus($event ? 'active' : 'inactive', scope.row.id)"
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
        @size-change="currentPage = 1"
        @current-change="() => {}"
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
          <el-descriptions-item label="手机号码">{{ currentUser.phone || '--' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentUser.email || '--' }}</el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-select v-model="editRole" placeholder="请选择角色" style="width: 200px;">
              <el-option label="普通用户" value="USER"></el-option>
              <el-option label="教练" value="TRAINER"></el-option>
              <el-option label="管理员" value="ADMIN"></el-option>
            </el-select>
          </el-descriptions-item>
          <el-descriptions-item label="用户状态">
            <el-tag
              :type="(currentUser.status || '').toLowerCase() === 'active' ? 'success' : 'danger'"
              size="large"
            >
              {{ (currentUser.status || '').toLowerCase() === 'active' ? '激活' : '未激活' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentUser.createdAt || '--' }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ currentUser.updatedAt || '--' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="updateUserRole">保存角色</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.users-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>
