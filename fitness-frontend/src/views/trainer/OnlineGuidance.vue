<script setup lang="ts">
import { ref, onMounted, watch, onUnmounted } from 'vue'
import { ElMessage, ElTable, ElTableColumn, ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTextarea, ElDescriptions, ElDescriptionsItem, ElEmpty } from 'element-plus'
import { Loading, Check, Warning } from '@element-plus/icons-vue'
import { useUserStore } from '../../store'
import SockJS from 'sockjs-client'
import Stomp from 'stompjs'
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
// STOMP客户端
let stompClient: Stomp.Client | null = null
// WebSocket连接状态
const wsConnected = ref(false)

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
      const response = await get('/api/diet/advice/latest', {
        userId: studentId
      })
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

// 连接WebSocket
const connectWebSocket = () => {
  try {
    // 创建SockJS连接，直接连接到后端WebSocket端口
    const socket = new SockJS('http://localhost:8301/ws')
    
    // 创建STOMP客户端
    stompClient = Stomp.over(socket)
    
    // 获取教练ID
    const trainerId = userStore.userInfo?.id || 0
    console.log('WebSocket连接，教练ID:', trainerId)
    
    // 连接到STOMP服务器，传递用户身份
    stompClient.connect({ 'userId': trainerId.toString() }, () => {
      console.log('STOMP连接已打开')
      wsConnected.value = true
      ElMessage.success('已连接到消息服务器')
      
      // 订阅在线状态更新
      stompClient?.subscribe('/topic/online-status', (message) => {
        try {
          const statusUpdate = JSON.parse(message.body)
          console.log('收到在线状态更新:', statusUpdate)
          updateStudentStatus(statusUpdate.userId, statusUpdate.isOnline)
        } catch (error) {
          console.error('解析在线状态更新失败:', error)
        }
      })
    }, (error) => {
      console.error('STOMP连接错误:', error)
      wsConnected.value = false
      ElMessage.error('与消息服务器的连接出现错误')
    })
    
  } catch (error) {
    console.error('WebSocket连接失败:', error)
    wsConnected.value = false
    ElMessage.error('连接消息服务器失败')
  }
}

// 订阅学员消息
const subscribeToStudentMessages = (studentId: number) => {
  if (stompClient && stompClient.connected) {
    // 订阅指定学员的消息队列
    const trainerId = userStore.userInfo?.id || 0
    console.log('订阅消息，教练ID:', trainerId, '学员ID:', studentId)
    
    const subscription = stompClient.subscribe('/user/queue/messages', (message) => {
      try {
        console.log('收到消息:', message.body)
        const receivedMessage = JSON.parse(message.body)
        console.log('消息详情 - senderId:', receivedMessage.senderId, ', receiverId:', receivedMessage.receiverId, ', trainerId:', trainerId, ', selectedStudentId:', selectedStudent.value?.id)
        
        // 处理与当前选中学员相关的消息，或者教练作为接收者的消息
        if (selectedStudent.value && 
            (receivedMessage.senderId === selectedStudent.value.id || 
             receivedMessage.receiverId === selectedStudent.value.id ||
             receivedMessage.receiverId === trainerId)) {
          messages.value.push({
            id: Date.now(),
            content: receivedMessage.content,
            sender: receivedMessage.senderId === trainerId ? 'trainer' : 'student',
            senderId: receivedMessage.senderId,
            senderName: receivedMessage.senderId === trainerId ? userStore.userInfo?.username || '教练' : '学员',
            timestamp: new Date().toLocaleString('zh-CN'),
            read: receivedMessage.senderId !== trainerId // 学员发送的消息默认为已读
          })
          
          // 滚动到底部
          setTimeout(() => {
            const chatContainer = document.querySelector('.chat-messages')
            if (chatContainer) {
              chatContainer.scrollTop = chatContainer.scrollHeight
            }
          }, 100)
        }
      } catch (error) {
        console.error('解析WebSocket消息失败:', error)
      }
    })
    
    console.log('订阅成功，订阅ID:', subscription.id)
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
  connectWebSocket()
})

// 组件卸载时关闭WebSocket连接
onUnmounted(() => {
  if (stompClient) {
    stompClient.disconnect()
    console.log('STOMP连接已关闭')
  }
})
</script>

