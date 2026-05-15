<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import SockJS from 'sockjs-client'
import Stomp from 'stompjs'

// 消息列表
const messageList = ref([
  {
    id: 1,
    senderId: 1001,
    senderName: '教练',
    content: '您好！有什么可以帮助您的吗？',
    timestamp: new Date().toLocaleTimeString(),
    isMine: false
  }
])

// 输入消息
const inputMessage = ref('')

// STOMP客户端
let stompClient: Stomp.Client | null = null

// 连接WebSocket
const connectWebSocket = () => {
  try {
    // 创建SockJS连接
    const socket = new SockJS('http://localhost:8301/ws')
    
    // 创建STOMP客户端
    stompClient = Stomp.over(socket)
    
    // 连接到STOMP服务器
    stompClient.connect({}, () => {
      console.log('STOMP连接已打开')
      ElMessage.success('已连接到教练')
      
      // 订阅个人消息队列
      const userId = localStorage.getItem('userId') || '1' // 从localStorage获取用户ID
      console.log('订阅消息，用户ID:', userId)
      stompClient?.subscribe('/user/queue/messages', (message) => {
        try {
          console.log('收到消息:', message.body)
          const receivedMessage = JSON.parse(message.body)
          messageList.value.push({
            id: Date.now(),
            senderId: receivedMessage.senderId,
            senderName: receivedMessage.senderId == userId ? '我' : '教练',
            content: receivedMessage.content,
            timestamp: new Date().toLocaleString('zh-CN'),
            isMine: receivedMessage.senderId == userId
          })
        } catch (error) {
          console.error('解析WebSocket消息失败:', error)
        }
      })
    }, (error) => {
      console.error('STOMP连接错误:', error)
      ElMessage.error('与教练的连接出现错误')
    })
    
  } catch (error) {
    console.error('WebSocket连接失败:', error)
    ElMessage.error('连接教练失败')
  }
}

// 发送消息
const sendMessage = () => {
  if (!inputMessage.value.trim() || !stompClient?.connected) {
    return
  }
  
  const userId = localStorage.getItem('userId') || '1' // 从localStorage获取用户ID
  
  // 构造消息对象
  const message = {
    senderId: parseInt(userId), // 从localStorage获取用户ID
    receiverId: 20, // 教练ID，实际项目中应该从后端获取
    content: inputMessage.value,
    type: 'TEXT',
    timestamp: new Date().toISOString()
  }
  
  // 添加到消息列表
  messageList.value.push({
    id: Date.now(),
    senderId: message.senderId,
    senderName: '我',
    content: message.content,
    timestamp: new Date().toLocaleString('zh-CN'),
    isMine: true
  })
  
  // 通过STOMP发送消息
  stompClient.send('/app/sendPrivateMessage', {}, JSON.stringify(message))
  
  // 清空输入框
  inputMessage.value = ''
}

// 页面加载时连接WebSocket
onMounted(() => {
  connectWebSocket()
})

// 页面卸载时关闭WebSocket连接
onUnmounted(() => {
  if (stompClient) {
    stompClient.disconnect()
    console.log('STOMP连接已关闭')
  }
})
</script>

<template>
  <div class="consult-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2 class="page-title">教练咨询</h2>
      <div class="connection-status">
        <span class="status-dot connected"></span>
        <span>在线</span>
      </div>
    </div>
    
    <!-- 聊天卡片 -->
    <div class="chat-card">
      <!-- 教练信息 -->
      <div class="chat-header">
        <div class="trainer-info">
          <div class="trainer-avatar">
            <el-icon class="avatar-icon">👨‍🏫</el-icon>
          </div>
          <div class="trainer-details">
            <h3>私人教练</h3>
            <p>在线指导 · 专业认证</p>
          </div>
        </div>
        <div class="chat-actions">
          <el-button class="action-btn" icon="el-icon-phone">
          </el-button>
          <el-button class="action-btn" icon="el-icon-video-camera">
          </el-button>
        </div>
      </div>
      
      <!-- 消息列表 -->
      <div class="message-list" ref="messageContainer">
        <div 
          v-for="message in messageList" 
          :key="message.id" 
          class="message-item"
          :class="{ 'mine': message.isMine }"
        >
          <div class="message-avatar">
            <el-icon>{{ message.isMine ? '👤' : '👨‍🏫' }}</el-icon>
          </div>
          <div class="message-content">
            <div class="message-bubble">
              <div class="message-text">{{ message.content }}</div>
              <div class="message-time">{{ message.timestamp }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 消息输入区域 -->
      <div class="message-input-area">
        <div class="input-wrapper">
          <el-input 
            v-model="inputMessage" 
            placeholder="输入消息..." 
            @keyup.enter="sendMessage"
            class="message-input"
          ></el-input>
          <el-button class="send-btn" @click="sendMessage">
            <el-icon class="send-icon">➤</el-icon>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.consult-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
  margin: 0;
  text-shadow: 0 2px 10px rgba(255, 107, 53, 0.3);
}

.connection-status {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(103, 194, 58, 0.15);
  padding: 8px 16px;
  border-radius: 20px;
  border: 1px solid rgba(103, 194, 58, 0.3);
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #67c23a;
}

.connection-status span:last-child {
  color: #67c23a;
  font-size: 14px;
  font-weight: 500;
}

.chat-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  height: calc(100vh - 140px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.05);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.trainer-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.trainer-avatar {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.3) 0%, rgba(255, 210, 63, 0.3) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid rgba(255, 107, 53, 0.5);
}

.avatar-icon {
  font-size: 28px;
}

.trainer-details h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
}

.trainer-details p {
  margin: 4px 0 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.chat-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: rgba(255, 107, 53, 0.2);
  border-color: rgba(255, 107, 53, 0.4);
  color: #ff6b35;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message-item {
  display: flex;
  gap: 12px;
}

.message-item.mine {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 20px;
}

.message-item:not(.mine) .message-avatar {
  background: rgba(255, 107, 53, 0.2);
  border: 1px solid rgba(255, 107, 53, 0.3);
}

.message-item.mine .message-avatar {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.message-content {
  max-width: 70%;
}

.message-bubble {
  padding: 14px 18px;
  border-radius: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.message-item:not(.mine) .message-bubble {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-bottom-left-radius: 6px;
}

.message-item.mine .message-bubble {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border-bottom-right-radius: 6px;
}

.message-text {
  font-size: 15px;
  line-height: 1.5;
  margin-bottom: 8px;
}

.message-item:not(.mine) .message-text {
  color: #ffffff;
}

.message-item.mine .message-text {
  color: #ffffff;
}

.message-time {
  font-size: 12px;
  text-align: right;
  opacity: 0.6;
}

.message-item:not(.mine) .message-time {
  color: rgba(255, 255, 255, 0.6);
}

.message-item.mine .message-time {
  color: rgba(255, 255, 255, 0.7);
}

.message-input-area {
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.05);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.input-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
}

.message-input {
  flex: 1;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 30px;
  padding: 14px 20px;
  color: #ffffff;
  font-size: 15px;
}

.message-input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.send-btn {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.4);
}

.send-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.5);
}

.send-icon {
  font-size: 20px;
}

/* 滚动条样式 */
.message-list::-webkit-scrollbar {
  width: 6px;
}

.message-list::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-thumb {
  background: rgba(255, 107, 53, 0.3);
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 107, 53, 0.5);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .chat-card {
    height: calc(100vh - 120px);
  }
  
  .message-content {
    max-width: 85%;
  }
  
  .chat-header {
    padding: 16px 20px;
  }
  
  .trainer-avatar {
    width: 48px;
    height: 48px;
  }
}
</style>