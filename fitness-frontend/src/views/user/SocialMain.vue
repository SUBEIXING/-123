<script setup lang="ts">
import { ref, onMounted, watch, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { get, post } from '../../utils/axios'
import { useUserStore } from '../../store'
import { chatState, clearUnread, drainPending, getStomp } from '../../store/chat'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const currentUserId = ref(0)

async function initUserId() {
  try {
    const res = await get('/api/user/auth/current-user')
    if (res?.data?.id) { currentUserId.value = parseInt(res.data.id); localStorage.setItem('userId', String(res.data.id)) }
    else currentUserId.value = parseInt(localStorage.getItem('userId') || '0')
  } catch { currentUserId.value = parseInt(localStorage.getItem('userId') || '0') }
}

const functionOptions = [
  { label: '聊天房', value: 'chat-room' },
  { label: '好友', value: 'friend' },
  { label: '教练咨询', value: 'trainer-consult' }
]
const selectedFunction = ref('chat-room')
watch(() => route.query.function, (f) => {
  if (f && functionOptions.some(o => o.value === f)) selectedFunction.value = f as string
}, { immediate: true })

// ====== 聊天房 ======
const chatRooms = ref<any[]>([])
const currentRoom = ref<any>(null); const roomMessages = ref<any[]>([]); const newRoomMessage = ref('')
const createRoomDialogVisible = ref(false); const createRoomForm = ref({ roomName: '', description: '', isPrivate: false })
let roomSub: any = null

async function loadChatRooms() {
  try { const res = await get(`/api/training/chat-rooms/user/${currentUserId.value}`); if (res?.data) chatRooms.value = Array.isArray(res.data) ? res.data : [] } catch (e) {}
}

function enterChatRoom(room: any) {
  currentRoom.value = room; roomMessages.value = [{ id: 1, senderName: '系统', content: `欢迎进入 ${room.roomName}`, sendTime: new Date().toLocaleString(), isSelf: false }]
  const sc = getStomp()
  if (sc?.connected) {
    if (roomSub) roomSub.unsubscribe()
    roomSub = sc.subscribe(`/topic/room/${room.id}`, (msg: any) => {
      try { const m = JSON.parse(msg.body); if (m.senderId != currentUserId.value) roomMessages.value.push({ id: Date.now(), senderName: m.senderName || `用户${m.senderId}`, content: m.content, sendTime: new Date(m.timestamp).toLocaleString() || '', isSelf: false }) } catch (e) {}
    })
  }
}

function exitChatRoom() { currentRoom.value = null; roomMessages.value = [] }

function sendRoomMessage() {
  const sc = getStomp()
  if (!newRoomMessage.value.trim() || !sc?.connected) return
  const content = newRoomMessage.value; newRoomMessage.value = ''
  roomMessages.value.push({ id: Date.now(), senderId: currentUserId.value, senderName: '我', content, sendTime: new Date().toLocaleString(), isSelf: true })
  sc.send('/app/sendRoomMessage', {}, JSON.stringify({ senderId: currentUserId.value, senderName: userStore.userInfo?.username || '我', content, roomId: currentRoom.value?.id, type: 'ROOM', timestamp: new Date().toISOString() }))
}

function openCreateRoomDialog() { createRoomDialogVisible.value = true }

async function createChatRoom() {
  if (!createRoomForm.value.roomName.trim()) { ElMessage.warning('请输入聊天室名称'); return }
  try { await post('/api/training/chat-rooms', { roomName: createRoomForm.value.roomName, roomType: createRoomForm.value.isPrivate ? 'PRIVATE' : 'GROUP', creatorId: currentUserId.value }); ElMessage.success('聊天室创建成功'); createRoomDialogVisible.value = false; createRoomForm.value = { roomName: '', description: '', isPrivate: false }; await loadChatRooms() } catch (e: any) { ElMessage.error('创建失败') }
}

// ====== 好友 ======
const friends = ref<any[]>([]); const friendRequests = ref<any[]>([]); const searchUsername = ref(''); const searchResults = ref<any[]>([])
const selectedFriend = ref<any>(null); const friendChatMessages = ref<any[]>([]); const newFriendMessage = ref(''); const friendChatVisible = ref(false)

async function loadFriends() { try { const res = await get(`/api/training/friend-requests/user/${currentUserId.value}`); if (res?.data) friends.value = Array.isArray(res.data) ? res.data : [] } catch (e) {} }
async function loadFriendRequests() { try { const res = await get(`/api/training/friend-requests/requests/user/${currentUserId.value}`); if (res?.data) friendRequests.value = Array.isArray(res.data) ? res.data : [] } catch (e) {} }
async function searchUsers() { if (!searchUsername.value.trim()) return; try { const res = await get(`/api/training/users/search?username=${searchUsername.value}`); if (res?.data) searchResults.value = Array.isArray(res.data) ? res.data : [] } catch (e) {} }
async function addFriendByUserId(user: any) { try { await post('/api/training/friend-requests/send', { userId: currentUserId.value, friendId: user.id }); ElMessage.success(`已向 ${user.username} 发送好友请求`); searchResults.value = []; searchUsername.value = '' } catch (e) {} }
async function acceptFriendRequest(req: any) { try { await post(`/api/training/friend-requests/${req.id}/accept`); ElMessage.success('已接受'); await loadFriends(); await loadFriendRequests() } catch (e) {} }
async function rejectFriendRequest(id: number) { try { await post(`/api/training/friend-requests/${id}/reject`); ElMessage.success('已拒绝'); await loadFriendRequests() } catch (e) {} }

function startFriendChat(friend: any) { selectedFriend.value = friend; friendChatMessages.value = []; friendChatVisible.value = true }
function closeFriendChat() { friendChatVisible.value = false; selectedFriend.value = null; friendChatMessages.value = [] }

function sendFriendMessage() {
  const sc = getStomp()
  if (!newFriendMessage.value.trim() || !sc?.connected) return
  const content = newFriendMessage.value; newFriendMessage.value = ''
  friendChatMessages.value.push({ id: Date.now(), senderName: '我', content, sendTime: new Date().toLocaleString(), isSelf: true })
  sc.send('/app/sendPrivateMessage', {}, JSON.stringify({ senderId: currentUserId.value, receiverId: selectedFriend.value?.friendId || selectedFriend.value?.id, content, type: 'TEXT', timestamp: new Date().toISOString() }))
}

// ====== 教练咨询 ======
const trainers = ref<any[]>([]); const currentTrainer = ref<any>(null); const messages = ref<any[]>([]); const newMessage = ref('')

async function loadTrainers() { try { const res = await get('/api/user/auth/trainers'); trainers.value = Array.isArray(res?.data) ? res.data : [] } catch (e) {} }
async function loadTrainerChatHistory() { try { const res = await get(`/api/training/chat/user/${currentUserId.value}`); if (res?.data && Array.isArray(res.data)) messages.value = res.data.map((c: any) => ({ id: c.id, senderId: c.userId, senderName: c.senderType === 'USER' ? '我' : (currentTrainer.value?.username || '教练'), content: c.message, sendTime: new Date(c.sendTime).toLocaleString(), isSelf: c.senderType === 'USER' })) } catch (e) {} }

async function initCurrentTrainer() {
  await loadTrainers()
  try {
    const res = await get('/api/user/auth/current-user'); const user = res?.data
    if (user?.trainerId && trainers.value.length > 0) { currentTrainer.value = trainers.value.find((t: any) => Number(t.id) === Number(user.trainerId)); if (currentTrainer.value) currentTrainer.value.name = currentTrainer.value.username }
  } catch (e) {}
}

function selectTrainer(trainer: any) { currentTrainer.value = trainer; ElMessage.success(`已选择 ${trainer.username || trainer.name}`) }

function sendCoachMessage() {
  const sc = getStomp()
  if (!newMessage.value.trim()) return
  if (!sc?.connected) { ElMessage.warning('消息服务器未连接'); return }
  if (!currentTrainer.value) { ElMessage.warning('请先选择教练'); return }

  const content = newMessage.value; newMessage.value = ''
  messages.value.push({ id: Date.now(), senderId: currentUserId.value, senderName: '我', content, sendTime: new Date().toLocaleString(), isSelf: true })
  sc.send('/app/sendPrivateMessage', {}, JSON.stringify({ senderId: currentUserId.value, receiverId: Number(currentTrainer.value.id), content, type: 'TEXT', timestamp: new Date().toISOString() }))
}

// ====== WebSocket 接收 ======
function setupWSListener() {
  // 接管全局 WS 的消息处理，追加到当前页面消息列表
  const origHandler = (window as any).__globalChatHandler
  ;(window as any).__globalChatHandler = (m: any) => {
    if (origHandler) origHandler(m)
    if (selectedFunction.value === 'trainer-consult') {
      messages.value.push({ id: Date.now(), senderId: m.senderId, senderName: currentTrainer.value?.username || '教练', content: m.content, sendTime: new Date(m.timestamp).toLocaleString() || new Date().toLocaleString(), isSelf: false })
    }
    if (friendChatVisible.value && selectedFriend.value && (m.senderId === selectedFriend.value.friendId || m.senderId === selectedFriend.value.id)) {
      friendChatMessages.value.push({ id: Date.now(), senderName: selectedFriend.value.username || '好友', content: m.content, sendTime: new Date().toLocaleString(), isSelf: false })
    }
  }
}

onMounted(async () => {
  await initUserId()
  if (!currentUserId.value) { ElMessage.error('无法获取用户信息'); return }
  setupWSListener()
  // 加载之前不在聊天页时收到的离线消息
  drainPending().forEach((m: any) => {
    if (m.senderId != currentUserId.value) messages.value.push({ id: Date.now(), senderId: m.senderId, senderName: currentTrainer.value?.username || '教练', content: m.content, sendTime: new Date(m.timestamp).toLocaleString() || '', isSelf: false })
  })
  clearUnread()
  await loadChatRooms(); await loadFriends(); await loadFriendRequests(); await initCurrentTrainer(); await loadTrainerChatHistory()
})

onUnmounted(() => { if (roomSub) roomSub.unsubscribe() })
</script>

<template>
  <div class="social-container">
    <div class="function-tabs">
      <button v-for="opt in functionOptions" :key="opt.value" class="tab-btn" :class="{ active: selectedFunction === opt.value }" @click="selectedFunction = opt.value">{{ opt.label }}</button>
    </div>

    <!-- 聊天房 -->
    <div v-if="selectedFunction === 'chat-room'">
      <div v-if="!currentRoom">
        <div class="section-header"><h2>聊天房</h2><button class="create-btn" @click="openCreateRoomDialog">创建聊天室</button></div>
        <div v-if="chatRooms.length > 0" class="rooms-list">
          <div v-for="room in chatRooms" :key="room.id" class="room-item" @click="enterChatRoom(room)">
            <div class="room-icon-wrap"><span class="room-emoji">👥</span></div>
            <div class="room-info"><h4>{{ room.roomName }}</h4><p>{{ room.lastMessage || '暂无消息' }}</p></div>
            <div class="room-meta"><span class="member-count">{{ room.memberCount || 0 }}人</span></div>
          </div>
        </div>
        <div v-else class="empty-block"><span class="empty-icon">💬</span><p>暂无聊天室</p></div>
      </div>
      <div v-else class="chat-detail">
        <div class="detail-header"><h3>{{ currentRoom.roomName }}</h3><button class="exit-btn" @click="exitChatRoom">退出</button></div>
        <div class="msg-list">
          <div v-for="m in roomMessages" :key="m.id" class="msg-row" :class="{ mine: m.isSelf }">
            <div class="msg-bubble" :class="{ mine: m.isSelf }"><div class="msg-name" v-if="!m.isSelf">{{ m.senderName }}</div><div class="msg-text">{{ m.content }}</div></div>
          </div>
        </div>
        <div class="input-row"><input v-model="newRoomMessage" placeholder="输入消息..." @keyup.enter="sendRoomMessage" class="msg-input" /><button class="send-btn" @click="sendRoomMessage" :disabled="!chatState.wsConnected">发送</button></div>
      </div>
    </div>

    <!-- 好友 -->
    <div v-if="selectedFunction === 'friend'">
      <div class="section-header"><h2>好友</h2><div class="search-row"><input v-model="searchUsername" placeholder="搜索用户" @keyup.enter="searchUsers" class="search-input" /><button class="search-btn" @click="searchUsers">搜索</button></div></div>
      <div v-if="searchResults.length > 0" class="sub-section"><h3>搜索结果</h3>
        <div v-for="u in searchResults" :key="u.id" class="list-item"><span class="item-name">{{ u.username }}</span><button class="add-btn" @click="addFriendByUserId(u)">添加好友</button></div>
      </div>
      <div v-if="friendRequests.length > 0" class="sub-section"><h3>好友请求</h3>
        <div v-for="r in friendRequests" :key="r.id" class="list-item"><span class="item-name">{{ r.username }}</span><div class="req-actions"><button class="accept-btn" @click="acceptFriendRequest(r)">接受</button><button class="reject-btn" @click="rejectFriendRequest(r.id)">拒绝</button></div></div>
      </div>
      <div class="sub-section"><h3>好友列表</h3>
        <div v-if="friends.length > 0">
          <div v-for="f in friends" :key="f.id" class="list-item clickable" @click="startFriendChat(f)">
            <div class="friend-left"><span class="friend-avatar">{{ (f.username || '?')[0] }}</span><div><strong>{{ f.username }}</strong><p>{{ f.lastMessage || '' }}</p></div></div>
            <span class="conn-dot" :class="{ on: chatState.wsConnected }"></span>
          </div>
        </div>
        <div v-else class="empty-block"><span class="empty-icon">👥</span><p>暂无好友</p></div>
      </div>
      <div v-if="friendChatVisible" class="modal-overlay" @click="closeFriendChat"><div class="modal-chat" @click.stop>
        <div class="detail-header"><h3>{{ selectedFriend?.username }}</h3><button class="close-btn" @click="closeFriendChat">✕</button></div>
        <div class="msg-list">
          <div v-for="m in friendChatMessages" :key="m.id" class="msg-row" :class="{ mine: m.isSelf }"><div class="msg-bubble" :class="{ mine: m.isSelf }"><div class="msg-name" v-if="!m.isSelf">{{ m.senderName }}</div><div class="msg-text">{{ m.content }}</div></div></div>
        </div>
        <div class="input-row"><input v-model="newFriendMessage" placeholder="输入消息..." @keyup.enter="sendFriendMessage" class="msg-input" /><button class="send-btn" @click="sendFriendMessage" :disabled="!chatState.wsConnected">发送</button></div>
      </div></div>
    </div>

    <!-- 教练咨询 -->
    <div v-if="selectedFunction === 'trainer-consult'">
      <h2>教练咨询</h2>
      <div v-if="currentTrainer" class="trainer-card">
        <div class="trainer-avatar">{{ (currentTrainer.username || currentTrainer.name || '教')[0] }}</div>
        <div class="trainer-info"><strong>{{ currentTrainer.username || currentTrainer.name }}</strong><span>{{ currentTrainer.specialty || '专业教练' }}</span></div>
        <span class="conn-dot on">当前教练</span>
      </div>
      <div v-else class="empty-block"><span class="empty-icon">🏋️</span><p>请先在个人中心选择教练</p></div>
      <div class="chat-detail" style="margin-top:20px">
        <div class="msg-list">
          <div v-for="m in messages" :key="m.id" class="msg-row" :class="{ mine: m.isSelf }"><div class="msg-bubble" :class="{ mine: m.isSelf }"><div class="msg-name" v-if="!m.isSelf">{{ m.senderName }}</div><div class="msg-text">{{ m.content }}</div></div></div>
        </div>
        <div class="input-row"><input v-model="newMessage" placeholder="输入消息..." @keyup.enter="sendCoachMessage" class="msg-input" /><button class="send-btn" @click="sendCoachMessage" :disabled="!chatState.wsConnected || !currentTrainer">发送</button></div>
      </div>
    </div>

    <!-- 创建聊天室弹窗 -->
    <div v-if="createRoomDialogVisible" class="modal-overlay" @click="createRoomDialogVisible=false"><div class="modal-form" @click.stop>
      <div class="detail-header"><h3>创建聊天室</h3><button class="close-btn" @click="createRoomDialogVisible=false">✕</button></div>
      <div class="form-body"><label>聊天室名称</label><input v-model="createRoomForm.roomName" placeholder="输入名称" class="msg-input" /><label style="margin-top:14px">私密</label><el-switch v-model="createRoomForm.isPrivate" /></div>
      <div class="form-footer"><button class="cancel-btn" @click="createRoomDialogVisible=false">取消</button><button class="submit-btn" @click="createChatRoom">创建</button></div>
    </div></div>
  </div>
</template>

<style scoped>
.social-container { padding-bottom: 40px; }
.function-tabs { display: flex; gap: 10px; margin-bottom: 24px; }
.tab-btn { padding: 10px 28px; background: #F5F3FF; border: 1px solid #EEECF4; border-radius: 24px; font-size: 14px; font-weight: 600; color: #6B7280; cursor: pointer; transition: all 0.2s; border: none; }
.tab-btn.active { background: linear-gradient(135deg, #6366F1, #8B5CF6); color: #fff; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.section-header h2, h2 { font-size: 22px; font-weight: 700; color: var(--text-main, #1E1B4B); margin: 0 0 20px; }
.sub-section { margin-bottom: 24px; }
.sub-section h3 { font-size: 16px; font-weight: 700; color: var(--text-main, #1E1B4B); margin-bottom: 12px; }
.create-btn, .send-btn, .submit-btn { background: linear-gradient(135deg, #6366F1, #8B5CF6); border: none; color: #fff; padding: 10px 22px; border-radius: 10px; font-weight: 600; cursor: pointer; transition: all 0.2s; }
.send-btn:disabled, button:disabled { opacity: 0.4; cursor: not-allowed; }
.rooms-list { display: flex; flex-direction: column; gap: 10px; }
.room-item { display: flex; align-items: center; gap: 14px; background: #fff; border: 1px solid #EEECF4; border-radius: 14px; padding: 16px 20px; cursor: pointer; transition: all 0.2s; }
.room-item:hover { border-color: #DDD6FE; box-shadow: 0 4px 16px rgba(0,0,0,0.04); }
.room-icon-wrap { width: 48px; height: 48px; background: #F5F3FF; border-radius: 12px; display: flex; align-items: center; justify-content: center; }
.room-emoji { font-size: 24px; }
.room-info { flex: 1; } .room-info h4 { font-size: 15px; font-weight: 600; color: var(--text-main, #1E1B4B); margin: 0 0 4px; } .room-info p { font-size: 13px; color: #8E8EA0; margin: 0; }
.member-count { font-size: 12px; background: #EEF2FF; color: #6366F1; padding: 4px 12px; border-radius: 12px; font-weight: 600; }
.empty-block { text-align: center; padding: 60px 0; color: #9CA3AF; }
.empty-icon { font-size: 48px; display: block; margin-bottom: 12px; }
.chat-detail { background: #fff; border: 1px solid #EEECF4; border-radius: 16px; overflow: hidden; }
.detail-header { display: flex; justify-content: space-between; align-items: center; padding: 16px 20px; border-bottom: 1px solid #F0EEF4; }
.detail-header h3 { font-size: 16px; font-weight: 700; color: var(--text-main, #1E1B4B); margin: 0; }
.exit-btn, .close-btn { background: transparent; border: 1px solid #E4E4ED; padding: 6px 16px; border-radius: 8px; cursor: pointer; color: #6B7280; font-size: 13px; }
.msg-list { height: 360px; overflow-y: auto; padding: 16px 20px; display: flex; flex-direction: column; gap: 12px; background: #FAFAFE; }
.msg-row { display: flex; } .msg-row.mine { justify-content: flex-end; }
.msg-bubble { max-width: 75%; padding: 10px 16px; border-radius: 16px; background: #F5F3FF; border-bottom-left-radius: 4px; }
.msg-bubble.mine { background: linear-gradient(135deg, #6366F1, #8B5CF6); border-bottom-right-radius: 4px; border-bottom-left-radius: 16px; }
.msg-name { font-size: 11px; color: #8E8EA0; margin-bottom: 4px; font-weight: 600; }
.msg-text { font-size: 14px; color: #1E1B4B; line-height: 1.5; word-break: break-word; }
.msg-bubble.mine .msg-text { color: #fff; }
.input-row { display: flex; gap: 10px; padding: 14px 20px; border-top: 1px solid #F0EEF4; }
.msg-input { flex: 1; border: 1px solid #E4E4ED; border-radius: 20px; padding: 10px 18px; font-size: 14px; outline: none; background: #F8F7FC; color: #1E1B4B; }
.msg-input:focus { border-color: #6366F1; }
.list-item { display: flex; align-items: center; justify-content: space-between; padding: 14px 18px; background: #fff; border: 1px solid #EEECF4; border-radius: 12px; margin-bottom: 8px; }
.list-item.clickable { cursor: pointer; } .item-name { font-weight: 600; color: var(--text-main, #1E1B4B); font-size: 14px; }
.friend-left { display: flex; align-items: center; gap: 12px; } .friend-avatar { width: 40px; height: 40px; border-radius: 50%; background: #EEF2FF; color: #6366F1; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 16px; }
.friend-left strong { font-size: 14px; color: var(--text-main, #1E1B4B); } .friend-left p { font-size: 12px; color: #8E8EA0; margin: 2px 0 0; }
.conn-dot { width: 10px; height: 10px; border-radius: 50%; background: #D4D4D8; flex-shrink: 0; }
.conn-dot.on { background: #22C55E; }
.add-btn, .accept-btn, .search-btn { background: #EEF2FF; color: #6366F1; border: none; padding: 7px 18px; border-radius: 8px; font-weight: 600; cursor: pointer; font-size: 13px; }
.reject-btn { background: #FEE2E2; color: #EF4444; border: none; padding: 7px 18px; border-radius: 8px; font-weight: 600; cursor: pointer; font-size: 13px; }
.req-actions { display: flex; gap: 8px; } .search-row { display: flex; gap: 8px; }
.search-input { border: 1px solid #E4E4ED; border-radius: 10px; padding: 8px 14px; font-size: 13px; outline: none; width: 220px; }
.trainer-card { display: flex; align-items: center; gap: 14px; background: #fff; border: 1px solid #EEECF4; border-radius: 14px; padding: 20px; margin-bottom: 8px; }
.trainer-avatar { width: 48px; height: 48px; border-radius: 50%; background: linear-gradient(135deg, #6366F1, #8B5CF6); color: #fff; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 20px; }
.trainer-info { display: flex; flex-direction: column; flex: 1; } .trainer-info strong { font-size: 16px; color: var(--text-main, #1E1B4B); } .trainer-info span { font-size: 13px; color: #8E8EA0; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-chat { width: 560px; max-width: 92vw; background: #fff; border-radius: 16px; overflow: hidden; }
.modal-form { width: 440px; max-width: 92vw; background: #fff; border-radius: 16px; overflow: hidden; }
.form-body { padding: 20px 24px; } .form-footer { display: flex; justify-content: flex-end; gap: 10px; padding: 16px 24px; border-top: 1px solid #F0EEF4; }
.cancel-btn { background: transparent; border: 1px solid #E4E4ED; padding: 10px 20px; border-radius: 10px; cursor: pointer; color: #6B7280; font-weight: 500; }
</style>
