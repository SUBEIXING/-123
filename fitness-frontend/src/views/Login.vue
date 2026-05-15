<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { post } from '../utils/axios'
import { useUserStore } from '../store'

const router = useRouter()
const userStore = useUserStore()

const loginForm = ref({
  username: '',
  password: ''
})

const loginFormRef = ref(null)

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  try {
    console.log('开始登录，用户名:', loginForm.value.username, '密码:', loginForm.value.password)
    const response = await post('/api/user/auth/login', {
      username: loginForm.value.username,
      password: loginForm.value.password
    })
    console.log('登录API返回:', response)

    if (!response) {
      ElMessage.error('登录失败，服务器未返回数据')
      console.error('登录失败，响应为空:', response)
      return
    }

    if (response.data) {
      const data = response.data

      const userInfo = data.user || data
      if (data.userId && userInfo.id !== data.userId) {
        userInfo.id = data.userId
      }

      console.log('登录成功，用户ID:', userInfo.id, '用户名:', userInfo.username)

      userStore.login(
        userInfo,
        data.token || response.token,
        data.role || (data.user?.role) || 'USER'
      )

      if (userStore.role === 'ADMIN') {
        router.push('/admin/statistics')
      } else if (userStore.role === 'TRAINER') {
        router.push('/trainer/students')
      } else {
        router.push('/user/profile')
      }

      ElMessage.success('登录成功')
    } else {
      ElMessage.error('登录失败，服务器返回数据格式错误')
      console.error('登录失败，响应数据格式错误:', response)
    }
  } catch (error) {
    if (error.message === '响应数据为空') {
      ElMessage.error('登录失败，服务器返回数据为空')
    } else if (error.message === '响应为空') {
      ElMessage.error('登录失败，服务器未响应')
    } else if (error.response) {
      const status = error.response.status
      if (status === 401) {
        ElMessage.error('登录失败，用户名或密码错误')
      } else if (status === 500) {
        ElMessage.error('登录失败，服务器内部错误')
      } else {
        ElMessage.error(`登录失败，服务器错误 ${status}`)
      }
    } else if (error.request) {
      ElMessage.error('登录失败，无法连接到服务器')
    } else {
      ElMessage.error('登录失败，请检查用户名和密码')
    }
    console.error('登录失败:', error)
  }
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<template>
  <div class="login-page">
    <div class="background-effects">
      <div class="glow glow-1"></div>
      <div class="glow glow-2"></div>
      <div class="glow glow-3"></div>
    </div>

    <div class="login-container fade-in-up">
      <div class="login-card glass-strong">
        <div class="login-header">
          <div class="logo-icon pulse">
            <i class="el-icon-s-marketing"></i>
          </div>
          <h1 class="gradient-text">健身管理系统</h1>
          <p class="subtitle">FITNESS PRO</p>
        </div>

        <el-form
          :model="loginForm"
          :rules="rules"
          ref="loginFormRef"
          class="login-form"
        >
          <el-form-item prop="username" class="form-item">
            <div class="input-wrapper">
              <i class="el-icon-user input-icon"></i>
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                class="custom-input"
              />
            </div>
          </el-form-item>

          <el-form-item prop="password" class="form-item">
            <div class="input-wrapper">
              <i class="el-icon-lock input-icon"></i>
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
                class="custom-input"
              />
            </div>
          </el-form-item>

          <el-form-item class="form-item submit-item">
            <button class="submit-btn" @click.prevent="handleLogin">
              <i class="el-icon-right"></i>
              登录
            </button>
          </el-form-item>
        </el-form>

        <div class="register-link">
          <span class="text">还没有账号？</span>
          <button class="link-btn" @click="goToRegister">
            立即注册
            <i class="el-icon-arrow-right"></i>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: var(--background-primary);
  position: relative;
  overflow: hidden;
}

.background-effects {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.3;
  animation: float 8s ease-in-out infinite;
}

.glow-1 {
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(255, 107, 53, 0.4) 0%, transparent 70%);
  top: -200px;
  left: -200px;
  animation-delay: 0s;
}

.glow-2 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(108, 92, 231, 0.4) 0%, transparent 70%);
  bottom: -150px;
  right: -150px;
  animation-delay: 2s;
}

.glow-3 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(0, 217, 165, 0.3) 0%, transparent 70%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  50% {
    transform: translateY(-30px) scale(1.05);
  }
}

.login-container {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 460px;
  padding: 20px;
}

.login-card {
  padding: 48px;
  border-radius: 24px;
  position: relative;
  overflow: hidden;
}

.login-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--gradient-primary);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  width: 80px;
  height: 80px;
  background: var(--gradient-primary);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  font-size: 40px;
  color: white;
  box-shadow: var(--shadow-glow);
}

.login-header h1 {
  font-size: 28px;
  font-weight: 800;
  margin-bottom: 8px;
}

.subtitle {
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.3em;
  color: var(--text-muted);
  text-transform: uppercase;
}

.login-form {
  margin-bottom: 24px;
}

.form-item {
  margin-bottom: 24px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  background: var(--background-glass);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 4px 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.input-wrapper:focus-within {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 4px rgba(255, 107, 53, 0.15);
  background: rgba(255, 107, 53, 0.05);
}

.input-icon {
  font-size: 18px;
  color: var(--text-muted);
  margin-right: 12px;
  flex-shrink: 0;
}

.custom-input {
  flex: 1;
}

:deep(.el-input__wrapper) {
  background: transparent !important;
  box-shadow: none !important;
  padding: 0;
  border: none;
}

:deep(.el-input__inner) {
  background: transparent;
  border: none;
  color: var(--text-primary);
  font-weight: 500;
  height: 44px;
  line-height: 44px;
}

:deep(.el-input__inner::placeholder) {
  color: var(--text-muted);
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus) {
  box-shadow: none !important;
}

.submit-item {
  margin-bottom: 0;
  margin-top: 32px;
}

.submit-btn {
  width: 100%;
  height: 52px;
  background: var(--gradient-primary);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-glow);
  position: relative;
  overflow: hidden;
}

.submit-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.submit-btn:hover::before {
  left: 100%;
}

.submit-btn:hover {
  box-shadow: var(--shadow-lg), 0 0 40px rgba(255, 107, 53, 0.5);
  transform: translateY(-2px);
}

.submit-btn i {
  font-size: 18px;
  transition: transform 0.3s;
}

.submit-btn:hover i {
  transform: translateX(4px);
}

.register-link {
  text-align: center;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
}

.text {
  color: var(--text-secondary);
  font-size: 14px;
  margin-right: 8px;
}

.link-btn {
  background: transparent;
  border: none;
  color: var(--primary-color);
  font-weight: 700;
  font-size: 14px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.link-btn:hover {
  background: rgba(255, 107, 53, 0.1);
  color: var(--hover-color);
  transform: translateX(4px);
}

.link-btn i {
  transition: transform 0.3s;
}

.link-btn:hover i {
  transform: translateX(4px);
}

@media (max-width: 480px) {
  .login-card {
    padding: 32px 24px;
  }

  .logo-icon {
    width: 60px;
    height: 60px;
    font-size: 30px;
  }

  .login-header h1 {
    font-size: 24px;
  }
}
</style>