<template>
  <div>
    <el-card style="margin-top: 20px;">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
        <h3>在线指导</h3>
        <div style="display: flex; align-items: center; gap: 10px;">
          <el-tag :type="wsConnected ? 'success' : 'danger'" size="small">
            <el-icon v-if="wsConnected"><Check /></el-icon>
            <el-icon v-else><Warning /></el-icon>
            {{ wsConnected ? '已连接' : '未连接' }}
          </el-tag>
          <el-button size="small" @click="connectWebSocket" :disabled="wsConnected">重新连接</el-button>
        </div>
      </div>
      
      <div style="display: flex; gap: 20px; margin-top: 20px;">
        <!-- 学员列表 -->
        <el-card style="width: 300px; height: 600px; overflow: hidden;">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <h4>学员列表</h4>
              <el-tag size="small" type="success" v-if="onlineStudents.length > 0">
                {{ onlineStudents.length }} 在线
              </el-tag>
            </div>
          </template>
          
          <div style="height: 540px; overflow-y: auto;">
            <el-table 
              :data="students" 
              stripe 
              style="width: 100%" 
              v-loading="loading"
              @row-click="selectStudent"
              :row-class-name="({ row }) => selectedStudent?.id === row.id ? 'selected-row' : ''"
            >
              <el-table-column prop="id" label="学员ID" width="80"></el-table-column>
              <el-table-column prop="username" label="学员名称" width="120"></el-table-column>
              <el-table-column prop="status" label="状态" width="80">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'online' ? 'success' : 'info'">
                    {{ scope.row.status === 'online' ? '在线' : '离线' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="lastSeen" label="最后在线" width="150">
                <template #default="scope">
                  {{ scope.row.lastSeen || '未知' }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="scope">
                  <el-button size="small" @click.stop="viewStudentProfile(scope.row)">查看资料</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
        
        <!-- 聊天区域 -->
        <el-card style="flex: 1; height: 600px; overflow: hidden;">
          <!-- 聊天头部 -->
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <h4 v-if="selectedStudent">与 {{ selectedStudent.username }} 聊天</h4>
              <h4 v-else style="color: #999;">请选择一个学员开始聊天</h4>
              <div style="display: flex; align-items: center; gap: 10px;">
                <el-tag v-if="selectedStudent && selectedStudent.status === 'online'" type="success">在线</el-tag>
                <el-tag v-else-if="selectedStudent" type="info">离线</el-tag>
                <el-button v-if="selectedStudent" size="small" @click="viewStudentAdvice('dietary')">饮食建议</el-button>
                <el-button v-if="selectedStudent" size="small" @click="viewStudentAdvice('training')">训练建议</el-button>
                <el-button v-if="selectedStudent" size="small" @click="exportChatHistory">导出聊天记录</el-button>
              </div>
            </div>
          </template>
          
          <!-- 聊天消息区域 -->
          <div style="height: 450px; overflow-y: auto; padding: 20px; background-color: #f5f7fa; border-radius: 8px; margin-bottom: 20px;">
            <div v-if="loadingHistory" style="text-align: center; color: #999; margin-top: 50px;">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span style="margin-left: 10px;">加载历史消息中...</span>
            </div>
            <div v-else-if="messages.length === 0" style="text-align: center; color: #999; margin-top: 50px;">
              暂无聊天记录
            </div>
            <div v-else>
              <div 
                v-for="message in messages" 
                :key="message.id"
                style="margin-bottom: 15px; display: flex;" 
                :style="{ justifyContent: message.sender === 'trainer' ? 'flex-end' : 'flex-start' }"
              >
                <div v-if="message.sender === 'student'" style="display: flex; gap: 10px; max-width: 70%;">
                  <img src="https://randomuser.me/api/portraits/men/32.jpg" alt="avatar" style="width: 40px; height: 40px; border-radius: 50%;" />
                  <div style="background-color: white; padding: 10px 15px; border-radius: 18px; box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);">
                    <p style="margin: 0 0 5px 0; font-size: 12px; color: #909399;">{{ message.senderName }}</p>
                    <p style="margin: 0; font-size: 14px;">{{ message.content }}</p>
                    <div style="margin: 5px 0 0 0; display: flex; justify-content: flex-end; align-items: center; gap: 5px;">
                      <p style="margin: 0; font-size: 12px; color: #909399;">{{ message.timestamp }}</p>
                      <el-icon v-if="message.read" style="font-size: 12px; color: #67c23a;"><Check /></el-icon>
                    </div>
                  </div>
                </div>
                <div v-else style="display: flex; gap: 10px; max-width: 70%;">
                  <div style="background-color: #409eff; color: white; padding: 10px 15px; border-radius: 18px; box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); position: relative;">
                    <div v-if="!message.withdrawn">
                      <p style="margin: 0; font-size: 14px;">{{ message.content }}</p>
                      <div style="margin: 5px 0 0 0; display: flex; justify-content: space-between; align-items: center;">
                        <p style="margin: 0; font-size: 12px; opacity: 0.8;">{{ message.timestamp }}</p>
                        <div v-if="message.status" style="font-size: 12px; opacity: 0.8; display: flex; align-items: center;">
                          <el-icon v-if="message.status === 'sending'" class="is-loading"><Loading /></el-icon>
                          <el-icon v-else-if="message.status === 'sent'" style="color: #67c23a;"><Check /></el-icon>
                          <el-icon v-else-if="message.status === 'failed'" style="color: #f56c6c;"><Warning /></el-icon>
                          <span style="margin-left: 5px;">
                            {{ message.status === 'sending' ? '发送中' : message.status === 'sent' ? '已发送' : '发送失败' }}
                          </span>
                        </div>
                      </div>
                    </div>
                    <div v-else style="font-style: italic; opacity: 0.7;">
                      <p style="margin: 0; font-size: 12px;">消息已撤回</p>
                      <p style="margin: 5px 0 0 0; font-size: 10px;">{{ message.withdrawnAt }}</p>
                    </div>
                    <div v-if="!message.withdrawn && message.sender === 'trainer'" style="position: absolute; top: -5px; right: -5px;">
                      <el-dropdown @command="(command) => { if (command === 'withdraw') withdrawMessage(message.id) }">
                        <el-icon style="font-size: 14px; cursor: pointer; opacity: 0.6;"><More /></el-icon>
                        <template #dropdown>
                          <el-dropdown-menu>
                            <el-dropdown-item command="withdraw">撤回消息</el-dropdown-item>
                          </el-dropdown-menu>
                        </template>
                      </el-dropdown>
                    </div>
                  </div>
                  <img src="https://randomuser.me/api/portraits/men/67.jpg" alt="avatar" style="width: 40px; height: 40px; border-radius: 50%;" />
                </div>
              </div>
            </div>
          </div>
          
          <!-- 消息输入区域 -->
          <div style="display: flex; gap: 10px;">
            <el-input v-model="newMessage" placeholder="输入消息" style="flex: 1;" @keyup.enter="sendMessage" />
            <el-button type="primary" @click="sendMessage" :disabled="!selectedStudent">发送</el-button>
          </div>
        </el-card>
      </div>
    </el-card>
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
/* 在线指导页面样式 */
.online-guidance-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.selected-row {
  background-color: #ecf5ff !important;
}

.message-item {
  display: flex;
  margin-bottom: 15px;
}

.trainer-message {
  justify-content: flex-end;
}

.student-message {
  justify-content: flex-start;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .el-card {
    margin-top: 10px !important;
  }
  
  .chat-container {
    flex-direction: column;
  }
  
  .student-list {
    width: 100% !important;
    height: 300px !important;
  }
  
  .chat-area {
    height: 500px !important;
  }
}

@media (max-width: 768px) {
  .el-card {
    margin-top: 5px !important;
  }
  
  .chat-container {
    gap: 10px !important;
  }
  
  .student-list {
    height: 250px !important;
  }
  
  .chat-area {
    height: 400px !important;
  }
  
  .chat-messages {
    height: 300px !important;
    padding: 10px !important;
  }
  
  .message-content {
    max-width: 80% !important;
    padding: 8px 12px !important;
  }
  
  .avatar {
    width: 32px !important;
    height: 32px !important;
    margin: 0 5px !important;
  }
}

@media (max-width: 480px) {
  .el-card {
    padding: 10px !important;
  }
  
  h3 {
    font-size: 18px !important;
  }
  
  h4 {
    font-size: 16px !important;
  }
  
  .chat-messages {
    height: 250px !important;
  }
  
  .message-content {
    max-width: 85% !important;
  }
}
</style>