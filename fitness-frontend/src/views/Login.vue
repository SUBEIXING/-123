<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { post } from '../utils/axios'
import { useUserStore } from '../store'
import ParticleBackground from '../components/ParticleBackground.vue'
import AnimatedCharacters from '../components/AnimatedCharacters.vue'

const router = useRouter()
const userStore = useUserStore()

const loginForm = ref({
  username: '',
  password: ''
})
const loginFormRef = ref(null)
const logging = ref(false)

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const loggingIn = ref(false)
const targetPath = ref('')
const isTyping = ref(false)
const showPassword = ref(false)

const handleLogin = async () => {
  if (logging.value) return  // 防重复提交
  logging.value = true
  try {
    const response = await post('/api/user/auth/login', {
      username: loginForm.value.username,
      password: loginForm.value.password
    })

    if (!response || !response.data) {
      ElMessage.error('登录失败，服务器返回数据格式错误')
      return
    }

    const data = response.data
    const userInfo = data.user || data
    const token = data.token || response.token
    const role = data.role || (data.user?.role) || 'USER'

    userStore.login(userInfo, token, role)
    console.log('登录成功, role=', role, 'token=', token?.substring(0, 20))

    let path = '/user/profile'
    if (role === 'ADMIN') path = '/admin/statistics'
    else if (role === 'TRAINER') path = '/trainer/students'

    console.log('即将跳转到:', path)
    loggingIn.value = true
    await new Promise(r => setTimeout(r, 600))
    console.log('执行跳转:', path)
    router.push(path).catch(e => {
      console.error('路由跳转失败:', e)
      window.location.href = path
    })
  } catch (error: any) {
    if (error.message === '响应数据为空') {
      ElMessage.error('登录失败，服务器返回数据为空')
    } else if (error.message === '响应为空') {
      ElMessage.error('登录失败，服务器未响应')
    } else if (error.response) {
      const status = error.response.status
      if (status === 401) {
        ElMessage.error('用户名或密码错误')
      } else if (status === 500) {
        ElMessage.error('服务器内部错误，请稍后重试')
      } else {
        ElMessage.error(`服务器错误 ${status}`)
      }
    } else if (error.request) {
      ElMessage.error('无法连接到服务器，请检查网络')
    } else {
      ElMessage.error('登录失败，请检查用户名和密码')
    }
    console.error('登录失败:', error)
  } finally {
    logging.value = false
  }
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<template>
  <div class="login-page">
    <!-- 登录成功过渡层 -->
    <transition name="welcome-overlay">
      <div v-if="loggingIn" class="login-overlay">
        <div class="overlay-content">
          <div class="overlay-check">
            <svg viewBox="0 0 48 48" fill="none"><circle cx="24" cy="24" r="22" stroke="white" stroke-width="2.5"/><path d="M14 25l7 7 13-13" stroke="white" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/></svg>
          </div>
          <h2>欢迎回来</h2>
          <p>正在进入...</p>
        </div>
      </div>
    </transition>

    <!-- 左侧：动画角色展示区 -->
    <div class="brand-panel">
      <ParticleBackground />
      <div class="brand-overlay"></div>
      <div class="brand-content" style="display:flex;flex-direction:column;align-items:center;justify-content:center;">
        <div class="brand-logo" style="margin-bottom:8px;">
          <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect width="48" height="48" rx="14" fill="url(#lg)"/>
            <path d="M16 28C16 28 19 34 24 34C29 34 32 28 32 28" stroke="white" stroke-width="2.5" stroke-linecap="round"/>
            <path d="M20 22V18C20 15.79 21.79 14 24 14C26.21 14 28 15.79 28 18V22" stroke="white" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
            <circle cx="24" cy="26" r="1.5" fill="white"/>
            <defs>
              <linearGradient id="lg" x1="0" y1="0" x2="48" y2="48">
                <stop stop-color="#6366F1"/>
                <stop offset="1" stop-color="#8B5CF6"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1 class="brand-name" style="margin-bottom:16px;">GYM PRO</h1>
        <AnimatedCharacters
          :is-typing="isTyping"
          :password-visible="showPassword"
          :has-password="loginForm.password.length > 0"
        />
      </div>
    </div>

    <!-- 右侧登录表单区 -->
    <div class="form-panel">
      <div class="form-container">
        <div class="form-header">
          <h2>欢迎回来</h2>
          <p>登录您的账户继续训练之旅</p>
        </div>

        <el-form
          :model="loginForm"
          :rules="rules"
          ref="loginFormRef"
          class="login-form"
        >
          <el-form-item prop="username">
            <div class="input-box">
              <svg class="input-icon" viewBox="0 0 20 20" fill="none">
                <circle cx="10" cy="7" r="3.5" stroke="currentColor" stroke-width="1.5"/>
                <path d="M4 17C4 14.1 6.69 11.5 10 11.5C13.31 11.5 16 14.1 16 17" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
              </svg>
              <el-input
                v-model="loginForm.username"
                placeholder="用户名"
                class="custom-input"
                @focus="isTyping = true"
                @blur="isTyping = false"
              />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-box">
              <svg class="input-icon" viewBox="0 0 20 20" fill="none">
                <rect x="3" y="8" width="14" height="9" rx="2" stroke="currentColor" stroke-width="1.5"/>
                <path d="M7 8V5.5C7 3.84 8.34 2.5 10 2.5C11.66 2.5 13 3.84 13 5.5V8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                <circle cx="10" cy="12.5" r="1" fill="currentColor"/>
              </svg>
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="密码"
                show-password
                class="custom-input"
              />
            </div>
          </el-form-item>

          <div class="form-options">
            <label class="remember-me">
              <input type="checkbox" />
              <span>记住我</span>
            </label>
            <a href="#" class="forgot-link">忘记密码?</a>
          </div>

          <el-form-item>
            <button
              type="button"
              class="submit-btn"
              @click.prevent="handleLogin"
              :disabled="logging"
            >
              <span v-if="!logging">登 录</span>
              <span v-else class="btn-loading">
                <span class="loading-dot"></span>
                <span class="loading-dot"></span>
                <span class="loading-dot"></span>
              </span>
            </button>
          </el-form-item>
        </el-form>

        <div class="register-link">
          <span>还没有账号？</span>
          <button class="link-btn" @click="goToRegister">
            立即注册
            <svg viewBox="0 0 16 16" fill="none" class="link-arrow">
              <path d="M6 4L10 8L6 12" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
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
  overflow: hidden;
}

