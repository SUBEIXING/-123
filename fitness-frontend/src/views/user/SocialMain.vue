<script setup lang="ts">
import { ref, onMounted, watch, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { get, post } from '../../utils/axios'
import { User, Plus, ChatDotRound } from '@element-plus/icons-vue'
import SockJS from 'sockjs-client'
import Stomp from 'stompjs'

const route = useRoute()
const router = useRouter()

let stompClient: Stomp.Client | null = null

const getCurrentUserId = () => {
  const userId = localStorage.getItem('userId')
  return userId ? parseInt(userId) : 2
}

const currentUserId = ref(getCurrentUserId())

const functionOptions = [
  { label: '聊天房', value: 'chat-room' },
  { label: '好友', value: 'friend' },
  { label: '教练咨询', value: 'trainer-consult' }
]

const selectedFunction = ref('chat-room')

watch(() => route.query.function, (newFunction) => {
  if (newFunction && functionOptions.some(option => option.value === newFunction)) {
    selectedFunction.value = newFunction as string
  } else if (!newFunction) {
    selectedFunction.value = 'chat-room'
  }
}, { immediate: true })

const chatRooms = ref([])
const newRoomName = ref('')

const createRoomDialogVisible = ref(false)
const createRoomForm = ref({
  roomName: '',
  description: '',
  password: '',
  maxMembers: 50,
  isPrivate: false
})

const currentRoom = ref(null)
const roomMessages = ref([])
const newRoomMessage = ref('')

const userMenuVisible = ref(false)
const selectedUser = ref(null)
const userMenuPosition = ref({ x: 0, y: 0 })

const showUserMenu = (event, user) => {
  selectedUser.value = user
  userMenuPosition.value = { x: event.clientX, y: event.clientY }
  userMenuVisible.value = true
}

const hideUserMenu = () => {
  userMenuVisible.value = false
  selectedUser.value = null
}

const addFriend = async () => {
  if (selectedUser.value) {
    try {
      const response = await post('http://localhost:8301/friend-requests/send', {
        userId: currentUserId.value,
        friendId: selectedUser.value.id
      })
      if (response.code === 200) {
        ElMessage.success(`已向 ${selectedUser.value.senderName} 发送好友请求`)
        hideUserMenu()
      }
    } catch (error) {
      console.error('发送好友请求失败:', error)
      ElMessage.error('发送好友请求失败')
    }
  }
}

const viewUserProfile = () => {
  if (selectedUser.value) {
    ElMessage.info(`查看 ${selectedUser.value.senderName} 的资料`)
    hideUserMenu()
  }
}

const friendMenuVisible = ref(false)
const selectedFriendForMenu = ref(null)
const friendMenuPosition = ref({ x: 0, y: 0 })

const showFriendMenu = (event, friend) => {
  selectedFriendForMenu.value = friend
  friendMenuPosition.value = { x: event.clientX, y: event.clientY }
  friendMenuVisible.value = true
}

const hideFriendMenu = () => {
  friendMenuVisible.value = false
  selectedFriendForMenu.value = null
}

const startChatFromMenu = () => {
  if (selectedFriendForMenu.value) {
    startFriendChat(selectedFriendForMenu.value)
    hideFriendMenu()
  }
}

const viewFriendProfile = () => {
  if (selectedFriendForMenu.value) {
    ElMessage.info(`查看 ${selectedFriendForMenu.value.username} 的资料`)
    hideFriendMenu()
  }
}

const enterChatRoom = (room) => {
  currentRoom.value = room
  roomMessages.value = [
    { id: 1, senderName: '系统', content: `欢迎进入${room.roomName}`, sendTime: new Date().toLocaleString(), isSelf: false },
    { id: 2, senderName: '张三', content: '大家好！', sendTime: new Date().toLocaleString(), isSelf: false },
    { id: 3, senderName: '李四', content: '欢迎新人！', sendTime: new Date().toLocaleString(), isSelf: false }
  ]
}

const exitChatRoom = () => {
  currentRoom.value = null
  roomMessages.value = []
}

const sendRoomMessage = async () => {
  if (!newRoomMessage.value.trim()) return
  
  try {
    roomMessages.value.push({
      id: roomMessages.value.length + 1,
      senderName: '我',
      content: newRoomMessage.value,
      sendTime: new Date().toLocaleString(),
      isSelf: true
    })
    newRoomMessage.value = ''
    
    setTimeout(() => {
      roomMessages.value.push({
        id: roomMessages.value.length + 1,
        senderName: '张三',
        content: '收到！',
        sendTime: new Date().toLocaleString(),
        isSelf: false
      })
    }, 1000)
  } catch (error) {
    ElMessage.error('发送消息失败')
  }
}

const friends = ref([])
const friendRequests = ref([])
const searchUsername = ref('')
const searchResults = ref([])
const trainers = ref([])
const currentTrainer = ref(null)
const messages = ref([])
const newMessage = ref('')

const connectWebSocket = () => {
  try {
    console.log('开始连接WebSocket...')
    const socket = new SockJS('http://localhost:8301/ws')
    stompClient = Stomp.over(socket)
    
    const userId = localStorage.getItem('userId') || '1'
    console.log('WebSocket连接，用户ID:', userId)
    
    stompClient.connect({ 'userId': userId }, () => {
      console.log('STOMP连接已打开')
      ElMessage.success('已连接到消息服务器')
      
      stompClient?.subscribe('/user/queue/messages', (message) => {
        try {
          console.log('收到WebSocket消息:', message.body)
          const receivedMessage = JSON.parse(message.body)
          
          if (receivedMessage.senderId === currentUserId.value) {
            messages.value.push({
              id: Date.now(),
              senderId: receivedMessage.senderId,
              senderName: '我',
              content: receivedMessage.content,
              sendTime: new Date().toLocaleString('zh-CN'),
              isSelf: true
            })
          } else if (receivedMessage.receiverId === currentUserId.value) {
            messages.value.push({
              id: Date.now(),
              senderId: receivedMessage.senderId,
              senderName: '教练',
              content: receivedMessage.content,
              sendTime: new Date().toLocaleString('zh-CN'),
              isSelf: false
            })
          }
        } catch (error) {
          console.error('解析WebSocket消息失败:', error)
        }
      }, (subError) => {
        console.error('订阅失败:', subError)
      })
    }, (error) => {
      console.error('STOMP连接错误:', error)
    })
  } catch (error) {
    console.error('WebSocket连接失败:', error)
  }
}

const sendWebSocketMessage = async () => {
  if (!newMessage.value.trim()) return
  if (!stompClient?.connected) {
    ElMessage.error('消息服务器连接已断开')
    return
  }
  if (!currentTrainer.value) {
    ElMessage.warning('请先选择一个教练')
    return
  }
  
  try {
    const userResponse = await get('/api/user/auth/current-user')
    const userId = userResponse.data?.id || currentUserId.value
    const trainerId = currentTrainer.value.id
    
    console.log('发送WebSocket消息 - senderId:', userId, ', receiverId:', trainerId)
    
    const message = {
      senderId: userId,
      receiverId: trainerId,
      content: newMessage.value,
      type: 'TEXT',
      timestamp: new Date().toISOString()
    }
    
    stompClient.send('/app/sendPrivateMessage', {}, JSON.stringify(message))
    newMessage.value = ''
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败，请重试')
  }
}

const useSandboxMode = () => {
  console.log('启用沙盒模式，使用模拟数据')
  
  chatRooms.value = [
    { id: 1, roomName: '健身爱好者群', memberCount: 42, lastMessage: '今天的训练计划完成了吗？', lastMessageTime: '2024-01-15 18:30' },
    { id: 2, roomName: '跑步打卡群', memberCount: 28, lastMessage: '明天早上6点集合跑步', lastMessageTime: '2024-01-15 17:45' }
  ]
  
  friends.value = [
    { id: 1, username: '张三', avatar: 'https://randomuser.me/api/portraits/men/32.jpg', lastMessage: '最近健身怎么样？', lastMessageTime: '2024-01-15 16:20', status: 'online' },
    { id: 2, username: '李四', avatar: 'https://randomuser.me/api/portraits/women/44.jpg', lastMessage: '一起去健身房吗？', lastMessageTime: '2024-01-15 15:10', status: 'offline' }
  ]
  
  friendRequests.value = [
    { id: 1, username: '王五', avatar: 'https://randomuser.me/api/portraits/men/55.jpg', requestTime: '2024-01-15 14:30' }
  ]
}

const openCreateRoomDialog = () => {
  createRoomDialogVisible.value = true
}

const createChatRoom = async () => {
  if (!createRoomForm.value.roomName.trim()) {
    ElMessage.warning('请输入聊天室名称')
    return
  }
  
  try {
    const data = {
      roomName: createRoomForm.value.roomName,
      roomType: createRoomForm.value.isPrivate ? 'PRIVATE' : 'GROUP',
      creatorId: currentUserId.value
    }
    
    const response = await post('http://localhost:8301/chat-rooms', data)
    if (response.data) {
      ElMessage.success('聊天室创建成功')
      await loadChatRooms()
      
      createRoomDialogVisible.value = false
      createRoomForm.value = {
        roomName: '',
        description: '',
        password: '',
        maxMembers: 50,
        isPrivate: false
      }
    }
  } catch (error) {
    console.error('创建聊天室失败:', error)
    ElMessage.error('创建聊天室失败')
  }
}

const loadTrainers = async () => {
  try {
    const response = await get('/api/user/auth/trainers')
    console.log('加载教练列表响应:', response)
    if (response.data) {
      trainers.value = response.data
      console.log('加载的教练列表:', trainers.value)
    } else {
      trainers.value = [
        { id: 1, name: '王教练', specialty: '力量训练', experience: '5年', rating: 4.8, avatar: 'https://randomuser.me/api/portraits/men/67.jpg' },
        { id: 2, name: '李教练', specialty: '有氧运动', experience: '3年', rating: 4.6, avatar: 'https://randomuser.me/api/portraits/women/33.jpg' }
      ]
      console.log('使用模拟教练数据:', trainers.value)
    }
  } catch (error) {
    console.error('加载教练列表失败:', error)
    ElMessage.error('加载教练列表失败')
    trainers.value = [
      { id: 1, name: '王教练', specialty: '力量训练', experience: '5年', rating: 4.8, avatar: 'https://randomuser.me/api/portraits/men/67.jpg' },
      { id: 2, name: '李教练', specialty: '有氧运动', experience: '3年', rating: 4.6, avatar: 'https://randomuser.me/api/portraits/women/33.jpg' }
    ]
  }
}

const loadTrainerChats = async () => {
  try {
    const response = await get(`http://localhost:8301/chat/user/${currentUserId.value}`)
    if (response.data) {
      messages.value = response.data.map(chat => ({
        id: chat.id,
        senderId: chat.userId,
        senderName: chat.senderType === 'USER' ? '我' : '王教练',
        content: chat.message,
        sendTime: new Date(chat.sendTime).toLocaleString(),
        isSelf: chat.senderType === 'USER'
      }))
    }
  } catch (error) {
    console.error('加载聊天记录失败:', error)
    messages.value = [
      { id: 1, senderId: 1, senderName: '王教练', content: '你好，有什么可以帮你的吗？', sendTime: '2024-01-15 10:00', isSelf: false },
      { id: 2, senderId: 2, senderName: '我', content: '我想咨询一下如何制定训练计划', sendTime: '2024-01-15 10:05', isSelf: true },
      { id: 3, senderId: 1, senderName: '王教练', content: '好的，请问你的健身目标是什么？', sendTime: '2024-01-15 10:10', isSelf: false }
    ]
  }
}

const sendMessage = async () => {
  if (!newMessage.value.trim()) return
  
  try {
    const response = await post('http://localhost:8301/chat/send', {
      userId: currentUserId.value,
      message: newMessage.value
    })
    
    if (response.data) {
      messages.value.push({
        id: response.data.userMessage.id,
        senderId: currentUserId.value,
        senderName: '我',
        content: response.data.userMessage.message,
        sendTime: new Date(response.data.userMessage.sendTime).toLocaleString(),
        isSelf: true
      })
      
      messages.value.push({
        id: response.data.coachMessage.id,
        senderId: currentTrainer.value?.id || 1,
        senderName: currentTrainer.value?.name || '王教练',
        content: response.data.coachMessage.message,
        sendTime: new Date(response.data.coachMessage.sendTime).toLocaleString(),
        isSelf: false
      })
      
      newMessage.value = ''
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送消息失败')
  }
}

const getUserInfoAndCurrentTrainer = async () => {
  try {
    const response = await get('/api/user/auth/current-user')
    console.log('获取用户信息响应:', response)
    if (response.data) {
      const user = response.data
      console.log('用户信息:', user)
      
      if (user.trainerId) {
        console.log('用户的教练ID:', user.trainerId)
        if (trainers.value.length > 0) {
          console.log('教练列表长度:', trainers.value.length)
          currentTrainer.value = trainers.value.find((trainer: any) => Number(trainer.id) === Number(user.trainerId))
          console.log('找到的教练:', currentTrainer.value)
          if (currentTrainer.value) {
            currentTrainer.value.name = currentTrainer.value.username
            currentTrainer.value.specialty = '专业教练'
            currentTrainer.value.experience = '5年'
            currentTrainer.value.rating = 4.8
            currentTrainer.value.avatar = currentTrainer.value.avatar || 'https://randomuser.me/api/portraits/men/67.jpg'
            console.log('适配后的教练:', currentTrainer.value)
          }
        } else {
          console.log('教练列表为空，加载教练列表')
          await loadTrainers()
          console.log('加载后的教练列表:', trainers.value)
          currentTrainer.value = trainers.value.find((trainer: any) => Number(trainer.id) === Number(user.trainerId))
          console.log('找到的教练:', currentTrainer.value)
          if (currentTrainer.value) {
            currentTrainer.value.name = currentTrainer.value.username
            currentTrainer.value.specialty = '专业教练'
            currentTrainer.value.experience = '5年'
            currentTrainer.value.rating = 4.8
            currentTrainer.value.avatar = currentTrainer.value.avatar || 'https://randomuser.me/api/portraits/men/67.jpg'
            console.log('适配后的教练:', currentTrainer.value)
          }
        }
      } else {
        console.log('用户未选择教练')
      }
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const selectTrainer = (trainer) => {
  currentTrainer.value = trainer
  ElMessage.success(`已选择 ${trainer.name} 作为您的教练`)
}

const acceptFriendRequest = async (request) => {
  try {
    const response = await post(`http://localhost:8301/friend-requests/${request.id}/accept`)
    if (response.code === 200) {
      ElMessage.success('好友请求已接受')
      await loadFriends()
      await loadFriendRequests()
    }
  } catch (error) {
    console.error('接受好友请求失败:', error)
    ElMessage.error('操作失败')
  }
}

const selectedFriend = ref(null)
const friendChatMessages = ref([])
const newFriendMessage = ref('')
const friendChatVisible = ref(false)

const startFriendChat = (friend) => {
  selectedFriend.value = friend
  friendChatVisible.value = true
  friendChatMessages.value = [
    { id: 1, senderName: friend.username, content: '你好！', sendTime: new Date().toLocaleString(), isSelf: false },
    { id: 2, senderName: '我', content: '你好，最近怎么样？', sendTime: new Date().toLocaleString(), isSelf: true }
  ]
}

const closeFriendChat = () => {
  friendChatVisible.value = false
  selectedFriend.value = null
  friendChatMessages.value = []
}

const sendFriendMessage = async () => {
  if (!newFriendMessage.value.trim()) return
  
  try {
    friendChatMessages.value.push({
      id: friendChatMessages.value.length + 1,
      senderName: '我',
      content: newFriendMessage.value,
      sendTime: new Date().toLocaleString(),
      isSelf: true
    })
    newFriendMessage.value = ''
    
    setTimeout(() => {
      friendChatMessages.value.push({
        id: friendChatMessages.value.length + 1,
        senderName: selectedFriend.value.username,
        content: '收到你的消息了！',
        sendTime: new Date().toLocaleString(),
        isSelf: false
      })
    }, 1000)
  } catch (error) {
    ElMessage.error('发送消息失败')
  }
}

const rejectFriendRequest = async (id) => {
  try {
    const response = await post(`http://localhost:8301/friend-requests/${id}/reject`)
    if (response.code === 200) {
      ElMessage.success('好友请求已拒绝')
      await loadFriendRequests()
    }
  } catch (error) {
    console.error('拒绝好友请求失败:', error)
    ElMessage.error('操作失败')
  }
}

onMounted(async () => {
  try {
    const userResponse = await get('/api/user/auth/current-user')
    if (userResponse.data && userResponse.data.id) {
      const correctUserId = userResponse.data.id
      console.log('从后端获取的用户ID:', correctUserId, 'localStorage中的userId:', localStorage.getItem('userId'))
      
      if (correctUserId.toString() !== localStorage.getItem('userId')) {
        console.log('更新localStorage中的userId:', correctUserId)
        localStorage.setItem('userId', correctUserId)
        currentUserId.value = correctUserId
      }
    }
    
    await loadChatRooms()
    await loadFriends()
    await loadFriendRequests()
    await loadTrainers()
    await loadTrainerChats()
    await getUserInfoAndCurrentTrainer()
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  }
  
  connectWebSocket()
  
  window.addEventListener('trainerUpdated', (event) => {
    console.log('收到教练更新事件:', event.detail)
    currentTrainer.value = event.detail
    if (currentTrainer.value) {
      currentTrainer.value.name = currentTrainer.value.username
      currentTrainer.value.specialty = '专业教练'
      currentTrainer.value.experience = '5年'
      currentTrainer.value.rating = 4.8
      currentTrainer.value.avatar = currentTrainer.value.avatar || 'https://randomuser.me/api/portraits/men/67.jpg'
      console.log('适配后的教练:', currentTrainer.value)
    }
  })
})

onUnmounted(() => {
  if (stompClient) {
    stompClient.disconnect()
    console.log('STOMP连接已关闭')
  }
})

const loadChatRooms = async () => {
  try {
    const response = await get(`http://localhost:8301/chat-rooms/user/${currentUserId.value}`)
    if (response.data) {
      chatRooms.value = response.data
    }
  } catch (error) {
    console.error('加载聊天房失败:', error)
    useSandboxMode()
  }
}

const loadFriends = async () => {
  try {
    const response = await get(`http://localhost:8301/friend-requests/user/${currentUserId.value}`)
    if (response.data) {
      friends.value = response.data
    }
  } catch (error) {
    console.error('加载好友失败:', error)
  }
}

const loadFriendRequests = async () => {
  try {
    const response = await get(`http://localhost:8301/friend-requests/requests/user/${currentUserId.value}`)
    if (response.data) {
      friendRequests.value = response.data
    }
  } catch (error) {
    console.error('加载好友请求失败:', error)
  }
}

const searchUsers = async () => {
  if (!searchUsername.value.trim()) {
    ElMessage.warning('请输入用户名')
    return
  }
  
  try {
    const response = await get(`http://localhost:8301/users/search?username=${searchUsername.value}`)
    if (response.data) {
      searchResults.value = response.data
    }
  } catch (error) {
    console.error('搜索用户失败:', error)
    ElMessage.error('搜索用户失败')
  }
}

const addFriendByUserId = async (user) => {
  try {
    const response = await post('http://localhost:8301/friend-requests/send', {
      userId: currentUserId.value,
      friendId: user.id
    })
    if (response.code === 200) {
      ElMessage.success(`已向 ${user.username} 发送好友请求`)
      searchResults.value = []
      searchUsername.value = ''
    }
  } catch (error) {
    console.error('发送好友请求失败:', error)
    ElMessage.error('发送好友请求失败')
  }
}
</script>

<template>
  <div class="social-container">
    <!-- 功能选项卡 -->
    <div class="function-tabs">
      <button 
        v-for="option in functionOptions" 
        :key="option.value"
        class="tab-btn"
        :class="{ active: selectedFunction === option.value }"
        @click="selectedFunction = option.value"
      >
        {{ option.label }}
      </button>
    </div>

    <!-- 聊天房 -->
    <div v-if="selectedFunction === 'chat-room'" class="chat-room-section">
      <!-- 聊天室列表 -->
      <div v-if="!currentRoom">
        <div class="section-header">
          <h2>聊天房</h2>
          <el-button class="create-btn" @click="openCreateRoomDialog">
            <el-icon><Plus /></el-icon>
            创建聊天室
          </el-button>
        </div>
        
        <div v-if="chatRooms.length > 0" class="rooms-list">
          <div 
            v-for="room in chatRooms" 
            :key="room.id" 
            class="room-item"
            @click="enterChatRoom(room)"
          >
            <div class="room-icon-wrapper">
              <el-icon class="room-icon">👥</el-icon>
            </div>
            <div class="room-info">
              <h4>{{ room.roomName }}</h4>
              <p class="room-message">{{ room.lastMessage }}</p>
            </div>
            <div class="room-meta">
              <p class="room-time">{{ room.lastMessageTime }}</p>
              <span class="member-count">{{ room.memberCount }}人</span>
            </div>
          </div>
        </div>
        
        <div v-else class="empty-state">
          <div class="empty-icon-wrapper">
            <el-icon class="empty-icon">💬</el-icon>
          </div>
          <p>暂无聊天室，创建一个新的聊天室吧</p>
          <el-button class="create-btn" @click="openCreateRoomDialog">创建聊天室</el-button>
        </div>
      </div>
      
      <!-- 聊天室详情 -->
      <div v-else class="chat-room-detail">
        <div class="room-header">
          <div class="room-title">
            <h2>{{ currentRoom.roomName }}</h2>
            <p>{{ currentRoom.description || '暂无描述' }}</p>
          </div>
          <el-button class="exit-btn" @click="exitChatRoom">退出</el-button>
        </div>
        
        <div class="messages-container">
          <div 
            v-for="message in roomMessages" 
            :key="message.id" 
            class="message-item"
            :class="{ 'self': message.isSelf }"
          >
            <div v-if="!message.isSelf" class="message-content">
              <img src="https://randomuser.me/api/portraits/men/32.jpg" alt="avatar" class="avatar" />
              <div class="message-bubble">
                <p class="sender-name">{{ message.senderName }}</p>
                <p class="message-text">{{ message.content }}</p>
              </div>
            </div>
            <div v-else class="message-content">
              <div class="message-bubble self-bubble">
                <p class="message-text">{{ message.content }}</p>
              </div>
              <img src="https://randomuser.me/api/portraits/men/32.jpg" alt="avatar" class="avatar" />
            </div>
          </div>
        </div>
        
        <div class="message-input-container">
          <el-input 
            v-model="newRoomMessage" 
            placeholder="输入消息..." 
            class="message-input"
            @keyup.enter="sendRoomMessage" 
          />
          <el-button class="send-btn" @click="sendRoomMessage">发送</el-button>
        </div>
      </div>
    </div>
    
    <!-- 好友 -->
    <div v-if="selectedFunction === 'friend'" class="friend-section">
      <div class="section-header">
        <h2>好友</h2>
        <div class="search-box">
          <el-input 
            v-model="searchUsername" 
            placeholder="搜索用户" 
            class="search-input"
            @keyup.enter="searchUsers" 
          />
          <el-button class="search-btn" @click="searchUsers">搜索</el-button>
        </div>
      </div>
      
      <div v-if="searchResults.length > 0" class="search-results">
        <h3>搜索结果</h3>
        <div class="results-list">
          <div v-for="user in searchResults" :key="user.id" class="search-item">
            <img :src="user.avatar" alt="avatar" class="avatar" />
            <div class="user-info">
              <h4>{{ user.username }}</h4>
              <p>{{ user.email }}</p>
            </div>
            <el-button class="add-friend-btn" @click="addFriendByUserId(user)">添加好友</el-button>
          </div>
        </div>
      </div>
      
      <div v-if="friendRequests.length > 0" class="friend-requests">
        <h3>好友请求</h3>
        <div class="requests-list">
          <div v-for="request in friendRequests" :key="request.id" class="request-item">
            <img :src="request.avatar" alt="avatar" class="avatar" />
            <div class="request-info">
              <h4>{{ request.username }}</h4>
              <p>{{ request.requestTime }}</p>
            </div>
            <div class="request-actions">
              <el-button class="accept-btn" @click="acceptFriendRequest(request)">接受</el-button>
              <el-button class="reject-btn" @click="rejectFriendRequest(request.id)">拒绝</el-button>
            </div>
          </div>
        </div>
      </div>
      
      <div class="friends-section">
        <h3>好友列表</h3>
        <div v-if="friends.length > 0" class="friends-list">
          <div 
            v-for="friend in friends" 
            :key="friend.id" 
            class="friend-item"
            @click="startFriendChat(friend)"
          >
            <div class="friend-avatar-wrapper">
              <img :src="friend.avatar" alt="avatar" class="avatar" />
              <span class="status-dot" :class="friend.status"></span>
            </div>
            <div class="friend-info">
              <div class="friend-name-row">
                <h4>{{ friend.username }}</h4>
                <span class="status-tag" :class="friend.status">{{ friend.status === 'online' ? '在线' : '离线' }}</span>
              </div>
              <p>{{ friend.lastMessage }}</p>
            </div>
            <p class="friend-time">{{ friend.lastMessageTime }}</p>
          </div>
        </div>
        <div v-else class="empty-state">
          <div class="empty-icon-wrapper">
            <el-icon class="empty-icon">👥</el-icon>
          </div>
          <p>暂无好友，添加一些好友吧</p>
        </div>
      </div>
    </div>
    
    <!-- 好友聊天对话框 -->
    <div v-if="friendChatVisible" class="friend-chat-overlay" @click="closeFriendChat">
      <div class="friend-chat-dialog" @click.stop>
        <div class="chat-header">
          <h3>与 {{ selectedFriend?.username }} 聊天</h3>
          <button class="close-btn" @click="closeFriendChat">✕</button>
        </div>
        <div class="chat-messages">
          <div 
            v-for="message in friendChatMessages" 
            :key="message.id" 
            class="message-item"
            :class="{ 'self': message.isSelf }"
          >
            <div v-if="!message.isSelf" class="message-content">
              <img :src="selectedFriend?.avatar" alt="avatar" class="avatar" />
              <div class="message-bubble">
                <p class="sender-name">{{ message.senderName }}</p>
                <p class="message-text">{{ message.content }}</p>
              </div>
            </div>
            <div v-else class="message-content">
              <div class="message-bubble self-bubble">
                <p class="message-text">{{ message.content }}</p>
              </div>
              <img src="https://randomuser.me/api/portraits/men/32.jpg" alt="avatar" class="avatar" />
            </div>
          </div>
        </div>
        <div class="chat-input-container">
          <el-input 
            v-model="newFriendMessage" 
            placeholder="输入消息..." 
            class="message-input"
            @keyup.enter="sendFriendMessage" 
          />
          <el-button class="send-btn" @click="sendFriendMessage">发送</el-button>
        </div>
      </div>
    </div>
    
    <!-- 教练咨询 -->
    <div v-if="selectedFunction === 'trainer-consult'" class="trainer-section">
      <h2>教练咨询</h2>
      
      <div class="current-trainer">
        <h3>当前教练</h3>
        <div v-if="currentTrainer" class="trainer-card">
          <div class="trainer-avatar-wrapper">
            <img :src="currentTrainer.avatar" alt="avatar" class="trainer-avatar" />
            <span class="trainer-badge">当前选择</span>
          </div>
          <div class="trainer-info">
            <h4>{{ currentTrainer.name }}</h4>
            <p class="trainer-specialty">{{ currentTrainer.specialty }}</p>
            <p class="trainer-experience">{{ currentTrainer.experience }}经验</p>
            <div class="trainer-rating">
              <el-rate v-model="currentTrainer.rating" disabled :max="5" />
              <span>{{ currentTrainer.rating }}</span>
            </div>
          </div>
        </div>
        <div v-else class="empty-state">
          <div class="empty-icon-wrapper">
            <el-icon class="empty-icon">🏋️</el-icon>
          </div>
          <p>您还未选择教练，请在个人中心选择一位教练</p>
        </div>
      </div>
      
      <div class="trainer-chat">
        <h3>与 {{ currentTrainer?.name || '教练' }} 咨询聊天</h3>
        <div class="chat-container">
          <div class="messages-container">
            <div 
              v-for="message in messages" 
              :key="message.id" 
              class="message-item"
              :class="{ 'self': message.isSelf }"
            >
              <div v-if="!message.isSelf" class="message-content">
                <img :src="currentTrainer?.avatar || 'https://randomuser.me/api/portraits/men/67.jpg'" alt="avatar" class="avatar" />
                <div class="message-bubble">
                  <p class="sender-name">{{ message.senderName }}</p>
                  <p class="message-text">{{ message.content }}</p>
                </div>
              </div>
              <div v-else class="message-content">
                <div class="message-bubble self-bubble">
                  <p class="message-text">{{ message.content }}</p>
                </div>
                <img src="https://randomuser.me/api/portraits/men/32.jpg" alt="avatar" class="avatar" />
              </div>
            </div>
          </div>
          <div class="message-input-container">
            <el-input 
              v-model="newMessage" 
              placeholder="输入消息..." 
              class="message-input"
              @keyup.enter="sendWebSocketMessage" 
            />
            <el-button class="send-btn" :disabled="!currentTrainer">发送</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
  
  <!-- 创建聊天房对话框 -->
  <div v-if="createRoomDialogVisible" class="dialog-overlay" @click="createRoomDialogVisible = false">
    <div class="create-room-dialog" @click.stop>
      <div class="dialog-header">
        <h3>创建聊天室</h3>
        <button class="close-btn" @click="createRoomDialogVisible = false">✕</button>
      </div>
      <div class="dialog-body">
        <div class="form-group">
          <label>聊天室名称</label>
          <el-input v-model="createRoomForm.roomName" placeholder="请输入聊天室名称" class="dark-input" />
        </div>
        <div class="form-group">
          <label>聊天室描述</label>
          <el-input v-model="createRoomForm.description" type="textarea" :rows="3" placeholder="请输入聊天室描述" class="dark-input" />
        </div>
        <div class="form-group">
          <label>最大人数</label>
          <el-input-number v-model="createRoomForm.maxMembers" :min="2" :max="200" :step="10" />
        </div>
        <div class="form-group">
          <label>私密聊天室</label>
          <el-switch v-model="createRoomForm.isPrivate" />
        </div>
        <div class="form-group" v-if="createRoomForm.isPrivate">
          <label>密码</label>
          <el-input v-model="createRoomForm.password" type="password" placeholder="请输入聊天室密码" show-password class="dark-input" />
        </div>
      </div>
      <div class="dialog-footer">
        <el-button class="cancel-btn" @click="createRoomDialogVisible = false">取消</el-button>
        <el-button class="submit-btn" @click="createChatRoom">创建</el-button>
      </div>
    </div>
  </div>
  
  <!-- 用户菜单弹出层 -->
  <div v-if="userMenuVisible" class="user-menu-overlay" @click="hideUserMenu">
    <div class="user-menu" :style="{ left: userMenuPosition.x + 'px', top: userMenuPosition.y + 'px' }" @click.stop>
      <div class="user-menu-header" v-if="selectedUser">
        <img src="https://randomuser.me/api/portraits/men/32.jpg" alt="avatar" class="menu-avatar" />
        <span>{{ selectedUser.senderName }}</span>
      </div>
      <div class="menu-divider"></div>
      <div class="user-menu-item" @click="viewUserProfile">
        <el-icon><User /></el-icon>
        <span>查看资料</span>
      </div>
      <div class="user-menu-item" @click="addFriend">
        <el-icon><Plus /></el-icon>
        <span>添加好友</span>
      </div>
    </div>
  </div>
  
  <!-- 好友菜单弹出层 -->
  <div v-if="friendMenuVisible" class="user-menu-overlay" @click="hideFriendMenu">
    <div class="user-menu" :style="{ left: friendMenuPosition.x + 'px', top: friendMenuPosition.y + 'px' }" @click.stop>
      <div class="user-menu-header" v-if="selectedFriendForMenu">
        <img :src="selectedFriendForMenu.avatar" alt="avatar" class="menu-avatar" />
        <span>{{ selectedFriendForMenu.username }}</span>
      </div>
      <div class="menu-divider"></div>
      <div class="user-menu-item" @click="viewFriendProfile">
        <el-icon><User /></el-icon>
        <span>查看资料</span>
      </div>
      <div class="user-menu-item" @click="startChatFromMenu">
        <el-icon><ChatDotRound /></el-icon>
        <span>发起聊天</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.social-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
}

.function-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.tab-btn {
  padding: 12px 32px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 25px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tab-btn:hover {
  background: rgba(255, 255, 255, 0.15);
}

.tab-btn.active {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border-color: transparent;
  color: white;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.3);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #ffffff;
  margin: 0;
}

.create-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 10px 20px;
  border-radius: 10px;
  font-weight: 600;
}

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

/* 聊天室列表 */
.rooms-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.room-item {
  display: flex;
  align-items: center;
  gap: 16px;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.room-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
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

.room-info h4 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 8px 0;
}

.room-message {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
}

.room-meta {
  text-align: right;
}

.room-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin: 0 0 8px 0;
}

.member-count {
  padding: 4px 12px;
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
  border-radius: 20px;
  font-size: 12px;
}

/* 聊天室详情 */
.chat-room-detail {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 24px;
}

.room-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.room-title h2 {
  font-size: 24px;
  font-weight: 700;
  color: #ffffff;
  margin: 0 0 8px 0;
}

.room-title p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
}

.exit-btn {
  background: rgba(255, 71, 87, 0.2);
  border: 1px solid rgba(255, 71, 87, 0.4);
  color: #ff4757;
  padding: 8px 20px;
  border-radius: 10px;
}

.messages-container {
  height: 400px;
  overflow-y: auto;
  padding: 20px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 16px;
  margin-bottom: 20px;
}

.message-item {
  margin-bottom: 20px;
}

.message-content {
  display: flex;
  gap: 12px;
  max-width: 70%;
}

.message-item.self .message-content {
  flex-direction: row-reverse;
}

.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  flex-shrink: 0;
}

