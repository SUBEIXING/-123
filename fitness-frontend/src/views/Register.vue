<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { post } from '../utils/axios'
import Stepper from '../components/Stepper.vue'

const router = useRouter()
const registering = ref(false)
const stepperRef = ref<InstanceType<typeof Stepper> | null>(null)

const registerForm = ref({
  username: '',
  password: '',
  email: '',
  phone: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
  ]
}

const registered = ref(false)

const isStepValid = (step: number): boolean => {
  switch (step) {
    case 1: return !!registerForm.value.username && registerForm.value.username.length >= 3 && !!registerForm.value.password && registerForm.value.password.length >= 6
    case 2: return !!registerForm.value.email && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(registerForm.value.email) && !!registerForm.value.phone && /^1[3-9]\d{9}$/.test(registerForm.value.phone)
    default: return true
  }
}

const onStepChange = (step: number) => {
  // 步骤变化时不做拦截，允许自由切换
}

const handleComplete = async () => {
  if (!isStepValid(1) || !isStepValid(2)) {
    ElMessage.warning('请完善所有信息')
    return
  }
  try {
    registering.value = true
    await post('/api/user/auth/register', registerForm.value)
    registered.value = true
    setTimeout(() => { router.push('/login') }, 700)
  } catch (error) {
    ElMessage.error('注册失败，请检查输入信息')
    console.error('注册失败:', error)
  } finally {
    registering.value = false
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<template>
  <div class="register-page">
    <transition name="welcome-overlay">
      <div v-if="registered" class="reg-overlay">
        <div class="overlay-content">
          <div class="overlay-check">
            <svg viewBox="0 0 48 48" fill="none"><circle cx="24" cy="24" r="22" stroke="white" stroke-width="2.5"/><path d="M14 25l7 7 13-13" stroke="white" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/></svg>
          </div>
          <h2>注册成功</h2>
          <p>即将跳转登录...</p>
        </div>
      </div>
    </transition>

    <!-- 左侧品牌展示区 -->
    <div class="brand-panel">
      <div class="brand-overlay"></div>
      <div class="brand-content">
        <div class="brand-logo">
          <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect width="48" height="48" rx="14" fill="url(#rg)"/>
            <path d="M24 14C24 14 20 20 20 26C20 28.21 21.79 30 24 30C26.21 30 28 28.21 28 26C28 20 24 14 24 14Z" stroke="white" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M19 34L22 28M29 34L26 28" stroke="white" stroke-width="2" stroke-linecap="round"/>
            <defs>
              <linearGradient id="rg" x1="0" y1="0" x2="48" y2="48">
                <stop stop-color="#16A34A"/>
                <stop offset="1" stop-color="#22C55E"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1 class="brand-name">GYM PRO</h1>
        <p class="brand-tagline">专业健身管理平台</p>
        <div class="brand-quote">
          <p>"千里之行，始于足下，</p>
          <p>从这里开始你的健身之旅"</p>
        </div>
        <div class="brand-features">
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>个性化训练方案</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>科学营养搭配</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>专属教练指导</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧注册表单区（Stepper 三步注册） -->
    <div class="form-panel">
      <div class="form-container">
        <div class="form-header">
          <h2>创建账户</h2>
          <p>立即加入，开启你的健身之旅</p>
        </div>

        <Stepper ref="stepperRef" :totalSteps="3" @complete="handleComplete" @step-change="onStepChange" backButtonText="上一步" nextButtonText="下一步" completeButtonText="创建账户">
          <!-- Step 1: 账号信息 -->
          <template #step-1>
            <div class="step-fields">
              <label class="step-label">设置你的登录信息</label>
              <div class="input-box">
                <svg class="input-icon" viewBox="0 0 20 20" fill="none">
                  <circle cx="10" cy="7" r="3.5" stroke="currentColor" stroke-width="1.5"/>
                  <path d="M4 17C4 14.1 6.69 11.5 10 11.5C13.31 11.5 16 14.1 16 17" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                </svg>
                <input v-model="registerForm.username" placeholder="用户名 (3-20位)" class="native-input" />
              </div>
              <div class="input-box">
                <svg class="input-icon" viewBox="0 0 20 20" fill="none">
                  <rect x="3" y="8" width="14" height="9" rx="2" stroke="currentColor" stroke-width="1.5"/>
                  <path d="M7 8V5.5C7 3.84 8.34 2.5 10 2.5C11.66 2.5 13 3.84 13 5.5V8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                  <circle cx="10" cy="12.5" r="1" fill="currentColor"/>
                </svg>
                <input v-model="registerForm.password" type="password" placeholder="密码 (6-20位)" class="native-input" />
              </div>
            </div>
          </template>

          <!-- Step 2: 联系方式 -->
          <template #step-2>
            <div class="step-fields">
              <label class="step-label">填写你的联系方式</label>
              <div class="input-box">
                <svg class="input-icon" viewBox="0 0 20 20" fill="none">
                  <rect x="2.5" y="4.5" width="15" height="11" rx="2" stroke="currentColor" stroke-width="1.5"/>
                  <path d="M3 5L10 11L17 5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                <input v-model="registerForm.email" placeholder="邮箱地址" class="native-input" />
              </div>
              <div class="input-box">
                <svg class="input-icon" viewBox="0 0 20 20" fill="none">
                  <rect x="4" y="2" width="12" height="16" rx="2.5" stroke="currentColor" stroke-width="1.5"/>
                  <line x1="7.5" y1="15" x2="12.5" y2="15" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                </svg>
                <input v-model="registerForm.phone" placeholder="手机号 (11位)" class="native-input" />
              </div>
            </div>
          </template>

          <!-- Step 3: 确认信息 -->
          <template #step-3>
            <div class="step-fields">
              <label class="step-label">确认你的注册信息</label>
              <div class="summary-card">
                <div class="summary-row"><span class="s-label">用户名</span><span class="s-value">{{ registerForm.username || '--' }}</span></div>
                <div class="summary-row"><span class="s-label">密码</span><span class="s-value">●●●●●●</span></div>
                <div class="summary-row"><span class="s-label">邮箱</span><span class="s-value">{{ registerForm.email || '--' }}</span></div>
                <div class="summary-row"><span class="s-label">手机号</span><span class="s-value">{{ registerForm.phone || '--' }}</span></div>
              </div>
              <p class="summary-tip" v-if="!registering" style="margin-top:12px;font-size:12px;color:#909399;">点击「创建账户」完成注册</p>
              <div v-else class="btn-loading" style="margin-top:16px;display:flex;justify-content:center;gap:6px;">
                <span class="loading-dot"></span><span class="loading-dot"></span><span class="loading-dot"></span>
              </div>
            </div>
          </template>
        </Stepper>

        <div class="login-link">
          <span>已有账号？</span>
          <button class="link-btn" @click="goToLogin">
            <svg viewBox="0 0 16 16" fill="none" class="link-arrow-left">
              <path d="M10 4L6 8L10 12" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            返回登录
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  overflow: hidden;
}

.reg-overlay {
  position: fixed; inset: 0; z-index: 9999;
  background: linear-gradient(135deg, #16A34A, #22C55E);
  display: flex; align-items: center; justify-content: center;
}
.reg-overlay .overlay-content { text-align: center; color: #fff; }
.reg-overlay .overlay-check { width: 64px; height: 64px; margin: 0 auto 20px; }
.reg-overlay .overlay-check svg { width: 64px; height: 64px; }
.reg-overlay h2 { color: #fff; font-size: 28px; font-weight: 800; margin-bottom: 6px; }
.reg-overlay p { color: rgba(255,255,255,0.6); font-size: 14px; }
.welcome-overlay-enter-active { transition: opacity 0.3s ease; }
.welcome-overlay-leave-active { transition: opacity 0.25s ease 0.3s; }
.welcome-overlay-enter-from,
.welcome-overlay-leave-to { opacity: 0; }

/* ==================== 左侧品牌面板 ==================== */
.brand-panel {
  flex: 1;
  background: linear-gradient(135deg, #052E16 0%, #14532D 30%, #166534 60%, #16A34A 100%);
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
    radial-gradient(ellipse 80% 80% at 30% 20%, rgba(34, 197, 94, 0.25) 0%, transparent 50%),
    radial-gradient(ellipse 60% 60% at 70% 80%, rgba(22, 163, 74, 0.2) 0%, transparent 50%),
    radial-gradient(circle at 50% 50%, rgba(34, 197, 94, 0.08) 0%, transparent 70%);
}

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
  background: linear-gradient(to right, #FFFFFF, #BBF7D0);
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
  background: #4ADE80;
  box-shadow: 0 0 8px #4ADE80;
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
  margin-bottom: 36px;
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

.register-form {
  margin-bottom: 0;
}

:deep(.el-form-item) {
  margin-bottom: 16px;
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
  border-color: #16A34A;
  box-shadow: 0 0 0 4px rgba(22, 163, 74, 0.06);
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
  color: #16A34A;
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

/* 提交按钮 */
.submit-btn {
  width: 100%;
  height: 52px;
  background: linear-gradient(135deg, #16A34A 0%, #22C55E 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(22, 163, 74, 0.3);
  letter-spacing: 0.3em;
  margin-top: 12px;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(22, 163, 74, 0.4);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 10px rgba(22, 163, 74, 0.3);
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

/* 登录链接 */
.login-link {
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
  color: #16A34A;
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
  background: rgba(22, 163, 74, 0.06);
  color: #15803D;
}

.link-arrow-left {
  width: 14px;
  height: 14px;
  transition: transform 0.2s;
}

.link-btn:hover .link-arrow-left {
  transform: translateX(-2px);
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

/* ==================== Stepper 内联样式 ==================== */
.step-fields { display: flex; flex-direction: column; gap: 14px; }
.step-label { font-size: 13px; font-weight: 600; color: #5A6070; margin-bottom: 4px; display: block; }

.native-input {
  flex: 1; height: 46px; border: none; outline: none; background: transparent;
  font-size: 15px; color: #1E1B4B; font-family: inherit; font-weight: 400;
}
.native-input::placeholder { color: #B0B8C8; }

.summary-card {
  background: rgba(22,163,74,0.04); border-radius: 14px; padding: 16px 20px;
  border: 1px solid rgba(22,163,74,0.1);
}
.summary-row { display: flex; justify-content: space-between; padding: 8px 0; font-size: 14px; }
.summary-row:not(:last-child) { border-bottom: 1px solid rgba(0,0,0,0.04); }
.s-label { color: #8E8EA0; }
.s-value { color: #1E1B4B; font-weight: 600; }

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