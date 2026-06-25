<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../store'
import { get } from '../../utils/axios'
import { chatState, getStomp } from '../../store/chat'

const userStore = useUserStore()

const messageList = ref<any[]>([])
const inputMessage = ref('')
const connected = ref(false)
const trainerInfo = ref({ id: 0, username: '', })
const showEmoji = ref(false)

const msgContainer = ref<HTMLElement | null>(null)

const userId = computed(() => {
  return parseInt(userStore.userId || localStorage.getItem('userId') || '0')
})

const emojis = ['😀','😂','🤣','😊','😍','🤩','😎','🥳','😢','😡','👍','👎','💪','🙏','👏','🔥','❤️','💯','✨','🎉','🏋️','🤸','⏰','📝','💡','🏆','🥇','🍎','💊','⚡']

function scrollToBottom() {
  nextTick(() => {
    if (msgContainer.value) msgContainer.value.scrollTop = msgContainer.value.scrollHeight
  })
}

async function loadTrainerInfo() {
  try {
    const uid = userStore.userId || localStorage.getItem('userId')
    const res = await get(`/api/user/auth/current-user`)
    if (res?.data?.trainerId && res.data.trainerId > 0) {
      trainerInfo.value = { id: res.data.trainerId, username: '我的教练' }
    }
    const tr = await get('/api/user/auth/trainers')
    const list = Array.isArray(tr?.data) ? tr.data : []
    if (list.length > 0 && trainerInfo.value.id === 0) {
      trainerInfo.value = { id: list[0].id, username: list[0].username || '教练' }
    }
  } catch (e) { console.error('加载教练信息失败:', e) }
}

async function loadHistory() {
  const uid = userId.value
  const tid = trainerInfo.value.id
  if (!uid || !tid) return
  try {
    const res = await get(`/chat/history`, { trainerId: tid, studentId: uid, page: 1, size: 50 })
    const list = Array.isArray(res?.data) ? res.data : (Array.isArray(res) ? res : [])
    messageList.value = list.map((m: any) => ({
      id: m.id || Date.now(),
      senderId: m.senderId,
      senderName: m.senderId == uid ? '我' : '教练',
      content: m.content || m.message || '',
      timestamp: m.timestamp || m.sendTime || '',
      isMine: m.senderId == uid,
      status: m.status || 'SENT',
    }))
    scrollToBottom()
  } catch (e) { console.error('加载历史消息失败:', e) }
}

function connectWebSocket() {
  // 使用全局 Layout 的 WebSocket 连接（已在 Layout 中建立）
  connected.value = chatState.wsConnected
  // 注册消息处理器
  const uid = userId.value
  ;(window as any).__globalChatHandler = (m: any) => {
    if (m.senderId == uid) return
    messageList.value.push({
      id: Date.now(), senderId: m.senderId,
      senderName: trainerInfo.value.username || '教练',
      content: m.content, timestamp: m.timestamp || new Date().toLocaleString('zh-CN'),
      isMine: false, status: 'READ',
    })
    window.dispatchEvent(new CustomEvent('new-message'))
    scrollToBottom()
  }
}

function sendMessage() {
  if (!inputMessage.value.trim()) return
  const sc = getStomp()
  if (!sc?.connected) {
    ElMessage.warning('连接未建立，请刷新页面')
    return
  }
  const uid = userId.value
  const tid = trainerInfo.value.id
  if (!tid) { ElMessage.warning('未找到教练'); return }

  const msg = { senderId: uid, receiverId: tid, content: inputMessage.value, type: 'TEXT', timestamp: new Date().toISOString() }
  messageList.value.push({ id: Date.now(), senderId: uid, senderName: '我', content: msg.content, timestamp: new Date().toLocaleString('zh-CN'), isMine: true, status: 'SENT' })
  sc.send('/app/sendPrivateMessage', {}, JSON.stringify(msg))
  inputMessage.value = ''
  scrollToBottom()
}

function insertEmoji(emoji: string) {
  inputMessage.value += emoji
  showEmoji.value = false
}

onMounted(async () => {
  await loadTrainerInfo()
  await loadHistory()
  connectWebSocket()
  scrollToBottom()
})

onUnmounted(() => {
  (window as any).__globalChatHandler = null
})
</script>

