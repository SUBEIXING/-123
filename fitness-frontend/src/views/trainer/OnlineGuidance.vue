<script setup lang="ts">
import { ref, onMounted, watch, onUnmounted, computed } from 'vue'
import { ElMessage, ElTable, ElTableColumn, ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTextarea, ElDescriptions, ElDescriptionsItem, ElEmpty, ElIcon } from 'element-plus'
import { Loading, Check, Warning } from '@element-plus/icons-vue'
import { useUserStore } from '../../store'
import { chatState, getStomp } from '../../store/chat'
import { get, post } from '@/utils/axios'

const userStore = useUserStore()

// 定义类型
interface Student {
  id: number;
  username: string;
  phone: string;
  status: string;
  lastSeen?: string;
}

// 在线学员列表
const onlineStudents = ref<number[]>([])

interface Message {
  id: number;
  content: string;
  sender: string;
  senderId: number;
  senderName: string;
  timestamp: string;
  status?: 'sending' | 'sent' | 'failed';
  read?: boolean;
  withdrawn?: boolean;
  withdrawnBy?: number;
  withdrawnAt?: string;
}

// 学员列表数据
const students = ref<Student[]>([])
// 选中的学员
const selectedStudent = ref<Student | null>(null)
// 聊天消息列表
const messages = ref<Message[]>([])
// 新消息内容
const newMessage = ref('')
// 加载状态
const loading = ref(false)
// STOMP客户端（使用全局连接）
let localSubscription: any = null
// WebSocket连接状态（使用全局状态）
const wsConnected = computed(() => chatState.wsConnected)

// 获取学员列表
const getStudents = async () => {
  loading.value = true
  try {
    // 调用后端API获取学员列表
    const response = await get('/api/user/auth/students')
    console.log('获取学员列表响应:', response)
    if (response.data) {
      // 为每个学员添加状态字段
      students.value = response.data.map((student) => ({
        ...student,
        status: 'offline' // 默认状态为离线，后续可以根据WebSocket连接状态更新
      }))
      console.log('学员列表:', students.value)
    }
  } catch (error) {
    console.error('获取学员列表失败:', error)
    ElMessage.error('获取学员列表失败')
  } finally {
    loading.value = false
  }
}

// 历史聊天记录加载状态
const loadingHistory = ref(false)
// 学员资料对话框
const studentProfileVisible = ref(false)
// 当前查看的学员资料
const currentStudentProfile = ref<any>(null)
// 建议对话框
const adviceDialogVisible = ref(false)
// 建议类型
const adviceType = ref('dietary') // dietary or training
// 学员建议数据
const studentAdvice = ref<any>(null)
// 加载建议状态
const loadingAdvice = ref(false)

// 加载历史聊天记录
const loadHistoryMessages = async (trainerId: number, studentId: number) => {
  loadingHistory.value = true
  try {
    // 调用后端API获取历史聊天记录
    const response = await get('/api/chat/history', {
      trainerId,
      studentId,
      page: 1,
      size: 50
    })
    console.log('获取历史聊天记录响应:', response)
    
    if (response.data) {
      // 转换历史消息格式
      messages.value = response.data.map((msg) => ({
        id: msg.id || Date.now() + Math.random(),
        content: msg.content,
        sender: msg.senderId === trainerId ? 'trainer' : 'student',
        senderId: msg.senderId,
        senderName: msg.senderId === trainerId ? userStore.userInfo?.username || '教练' : '学员',
        timestamp: new Date(msg.timestamp).toLocaleString('zh-CN')
      }))
    }
  } catch (error) {
    console.error('获取历史聊天记录失败:', error)
    ElMessage.error('获取历史聊天记录失败')
    // 使用模拟数据
    messages.value = [
      { id: 1, content: '教练好，我今天的训练完成了', sender: 'student', senderId: studentId, senderName: '学员', timestamp: '2024-01-01 14:30:00', read: true },
      { id: 2, content: '很好，继续保持！', sender: 'trainer', senderId: trainerId, senderName: '教练', timestamp: '2024-01-01 14:31:00' }
    ]
  } finally {
    loadingHistory.value = false
  }
}

// 选择学员开始聊天
const selectStudent = (student) => {
  selectedStudent.value = student
  const trainerId = userStore.userInfo?.id || 0
  loadHistoryMessages(trainerId, student.id)
}

// 查看学员资料
const viewStudentProfile = (student) => {
  currentStudentProfile.value = student
  studentProfileVisible.value = true
}

