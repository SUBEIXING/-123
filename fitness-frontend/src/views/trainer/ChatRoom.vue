<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElButton, ElInput, ElEmpty } from 'element-plus'
import { useUserStore } from '../../store'
import { chatState, getStomp } from '../../store/chat'
import { get } from '@/utils/axios'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 聊天室列表
const chatRooms = ref<any[]>([])
// 当前选中的聊天室
const currentRoom = ref<any>(null)
// 房间消息列表
const roomMessages = ref<any[]>([])
// 新消息内容
const newRoomMsg = ref('')
// WebSocket订阅
let roomSub: any = null

// WebSocket连接状态
const wsConnected = computed(() => chatState.wsConnected)

// 加载聊天室列表
async function loadChatRooms() {
  try {
    const res = await get(`/api/training/chat-rooms/user/${userStore.userInfo?.id || 0}`)
    if (res?.data) {
      chatRooms.value = Array.isArray(res.data) ? res.data : []
      // 如果URL中有房间ID，自动选择
      const roomId = parseInt(route.params.roomId as string) || 0
      if (roomId > 0) {
        const room = chatRooms.value.find(r => r.id === roomId)
        if (room) {
          enterRoom(room)
        }
      }
    }
  } catch (e) { console.error('加载聊天室列表失败:', e) }
}

// 进入聊天室
function enterRoom(room: any) {
  currentRoom.value = room
  roomMessages.value = [{ id: 1, senderName: '系统', content: `欢迎进入 ${room.roomName}`, sendTime: new Date().toLocaleString(), isSelf: false }]
  
  const stompClient = getStomp()
  if (stompClient?.connected) {
    // 取消之前的订阅
    if (roomSub) {
      roomSub.unsubscribe()
    }
    
    // 订阅房间消息
    roomSub = stompClient.subscribe(`/topic/room/${room.id}`, (msg: any) => {
      try {
        const m = JSON.parse(msg.body)
        const tid = userStore.userInfo?.id || 0
        if (m.senderId != tid) {
          roomMessages.value.push({
            id: Date.now(),
            senderName: m.senderName || '用户',
            content: m.content,
            sendTime: new Date(m.timestamp).toLocaleString() || new Date().toLocaleString(),
            isSelf: false
          })
          scrollToBottom()
        }
      } catch (e) { console.error('解析房间消息失败:', e) }
    })
  }
  
  // 更新URL
  router.push(`/trainer/chat-room/${room.id}`)
}

// 退出聊天室
function exitRoom() {
  if (roomSub) {
    roomSub.unsubscribe()
    roomSub = null
  }
  currentRoom.value = null
  roomMessages.value = []
  router.push('/trainer/chat-room')
}

// 发送房间消息
function sendRoomMsg() {
  const stompClient = getStomp()
  if (!newRoomMsg.value.trim() || !stompClient?.connected || !currentRoom.value) return
  
  const content = newRoomMsg.value
  const tid = userStore.userInfo?.id || 0
  newRoomMsg.value = ''
  
  // 添加本地消息
  roomMessages.value.push({
    id: Date.now(),
    senderId: tid,
    senderName: '我',
    content,
    sendTime: new Date().toLocaleString(),
    isSelf: true
  })
  
  scrollToBottom()
  
  // 发送到服务器
  stompClient.send('/app/sendRoomMessage', {}, JSON.stringify({
    senderId: tid,
    senderName: userStore.userInfo?.username || '教练',
    content,
    roomId: currentRoom.value.id,
    type: 'ROOM',
    timestamp: new Date().toISOString()
  }))
}

// 滚动到底部
function scrollToBottom() {
  setTimeout(() => {
    const container = document.querySelector('.room-messages')
    if (container) {
      container.scrollTop = container.scrollHeight
    }
  }, 100)
}

// 组件挂载
onMounted(async () => {
  await userStore.initUserInfo()
  loadChatRooms()
})

// 组件卸载
onUnmounted(() => {
  if (roomSub) {
    roomSub.unsubscribe()
    roomSub = null
  }
})
</script>