<template>
  <div class="consult-page">
    <!-- 聊天卡片 -->
    <div class="chat-card">
      <!-- 顶栏 -->
      <div class="chat-top">
        <div class="trainer-info">
          <div class="trainer-avatar">{{ (trainerInfo.username || '教')[0] }}</div>
          <div class="trainer-text">
            <strong>{{ trainerInfo.username || '教练' }}</strong>
            <span><span class="dot" :class="{ on: connected }"></span>{{ connected ? '在线' : '连接中...' }}</span>
          </div>
        </div>
      </div>

      <!-- 消息区 -->
      <div class="msg-list" ref="msgContainer">
        <div v-if="messageList.length === 0" class="msg-empty">
          <svg viewBox="0 0 60 60" fill="none"><circle cx="30" cy="30" r="24" stroke="#DDD6FE" stroke-width="2"/><path d="M20 25h20M20 32h14M20 39h8" stroke="#C7D2FE" stroke-width="2" stroke-linecap="round"/></svg>
          <p>开始和教练对话吧</p>
        </div>
        <div v-for="msg in messageList" :key="msg.id" class="msg-row" :class="{ mine: msg.isMine }">
          <div class="msg-bubble" :class="{ mine: msg.isMine }">
            <div class="msg-text">{{ msg.content }}</div>
            <div class="msg-foot">
              <span class="msg-time">{{ msg.timestamp }}</span>
              <span v-if="msg.isMine" class="msg-status">
                <template v-if="msg.status === 'READ'">✓✓</template>
                <template v-else>✓</template>
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区 -->
      <div class="chat-input-area">
        <div class="emoji-panel" v-if="showEmoji">
          <span v-for="e in emojis" :key="e" class="emoji-item" @click="insertEmoji(e)">{{ e }}</span>
        </div>
        <div class="input-row">
          <button class="emoji-btn" @click="showEmoji = !showEmoji" title="表情">😊</button>
          <input v-model="inputMessage" type="text" placeholder="输入消息..." @keyup.enter="sendMessage" class="msg-input" />
          <button class="send-btn" @click="sendMessage" :disabled="!inputMessage.trim()">
            <svg viewBox="0 0 20 20" fill="none"><path d="M3 10h14M13 6l4 4-4 4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.consult-page { display: flex; flex-direction: column; height: calc(100vh - 160px); }

.chat-card {
  flex: 1; display: flex; flex-direction: column;
  background: #fff; border: 1px solid #EEECF4; border-radius: 20px; overflow: hidden;
}

.chat-top {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16px 24px; border-bottom: 1px solid #F0EEF4;
}
.trainer-info { display: flex; align-items: center; gap: 12px; }
.trainer-avatar {
  width: 42px; height: 42px; border-radius: 50%;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 16px;
}
.trainer-text { display: flex; flex-direction: column; }
.trainer-text strong { font-size: 15px; color: #1E1B4B; }
.trainer-text span { font-size: 12px; color: #8E8EA0; display: flex; align-items: center; gap: 6px; }
.dot { width: 7px; height: 7px; border-radius: 50%; background: #D4D4D8; }
.dot.on { background: #22C55E; }

.msg-list { flex: 1; overflow-y: auto; padding: 20px 24px; display: flex; flex-direction: column; gap: 16px; }
.msg-empty { text-align: center; padding: 60px 0; color: #9CA3AF; }
.msg-empty svg { width: 60px; height: 60px; margin-bottom: 12px; }
.msg-empty p { font-size: 14px; margin: 0; }

.msg-row { display: flex; }
.msg-row.mine { justify-content: flex-end; }
.msg-bubble {
  max-width: 75%; padding: 12px 16px; border-radius: 18px; position: relative;
}
.msg-bubble:not(.mine) { background: #F5F3FF; border-bottom-left-radius: 6px; }
.msg-bubble.mine { background: linear-gradient(135deg, #6366F1, #8B5CF6); border-bottom-right-radius: 6px; }
.msg-text { font-size: 14px; line-height: 1.55; word-break: break-word; }
.msg-bubble:not(.mine) .msg-text { color: #1E1B4B; }
.msg-bubble.mine .msg-text { color: #fff; }
.msg-foot { display: flex; align-items: center; gap: 4px; margin-top: 6px; justify-content: flex-end; }
.msg-time { font-size: 11px; opacity: 0.65; }
.msg-bubble:not(.mine) .msg-time { color: #8E8EA0; }
.msg-bubble.mine .msg-time { color: rgba(255,255,255,0.75); }
.msg-status { font-size: 11px; color: rgba(255,255,255,0.7); letter-spacing: -1px; }

.chat-input-area { border-top: 1px solid #F0EEF4; position: relative; }
.emoji-panel {
  display: flex; flex-wrap: wrap; gap: 4px; padding: 10px 16px;
  background: #F8F7FC; border-bottom: 1px solid #F0EEF4; max-height: 140px; overflow-y: auto;
}
.emoji-item { font-size: 22px; cursor: pointer; padding: 4px; border-radius: 6px; transition: background 0.15s; }
.emoji-item:hover { background: #EEF2FF; }
.input-row { display: flex; align-items: center; gap: 10px; padding: 14px 20px; }
.emoji-btn {
  width: 36px; height: 36px; border: none; background: #F5F3FF;
  border-radius: 50%; cursor: pointer; font-size: 18px; display: flex;
  align-items: center; justify-content: center; transition: background 0.2s;
}
.emoji-btn:hover { background: #EEF2FF; }
.msg-input {
  flex: 1; border: none; outline: none; background: #F8F7FC;
  border-radius: 20px; padding: 10px 18px; font-size: 14px; color: #1E1B4B;
}
.msg-input::placeholder { color: #B0B8C8; }
.send-btn {
  width: 40px; height: 40px; border: none; border-radius: 50%;
  background: linear-gradient(135deg, #6366F1, #8B5CF6); color: #fff;
  cursor: pointer; display: flex; align-items: center; justify-content: center;
  transition: all 0.2s; flex-shrink: 0;
}
.send-btn:hover:not(:disabled) { transform: scale(1.05); box-shadow: 0 4px 16px rgba(99,102,241,0.35); }
.send-btn:disabled { opacity: 0.4; cursor: not-allowed; }
.send-btn svg { width: 18px; height: 18px; }
</style>