// 撤回消息
const withdrawMessage = (messageId) => {
  const message = messages.value.find(m => m.id === messageId)
  if (message) {
    message.withdrawn = true
    message.withdrawnBy = userStore.userInfo?.id
    message.withdrawnAt = new Date().toLocaleString('zh-CN')
    ElMessage.success('消息已撤回')
  }
}

// 导出聊天记录
const exportChatHistory = () => {
  if (!selectedStudent.value) {
    ElMessage.warning('请先选择一个学员')
    return
  }
  
  if (messages.value.length === 0) {
    ElMessage.warning('暂无聊天记录')
    return
  }
  
  // 生成聊天记录文本
  let chatText = `与 ${selectedStudent.value.username} 的聊天记录\n`
  chatText += `导出时间: ${new Date().toLocaleString('zh-CN')}\n`
  chatText += '\n=====================================\n\n'
  
  messages.value.forEach(message => {
    if (message.withdrawn) {
      chatText += `[${message.timestamp}] ${message.senderName}: 消息已撤回\n`
    } else {
      chatText += `[${message.timestamp}] ${message.senderName}: ${message.content}\n`
    }
  })
  
  // 创建下载链接
  const blob = new Blob([chatText], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `chat_${selectedStudent.value.username}_${new Date().getTime()}.txt`
  link.click()
  URL.revokeObjectURL(url)
  
  ElMessage.success('聊天记录导出成功')
}

// 查看学员建议
const viewStudentAdvice = (type: string) => {
  if (!selectedStudent.value) {
    ElMessage.warning('请先选择一个学员')
    return
  }
  
  adviceType.value = type
  loadStudentAdvice(selectedStudent.value.id)
  adviceDialogVisible.value = true
}

// 加载学员建议
const loadStudentAdvice = async (studentId: number) => {
  loadingAdvice.value = true
  try {
    if (adviceType.value === 'dietary') {
      // 获取饮食建议
      const response = await get(`/api/diet/advice/user/${studentId}`)
      if (response.data) {
        studentAdvice.value = response.data
      }
    } else {
      // 获取训练建议
      const response = await get('/api/training/analysis/suggestions', {
        userId: studentId
      })
      if (response.data) {
        studentAdvice.value = response.data
      }
    }
  } catch (error) {
    console.error('获取学员建议失败:', error)
    ElMessage.error('获取学员建议失败')
  } finally {
    loadingAdvice.value = false
  }
}

// 生成新的建议
const generateNewAdvice = async () => {
  if (!selectedStudent.value) {
    ElMessage.warning('请先选择一个学员')
    return
  }
  
  loadingAdvice.value = true
  try {
    if (adviceType.value === 'dietary') {
      // 生成饮食建议
      const response = await post('/api/diet/advice/generate', {
        userId: selectedStudent.value.id
      })
      if (response.data) {
        studentAdvice.value = response.data
        ElMessage.success('饮食建议生成成功')
      }
    } else {
      // 生成训练建议
      const response = await post('/api/training/analysis/generate-suggestions', {
        userId: selectedStudent.value.id
      })
      if (response.data) {
        studentAdvice.value = response.data
        ElMessage.success('训练建议生成成功')
      }
    }
  } catch (error) {
    console.error('生成建议失败:', error)
    ElMessage.error('生成建议失败')
  } finally {
    loadingAdvice.value = false
  }
}

// 更新学员在线状态
const updateStudentStatus = (studentId: number, isOnline: boolean) => {
  const student = students.value.find(s => s.id === studentId)
  if (student) {
    student.status = isOnline ? 'online' : 'offline'
    if (!isOnline) {
      student.lastSeen = new Date().toLocaleString('zh-CN')
    }
  }
  
  if (isOnline) {
    if (!onlineStudents.value.includes(studentId)) {
      onlineStudents.value.push(studentId)
    }
  } else {
    onlineStudents.value = onlineStudents.value.filter(id => id !== studentId)
  }
}

// 使用全局WebSocket连接（Layout.vue中已建立）
const initGlobalChatHandler = () => {
  const trainerId = userStore.userInfo?.id || 0
  console.log('初始化全局消息处理器，教练ID:', trainerId)
  
  // 注册全局消息处理器
  ;(window as any).__globalChatHandler = (m: any) => {
    // 跳过自己发出的消息
    if (m.senderId === trainerId) return
    
    // 如果当前选中了学员，且消息来自该学员或发给该学员
    if (selectedStudent.value &&
        (m.senderId === selectedStudent.value.id ||
         m.receiverId === selectedStudent.value.id)) {
      messages.value.push({
        id: Date.now(),
        content: m.content,
        sender: 'student',
        senderId: m.senderId,
        senderName: '学员',
        timestamp: new Date(m.timestamp).toLocaleString('zh-CN') || new Date().toLocaleString('zh-CN'),
        read: true
      })
      window.dispatchEvent(new CustomEvent('new-message'))
    }
  }
}

// 订阅学员消息（使用全局连接）
const subscribeToStudentMessages = (studentId: number) => {
  const stompClient = getStomp()
  if (stompClient && stompClient.connected) {
    const trainerId = userStore.userInfo?.id || 0
    console.log('订阅消息，教练ID:', trainerId, '学员ID:', studentId)
    
    // 取消之前的订阅
    if (localSubscription) {
      localSubscription.unsubscribe()
    }
    
    // 使用全局连接订阅消息
    localSubscription = stompClient.subscribe('/user/queue/messages', (message: any) => {
      try {
        const receivedMessage = JSON.parse(message.body)
        // 跳过自己发出的消息（本地已添加）
        if (receivedMessage.senderId === trainerId) return

        if (selectedStudent.value &&
            (receivedMessage.senderId === selectedStudent.value.id ||
             receivedMessage.receiverId === selectedStudent.value.id)) {
          messages.value.push({
            id: Date.now(),
            content: receivedMessage.content,
            sender: 'student',
            senderId: receivedMessage.senderId,
            senderName: '学员',
            timestamp: new Date(receivedMessage.timestamp).toLocaleString('zh-CN') || new Date().toLocaleString('zh-CN'),
            read: true
          })
          window.dispatchEvent(new CustomEvent('new-message'))
        }
      } catch (error) {
        console.error('解析WebSocket消息失败:', error)
      }
    })
    
    console.log('订阅成功，订阅ID:', localSubscription.id)
  } else {
    console.error('WebSocket未连接，无法订阅消息')
  }
}

// 发送消息
const sendMessage = () => {
  if (!newMessage.value.trim()) {
    return
  }
  
  if (!selectedStudent.value) {
    ElMessage.warning('请先选择一个学员')
    return
  }
  
  const stompClient = getStomp()
  if (!stompClient?.connected) {
    ElMessage.error('消息服务器连接已断开，请刷新页面重试')
    return
  }
  
  const trainerId = userStore.userInfo?.id || 0
  const messageId = Date.now()
  
  // 构造消息对象
  const message = {
    senderId: trainerId,
    receiverId: selectedStudent.value.id,
    content: newMessage.value,
    type: 'TEXT',
    timestamp: new Date().toISOString()
  }
  
  // 添加到本地消息列表（发送中状态）
  const localMessage = {
    id: messageId,
    content: newMessage.value,
    sender: 'trainer',
    senderId: trainerId,
    senderName: userStore.userInfo?.username || '教练',
    timestamp: new Date().toLocaleString('zh-CN'),
    status: 'sending'
  }
  
  messages.value.push(localMessage)
  newMessage.value = ''
  
  // 滚动到底部
  setTimeout(() => {
    const chatContainer = document.querySelector('.chat-messages')
    if (chatContainer) {
      chatContainer.scrollTop = chatContainer.scrollHeight
    }
  }, 100)
  
  try {
    // 发送消息到后端
    stompClient.send('/app/sendPrivateMessage', {}, JSON.stringify(message))
    
    // 更新消息状态为已发送
    setTimeout(() => {
      const msg = messages.value.find(m => m.id === messageId)
      if (msg) {
        msg.status = 'sent'
      }
    }, 500)
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送消息失败')
    
    // 更新消息状态为发送失败
    const msg = messages.value.find(m => m.id === messageId)
    if (msg) {
      msg.status = 'failed'
    }
  }
}

// 监听学员选择变化
watch(selectedStudent, (newStudent) => {
  if (newStudent) {
    // 清空现有消息
    messages.value = []
    // 订阅新学员的消息
    subscribeToStudentMessages(newStudent.id)
  }
})

// 初始化加载数据
onMounted(async () => {
  // 初始化用户信息
  await userStore.initUserInfo()
  getStudents()
  // 使用全局WebSocket连接，初始化消息处理器
  initGlobalChatHandler()
})

// 组件卸载时清理订阅
onUnmounted(() => {
  // 取消本地订阅
  if (localSubscription) {
    localSubscription.unsubscribe()
    localSubscription = null
  }
  // 清理全局消息处理器
  ;(window as any).__globalChatHandler = null
})
</script>

<template>
  <div class="online-guidance-container">
    <!-- 顶部标题栏 -->
    <div class="section-header">
      <h2>在线指导</h2>
      <div class="header-right">
        <span class="conn-badge" :class="{ connected: wsConnected }">
          <span class="conn-dot"></span>
          {{ wsConnected ? '已连接' : '未连接' }}
        </span>
        <button class="refresh-btn" @click="() => location.reload()" :disabled="wsConnected">刷新页面</button>
      </div>
    </div>

    <div class="chat-container">
      <!-- 学员列表 -->
      <div class="student-sidebar">
        <div class="sidebar-header">
          <h3>学员列表</h3>
          <span v-if="onlineStudents.length > 0" class="online-count">{{ onlineStudents.length }} 在线</span>
        </div>
        <div class="students-list">
          <div v-if="loading" class="loading-text">加载中...</div>
          <div v-else-if="students.length === 0" class="empty-block">
            <span class="empty-icon">👥</span>
            <p>暂无学员</p>
          </div>
          <div 
            v-for="student in students" 
            :key="student.id" 
            class="student-item"
            :class="{ active: selectedStudent?.id === student.id }"
            @click="selectStudent(student)"
          >
            <div class="student-avatar">{{ (student.username || '学')[0] }}</div>
            <div class="student-info">
              <strong>{{ student.username }}</strong>
              <span class="student-id">#{{ student.id }}</span>
            </div>
            <span class="status-dot" :class="{ online: student.status === 'online' }"></span>
          </div>
        </div>
      </div>

      <!-- 聊天区域 -->
      <div class="chat-main">
        <!-- 聊天头部 -->
        <div class="chat-header" v-if="selectedStudent">
          <div class="chat-title">
            <div class="trainer-avatar">{{ (selectedStudent.username || '学')[0] }}</div>
            <div>
              <h3>{{ selectedStudent.username }}</h3>
              <span class="online-status" :class="{ online: selectedStudent.status === 'online' }">
                {{ selectedStudent.status === 'online' ? '在线' : '离线' }}
              </span>
            </div>
          </div>
          <div class="chat-actions">
            <button class="action-btn" @click="viewStudentAdvice('dietary')">饮食建议</button>
            <button class="action-btn" @click="viewStudentAdvice('training')">训练建议</button>
            <button class="action-btn" @click="exportChatHistory">导出聊天记录</button>
          </div>
        </div>
        <div class="chat-header empty" v-else>
          <span class="empty-tip">请选择一个学员开始聊天</span>
        </div>

        <!-- 聊天消息区域 -->
        <div class="chat-messages">
          <div v-if="loadingHistory" class="loading-text">加载历史消息中...</div>
          <div v-else-if="messages.length === 0" class="empty-block">
            <span class="empty-icon">💬</span>
            <p>暂无聊天记录</p>
          </div>
          <div v-else>
            <div 
              v-for="message in messages" 
              :key="message.id"
              class="msg-row"
              :class="{ mine: message.sender === 'trainer' }"
            >
              <div class="msg-bubble" :class="{ mine: message.sender === 'trainer' }">
                <div class="msg-name" v-if="message.sender !== 'trainer'">{{ message.senderName }}</div>
                <div class="msg-text">{{ message.content }}</div>
                <div class="msg-footer">
                  <span class="msg-time">{{ message.timestamp }}</span>
                  <span v-if="message.sender === 'trainer'" class="msg-status">
                    <span v-if="message.status === 'sending'" class="status-icon loading">●</span>
                    <span v-else-if="message.status === 'sent'" class="status-icon sent">✓</span>
                    <span v-else-if="message.status === 'failed'" class="status-icon failed">✕</span>
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 消息输入区域 -->
        <div class="chat-input" v-if="selectedStudent">
          <input 
            v-model="newMessage" 
            placeholder="输入消息..." 
            class="msg-input" 
            @keyup.enter="sendMessage"
          />
          <button class="send-btn" @click="sendMessage" :disabled="!newMessage.trim() || !chatState.wsConnected">发送</button>
        </div>
      </div>
    </div>
  </div>
  
  <!-- 学员资料对话框 -->
  <el-dialog
    v-model="studentProfileVisible"
    :title="currentStudentProfile ? currentStudentProfile.username + ' 的资料' : '学员资料'"
    width="400px"
    :close-on-click-modal="false"
  >
    <div v-if="currentStudentProfile" style="text-align: center; padding: 20px 0;">
      <img 
        :src="currentStudentProfile.avatar || 'https://randomuser.me/api/portraits/men/32.jpg'" 
        alt="avatar" 
        style="width: 120px; height: 120px; border-radius: 50%; margin-bottom: 20px;"
      />
      <h4 style="margin: 0 0 15px 0;">{{ currentStudentProfile.username }}</h4>
      <el-divider style="margin: 20px 0;"></el-divider>
      <div style="text-align: left;">
        <p><strong>学员ID:</strong> {{ currentStudentProfile.id }}</p>
        <p><strong>邮箱:</strong> {{ currentStudentProfile.email || '未设置' }}</p>
        <p><strong>电话:</strong> {{ currentStudentProfile.phone || '未设置' }}</p>
        <p><strong>注册时间:</strong> {{ currentStudentProfile.createdAt || '未知' }}</p>
        <p><strong>当前状态:</strong> 
          <el-tag :type="currentStudentProfile.status === 'online' ? 'success' : 'info'">
            {{ currentStudentProfile.status === 'online' ? '在线' : '离线' }}
          </el-tag>
        </p>
        <p v-if="currentStudentProfile.lastSeen"><strong>最后在线:</strong> {{ currentStudentProfile.lastSeen }}</p>
      </div>
    </div>
    <div v-else style="text-align: center; padding: 50px 0;">
      <el-empty description="暂无学员资料" />
    </div>
  </el-dialog>
  
  <!-- 建议对话框 -->
  <el-dialog
    v-model="adviceDialogVisible"
    :title="adviceType === 'dietary' ? '饮食建议' : '训练建议'"
    width="600px"
    :close-on-click-modal="false"
  >
    <div v-if="loadingAdvice" style="text-align: center; padding: 50px 0;">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span style="margin-left: 10px;">加载中...</span>
    </div>
    <div v-else-if="studentAdvice" style="padding: 20px 0;">
      <div v-if="adviceType === 'dietary'">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <h5>饮食建议详情</h5>
              <el-button size="small" type="primary" @click="generateNewAdvice">生成新建议</el-button>
            </div>
          </template>
          <div style="margin-bottom: 20px;">
            <h6>基本信息</h6>
            <el-descriptions :column="2">
              <el-descriptions-item label="健身目标">{{ studentAdvice.goalType || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="生成时间">{{ studentAdvice.createTime || '未知' }}</el-descriptions-item>
            </el-descriptions>
          </div>
          <div style="margin-bottom: 20px;">
            <h6>营养摄入建议</h6>
            <el-descriptions :column="4">
              <el-descriptions-item label="每日卡路里">{{ studentAdvice.dailyCalories || 0 }} kcal</el-descriptions-item>
              <el-descriptions-item label="蛋白质">{{ studentAdvice.proteinIntake || 0 }} g</el-descriptions-item>
              <el-descriptions-item label="碳水化合物">{{ studentAdvice.carbohydrateIntake || 0 }} g</el-descriptions-item>
              <el-descriptions-item label="脂肪">{{ studentAdvice.fatIntake || 0 }} g</el-descriptions-item>
            </el-descriptions>
          </div>
          <div>
            <h6>详细建议</h6>
            <div style="white-space: pre-wrap; line-height: 1.6;">{{ studentAdvice.adviceContent || '暂无建议' }}</div>
          </div>
        </el-card>
      </div>
      <div v-else>
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <h5>训练建议详情</h5>
              <el-button size="small" type="primary" @click="generateNewAdvice">生成新建议</el-button>
            </div>
          </template>
          <div style="white-space: pre-wrap; line-height: 1.6;">{{ studentAdvice.suggestions || '暂无建议' }}</div>
        </el-card>
      </div>
    </div>
    <div v-else style="text-align: center; padding: 50px 0;">
      <el-empty description="暂无建议数据" />
      <el-button type="primary" style="margin-top: 20px;" @click="generateNewAdvice">生成建议</el-button>
    </div>
  </el-dialog>

  </template>

<style scoped>
.online-guidance-container {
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

.refresh-btn {
  padding: 6px 14px;
  border: 1px solid #E4E4ED;
  border-radius: 8px;
  font-size: 13px;
  color: #6B7280;
  background: transparent;
  cursor: pointer;
}

.refresh-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.chat-container {
  display: flex;
  gap: 20px;
  height: calc(100vh - 180px);
}

.student-sidebar {
  width: 280px;
  background: #fff;
  border: 1px solid #EEECF4;
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #F0EEF4;
}

.sidebar-header h3 {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-main, #1E1B4B);
  margin: 0;
}

.online-count {
  font-size: 12px;
  background: #ECFDF5;
  color: #10B981;
  padding: 4px 10px;
  border-radius: 10px;
  font-weight: 600;
}

.students-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.loading-text {
  text-align: center;
  color: #9CA3AF;
  padding: 40px 0;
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

.student-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 6px;
}

.student-item:hover {
  background: #FAFAFE;
}

.student-item.active {
  background: #EEF2FF;
  border: 1px solid #DDD6FE;
}

.student-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #EEF2FF;
  color: #6366F1;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
}

.student-info {
  flex: 1;
}

.student-info strong {
  font-size: 14px;
  color: var(--text-main, #1E1B4B);
  display: block;
}

.student-id {
  font-size: 12px;
  color: #8E8EA0;
}

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #D4D4D8;
}

.status-dot.online {
  background: #22C55E;
}

.chat-main {
  flex: 1;
  background: #fff;
  border: 1px solid #EEECF4;
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #F0EEF4;
}

.chat-header.empty {
  justify-content: center;
}

.empty-tip {
  color: #9CA3AF;
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.trainer-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 18px;
}

.chat-title h3 {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-main, #1E1B4B);
  margin: 0 0 4px;
}

.online-status {
  font-size: 13px;
  color: #8E8EA0;
}

.online-status.online {
  color: #22C55E;
}

.chat-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 7px 14px;
  border: 1px solid #E4E4ED;
  border-radius: 8px;
  font-size: 13px;
  color: #6B7280;
  background: transparent;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: #F8F7FC;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  background: #FAFAFE;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.msg-row {
  display: flex;
}

.msg-row.mine {
  justify-content: flex-end;
}

.msg-bubble {
  max-width: 75%;
  padding: 10px 16px;
  border-radius: 16px;
  background: #F5F3FF;
  border-bottom-left-radius: 4px;
}

.msg-bubble.mine {
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  border-bottom-right-radius: 4px;
  border-bottom-left-radius: 16px;
}

.msg-name {
  font-size: 11px;
  color: #8E8EA0;
  margin-bottom: 4px;
  font-weight: 600;
}

.msg-text {
  font-size: 14px;
  color: #1E1B4B;
  line-height: 1.5;
  word-break: break-word;
}

.msg-bubble.mine .msg-text {
  color: #fff;
}

.msg-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 8px;
  margin-top: 6px;
}

.msg-time {
  font-size: 11px;
  color: #8E8EA0;
}

.msg-bubble.mine .msg-time {
  color: rgba(255, 255, 255, 0.7);
}

.msg-status {
  display: flex;
  align-items: center;
}

.status-icon {
  font-size: 12px;
}

.status-icon.loading {
  color: rgba(255, 255, 255, 0.7);
  animation: pulse 1s infinite;
}

.status-icon.sent {
  color: #22C55E;
}

.status-icon.failed {
  color: #EF4444;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.chat-input {
  display: flex;
  gap: 10px;
  padding: 14px 20px;
  border-top: 1px solid #F0EEF4;
}

.msg-input {
  flex: 1;
  border: 1px solid #E4E4ED;
  border-radius: 20px;
  padding: 10px 18px;
  font-size: 14px;
  outline: none;
  background: #F8F7FC;
  color: #1E1B4B;
}

.msg-input:focus {
  border-color: #6366F1;
}

.send-btn {
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  border: none;
  color: #fff;
  padding: 10px 22px;
  border-radius: 10px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.send-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .chat-container {
    flex-direction: column;
  }
  
  .student-sidebar {
    width: 100%;
  }
  
  .students-list {
    height: 200px;
  }
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .chat-actions {
    flex-wrap: wrap;
  }
  
  .action-btn {
    padding: 6px 12px;
    font-size: 12px;
  }
  
  .chat-messages {
    padding: 12px 14px;
  }
  
  .msg-bubble {
    max-width: 85%;
    padding: 8px 14px;
  }
}
</style>