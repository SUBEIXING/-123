import { createPinia, defineStore } from 'pinia'
import { get } from '../utils/axios'

const pinia = createPinia()

export default pinia

// 用户状态存储
export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null,
    token: localStorage.getItem('token') || '',
    role: localStorage.getItem('role') || ''
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token && !!state.userInfo,
    userId: (state) => state.userInfo?.id || state.userInfo?.userId || localStorage.getItem('userId') || ''
  },
  
  actions: {
    // 设置用户信息
    setUserInfo(userInfo) {
      this.userInfo = userInfo
      // 将用户ID存储到localStorage
      if (userInfo && userInfo.id) {
        localStorage.setItem('userId', userInfo.id)
      }
    },
    
    // 设置token
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },
    
    // 设置角色
    setRole(role) {
      this.role = role
      localStorage.setItem('role', role)
    },
    
    // 登录
    login(userInfo, token, role) {
      this.setUserInfo(userInfo)
      this.setToken(token)
      this.setRole(role)
    },
    
    // 退出登录
    logout() {
      this.userInfo = null
      this.token = ''
      this.role = ''
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('userId')
    },
    
    // 初始化用户信息
    async initUserInfo() {
      if (this.token && !this.userInfo) {
        try {
          const response = await get('/api/user/auth/current-user')
          this.setUserInfo(response.data || response)
          this.setRole(response.data?.role || 'USER')
        } catch (error) {
          console.error('获取用户信息失败:', error)
          // 如果获取失败，清除token
          this.logout()
        }
      }
    }
  }
})

// 训练计划状态存储
export const useTrainingPlanStore = defineStore('trainingPlan', {
  state: () => ({
    currentPlan: null,
    planList: [],
    progress: 0
  }),
  
  actions: {
    // 设置当前训练计划
    setCurrentPlan(plan) {
      this.currentPlan = plan
    },
    
    // 设置训练计划列表
    setPlanList(planList) {
      this.planList = planList
    },
    
    // 设置训练进度
    setProgress(progress) {
      this.progress = progress
    },
    
    // 更新训练进度
    updateProgress(progress) {
      this.progress = progress
    }
  }
})
