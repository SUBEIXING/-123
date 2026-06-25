<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../store'
import { chatState, notifyNewMessage, setStomp } from '../../store/chat'
import ThemeToggle from '../../components/ThemeToggle.vue'
import SockJS from 'sockjs-client'
import Stomp from 'stompjs'
import { get } from '@/utils/axios'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const unreadCount = ref(0)
let stompClient: any = null

// 聊天室相关状态
const showChatRooms = ref(false)
const chatRooms = ref<any[]>([])

async function loadChatRooms() {
  try {
    const res = await get(`/api/training/chat-rooms/user/${userStore.userInfo?.id || 0}`)
    if (res?.data) chatRooms.value = Array.isArray(res.data) ? res.data : []
  } catch (e) { console.error('加载聊天室列表失败:', e) }
}

function enterChatRoom(room: any) {
  showChatRooms.value = false
  router.push(`/trainer/chat-room/${room.id}`)
}

function toggleChatRooms() {
  showChatRooms.value = !showChatRooms.value
  if (showChatRooms.value) {
    loadChatRooms()
  }
}

function handleNewMsg() { if (!route.path.startsWith('/trainer/online-guidance')) unreadCount.value = chatState.unread }

async function initTrainerChat() {
  try {
    const token = localStorage.getItem('token')
    if (!token) return
    
    const userResp = await get('/api/user/auth/current-user')
    const tid = userResp?.data?.id || parseInt(localStorage.getItem('userId') || '0')
    if (!tid) return
    chatState.trainerId = tid

    const socket = new SockJS((import.meta.env.VITE_WS_URL || 'http://localhost:8082/ws') + '?token=' + token)
    stompClient = Stomp.over(socket)
    stompClient.debug = () => {}
    stompClient.connect({ userId: String(tid) }, () => {
      chatState.wsConnected = true; setStomp(stompClient)
      stompClient?.subscribe('/user/queue/messages', (msg: any) => {
        try {
          const m = JSON.parse(msg.body)
          if (m.senderId == tid) return
          notifyNewMessage(m)
          const handler = (window as any).__globalChatHandler
          if (handler) handler(m)
        } catch (e) {}
      })
    })
  } catch (e) { console.error('教练全局聊天初始化失败:', e) }
}

onMounted(() => { window.addEventListener('new-message', handleNewMsg); initTrainerChat() })
onUnmounted(() => { window.removeEventListener('new-message', handleNewMsg); if (stompClient) stompClient.disconnect() })

const menuItems = [
  { key: 'students', path: '/trainer/students', title: '学员管理', icon: 'students' },
  { key: 'training-plans', path: '/trainer/training-plans', title: '训练计划', icon: 'plan' },
  { key: 'online-guidance', path: '/trainer/online-guidance', title: '在线指导', icon: 'chat' },
  { key: 'training-records', path: '/trainer/training-records', title: '训练记录', icon: 'record' },
  { key: 'achievements', path: '/trainer/achievements', title: '成就管理', icon: 'achievement' },
]
const activeKey = computed(() => { const item = menuItems.find(i => route.path.startsWith(i.path)); return item ? item.key : '' })
function navigate(path: string) { if (path.startsWith('/trainer/online-guidance')) unreadCount.value = 0; router.push(path) }
function logout() { userStore.logout(); router.push('/login') }
</script>

