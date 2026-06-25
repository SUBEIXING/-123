<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../store'
import { chatState, notifyNewMessage, clearUnread, setStomp } from '../../store/chat'
import ThemeToggle from '../../components/ThemeToggle.vue'
import SockJS from 'sockjs-client'
import Stomp from 'stompjs'
import { get } from '../../utils/axios'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const collapsed = ref(false)
let stompClient: any = null

const unreadCount = ref(0)
function onNewMsg() { if (!route.path.startsWith('/user/social')) unreadCount.value = chatState.unread }
function clearBadge() { clearUnread(); unreadCount.value = 0 }

async function initGlobalChat() {
  try {
    const token = localStorage.getItem('token')
    if (!token) return
    
    const userResp = await get('/api/user/auth/current-user')
    const uid = userResp?.data?.id || parseInt(localStorage.getItem('userId') || '0')
    if (!uid) return
    chatState.currentUserId = uid

    const socket = new SockJS((import.meta.env.VITE_WS_URL || 'http://localhost:8082/ws') + '?token=' + token)
    stompClient = Stomp.over(socket)
    stompClient.debug = () => {}
    stompClient.connect({ userId: String(uid) }, () => {
      chatState.wsConnected = true
      setStomp(stompClient)
      stompClient?.subscribe('/user/queue/messages', (msg: any) => {
        try {
          const m = JSON.parse(msg.body)
          if (m.senderId == uid) return // skip self echo
          notifyNewMessage(m)
          // 通知当前页面（SocialMain等）处理消息
          const handler = (window as any).__globalChatHandler
          if (handler) handler(m)
        } catch (e) { console.error('全局WS解析失败:', e) }
      })
    }, (err: any) => { console.error('全局WS连接失败:', err) })
  } catch (e) { console.error('初始化全局聊天失败:', e) }
}

onMounted(() => { window.addEventListener('new-message', onNewMsg); initGlobalChat() })
onUnmounted(() => { window.removeEventListener('new-message', onNewMsg); if (stompClient) stompClient.disconnect() })

const menuItems = [
  { key: 'profile', path: '/user/profile', title: '个人中心', icon: 'profile' },
  { key: 'body-data', path: '/user/body-data', title: '身体数据', icon: 'body' },
  { key: 'fitness-goal', path: '/user/fitness-goal', title: '健身目标', icon: 'goal' },
  { key: 'training-plan', path: '/user/training-plan', title: '训练计划', icon: 'plan' },
  { key: 'training-record', path: '/user/training-record', title: '训练记录', icon: 'record' },
  { key: 'dietary-advice', path: '/user/dietary-advice', title: '饮食建议', icon: 'diet' },
  { key: 'nutrition-plan', path: '/user/nutrition-plan', title: '营养计划', icon: 'nutrition' },
  { key: 'training-progress', path: '/user/training-progress', title: '训练进度', icon: 'progress' },
  { key: 'training-feedback', path: '/user/training-feedback', title: '训练反馈', icon: 'feedback' },
  { key: 'achievement', path: '/user/achievement', title: '成就中心', icon: 'achievement' },
  { key: 'exercise-video', path: '/user/exercise-video', title: '动作视频', icon: 'video' },
  { key: 'social', path: '/user/social', title: '健身社区', icon: 'social' },
  { key: 'data-center', path: '/user/data-center', title: '数据中心', icon: 'data' },
]

const activeKey = computed(() => {
  const p = route.path
  const item = menuItems.find(i => p.startsWith(i.path))
  return item ? item.key : ''
})

function navigate(path: string) { if (path.startsWith('/user/social')) clearBadge(); router.push(path) }
function logout() { userStore.logout(); router.push('/login') }
</script>

