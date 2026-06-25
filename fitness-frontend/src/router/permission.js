// 路由守卫配置
import router from './index'
import { useUserStore } from '../store'
import { ElMessage } from 'element-plus'
import { get } from '../utils/axios'

// 白名单路由，无需登录即可访问
const whiteList = ['/login', '/register', '/intro']

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const token = userStore.token
  const role = userStore.role
  
  // 如果有token
  if (token) {
    if (to.path === '/login') {
      // 已登录，跳转到用户首页
      next({ path: '/user/profile' })
    } else {
      // 检查用户角色是否存在
      if (role) {
        // 角色存在，根据角色检查权限
        if (checkPermission(to, role)) {
          next()
        } else {
          // 无权限，跳转到403页面（如果有）
          ElMessage.error('您没有权限访问该页面')
          next({ path: '/user/profile' })
        }
      } else {
        try {
          // 角色不存在，调用API获取用户信息
          const response = await get('/api/user/auth/current-user')
          if (response && response.data) {
            const userData = response.data
            userStore.setUserInfo(userData)
            userStore.setRole(userData.role || 'USER')
            // 重新检查权限
            if (checkPermission(to, userData.role || 'USER')) {
              next({ ...to, replace: true })
            } else {
              ElMessage.error('您没有权限访问该页面')
              next({ path: '/user/profile' })
            }
          } else {
            throw new Error('获取用户信息失败')
          }
        } catch (error) {
          // 获取用户信息失败，清除token并跳转到登录页
          console.error('获取用户信息失败:', error)
          userStore.logout()
          ElMessage.error('请重新登录')
          next({ path: '/login', query: { redirect: to.fullPath } })
        }
      }
    }
  } else {
    // 无token，检查是否在白名单中
    if (whiteList.includes(to.path)) {
      next()
    } else {
      // 不在白名单中，跳转到登录页
      next({ path: '/login', query: { redirect: to.fullPath } })
    }
  }
})

// 检查权限
function checkPermission(to, role) {
  // 公共路由，所有角色均可访问
  if (whiteList.includes(to.path)) {
    return true
  }
  if (to.path.startsWith('/user')) {
    return true
  }
  
  // 教练路由，仅教练角色可访问
  if (to.path.startsWith('/trainer') && role === 'TRAINER') {
    return true
  }
  
  // 管理员路由，仅管理员角色可访问
  if (to.path.startsWith('/admin') && role === 'ADMIN') {
    return true
  }
  
  return false
}