.message-bubble {
  background: rgba(255, 255, 255, 0.1);
  padding: 12px 18px;
  border-radius: 20px;
  border-bottom-left-radius: 6px;
}

.self-bubble {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border-radius: 20px;
  border-bottom-right-radius: 6px;
}

.sender-name {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 6px 0;
}

.message-text {
  font-size: 14px;
  color: #ffffff;
  margin: 0;
  line-height: 1.5;
}

.message-input-container {
  display: flex;
  gap: 12px;
}

.message-input {
  flex: 1;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 25px;
  padding: 14px 20px;
  color: #ffffff;
}

.message-input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.send-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 0 32px;
  border-radius: 25px;
  font-weight: 600;
}

/* 好友搜索 */
.search-box {
  display: flex;
  gap: 10px;
  width: 320px;
}

.search-input {
  flex: 1;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 25px;
  padding: 10px 16px;
  color: #ffffff;
}

.search-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
  padding: 0 20px;
  border-radius: 25px;
}

/* 搜索结果 */
.search-results {
  margin-bottom: 24px;
}

.search-results h3 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 16px 0;
}

.results-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.search-item {
  display: flex;
  align-items: center;
  gap: 16px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  padding: 16px;
}

.user-info h4 {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 6px 0;
}

.user-info p {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
}

