<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../store'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const menuItems = ref([
  { index: '1', path: '/admin/users', title: '用户管理', icon: 'el-icon-user' },
  { index: '2', path: '/admin/coach-applications', title: '教练申请管理', icon: 'el-icon-document-checked' },
  { index: '3', path: '/admin/trainers', title: '教练管理', icon: 'el-icon-s-custom' },
  { index: '4', path: '/admin/training-plans', title: '训练计划管理', icon: 'el-icon-document' },
  { index: '5', path: '/admin/achievements', title: '成就管理', icon: 'el-icon-trophy' },
  { index: '6', path: '/admin/statistics', title: '数据统计', icon: 'el-icon-data-analysis' }
])

const getActiveIndex = () => {
  const currentPath = route.path
  const item = menuItems.value.find(item => item.path === currentPath)
  return item ? item.index : ''
}

const handleMenuClick = (index: string) => {
  const item = menuItems.value.find(item => item.index === index)
  if (item) {
    router.push(item.path)
  }
}

const logout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <div class="layout-container">
    <div class="layout-wrapper">
      <el-container class="layout-content">
        <el-header class="header glass-strong">
          <div class="header-left">
            <div class="logo">
              <div class="logo-icon">
                <i class="el-icon-s-platform"></i>
              </div>
              <div class="logo-text">
                <span class="logo-title gradient-text-secondary">健身管理系统</span>
                <span class="logo-subtitle">ADMIN PANEL</span>
              </div>
            </div>
          </div>
          <div class="header-right">
            <div class="user-info">
              <div class="user-avatar">
                <i class="el-icon-user-solid"></i>
              </div>
              <div class="user-details">
                <span class="user-name">{{ userStore.userInfo?.username }}</span>
                <span class="user-role">管理员</span>
              </div>
            </div>
            <button class="logout-btn" @click="logout">
              <i class="el-icon-switch-button"></i>
              退出登录
            </button>
          </div>
        </el-header>
        <el-container class="main-container">
          <el-aside class="sidebar glass">
            <el-menu
              :default-active="getActiveIndex()"
              class="menu-vertical"
              @select="handleMenuClick"
              background-color="transparent"
              text-color="var(--text-secondary)"
              active-text-color="var(--info-color)"
              :unique-opened="true"
            >
              <el-menu-item
                v-for="item in menuItems"
                :key="item.index"
                :index="item.index"
                class="menu-item"
              >
                <i :class="item.icon" class="menu-icon"></i>
                <span class="menu-title">{{ item.title }}</span>
              </el-menu-item>
            </el-menu>
          </el-aside>
          <el-main class="main-content">
            <div class="content-wrapper fade-in-up">
              <router-view />
            </div>
          </el-main>
        </el-container>
      </el-container>
    </div>
  </div>
</template>

<style scoped>
.layout-container {
  width: 100%;
  min-width: 1200px;
  min-height: 100vh;
  background: transparent;
}

.layout-wrapper {
  width: 100%;
  max-width: 1600px;
  margin: 0 auto;
  background: var(--background-secondary);
  min-height: 100vh;
  box-shadow: var(--shadow-lg);
}

.layout-content {
  min-height: 100vh;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 32px;
  height: 80px;
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 1000;
  backdrop-filter: blur(30px);
  -webkit-backdrop-filter: blur(30px);
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-icon {
  width: 50px;
  height: 50px;
  background: var(--gradient-secondary);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  box-shadow: var(--shadow-glow-secondary);
  animation: pulse 3s ease-in-out infinite;
}

.logo-text {
  display: flex;
  flex-direction: column;
}

.logo-title {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.logo-subtitle {
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.3em;
  color: var(--text-muted);
  margin-top: 2px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: var(--background-glass);
  border-radius: 12px;
  border: 1px solid var(--border-color);
}

.user-avatar {
  width: 40px;
  height: 40px;
  background: var(--gradient-secondary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
}

.user-role {
  font-size: 11px;
  color: var(--info-color);
  font-weight: 600;
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: transparent;
  border: 2px solid var(--info-color);
  color: var(--info-color);
  border-radius: 10px;
  font-weight: 600;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: none;
}

.logout-btn:hover {
  background: var(--info-color);
  color: white;
  box-shadow: var(--shadow-glow-secondary);
  transform: translateY(-2px);
}

.sidebar {
  width: 260px;
  min-height: calc(100vh - 80px);
  border-right: 1px solid var(--border-color);
  padding: 24px 16px;
  overflow-y: auto;
}

.menu-vertical {
  border-right: none;
  background: transparent;
}

.menu-item {
  height: 50px;
  line-height: 50px;
  margin: 4px 0;
  border-radius: 12px;
  padding: 0 16px !important;
  background: transparent;
  color: var(--text-secondary);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.menu-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  width: 3px;
  background: var(--gradient-secondary);
  transform: scaleY(0);
  transition: transform 0.3s;
}

.menu-item:hover {
  background: var(--background-glass) !important;
  color: var(--text-primary) !important;
  transform: translateX(4px);
}

.menu-item.is-active {
  background: rgba(108, 92, 231, 0.1) !important;
  color: var(--info-color) !important;
  font-weight: 600;
}

.menu-item.is-active::before {
  transform: scaleY(1);
}

.menu-icon {
  font-size: 18px;
  margin-right: 12px;
  transition: transform 0.3s;
}

.menu-item:hover .menu-icon {
  transform: scale(1.2);
}

.menu-title {
  font-weight: 500;
}

.main-container {
  min-height: calc(100vh - 80px);
}

.main-content {
  background: var(--background-primary);
  padding: 32px;
  min-height: calc(100vh - 80px);
  overflow-y: auto;
}

.content-wrapper {
  max-width: 1400px;
  margin: 0 auto;
}

@media (max-width: 1400px) {
  .layout-wrapper {
    max-width: 100%;
  }

  .header {
    padding: 0 20px;
  }

  .main-content {
    padding: 24px;
  }
}

@media (max-width: 768px) {
  .sidebar {
    width: 200px;
  }

  .user-details {
    display: none;
  }

  .header-right {
    gap: 12px;
  }
}
</style>