/* 登录过渡层 */
.login-overlay {
  position: fixed; inset: 0; z-index: 9999;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  display: flex; align-items: center; justify-content: center;
}
.overlay-content { text-align: center; color: #fff; }
.overlay-check { width: 64px; height: 64px; margin: 0 auto 20px; }
.overlay-check svg { width: 64px; height: 64px; }
.overlay-content h2 { color: #fff; font-size: 28px; font-weight: 800; margin-bottom: 6px; }
.overlay-content p { color: rgba(255,255,255,0.6); font-size: 14px; }
.welcome-overlay-enter-active { transition: opacity 0.3s ease; }
.welcome-overlay-leave-active { transition: opacity 0.25s ease 0.3s; }
.welcome-overlay-enter-from,
.welcome-overlay-leave-to { opacity: 0; }

/* ==================== 左侧品牌面板 ==================== */
.brand-panel {
  flex: 1;
  background: linear-gradient(135deg, #1E1B4B 0%, #312E81 30%, #4338CA 60%, #6366F1 100%);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.brand-overlay {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse 80% 80% at 30% 20%, rgba(139, 92, 246, 0.3) 0%, transparent 50%),
    radial-gradient(ellipse 60% 60% at 70% 80%, rgba(99, 102, 241, 0.25) 0%, transparent 50%),
    radial-gradient(circle at 50% 50%, rgba(139, 92, 246, 0.1) 0%, transparent 70%);
}

/* 浮动装饰圆 */
.brand-panel::before {
  content: '';
  position: absolute;
  width: 320px;
  height: 320px;
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 50%;
  top: 15%;
  left: 10%;
  animation: floatCircle 8s ease-in-out infinite;
}

.brand-panel::after {
  content: '';
  position: absolute;
  width: 200px;
  height: 200px;
  border: 1px solid rgba(255, 255, 255, 0.04);
  border-radius: 50%;
  bottom: 20%;
  right: 15%;
  animation: floatCircle 6s ease-in-out 2s infinite;
}

@keyframes floatCircle {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  33% { transform: translateY(-15px) rotate(3deg); }
  66% { transform: translateY(8px) rotate(-2deg); }
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: 60px;
  color: white;
}

.brand-logo {
  width: 72px;
  height: 72px;
  margin: 0 auto 24px;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 18px;
  padding: 12px;
  backdrop-filter: blur(4px);
}

.brand-logo svg {
  width: 48px;
  height: 48px;
}

.brand-name {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: 0.08em;
  margin-bottom: 8px;
  background: linear-gradient(to right, #FFFFFF, #C7D2FE);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-tagline {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.65);
  font-weight: 400;
  margin-bottom: 48px;
}

.brand-quote {
  margin-bottom: 48px;
}

.brand-quote p {
  font-size: 20px;
  font-weight: 300;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.8;
  font-style: italic;
  letter-spacing: 0.02em;
}

.brand-features {
  display: flex;
  gap: 24px;
  justify-content: center;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  font-weight: 500;
}

.feature-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #818CF8;
  box-shadow: 0 0 8px #818CF8;
}

/* ==================== 右侧表单面板 ==================== */
.form-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #FAFAFE;
}

.form-container {
  width: 100%;
  max-width: 420px;
  padding: 40px;
}

.form-header {
  margin-bottom: 40px;
}

.form-header h2 {
  font-size: 32px;
  font-weight: 700;
  color: #1E1B4B;
  margin-bottom: 8px;
  letter-spacing: -0.03em;
}

.form-header p {
  font-size: 15px;
  color: #8E8EA0;
  font-weight: 400;
}

.login-form {
  margin-bottom: 0;
}

:deep(.el-form-item) {
  margin-bottom: 18px;
}

.input-box {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  border: 1.5px solid #E4E4ED;
  border-radius: 12px;
  padding: 2px 16px;
  transition: all 0.25s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.02);
}

.input-box:focus-within {
  border-color: #6366F1;
  box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.06);
}