<template>
  <div class="app-layout">
    <aside class="sidebar" :class="{ collapsed }">
      <div class="sidebar-brand" @click="router.push('/intro')">
        <div class="brand-icon">
          <svg viewBox="0 0 36 36" fill="none">
            <rect width="36" height="36" rx="10" fill="url(#sbg)"/>
            <path d="M12 21C12 21 14.5 25.5 18 25.5C21.5 25.5 24 21 24 21" stroke="white" stroke-width="2" stroke-linecap="round"/>
            <path d="M15 17V14C15 12.34 16.34 11 18 11C19.66 11 21 12.34 21 14V17" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <defs><linearGradient id="sbg" x1="0" y1="0" x2="36" y2="36"><stop stop-color="#6366F1"/><stop offset="1" stop-color="#8B5CF6"/></linearGradient></defs>
          </svg>
        </div>
        <div class="brand-text">
          <span class="brand-name">GYM PRO</span>
          <span class="brand-sub">健身管理</span>
        </div>
      </div>

      <nav class="sidebar-nav">
        <a v-for="item in menuItems" :key="item.key" class="nav-item" :class="{ active: activeKey === item.key }" @click="navigate(item.path)">
          <span class="nav-icon">
            <svg v-if="item.icon==='profile'" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="7" r="3.5" stroke="currentColor" stroke-width="1.5"/><path d="M4 17C4 14.1 6.69 11.5 10 11.5C13.31 11.5 16 14.1 16 17" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='body'" viewBox="0 0 20 20" fill="none"><rect x="4" y="2" width="12" height="16" rx="3" stroke="currentColor" stroke-width="1.5"/><path d="M7 7h6M7 11h4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='goal'" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="7" stroke="currentColor" stroke-width="1.5"/><circle cx="10" cy="10" r="3" stroke="currentColor" stroke-width="1.5"/><path d="M10 3v4m0 6v4M3 10h4m6 0h4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='plan'" viewBox="0 0 20 20" fill="none"><rect x="3" y="2" width="14" height="16" rx="2" stroke="currentColor" stroke-width="1.5"/><path d="M6 6h8M6 10h8M6 14h5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='record'" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="8" stroke="currentColor" stroke-width="1.5"/><path d="M10 5v5l3.5 3.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='diet'" viewBox="0 0 20 20" fill="none"><path d="M7 2v16M13 2v16M3 7h14M3 13h14" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/><circle cx="10" cy="9.5" r="1.5" fill="currentColor"/></svg>
            <svg v-else-if="item.icon==='nutrition'" viewBox="0 0 20 20" fill="none"><path d="M6 10c0-4 4-8 4-8s4 4 4 8a4 4 0 0 1-8 0z" stroke="currentColor" stroke-width="1.5"/><path d="M10 6v6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='progress'" viewBox="0 0 20 20" fill="none"><path d="M2 18l6-7 4 2 6-8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><path d="M14 5h4v4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>
            <svg v-else-if="item.icon==='feedback'" viewBox="0 0 20 20" fill="none"><rect x="3" y="3" width="14" height="11" rx="2" stroke="currentColor" stroke-width="1.5"/><path d="M7 10l2.5 2.5L17 6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>
            <svg v-else-if="item.icon==='achievement'" viewBox="0 0 20 20" fill="none"><path d="M10 2l2.5 5.5L18 8l-4 3.5L15 17.5l-5-3-5 3L6.5 11.5 2 8l5.5-.5L10 2z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/></svg>
            <svg v-else-if="item.icon==='video'" viewBox="0 0 20 20" fill="none"><rect x="3" y="4" width="14" height="12" rx="2" stroke="currentColor" stroke-width="1.5"/><path d="M9 8.5L13 10 9 11.5V8.5z" fill="currentColor" stroke="currentColor" stroke-width="0.5"/></svg>
            <svg v-else-if="item.icon==='social'" viewBox="0 0 20 20" fill="none"><circle cx="7" cy="7" r="3" stroke="currentColor" stroke-width="1.5"/><circle cx="13" cy="7" r="3" stroke="currentColor" stroke-width="1.5"/><path d="M1.5 16c1-1.8 3-3.5 5.5-3.5s4.5 1.7 5.5 3.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/><path d="M13 11.5c1.5 0 3 .8 4 2" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='data'" viewBox="0 0 20 20" fill="none"><rect x="2" y="15" width="4" height="5" rx="1" stroke="currentColor" stroke-width="1.5"/><rect x="8" y="10" width="4" height="10" rx="1" stroke="currentColor" stroke-width="1.5"/><rect x="14" y="6" width="4" height="14" rx="1" stroke="currentColor" stroke-width="1.5"/></svg>
          </span>
          <span class="nav-label">{{ item.title }}</span>
          <span v-if="item.key==='social' && unreadCount>0" class="nav-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
          <span class="nav-tooltip">{{ item.title }}</span>
        </a>
      </nav>

      <div class="sidebar-footer">
        <button class="collapse-btn" @click="collapsed = !collapsed">
          <svg viewBox="0 0 16 16" fill="none"><path d="M10 3L5 8l5 5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>
        </button>
      </div>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <div class="topbar-left">
          <h2 class="page-title">{{ menuItems.find(i => i.key === activeKey)?.title || '个人中心' }}</h2>
        </div>
        <div class="topbar-right">
          <div class="user-badge">
            <div class="user-avatar">{{ (userStore.userInfo?.username || 'U')[0].toUpperCase() }}</div>
            <div class="user-meta">
              <span class="user-name">{{ userStore.userInfo?.username }}</span>
              <span class="user-role">会员</span>
            </div>
          </div>
          <ThemeToggle class="btn-theme" />
          <button class="btn-logout" @click="logout" title="退出">
            <svg viewBox="0 0 18 18" fill="none"><path d="M6 15H3.5C3.22 15 3 14.78 3 14.5v-11C3 3.22 3.22 3 3.5 3H6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/><path d="M12 12l3-3-3-3" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><path d="M15 9H7" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
          </button>
        </div>
      </header>

      <div class="stats-bar">
        <div class="stats-bar-inner"><span>保持自律，遇见更好的自己</span></div>
      </div>

      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<style scoped>
