<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../store'
import ThemeToggle from '../../components/ThemeToggle.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const menuItems = [
  { key: 'statistics', path: '/admin/statistics', title: '数据统计', icon: 'chart' },
  { key: 'users', path: '/admin/users', title: '用户管理', icon: 'users' },
  { key: 'coach-applications', path: '/admin/coach-applications', title: '教练申请', icon: 'apply' },
  { key: 'trainers', path: '/admin/trainers', title: '教练管理', icon: 'coach' },
  { key: 'training-plans', path: '/admin/training-plans', title: '训练计划', icon: 'plan' },
  { key: 'achievements', path: '/admin/achievements', title: '成就管理', icon: 'achievement' },
]
const activeKey = computed(() => { const item = menuItems.find(i => route.path.startsWith(i.path)); return item ? item.key : '' })
function navigate(path: string) { router.push(path) }
function logout() { userStore.logout(); router.push('/login') }
</script>

<template>
  <div class="app-layout">
    <aside class="sidebar">
      <div class="sidebar-brand" @click="router.push('/intro')">
        <div class="brand-icon"><svg viewBox="0 0 36 36" fill="none"><rect width="36" height="36" rx="10" fill="url(#abg)"/><path d="M18 8l2.5 5.5L26 14l-4 3.5L23 23.5l-5-3-5 3L14.5 17.5 10 14l5.5-.5L18 8z" stroke="white" stroke-width="1.8" stroke-linejoin="round"/><defs><linearGradient id="abg" x1="0" y1="0" x2="36" y2="36"><stop stop-color="#F59E0B"/><stop offset="1" stop-color="#FBBF24"/></linearGradient></defs></svg></div>
        <div class="brand-text"><span class="brand-name">GYM PRO</span><span class="brand-sub">管理后台</span></div>
      </div>
      <nav class="sidebar-nav">
        <a v-for="item in menuItems" :key="item.key" class="nav-item" :class="{ active: activeKey === item.key }" @click="navigate(item.path)">
          <span class="nav-icon">
            <svg v-if="item.icon==='chart'" viewBox="0 0 20 20" fill="none"><rect x="2" y="15" width="4" height="5" rx="1" stroke="currentColor" stroke-width="1.5"/><rect x="8" y="10" width="4" height="10" rx="1" stroke="currentColor" stroke-width="1.5"/><rect x="14" y="6" width="4" height="14" rx="1" stroke="currentColor" stroke-width="1.5"/></svg>
            <svg v-else-if="item.icon==='users'" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="7" r="3.5" stroke="currentColor" stroke-width="1.5"/><path d="M4 17c0-2.9 2.69-5.5 6-5.5s6 2.6 6 5.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='apply'" viewBox="0 0 20 20" fill="none"><rect x="3" y="3" width="14" height="12" rx="2" stroke="currentColor" stroke-width="1.5"/><path d="M7 10l2.5 2.5L17 6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>
            <svg v-else-if="item.icon==='coach'" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="8" r="4" stroke="currentColor" stroke-width="1.5"/><path d="M4 20c1.5-3 4-5 6-5s4.5 2 6 5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='plan'" viewBox="0 0 20 20" fill="none"><rect x="3" y="2" width="14" height="16" rx="2" stroke="currentColor" stroke-width="1.5"/><path d="M6 6h8M6 10h8M6 14h5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            <svg v-else viewBox="0 0 20 20" fill="none"><path d="M10 2l2.5 5.5L18 8l-4 3.5L15 17.5l-5-3-5 3L6.5 11.5 2 8l5.5-.5L10 2z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/></svg>
          </span>
          <span class="nav-label">{{ item.title }}</span>
          <span class="nav-tooltip">{{ item.title }}</span>
        </a>
      </nav>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <h2 class="page-title">{{ menuItems.find(i => i.key === activeKey)?.title || '管理后台' }}</h2>
        <div class="topbar-right">
          <div class="user-badge">
            <div class="user-avatar">{{ (userStore.userInfo?.username || 'A')[0].toUpperCase() }}</div>
            <div class="user-meta"><span class="user-name">{{ userStore.userInfo?.username }}</span><span class="user-role">管理员</span></div>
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

/* ==================== 侧边栏 ==================== */
.sidebar { width: 232px; position: fixed; top: 0; left: 0; bottom: 0; background: var(--bg-sidebar); border-right: 1px solid var(--bd-color); display: flex; flex-direction: column; z-index: 100; overflow: hidden; }

/* 品牌区 */
.sidebar-brand { display: flex; align-items: center; gap: 12px; padding: 22px 20px 20px; cursor: pointer; border-bottom: 1px solid var(--bd-light); flex-shrink: 0; }
.brand-icon { width: 38px; height: 38px; flex-shrink: 0; border-radius: 10px; background: rgba(245,158,11,0.08); display: flex; align-items: center; justify-content: center; padding: 6px; transition: background 0.2s; }
.sidebar-brand:hover .brand-icon { background: rgba(245,158,11,0.15); }
.brand-icon svg { width: 26px; height: 26px; }
.brand-text { display: flex; flex-direction: column; gap: 1px; }
.brand-name { font-size: 16px; font-weight: 800; color: var(--text-main); letter-spacing: 0.04em; line-height: 1.2; }
.brand-sub { font-size: 10px; color: var(--text-muted); font-weight: 500; letter-spacing: 0.08em; text-transform: uppercase; }

