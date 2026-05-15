<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from '../../utils/axios'
import { ElMessage } from 'element-plus'

const chatRooms = ref([])
const loading = ref(false)
const error = ref('')

const createRoomForm = ref({
  roomName: '',
  roomType: 'GROUP',
  memberIds: []
})

const showCreateRoomDialog = ref(false)

const getChatRooms = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/chat/room/user/1')
    if (response.data.code === 200) {
      chatRooms.value = response.data.data
    }
  } catch (err) {
    error.value = '获取聊天房列表失败'
    console.error(err)
  } finally {
    loading.value = false
  }
}

const createRoom = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.post('/chat/room', createRoomForm.value)
    if (response.data.code === 200) {
      showCreateRoomDialog.value = false
      await getChatRooms()
    }
  } catch (err) {
    error.value = '创建聊天房失败'
    console.error(err)
  } finally {
    loading.value = false
  }
}

const enterRoom = (room: any) => {
  console.log('进入聊天房:', room.roomName)
  ElMessage.success(`进入聊天房: ${room.roomName}`)
}

const deleteRoom = (roomId: number) => {
  console.log('删除聊天房:', roomId)
  ElMessage.success('聊天房已删除')
}

const formatTime = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  getChatRooms()
})
</script>

<template>
  <div class="chat-room-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2 class="page-title">聊天房</h2>
      <el-button class="create-btn" @click="showCreateRoomDialog = true">
        <el-icon><Plus /></el-icon>
        创建聊天房
      </el-button>
    </div>

    <!-- 错误提示 -->
    <div v-if="error" class="error-alert">
      <el-icon class="error-icon">❌</el-icon>
      <span>{{ error }}</span>
      <button class="close-btn" @click="error = ''">✕</button>
    </div>

    <!-- 骨架屏 -->
    <div v-if="loading" class="skeleton-container">
      <div class="skeleton-card">
        <div class="skeleton-header"></div>
        <div class="skeleton-items">
          <div v-for="i in 5" :key="i" class="skeleton-item"></div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else-if="chatRooms.length === 0" class="empty-state">
      <div class="empty-icon-wrapper">
        <el-icon class="empty-icon">💬</el-icon>
      </div>
      <p>暂无聊天房</p>
      <el-button class="create-btn" @click="showCreateRoomDialog = true">
        创建第一个聊天房
      </el-button>
    </div>

    <!-- 聊天房列表 -->
    <div v-else class="rooms-grid">
      <div 
        v-for="room in chatRooms" 
        :key="room.id" 
        class="room-card"
        @click="enterRoom(room)"
      >
        <div class="room-icon-wrapper">
          <el-icon class="room-icon">{{ room.roomType === 'GROUP' ? '👥' : '👤' }}</el-icon>
        </div>
        <div class="room-info">
          <h4 class="room-name">{{ room.roomName }}</h4>
          <div class="room-meta">
            <span class="room-type" :class="room.roomType.toLowerCase()">
              {{ room.roomType === 'GROUP' ? '群组' : '私聊' }}
            </span>
            <span class="room-time">{{ formatTime(room.createTime) }}</span>
          </div>
          <p class="room-creator">创建者: 用户{{ room.creatorId }}</p>
        </div>
        <div class="room-actions">
          <button class="action-btn enter-btn">进入</button>
          <button class="action-btn delete-btn" @click.stop="deleteRoom(room.id)">删除</button>
        </div>
      </div>
    </div>

    <!-- 创建聊天房对话框 -->
    <el-dialog
      v-model="showCreateRoomDialog"
      title="创建聊天房"
      width="500px"
      class="create-dialog"
    >
      <div class="dialog-content">
        <div class="form-group">
          <label>聊天房名称</label>
          <el-input v-model="createRoomForm.roomName" placeholder="请输入聊天房名称" class="dark-input" />
        </div>
        <div class="form-group">
          <label>类型</label>
          <el-select v-model="createRoomForm.roomType" class="dark-select">
            <el-option label="群组" value="GROUP" />
            <el-option label="私聊" value="PRIVATE" />
          </el-select>
        </div>
        <div class="form-group">
          <label>成员ID</label>
          <el-input v-model="createRoomForm.memberIds" placeholder="请输入成员ID，多个用逗号分隔" class="dark-input" />
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button class="cancel-btn" @click="showCreateRoomDialog = false">取消</el-button>
          <el-button class="submit-btn" @click="createRoom" :loading="loading">创建</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.chat-room-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
  margin: 0;
  text-shadow: 0 2px 10px rgba(255, 107, 53, 0.3);
}