.app-layout { display: flex; min-height: 100vh; background: var(--bg-root); }

/* 侧边栏 */
.sidebar {
  width: 232px; position: fixed; top: 0; left: 0; bottom: 0;
  background: var(--bg-sidebar); border-right: 1px solid var(--bd-color);
  display: flex; flex-direction: column; z-index: 100; transition: width 0.25s ease;
}
.sidebar.collapsed { width: 68px; }

.sidebar-brand { display: flex; align-items: center; gap: 12px; padding: 20px 20px 24px; cursor: pointer; border-bottom: 1px solid var(--bd-light); }
.sidebar.collapsed .sidebar-brand { padding: 20px 16px; justify-content: center; }
.sidebar.collapsed .brand-text { display: none; }
.brand-icon { width: 36px; height: 36px; flex-shrink: 0; }
.brand-icon svg { width: 36px; height: 36px; }
.brand-text { display: flex; flex-direction: column; min-width: 0; }
.brand-name { font-size: 15px; font-weight: 800; color: var(--text-main); letter-spacing: 0.04em; }
.brand-sub { font-size: 10px; color: var(--text-muted); font-weight: 500; letter-spacing: 0.06em; }

.sidebar-nav { flex: 1; padding: 12px 10px; overflow-y: auto; display: flex; flex-direction: column; gap: 2px; }
.nav-item {
  display: flex; align-items: center; gap: 12px; padding: 10px 14px; border-radius: 10px;
  font-size: 14px; color: var(--text-secondary); font-weight: 500;
  cursor: pointer; transition: all 0.18s; text-decoration: none; white-space: nowrap;
  position: relative;
}
.nav-item:hover { background: var(--hover-bg); color: var(--nav-hover); }
.nav-item.active { background: var(--active-bg); color: var(--accent); font-weight: 600; }
.nav-item.active .nav-icon { color: var(--accent); }
.nav-icon { width: 20px; height: 20px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; color: var(--icon-color); transition: color 0.18s; }
.nav-item:hover .nav-icon { color: var(--accent); }
.nav-icon svg { width: 18px; height: 18px; }
.sidebar.collapsed .nav-label { display: none; }
.nav-badge {
  background: #EF4444; color: #fff; font-size: 11px; font-weight: 700;
  padding: 2px 7px; border-radius: 10px; margin-left: auto; line-height: 1.3;
  animation: badgePop 0.3s ease-out;
}
@keyframes badgePop { from{transform:scale(0)} to{transform:scale(1)} }
.sidebar.collapsed .nav-badge { margin-left: 0; position: absolute; top: 4px; right: 4px; padding: 2px 5px; font-size: 10px; }
.sidebar.collapsed .nav-item { justify-content: center; padding: 10px; position: relative; }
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

.sidebar-footer { padding: 12px 10px; border-top: 1px solid var(--bd-light); }
.collapse-btn {
  width: 100%; padding: 8px; background: transparent; border: 1px solid var(--border-color);
  border-radius: 8px; cursor: pointer; color: var(--icon-color);
  display: flex; align-items: center; justify-content: center; transition: all 0.2s;
}
.collapse-btn:hover { background: var(--hover-bg); color: var(--accent); border-color: var(--bd-accent); }
.collapse-btn svg { width: 16px; height: 16px; }
.sidebar.collapsed .collapse-btn svg { transform: rotate(180deg); }

.main-area {
  flex: 1; margin-left: 232px; display: flex; flex-direction: column;
  min-height: 100vh; min-width: 0; transition: margin-left 0.25s ease;
}
.sidebar.collapsed ~ .main-area { margin-left: 68px; }