.add-friend-btn {
  background: rgba(103, 194, 58, 0.2);
  border: 1px solid rgba(103, 194, 58, 0.4);
  color: #67c23a;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 13px;
}

/* 好友请求 */
.friend-requests {
  margin-bottom: 24px;
}

.friend-requests h3 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 16px 0;
}

.requests-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.request-item {
  display: flex;
  align-items: center;
  gap: 16px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  padding: 16px;
}

.request-info h4 {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 6px 0;
}

.request-info p {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
}

.request-actions {
  display: flex;
  gap: 10px;
  margin-left: auto;
}

.accept-btn {
  background: rgba(103, 194, 58, 0.2);
  border: 1px solid rgba(103, 194, 58, 0.4);
  color: #67c23a;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 13px;
}

.reject-btn {
  background: rgba(255, 71, 87, 0.2);
  border: 1px solid rgba(255, 71, 87, 0.4);
  color: #ff4757;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 13px;
}

/* 好友列表 */
.friends-section {
  margin-bottom: 24px;
}

.friends-section h3 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 16px 0;
}

.friends-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.friend-item {
  display: flex;
  align-items: center;
  gap: 16px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.friend-item:hover {
  background: rgba(255, 255, 255, 0.12);
}

.friend-avatar-wrapper {
  position: relative;
}

.status-dot {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 2px solid rgba(26, 26, 46, 0.8);
}

.status-dot.online {
  background: #67c23a;
}

.status-dot.offline {
  background: #909399;
}

.friend-info {
  flex: 1;
}

.friend-name-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.friend-name-row h4 {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.status-tag {
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.status-tag.online {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.status-tag.offline {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.friend-info p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0;
}

.friend-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
}

/* 好友聊天对话框 */
.friend-chat-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.friend-chat-dialog {
  width: 600px;
  max-width: 90%;
  background: rgba(26, 26, 46, 0.95);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.chat-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.6);
  font-size: 20px;
  cursor: pointer;
  padding: 5px;
}

.chat-messages {
  height: 350px;
  overflow-y: auto;
  padding: 20px;
  background: rgba(0, 0, 0, 0.2);
}

.chat-input-container {
  display: flex;
  gap: 12px;
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

/* 教练咨询 */
.trainer-section h2 {
  font-size: 24px;
  font-weight: 700;
  color: #ffffff;
  margin: 0 0 24px 0;
}

.current-trainer {
  margin-bottom: 32px;
}

.current-trainer h3 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 16px 0;
}

.trainer-card {
  display: flex;
  align-items: center;
  gap: 24px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 24px;
  max-width: 500px;
}

.trainer-avatar-wrapper {
  position: relative;
}

.trainer-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 3px solid rgba(255, 107, 53, 0.5);
}

.trainer-badge {
  position: absolute;
  bottom: -5px;
  left: 50%;
  transform: translateX(-50%);
  padding: 4px 14px;
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border-radius: 15px;
  font-size: 12px;
  font-weight: 600;
  color: white;
}

.trainer-info h4 {
  font-size: 20px;
  font-weight: 700;
  color: #ffffff;
  margin: 0 0 12px 0;
}

.trainer-specialty {
  font-size: 14px;
  color: #ff6b35;
  margin: 0 0 8px 0;
}

.trainer-experience {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 16px 0;
}

.trainer-rating {
  display: flex;
  align-items: center;
  gap: 10px;
}

.trainer-rating span {
  font-size: 16px;
  font-weight: 600;
  color: #faad14;
}

.trainer-chat {
  margin-top: 32px;
}

.trainer-chat h3 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 16px 0;
}

.chat-container {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px;
}

/* 创建聊天室对话框 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.create-room-dialog {
  width: 500px;
  max-width: 90%;
  background: rgba(26, 26, 46, 0.95);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.dialog-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.dialog-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 8px;
}

.dark-input {
  width: 100%;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  padding: 12px 14px;
  color: #ffffff;
}

.dark-input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.cancel-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
  padding: 10px 24px;
  border-radius: 10px;
}

.submit-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  border: none;
  color: white;
  padding: 10px 24px;
  border-radius: 10px;
}

/* 用户菜单 */
.user-menu-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 2000;
}

.user-menu {
  position: fixed;
  background: rgba(26, 26, 46, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 12px;
  min-width: 180px;
  z-index: 2001;
}

.user-menu-header {
  display: flex;
  align-items: center;
  padding: 10px;
}

.menu-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  margin-right: 10px;
}

.user-menu-header span {
  color: #ffffff;
  font-weight: 600;
}

.menu-divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
  margin: 8px 0;
}

.user-menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  cursor: pointer;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.8);
  transition: background-color 0.2s;
}

.user-menu-item:hover {
  background: rgba(255, 255, 255, 0.1);
}
</style>