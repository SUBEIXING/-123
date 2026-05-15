<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../store'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const menuItems = ref([
  { index: '1', path: '/user/profile', title: '个人中心', icon: 'el-icon-user' },
  { index: '2', path: '/user/body-data', title: '身体数据', icon: 'el-icon-data-line' },
  { index: '3', path: '/user/fitness-goal', title: '健身目标', icon: 'el-icon-aim' },
  { index: '4', path: '/user/training-plan', title: '训练计划', icon: 'el-icon-document' },
  { index: '5', path: '/user/training-record', title: '训练记录', icon: 'el-icon-time' },
  {
    index: '6',
    path: '/user/dietary-advice',
    title: '饮食建议',
    icon: 'el-icon-food',
    children: [
      { childIndex: '6-1', path: '/user/dietary-advice?function=overview', title: '概览' },
      { childIndex: '6-2', path: '/user/dietary-advice?function=generate', title: '生成饮食建议' },
      { childIndex: '6-3', path: '/user/dietary-advice?function=record', title: '记录饮食' },
      { childIndex: '6-4', path: '/user/dietary-advice?function=analysis', title: '饮食分析' },
      { childIndex: '6-5', path: '/user/dietary-advice?function=preference', title: '饮食偏好设置' }
    ]
  },
  { index: '7', path: '/user/nutrition-plan', title: '营养计划', icon: 'el-icon-connection' },
  { index: '8', path: '/user/training-progress', title: '训练进度', icon: 'el-icon-s-data' },
  { index: '9', path: '/user/training-feedback', title: '训练反馈', icon: 'el-icon-edit' },
  { index: '10', path: '/user/achievement', title: '成就中心', icon: 'el-icon-trophy' },
  { index: '11', path: '/user/exercise-video', title: '动作视频', icon: 'el-icon-video-camera' },
  {
    index: '12',
    path: '/user/social',
    title: '社交',
    icon: 'el-icon-chat-line-square',
    children: [
      { childIndex: '12-1', path: '/user/social?function=chat-room', title: '聊天房' },
      { childIndex: '12-2', path: '/user/social?function=friend', title: '好友' },
      { childIndex: '12-3', path: '/user/social?function=trainer-consult', title: '教练咨询' }
    ]
  },
  { index: '13', path: '/user/data-center', title: '数据中心', icon: 'el-icon-data-analysis' }
])

const getActiveIndex = () => {
  const currentPath = route.path
  if (currentPath === '/user/dietary-advice') {
    return '6'
  }
  if (currentPath === '/user/social') {
    return '12'
  }
  const item = menuItems.value.find(item => item.path === currentPath)
  return item ? item.index : ''
}

const handleMenuClick = (index: string) => {
  const item = menuItems.value.find(item => item.index === index)
  if (item) {
    router.push(item.path)
  }
}

const handleSubMenuItemClick = (path: string) => {
  router.push(path)
}

const navigateToDietaryFunction = (functionName: string) => {
  router.push({
    path: '/user/dietary-advice',
    query: { function: functionName },
    replace: true
  })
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
                <i class="el-icon-s-marketing"></i>
              </div>
              <div class="logo-text">
                <span class="logo-title gradient-text">健身管理系统</span>
                <span class="logo-subtitle">FITNESS PRO</span>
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
                <span class="user-role">VIP会员</span>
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
              active-text-color="var(--primary-color)"
              :unique-opened="true"
            >
              <template v-for="item in menuItems" :key="item.index">
                <el-menu-item
                  v-if="!item.children"
                  :index="item.index"
                  @click="handleMenuClick(item.index)"
                  class="menu-item"
                >
                  <i :class="item.icon" class="menu-icon"></i>
                  <span class="menu-title">{{ item.title }}</span>
                </el-menu-item>

                <el-sub-menu v-else :index="item.index" class="submenu">
                  <template #title>
                    <i :class="item.icon" class="menu-icon"></i>
                    <span class="menu-title">{{ item.title }}</span>
                  </template>
                  <el-menu-item
                    v-for="child in item.children"
                    :key="child.childIndex"
                    :index="child.childIndex"
                    @click="handleSubMenuItemClick(child.path)"
                    class="submenu-item"
                  >
                    {{ child.title }}
                  </el-menu-item>
                </el-sub-menu>
              </template>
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
  border-radius: 0;
  box-shadow: var(--shadow-lg);
}

.layout-content {
  min-height: 100vh;
}

/* Header 样式 */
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
  background: var(--gradient-primary);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  box-shadow: var(--shadow-glow);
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
  background: var(--gradient-primary);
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
  color: var(--primary-color);
  font-weight: 600;
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: transparent;
  border: 2px solid var(--primary-color);
  color: var(--primary-color);
  border-radius: 10px;
  font-weight: 600;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: none;
}

.logout-btn:hover {
  background: var(--primary-color);
  color: white;
  box-shadow: var(--shadow-glow);
  transform: translateY(-2px);
}

/* Sidebar 样式 */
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
  background: var(--gradient-primary);
  transform: scaleY(0);
  transition: transform 0.3s;
}

.menu-item:hover {
  background: var(--background-glass) !important;
  color: var(--text-primary) !important;
  transform: translateX(4px);
}

.menu-item.is-active {
  background: rgba(255, 107, 53, 0.1) !important;
  color: var(--primary-color) !important;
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

/* Submenu 样式 */
.submenu {
  margin: 4px 0;
}

:deep(.el-sub-menu__title) {
  height: 50px;
  line-height: 50px;
  padding: 0 16px !important;
  background: transparent;
  color: var(--text-secondary);
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

:deep(.el-sub-menu__title)::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  width: 3px;
  background: var(--gradient-primary);
  transform: scaleY(0);
  transition: transform 0.3s;
}

:deep(.el-sub-menu.is-active > .el-sub-menu__title) {
  color: var(--primary-color) !important;
  font-weight: 600;
  background: rgba(255, 107, 53, 0.1) !important;
}

:deep(.el-sub-menu.is-active > .el-sub-menu__title)::before {
  transform: scaleY(1);
}

:deep(.el-sub-menu__title:hover) {
  background: var(--background-glass) !important;
  color: var(--text-primary) !important;
  transform: translateX(4px);
}

:deep(.el-sub-menu .el-menu) {
  background: var(--background-glass) !important;
  border: 1px solid var(--border-color);
  border-radius: 12px;
  margin-top: 8px;
  padding: 8px 0;
  box-shadow: var(--shadow-md);
}

.submenu-item {
  height: 40px;
  line-height: 40px;
  padding: 0 16px 0 48px !important;
  background: transparent;
  color: var(--text-secondary);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 8px;
  margin: 2px 8px;
  font-size: 13px;
}

.submenu-item:hover {
  background: rgba(255, 107, 53, 0.1) !important;
  color: var(--primary-color) !important;
}

.submenu-item.is-active {
  background: rgba(255, 107, 53, 0.15) !important;
  color: var(--primary-color) !important;
  font-weight: 600;
}

/* Main Content 样式 */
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

/* 响应式设计 */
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