.topbar {
  display: flex; align-items: center; justify-content: space-between; height: 60px;
  padding: 0 28px; background: var(--bg-topbar); backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--bd-color); position: sticky; top: 0; z-index: 50;
}
.page-title { font-size: 18px; font-weight: 700; color: var(--text-main); letter-spacing: -0.02em; }
.topbar-right { display: flex; align-items: center; gap: 16px; }
.user-badge { display: flex; align-items: center; gap: 10px; background: var(--bg-badge); border-radius: 12px; padding: 6px 14px 6px 6px; }
.user-avatar { width: 32px; height: 32px; background: linear-gradient(135deg, #6366F1, #8B5CF6); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 13px; font-weight: 700; }
.user-meta { display: flex; flex-direction: column; }
.user-name { font-size: 13px; font-weight: 600; color: var(--text-main); }
.user-role { font-size: 10px; color: #6366F1; font-weight: 600; }

.btn-theme, .btn-logout {
  width: 36px; height: 36px; background: transparent; border: 1px solid var(--border-color);
  border-radius: 10px; cursor: pointer; display: flex; align-items: center; justify-content: center;
  color: var(--btn-icon); transition: all 0.2s;
}
.btn-theme svg, .btn-logout svg { width: 16px; height: 16px; }
.btn-theme:hover { background: var(--hover-bg); color: var(--accent); border-color: var(--bd-accent); }
.btn-logout:hover { background: #3B1219; border-color: #7F1D1D; color: #FCA5A5; }

.stats-bar { padding: 12px 28px; background: var(--bg-stats); border-bottom: 1px solid var(--bd-color); }
.stats-bar-inner { display: flex; align-items: center; gap: 24px; font-size: 13px; color: var(--text-secondary); font-weight: 500; }

.content { flex: 1; padding: 24px 28px 40px; min-width: 0; overflow-x: hidden; }

.page-fade-enter-active,
.page-fade-leave-active { transition: opacity 0.25s ease, transform 0.25s ease; }
.page-fade-enter-from { opacity: 0; transform: translateY(8px); }
.page-fade-leave-to { opacity: 0; transform: translateY(-6px); }

@media (max-width: 768px) {
  .sidebar { width: 68px; }
  .sidebar .brand-text,.sidebar .nav-label { display: none; }
  .sidebar .sidebar-brand { padding: 20px 16px; justify-content: center; }
  .sidebar .nav-item { justify-content: center; padding: 10px; }
  .main-area { margin-left: 68px; }
  .topbar { padding: 0 16px; }
  .content { padding: 16px; }
}
</style>

<style>
/* 暗色模式全覆盖 */
[data-theme="dark"] .content * { --el-bg-color: #18181B; --el-fill-color-blank: #18181B; }
[data-theme="dark"] .content .el-card,
[data-theme="dark"] .content .el-card__body,
[data-theme="dark"] .content .el-card > div,
[data-theme="dark"] .content [class*="card"],
[data-theme="dark"] .content [class*="-card"],
[data-theme="dark"] .content [class*="Card"],
[data-theme="dark"] .content [class*="section"],
[data-theme="dark"] .content [class*="Section"],
[data-theme="dark"] .content [class*="form"],
[data-theme="dark"] .content [class*="Form"],
[data-theme="dark"] .content [class*="item"],
[data-theme="dark"] .content [class*="wrapper"],
[data-theme="dark"] .content [class*="container"],
[data-theme="dark"] .content [class*="content"] { background: #18181B !important; border-color: #27272A !important; color: #FAFAFA !important; }
[data-theme="dark"] .content h1,
[data-theme="dark"] .content h2,
[data-theme="dark"] .content h3,
[data-theme="dark"] .content h4,
[data-theme="dark"] .content label,
[data-theme="dark"] .content .title,
[data-theme="dark"] .content [class*="title"],
[data-theme="dark"] .content [class*="Title"] { color: #FAFAFA !important; }
[data-theme="dark"] .content p,
[data-theme="dark"] .content span,
[data-theme="dark"] .content div:not([class*="btn"]) { color: #A1A1AA; }
[data-theme="dark"] .content .el-table th { color: #A1A1AA !important; }
[data-theme="dark"] .content .el-table td { color: #A1A1AA !important; border-color: #27272A !important; }
[data-theme="dark"] .content .el-input__inner { color: #FAFAFA !important; }
[data-theme="dark"] .content .el-dialog__body { color: #A1A1AA; }
[data-theme="dark"] .content input[disabled],
[data-theme="dark"] .content .el-input.is-disabled .el-input__inner { background: #27272A !important; color: #71717A !important; }
</style>