<template>
  <div class="app-layout">
    <aside class="sidebar">
      <div class="sidebar-brand" @click="router.push('/intro')">
        <div class="brand-icon"><svg viewBox="0 0 36 36" fill="none"><rect width="36" height="36" rx="10" fill="url(#tbg)"/><path d="M18 10C18 10 14 16 14 22c0 2.21 1.79 4 4 4s4-1.79 4-4c0-6-4-12-4-12z" stroke="white" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/><path d="M13 28l2-5m6 5l-2-5" stroke="white" stroke-width="1.6" stroke-linecap="round"/><defs><linearGradient id="tbg" x1="0" y1="0" x2="36" y2="36"><stop stop-color="#16A34A"/><stop offset="1" stop-color="#22C55E"/></linearGradient></defs></svg></div>
        <div class="brand-text"><span class="brand-name">GYM PRO</span><span class="brand-sub">教练面板</span></div>
      </div>
      <nav class="sidebar-nav">
        <a v-for="item in menuItems" :key="item.key" class="nav-item" :class="{ active: activeKey === item.key }" @click="navigate(item.path)">
          <span class="nav-icon">
            <svg v-if="item.icon==='students'" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="7" r="3.5" stroke="currentColor" stroke-width="1.5"/><path d="M4 17c0-2.9 2.69-5.5 6-5.5s6 2.6 6 5.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='plan'" viewBox="0 0 20 20" fill="none"><rect x="3" y="2" width="14" height="16" rx="2" stroke="currentColor" stroke-width="1.5"/><path d="M6 6h8M6 10h8M6 14h5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='chat'" viewBox="0 0 20 20" fill="none"><rect x="3" y="3" width="14" height="11" rx="2" stroke="currentColor" stroke-width="1.5"/><path d="M7 13l-3 3V7" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><path d="M7 9h6M7 12h3" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='record'" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="8" stroke="currentColor" stroke-width="1.5"/><path d="M10 5v5l3.5 3.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else viewBox="0 0 20 20" fill="none"><path d="M10 2l2.5 5.5L18 8l-4 3.5L15 17.5l-5-3-5 3L6.5 11.5 2 8l5.5-.5L10 2z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/></svg>
          </span>
          <span class="nav-label">{{ item.title }}</span>
          <span v-if="item.key==='online-guidance' && unreadCount>0" class="nav-badge">{{ unreadCount>99?'99+':unreadCount }}</span>
          <span class="nav-tooltip">{{ item.title }}</span>
        </a>
        
        <!-- 聊天室下拉列表 -->
        <div class="nav-item chat-room-dropdown" :class="{ active: showChatRooms || route.path.startsWith('/trainer/chat-room'), expanded: showChatRooms }" @click="toggleChatRooms">
          <span class="nav-icon">
            <svg viewBox="0 0 20 20" fill="none"><path d="M4 4h12c1.1 0 2 .9 2 2v8c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" stroke="currentColor" stroke-width="1.5"/><path d="M8 14l2-2 2 2M6 10h8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
          </span>
          <span class="nav-label">聊天室</span>
          <span class="nav-arrow" :class="{ rotated: showChatRooms }">▼</span>
          <span class="nav-tooltip">聊天室</span>
          
          <!-- 下拉内容 -->
          <div v-if="showChatRooms" class="dropdown-content">
            <div v-if="chatRooms.length === 0" class="empty-chatrooms">暂无聊天室</div>
            <a v-for="room in chatRooms" :key="room.id" class="dropdown-item" @click.stop="enterChatRoom(room)">
              <span class="room-name">{{ room.roomName }}</span>
              <span class="room-count">{{ room.memberCount || 0 }}人</span>
            </a>
          </div>
        </div>
      </nav>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <h2 class="page-title">{{ menuItems.find(i => i.key === activeKey)?.title || '教练面板' }}</h2>
        <div class="topbar-right">
          <div class="user-badge">
            <div class="user-avatar">{{ (userStore.userInfo?.username || 'T')[0].toUpperCase() }}</div>
            <div class="user-meta"><span class="user-name">{{ userStore.userInfo?.username }}</span><span class="user-role">教练</span></div>
          </div>
          <ThemeToggle class="btn-theme" />
          <button class="btn-logout" @click="logout" title="退出"><svg viewBox="0 0 18 18" fill="none"><path d="M6 15H3.5c-.28 0-.5-.22-.5-.5v-11c0-.28.22-.5.5-.5H6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/><path d="M12 12l3-3-3-3M15 9H7" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg></button>
        </div>
      </header>
      <main class="content"><router-view v-slot="{ Component }"><transition name="page-fade" mode="out-in"><component :is="Component" /></transition></router-view></main>
    </div>
  </div>
</template>