/* 导航区 */
.sidebar-nav { flex: 1; padding: 8px 10px; overflow-y: auto; display: flex; flex-direction: column; gap: 1px; }
.sidebar-nav::-webkit-scrollbar { width: 3px; }
.sidebar-nav::-webkit-scrollbar-thumb { background: var(--bd-color); border-radius: 3px; }

.nav-item { display: flex; align-items: center; gap: 12px; padding: 11px 14px; border-radius: 10px; font-size: 13.5px; color: var(--text-secondary); font-weight: 500; cursor: pointer; transition: all 0.2s cubic-bezier(0.4,0,0.2,1); text-decoration: none; position: relative; user-select: none; }
.nav-item:hover { background: #FFFDF5; color: #B45309; padding-left: 18px; }
.nav-item.active { background: #FFF9E5; color: #D97706; font-weight: 600; box-shadow: inset 3px 0 0 #F59E0B; }
.nav-item.active .nav-icon { color: #F59E0B; }
.nav-item.active::before { content: ''; position: absolute; left: 0; top: 50%; transform: translateY(-50%); width: 3px; height: 0; border-radius: 0 3px 3px 0; background: #F59E0B; display: none; }

.nav-icon { width: 20px; height: 20px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; color: var(--icon-color); transition: all 0.2s; }
.nav-item:hover .nav-icon { color: #F59E0B; transform: scale(1.08); }
.nav-item.active .nav-icon { color: #F59E0B; }
.nav-icon svg { width: 18px; height: 18px; }

.nav-label { transition: transform 0.2s; }
.nav-item:hover .nav-label { transform: translateX(2px); }

.nav-tooltip {
  position: absolute;
  left: calc(100% + 10px);
  top: 50%;
  transform: translateY(-50%);
  padding: 7px 14px;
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
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}
.nav-item:hover .nav-tooltip { opacity: 1; visibility: visible; }

/* ==================== 主体 ==================== */
.main-area { flex: 1; margin-left: 232px; display: flex; flex-direction: column; min-height: 100vh; min-width: 0; }

/* 顶栏 */
.topbar { display: flex; align-items: center; justify-content: space-between; height: 60px; padding: 0 28px; background: var(--bg-topbar); backdrop-filter: blur(12px); -webkit-backdrop-filter: blur(12px); border-bottom: 1px solid var(--bd-color); position: sticky; top: 0; z-index: 50; }
.page-title { font-size: 18px; font-weight: 700; color: var(--text-main); letter-spacing: -0.02em; position: relative; padding-left: 14px; }
.page-title::before { content: ''; position: absolute; left: 0; top: 50%; transform: translateY(-50%); width: 3px; height: 18px; border-radius: 2px; background: linear-gradient(180deg, #F59E0B, #FBBF24); }

.topbar-right { display: flex; align-items: center; gap: 14px; }
.user-badge { display: flex; align-items: center; gap: 10px; background: var(--bg-badge); border-radius: 12px; padding: 6px 14px 6px 6px; transition: box-shadow 0.2s; }
.user-badge:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.04); }
.user-avatar { width: 34px; height: 34px; background: linear-gradient(135deg, #F59E0B, #FBBF24); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 14px; font-weight: 700; transition: transform 0.2s; }
.user-badge:hover .user-avatar { transform: scale(1.05); }
.user-meta { display: flex; flex-direction: column; gap: 1px; }
.user-name { font-size: 13px; font-weight: 600; color: var(--text-main); line-height: 1.2; }
.user-role { font-size: 10px; color: #F59E0B; font-weight: 600; letter-spacing: 0.05em; }

.btn-theme, .btn-logout { width: 38px; height: 38px; background: transparent; border: 1px solid var(--bd-light); border-radius: 10px; cursor: pointer; display: flex; align-items: center; justify-content: center; color: var(--btn-icon); transition: all 0.2s; }
.btn-theme svg, .btn-logout svg { width: 17px; height: 17px; }
.btn-theme:hover { background: var(--hover-bg); color: var(--accent); border-color: var(--bd-accent); transform: translateY(-1px); }
.btn-logout:hover { background: #FEF2F2; border-color: #FECACA; color: #EF4444; transform: translateY(-1px); }

/* 内容区 */
.content { flex: 1; padding: 24px 28px 40px; min-width: 0; overflow-x: hidden; }

/* 路由过渡 */
.page-fade-enter-active,.page-fade-leave-active{transition:opacity .2s ease,transform .2s ease}
.page-fade-enter-from{opacity:0;transform:translateY(6px)}
.page-fade-leave-to{opacity:0;transform:translateY(-4px)}

/* ==================== 响应式 ==================== */
@media (max-width: 768px) {
  .sidebar { width: 68px; }
  .brand-text,.nav-label { display: none; }
  .sidebar-brand { justify-content: center; padding: 18px 16px; }
  .nav-item { justify-content: center; padding: 10px 8px; }
  .main-area { margin-left: 68px; }
  .topbar { padding: 0 16px; }
  .content { padding: 16px; }
}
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
[data-theme="dark"] .nav-item:hover { background: #1C1917; color: #FBBF24; }
[data-theme="dark"] .nav-item.active { background: #1C1917; color: #F59E0B; }
[data-theme="dark"] .btn-logout:hover { background: #1C1217; border-color: #7F1D1D; }
</style>