.create-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 12px 24px;
  border-radius: 10px;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.3);
  transition: all 0.3s ease;
}

.create-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4);
}

.error-alert {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  background: rgba(255, 71, 87, 0.15);
  border-radius: 12px;
  border-left: 4px solid #ff4757;
  color: #ff4757;
  margin-bottom: 20px;
}

.error-icon {
  font-size: 18px;
}

.close-btn {
  margin-left: auto;
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  font-size: 16px;
}

/* 骨架屏 */
.skeleton-container {
  padding: 20px 0;
}

.skeleton-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 24px;
}

.skeleton-header {
  height: 30px;
  width: 150px;
  background: linear-gradient(90deg, rgba(255,255,255,0.05) 25%, rgba(255,255,255,0.1) 50%, rgba(255,255,255,0.05) 75%);
  background-size: 200% 100%;
  animation: skeleton 1.5s infinite;
  border-radius: 8px;
  margin-bottom: 20px;
}

.skeleton-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-item {
  height: 80px;
  background: linear-gradient(90deg, rgba(255,255,255,0.05) 25%, rgba(255,255,255,0.1) 50%, rgba(255,255,255,0.05) 75%);
  background-size: 200% 100%;
  animation: skeleton 1.5s infinite;
  border-radius: 12px;
}

@keyframes skeleton {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon-wrapper {
  width: 80px;
  height: 80px;
  background: rgba(255, 107, 53, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  border: 2px solid rgba(255, 107, 53, 0.3);
}

.empty-icon {
  font-size: 40px;
}

.empty-state p {
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 20px;
}

/* 聊天房列表 */
.rooms-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.room-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.room-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
  border-color: rgba(255, 107, 53, 0.3);
}

.room-icon-wrapper {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.2) 0%, rgba(255, 210, 63, 0.2) 100%);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.room-icon {
  font-size: 28px;
}

.room-info {
  flex: 1;
}

.room-name {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 8px 0;
}

.room-meta {
  display: flex;
  gap: 12px;
  margin-bottom: 6px;
}

.room-type {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
}

.room-type.private {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.room-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.room-creator {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
}

.room-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.action-btn {
  padding: 8px 16px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 13px;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.enter-btn {
  background: rgba(255, 107, 53, 0.2);
  border: 1px solid rgba(255, 107, 53, 0.4);
  color: #ff6b35;
}

.enter-btn:hover {
  background: rgba(255, 107, 53, 0.3);
}

.delete-btn {
  background: rgba(255, 71, 87, 0.2);
  border: 1px solid rgba(255, 71, 87, 0.4);
  color: #ff4757;
}

.delete-btn:hover {
  background: rgba(255, 71, 87, 0.3);
}

/* 创建对话框 */
.create-dialog :deep(.el-dialog) {
  background: rgba(26, 26, 46, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
}

.create-dialog :deep(.el-dialog__title) {
  color: #ffffff;
  font-size: 18px;
  font-weight: 600;
}

.dialog-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.8);
}

.dark-input {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #ffffff;
  border-radius: 10px;
}

.dark-input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.dark-select :deep(.el-select__wrapper) {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
  padding: 10px 24px;
  border-radius: 10px;
  font-weight: 600;
}

.submit-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 10px 24px;
  border-radius: 10px;
  font-weight: 600;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .rooms-grid {
    grid-template-columns: 1fr;
  }
  
  .room-card {
    flex-direction: column;
    text-align: center;
  }
  
  .room-info {
    margin: 10px 0;
  }
  
  .room-actions {
    flex-direction: row;
    width: 100%;
    justify-content: center;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
}
</style>