<style scoped>
.app-layout { display: flex; min-height: 100vh; background: var(--bg-root); }
.sidebar { width: 232px; position: fixed; top: 0; left: 0; bottom: 0; background: var(--bg-sidebar); border-right: 1px solid var(--bd-color); display: flex; flex-direction: column; z-index: 100; }
.sidebar-brand { display: flex; align-items: center; gap: 12px; padding: 20px 20px 24px; cursor: pointer; border-bottom: 1px solid var(--bd-light); }
.brand-icon { width: 36px; height: 36px; flex-shrink: 0; }
.brand-icon svg { width: 36px; height: 36px; }
.brand-text { display: flex; flex-direction: column; }
.brand-name { font-size: 15px; font-weight: 800; color: var(--text-main); letter-spacing: 0.04em; }
.brand-sub { font-size: 10px; color: var(--text-muted); font-weight: 500; letter-spacing: 0.06em; }
.sidebar-nav { flex: 1; padding: 12px 10px; overflow-y: auto; display: flex; flex-direction: column; gap: 2px; }
.nav-item { display: flex; align-items: center; gap: 12px; padding: 10px 14px; border-radius: 10px; font-size: 14px; color: var(--text-secondary); font-weight: 500; cursor: pointer; transition: all 0.18s; text-decoration: none; position: relative; }
.nav-item:hover { background: #F0FDF4; color: #15803D; }
.nav-item.active { background: #DCFCE7; color: #16A34A; font-weight: 600; }
.nav-item.active .nav-icon { color: #16A34A; }
.nav-icon { width: 20px; height: 20px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; color: var(--icon-color); transition: color 0.18s; }
.nav-item:hover .nav-icon { color: #16A34A; }
.nav-badge { background: #EF4444; color: #fff; font-size: 11px; font-weight: 700; padding: 2px 7px; border-radius: 10px; margin-left: auto; animation: badgePop 0.3s ease-out; }
@keyframes badgePop { from{transform:scale(0)} to{transform:scale(1)} }
.nav-icon svg { width: 18px; height: 18px; }
.nav-arrow { font-size: 10px; margin-left: auto; transition: transform 0.2s; color: #9CA3AF; }
.nav-arrow.rotated { transform: rotate(180deg); }

/* 聊天室下拉样式 */
.chat-room-dropdown {
  position: relative;
}
.chat-room-dropdown.expanded {
  background: #DCFCE7;
  color: #16A34A;
}
.chat-room-dropdown.expanded .nav-icon {
  color: #16A34A;
}
.dropdown-content {
  position: absolute;
  top: 100%;
  left: 10px;
  right: 10px;
  margin-top: 4px;
  background: #fff;
  border: 1px solid #E4E4ED;
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  padding: 8px;
  z-index: 200;
}
.empty-chatrooms {
  text-align: center;
  padding: 16px;
  color: #9CA3AF;
  font-size: 13px;
}
.dropdown-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}
.dropdown-item:hover {
  background: #F0FDF4;
}
.room-name {
  font-size: 13px;
  font-weight: 500;
  color: #1E1B4B;
}
.room-count {
  font-size: 12px;
  color: #9CA3AF;
  background: #F3F4F6;
  padding: 2px 8px;
  border-radius: 10px;
}
.nav-tooltip {
  position: absolute;
  left: calc(100% + 8px);
  top: 50%;
  transform: translateY(-50%);
  padding: 6px 12px;
  background: var(--tooltip-bg);
  color: var(--tooltip-text);
  font-size: 13px;
  font-weight: 500;
  border-radius: 8px;
  white-space: nowrap;
  opacity: 0;
  visibility: hidden;
  pointer-events: none;
  transition: all 0.2s ease;
  z-index: 1000;
}
.nav-item:hover .nav-tooltip {
  opacity: 1;
  visibility: visible;
}

.main-area { flex: 1; margin-left: 232px; display: flex; flex-direction: column; min-height: 100vh; min-width: 0; }
.topbar { display: flex; align-items: center; justify-content: space-between; height: 60px; padding: 0 28px; background: var(--bg-topbar); backdrop-filter: blur(12px); border-bottom: 1px solid var(--bd-color); position: sticky; top: 0; z-index: 50; }
.page-title { font-size: 18px; font-weight: 700; color: var(--text-main); letter-spacing: -0.02em; }
.topbar-right { display: flex; align-items: center; gap: 16px; }
.user-badge { display: flex; align-items: center; gap: 10px; background: var(--bg-badge); border-radius: 12px; padding: 6px 14px 6px 6px; }
.user-avatar { width: 32px; height: 32px; background: linear-gradient(135deg, #16A34A, #22C55E); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 13px; font-weight: 700; }
.user-meta { display: flex; flex-direction: column; }
.user-name { font-size: 13px; font-weight: 600; color: var(--text-main); }
.user-role { font-size: 10px; color: #16A34A; font-weight: 600; }

.btn-theme, .btn-logout { width: 36px; height: 36px; background: transparent; border: 1px solid var(--border-color); border-radius: 10px; cursor: pointer; display: flex; align-items: center; justify-content: center; color: var(--btn-icon); transition: all 0.2s; }
.btn-theme svg, .btn-logout svg { width: 16px; height: 16px; }
.btn-theme:hover { background: var(--hover-bg); color: var(--accent); border-color: var(--bd-accent); }
.btn-logout:hover { background: #3B1219; border-color: #7F1D1D; color: #FCA5A5; }

.content { flex: 1; padding: 24px 28px 40px; min-width: 0; overflow-x: hidden; }
.page-fade-enter-active,.page-fade-leave-active{transition:opacity .25s ease,transform .25s ease}
.page-fade-enter-from{opacity:0;transform:translateY(8px)}
.page-fade-leave-to{opacity:0;transform:translateY(-6px)}

@media (max-width: 768px) { .sidebar { width: 68px; } .brand-text,.nav-label { display: none; } .sidebar-brand { justify-content: center; padding: 20px 16px; } .nav-item { justify-content: center; padding: 10px; } .main-area { margin-left: 68px; } .topbar { padding: 0 16px; } .content { padding: 16px; } }
</style>

<style>
[data-theme="dark"] .content [class*="card"],
[data-theme="dark"] .content [class*="Card"],
[data-theme="dark"] .content [class*="section"],
[data-theme="dark"] .content [class*="form"],
[data-theme="dark"] .content [class*="wrapper"],
[data-theme="dark"] .content [class*="container"],
[data-theme="dark"] .content [class*="content"],
[data-theme="dark"] .content .el-card,
[data-theme="dark"] .content .el-card__body { background: #18181B !important; border-color: #27272A !important; }
[data-theme="dark"] .content h1,[data-theme="dark"] .content h2,[data-theme="dark"] .content h3,[data-theme="dark"] .content h4,
[data-theme="dark"] .content label,[data-theme="dark"] .content [class*="title"],[data-theme="dark"] .content [class*="Title"] { color: #FAFAFA !important; }
[data-theme="dark"] .content .el-input__inner { color: #FAFAFA !important; }
[data-theme="dark"] .content .el-table th,[data-theme="dark"] .content .el-table td { color: #A1A1AA !important; border-color: #27272A !important; }
</style>