.input-icon {
  width: 20px;
  height: 20px;
  color: #B0B8C8;
  margin-right: 12px;
  flex-shrink: 0;
  transition: color 0.25s;
}

.input-box:focus-within .input-icon {
  color: #6366F1;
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
  color: #1E1B4B;
  font-weight: 400;
  height: 48px;
  line-height: 48px;
  font-size: 15px;
}

:deep(.el-input__inner::placeholder) {
  color: #B0B8C8;
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus) {
  box-shadow: none !important;
}

:deep(.el-input__suffix) {
  color: #B0B8C8;
}

:deep(.el-input__suffix-inner .el-icon) {
  color: #B0B8C8;
}

/* 记住我 & 忘记密码 */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #6B7280;
  font-weight: 500;
  user-select: none;
}

.remember-me input[type="checkbox"] {
  accent-color: #6366F1;
  width: 15px;
  height: 15px;
  cursor: pointer;
}

.forgot-link {
  font-size: 13px;
  color: #6366F1;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.2s;
}

.forgot-link:hover {
  color: #4F46E5;
}

/* 提交按钮 */
.submit-btn {
  width: 100%;
  height: 52px;
  background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(99, 102, 241, 0.3);
  letter-spacing: 0.4em;
  margin-top: 8px;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(99, 102, 241, 0.4);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 10px rgba(99, 102, 241, 0.3);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* loading 动效 */
.btn-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.loading-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: white;
  animation: dotBounce 1.4s ease-in-out infinite;
}

.loading-dot:nth-child(2) { animation-delay: 0.16s; }
.loading-dot:nth-child(3) { animation-delay: 0.32s; }

@keyframes dotBounce {
  0%, 80%, 100% { transform: scale(0.5); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

/* 注册链接 */
.register-link {
  text-align: center;
  margin-top: 28px;
  font-size: 14px;
  color: #8E8EA0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.link-btn {
  background: transparent;
  border: none;
  color: #6366F1;
  font-weight: 700;
  font-size: 14px;
  cursor: pointer;
  padding: 6px 10px;
  border-radius: 8px;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.link-btn:hover {
  background: rgba(99, 102, 241, 0.06);
  color: #4F46E5;
}

.link-arrow {
  width: 14px;
  height: 14px;
  transition: transform 0.2s;
}

.link-btn:hover .link-arrow {
  transform: translateX(2px);
}

/* ==================== 响应式 ==================== */
@media (max-width: 768px) {
  .brand-panel {
    display: none;
  }

  .form-panel {
    flex: 1;
    padding: 20px;
  }

  .form-container {
    padding: 24px;
  }

  .form-header h2 {
    font-size: 26px;
  }

  .form-header p {
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .form-container {
    padding: 16px;
  }

  .form-header h2 {
    font-size: 22px;
  }

  .input-box {
    padding: 2px 12px;
    border-radius: 10px;
  }

  .submit-btn {
    height: 48px;
    font-size: 15px;
  }
}
</style>