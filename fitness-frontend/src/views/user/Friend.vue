<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from '../../utils/axios'

const friends = ref([])
const friendRequests = ref([])
const loading = ref(false)
const error = ref('')

const sendRequestForm = ref({
  userId: localStorage.getItem('userId') || '',
  friendId: ''
})

const showSendRequestDialog = ref(false)

const getFriends = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/chat/friend/user/1')
    if (response.data.code === 200) {
      friends.value = response.data.data
    }
  } catch (err) {
    error.value = '获取好友列表失败'
    console.error(err)
  } finally {
    loading.value = false
  }
}

const getFriendRequests = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/chat/friend/requests/2')
    if (response.data.code === 200) {
      friendRequests.value = response.data.data
    }
  } catch (err) {
    error.value = '获取好友请求列表失败'
    console.error(err)
  } finally {
    loading.value = false
  }
}

const sendFriendRequest = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.post('/chat/friend/request', sendRequestForm.value)
    if (response.data.code === 200) {
      showSendRequestDialog.value = false
    }
  } catch (err) {
    error.value = '发送好友请求失败'
    console.error(err)
  } finally {
    loading.value = false
  }
}

const acceptFriendRequest = async (requestId) => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.post(`/chat/friend/accept/${requestId}`)
    if (response.data.code === 200) {
      await getFriendRequests()
      await getFriends()
    }
  } catch (err) {
    error.value = '接受好友请求失败'
    console.error(err)
  } finally {
    loading.value = false
  }
}

const rejectFriendRequest = async (requestId) => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.post(`/chat/friend/reject/${requestId}`)
    if (response.data.code === 200) {
      await getFriendRequests()
    }
  } catch (err) {
    error.value = '拒绝好友请求失败'
    console.error(err)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getFriends()
  getFriendRequests()
})
</script>

<template>
  <div class="friend-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>好友</span>
          <el-button type="primary" @click="showSendRequestDialog = true">添加好友</el-button>
        </div>
      </template>
      <div class="card-body">
        <el-alert
          v-if="error"
          type="error"
          :title="error"
          show-icon
          closable
          @close="error = ''"
        />
        <el-loading v-if="loading" element-loading-text="加载中..." fullscreen />

        <!-- 好友列表 -->
        <div class="section">
          <h3>好友列表</h3>
          <el-empty v-if="!loading && friends.length === 0" description="暂无好友" />
          <el-table v-else :data="friends" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="friendId" label="好友ID" width="120" />
            <el-table-column prop="status" label="状态" />
            <el-table-column prop="sendTime" label="发送时间" width="200" />
            <el-table-column prop="acceptTime" label="接受时间" width="200" />
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button size="small" type="primary">聊天</el-button>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 好友请求 -->
        <div class="section">
          <h3>好友请求</h3>
          <el-empty v-if="!loading && friendRequests.length === 0" description="暂无好友请求" />
          <el-table v-else :data="friendRequests" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="userId" label="请求人ID" width="120" />
            <el-table-column prop="status" label="状态" />
            <el-table-column prop="sendTime" label="发送时间" width="200" />
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button size="small" type="primary" @click="acceptFriendRequest(scope.row.id)">接受</el-button>
                <el-button size="small" type="danger" @click="rejectFriendRequest(scope.row.id)">拒绝</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-card>

    <!-- 发送好友请求对话框 -->
    <el-dialog
      v-model="showSendRequestDialog"
      title="发送好友请求"
      width="400px"
    >
      <el-form :model="sendRequestForm" label-width="100px">
        <el-form-item label="好友ID">
          <el-input v-model="sendRequestForm.friendId" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showSendRequestDialog = false">取消</el-button>
          <el-button type="primary" @click="sendFriendRequest">发送</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.friend-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-body {
  padding: 20px;
}

.section {
  margin-bottom: 30px;
}

.section h3 {
  margin-bottom: 15px;
  color: var(--accent-color);
  font-weight: 600;
}
</style>