<template>
  <div class="chat-room-container">
    <!-- 顶部标题栏 -->
    <div class="section-header">
      <h2>聊天室</h2>
      <div class="header-right">
        <span class="conn-badge" :class="{ connected: wsConnected }">
          <span class="conn-dot"></span>
          {{ wsConnected ? '已连接' : '未连接' }}
        </span>
      </div>
    </div>

    <div class="chat-room-wrapper">
      <!-- 聊天室列表侧边栏 -->
      <div class="rooms-sidebar">
        <div class="sidebar-header">
          <h3>聊天室列表</h3>
        </div>
        <div class="rooms-list">
          <div v-if="chatRooms.length === 0" class="empty-block">
            <span class="empty-icon">🏠</span>
            <p>暂无聊天室</p>
          </div>
          <div
            v-for="room in chatRooms"
            :key="room.id"
            class="room-item"
            :class="{ active: currentRoom?.id === room.id }"
            @click="enterRoom(room)"
          >
            <div class="room-icon">👥</div>
            <div class="room-info">
              <strong>{{ room.roomName }}</strong>
              <span class="room-meta">{{ room.memberCount || 0 }} 人</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 聊天区域 -->
      <div class="room-chat">
        <div v-if="!currentRoom" class="empty-chat">
          <ElEmpty description="请选择一个聊天室" :image-size="80" />
        </div>
        
        <div v-else class="room-content">
          <!-- 聊天室头部 -->
          <div class="room-header">
            <div class="room-title">
              <span class="room-icon-lg">👥</span>
              <div>
                <h3>{{ currentRoom.roomName }}</h3>
                <span class="member-count">{{ currentRoom.memberCount || 0 }} 人在线</span>
              </div>
            </div>
            <div class="room-actions">
              <button class="exit-btn" @click="exitRoom">退出</button>
            </div>
          </div>

          <!-- 消息区域 -->
          <div class="room-messages">
            <div
              v-for="m in roomMessages"
              :key="m.id"
              class="message-row"
              :class="{ mine: m.isSelf }"
            >
              <div class="message-bubble" :class="{ mine: m.isSelf }">
                <div v-if="!m.isSelf" class="message-sender">{{ m.senderName }}</div>
                <div class="message-content">{{ m.content }}</div>
                <div class="message-time">{{ m.sendTime }}</div>
              </div>
            </div>
          </div>

          <!-- 输入区域 -->
          <div class="room-input">
            <ElInput
              v-model="newRoomMsg"
              placeholder="输入消息..."
              @keyup.enter="sendRoomMsg"
              :disabled="!wsConnected"
            />
            <ElButton
              type="success"
              @click="sendRoomMsg"
              :disabled="!newRoomMsg.trim() || !wsConnected"
            >
              发送
            </ElButton>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chat-room-container {
  padding-bottom: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-header h2 {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-main, #1E1B4B);
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.conn-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 13px;
  background: #FEF2F2;
  color: #EF4444;
}

.conn-badge.connected {
  background: #ECFDF5;
  color: #10B981;
}

.conn-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #EF4444;
}

.conn-badge.connected .conn-dot {
  background: #10B981;
}

.chat-room-wrapper {
  display: flex;
  gap: 20px;
  height: calc(100vh - 180px);
}

/* 聊天室列表侧边栏 */
.rooms-sidebar {
  width: 280px;
  background: #fff;
  border: 1px solid #EEECF4;
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 16px 20px;
  border-bottom: 1px solid #F0EEF4;
}

.sidebar-header h3 {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-main, #1E1B4B);
  margin: 0;
}

.rooms-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.empty-block {
  text-align: center;
  padding: 60px 0;
  color: #9CA3AF;
}

.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}

.room-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 6px;
}

.room-item:hover {
  background: #FAFAFE;
}

.room-item.active {
  background: #EEF2FF;
  border: 1px solid #DDD6FE;
}

.room-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #EEF2FF;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.room-info {
  flex: 1;
}

.room-info strong {
  font-size: 14px;
  color: var(--text-main, #1E1B4B);
  display: block;
}

.room-meta {
  font-size: 12px;
  color: #8E8EA0;
}

/* 聊天区域 */
.room-chat {
  flex: 1;
  background: #fff;
  border: 1px solid #EEECF4;
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-chat {
  padding: 60px;
}

.room-content {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.room-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #F0EEF4;
}

.room-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.room-icon-lg {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.room-title h3 {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-main, #1E1B4B);
  margin: 0 0 4px;
}

.member-count {
  font-size: 13px;
  color: #8E8EA0;
}

.room-actions {
  display: flex;
  gap: 8px;
}

.exit-btn {
  padding: 7px 16px;
  border: 1px solid #E4E4ED;
  border-radius: 8px;
  font-size: 13px;
  color: #6B7280;
  background: transparent;
  cursor: pointer;
  transition: all 0.2s;
}

.exit-btn:hover {
  background: #FEF2F2;
  color: #EF4444;
  border-color: #FECACA;
}

/* 消息区域 */
.room-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  background: #FAFAFE;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.message-row {
  display: flex;
}

.message-row.mine {
  justify-content: flex-end;
}

.message-bubble {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 16px;
  background: #F5F3FF;
  border-bottom-left-radius: 4px;
}

.message-bubble.mine {
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  border-bottom-right-radius: 4px;
  border-bottom-left-radius: 16px;
}

.message-sender {
  font-size: 12px;
  color: #8E8EA0;
  margin-bottom: 4px;
  font-weight: 600;
}

.message-content {
  font-size: 14px;
  color: #1E1B4B;
  line-height: 1.5;
  word-break: break-word;
}

.message-bubble.mine .message-content {
  color: #fff;
}

.message-time {
  font-size: 11px;
  color: #8E8EA0;
  margin-top: 6px;
  text-align: right;
}

.message-bubble.mine .message-time {
  color: rgba(255, 255, 255, 0.7);
}

/* 输入区域 */
.room-input {
  display: flex;
  gap: 10px;
  padding: 14px 20px;
  border-top: 1px solid #F0EEF4;
}

.room-input :deep(.el-input) {
  flex: 1;
}

.room-input :deep(.el-input__inner) {
  border-radius: 20px;
  padding: 10px 18px;
  background: #F8F7FC;
}

.room-input :deep(.el-button) {
  border-radius: 10px;
  padding: 10px 22px;
  font-weight: 600;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .chat-room-wrapper {
    flex-direction: column;
  }
  
  .rooms-sidebar {
    width: 100%;
  }
  
  .rooms-list {
    max-height: 200px;
  }
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .room-messages {
    padding: 12px 14px;
  }
  
  .message-bubble {
    max-width: 85%;
    padding: 10px 14px;
  }
}
</style>