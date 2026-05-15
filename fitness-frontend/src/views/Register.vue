<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { post } from '../utils/axios'

const router = useRouter()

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

const handleRegister = async () => {
  try {
    await post('/api/user/auth/register', registerForm.value)

    ElMessage.success('注册成功，请登录')

    router.push('/login')
  } catch (error) {
    ElMessage.error('注册失败，请检查输入信息')
    console.error('注册失败:', error)
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<template>
  <div class="register-page">
    <div class="background-effects">
      <div class="glow glow-1"></div>
      <div class="glow glow-2"></div>
      <div class="glow glow-3"></div>
    </div>

    <div class="register-container fade-in-up">
      <div class="register-card glass-strong">
        <div class="register-header">
          <div class="logo-icon pulse">
            <i class="el-icon-user-solid"></i>
          </div>
          <h1 class="gradient-text">用户注册</h1>
          <p class="subtitle">CREATE ACCOUNT</p>
        </div>

        <el-form
          :model="registerForm"
          :rules="rules"
          ref="registerFormRef"
          class="register-form"
        >
          <el-form-item prop="username" class="form-item">
            <div class="input-wrapper">
              <i class="el-icon-user input-icon"></i>
              <el-input
                v-model="registerForm.username"
                placeholder="请输入用户名"
                class="custom-input"
              />
            </div>
          </el-form-item>

          <el-form-item prop="password" class="form-item">
            <div class="input-wrapper">
              <i class="el-icon-lock input-icon"></i>
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
                class="custom-input"
              />
            </div>
          </el-form-item>

          <el-form-item prop="email" class="form-item">
            <div class="input-wrapper">
              <i class="el-icon-message input-icon"></i>
              <el-input
                v-model="registerForm.email"
                placeholder="请输入邮箱"
                class="custom-input"
              />
            </div>
          </el-form-item>

          <el-form-item prop="phone" class="form-item">
            <div class="input-wrapper">
              <i class="el-icon-phone-outline input-icon"></i>
              <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号"
                class="custom-input"
              />
            </div>
          </el-form-item>

          <el-form-item class="form-item submit-item">
            <button class="submit-btn" @click.prevent="handleRegister">
              <i class="el-icon-check"></i>
              注册
            </button>
          </el-form-item>
        </el-form>

        <div class="login-link">
          <span class="text">已有账号？</span>
          <button class="link-btn" @click="goToLogin">
            <i class="el-icon-arrow-left"></i>
            立即登录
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
  background: radial-gradient(circle, rgba(0, 217, 165, 0.4) 0%, transparent 70%);
  top: -200px;
  right: -200px;
  animation-delay: 0s;
}

.glow-2 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(255, 107, 53, 0.4) 0%, transparent 70%);
  bottom: -150px;
  left: -150px;
  animation-delay: 2s;
}

.glow-3 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(108, 92, 231, 0.3) 0%, transparent 70%);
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

.register-container {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 460px;
  padding: 20px;
}

.register-card {
  padding: 48px;
  border-radius: 24px;
  position: relative;
  overflow: hidden;
}

.register-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--gradient-accent);
}

.register-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  width: 80px;
  height: 80px;
  background: var(--gradient-accent);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  font-size: 40px;
  color: white;
  box-shadow: var(--shadow-glow);
}

.register-header h1 {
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

.register-form {
  margin-bottom: 24px;
}

.form-item {
  margin-bottom: 20px;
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
  border-color: var(--success-color);
  box-shadow: 0 0 0 4px rgba(0, 217, 165, 0.15);
  background: rgba(0, 217, 165, 0.05);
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
  background: var(--gradient-accent);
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
  box-shadow: 0 0 20px rgba(0, 217, 165, 0.3);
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
  box-shadow: var(--shadow-lg), 0 0 40px rgba(0, 217, 165, 0.5);
  transform: translateY(-2px);
}

.submit-btn i {
  font-size: 18px;
  transition: transform 0.3s;
}

.submit-btn:hover i {
  transform: scale(1.2);
}

.login-link {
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
  color: var(--success-color);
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
  background: rgba(0, 217, 165, 0.1);
  color: var(--hover-color);
  transform: translateX(-4px);
}

.link-btn i {
  transition: transform 0.3s;
}

.link-btn:hover i {
  transform: translateX(-4px);
}

@media (max-width: 480px) {
  .register-card {
    padding: 32px 24px;
  }

  .logo-icon {
    width: 60px;
    height: 60px;
    font-size: 30px;
  }

  .register-header h1 {
    font-size: 24px;
  }
}
</style>
