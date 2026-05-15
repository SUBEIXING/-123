<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../store'
import { get, put, post } from '../../utils/axios'

const userStore = useUserStore()

const userInfo = ref({
  username: userStore.userInfo?.username || '',
  email: '',
  phone: '',
  role: '',
  trainerId: null,
  coachApplicationStatus: '',
  coachApplicationTime: '',
  coachApplicationReason: '',
  avatar: ''
})

const avatarDialogVisible = ref(false)
const avatarFile = ref(null)

const trainers = ref([])
const selectedTrainer = ref(null)
const loading = ref(false)

const coachApplication = ref({
  reason: ''
})
const applicationVisible = ref(false)

const getUserInfo = async () => {
  try {
    console.log('localStorage token:', localStorage.getItem('token'))
    const response = await get('/api/user/auth/current-user')
    console.log('获取用户信息响应:', response)
    console.log('用户信息中的trainerId:', response.data?.trainerId)
    userInfo.value = response.data || userInfo.value
    console.log('更新后的userInfo:', userInfo.value)
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

const getTrainers = async () => {
  loading.value = true
  try {
    const response = await get('/api/user/auth/trainers')
    console.log('获取教练列表响应:', response)
    trainers.value = Array.isArray(response.data) ? response.data : []
    console.log('教练列表:', trainers.value)
    if (userInfo.value.trainerId) {
      console.log('尝试查找教练ID:', userInfo.value.trainerId)
      const trainerId = Number(userInfo.value.trainerId)
      selectedTrainer.value = trainers.value.find((trainer: any) => Number(trainer.id) === trainerId)
      console.log('选中的教练:', selectedTrainer.value)
    }
  } catch (error) {
    console.error('获取教练列表失败:', error)
    ElMessage.error('获取教练列表失败')
  } finally {
    loading.value = false
  }
}

const updateTrainer = async () => {
  if (!selectedTrainer.value) {
    ElMessage.warning('请选择一个教练')
    return
  }
  
  try {
    await put('/api/user/auth/update-trainer', { trainerId: selectedTrainer.value.id })
    ElMessage.success('教练选择成功')
    await getUserInfo()
    window.dispatchEvent(new CustomEvent('trainerUpdated', { detail: selectedTrainer.value }))
  } catch (error) {
    console.error('更新教练失败:', error)
    ElMessage.error('更新教练失败')
  }
}

const updateProfile = () => {
  ElMessage.success('用户信息更新成功')
}

const submitCoachApplication = async () => {
  if (!coachApplication.value.reason) {
    ElMessage.warning('请填写申请理由')
    return
  }
  
  try {
    await post('/api/user/auth/submit-coach-application', {}, { params: { reason: coachApplication.value.reason } })
    ElMessage.success('教练申请已提交，等待管理员审核')
    applicationVisible.value = false
    getUserInfo()
  } catch (error) {
    console.error('提交教练申请失败:', error)
    ElMessage.error('提交教练申请失败')
  }
}

const openAvatarDialog = () => {
  avatarDialogVisible.value = true
}

const closeAvatarDialog = () => {
  avatarDialogVisible.value = false
  avatarFile.value = null
}

const handleAvatarChange = (file) => {
  avatarFile.value = file.raw
}

const uploadAvatar = async () => {
  if (!avatarFile.value) {
    ElMessage.warning('请选择头像文件')
    return
  }
  
  try {
    const formData = new FormData()
    formData.append('avatar', avatarFile.value)
    
    const response = await post('/api/user/auth/upload-avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    if (response.code === 200) {
      userInfo.value.avatar = response.data.avatarUrl
      ElMessage.success('头像设置成功')
      closeAvatarDialog()
    }
  } catch (error) {
    console.error('上传头像失败:', error)
    ElMessage.error('上传头像失败')
  }
}

onMounted(async () => {
  await getUserInfo()
  await getTrainers()
})
</script>

<template>
  <div class="profile-page">
    <div class="page-header fade-in-up">
      <h2 class="page-title">个人中心</h2>
      <p class="page-subtitle">管理您的个人信息和账户设置</p>
    </div>

    <div class="profile-card glass-strong fade-in-up delay-1">
      <div class="avatar-section">
        <div class="avatar-wrapper">
          <img 
            :src="userInfo.avatar || 'https://randomuser.me/api/portraits/men/32.jpg'" 
            alt="avatar" 
            class="avatar"
          />
          <div class="avatar-overlay">
            <button class="avatar-btn" @click="openAvatarDialog">
              <i class="el-icon-camera"></i>
            </button>
          </div>
        </div>
        <div class="avatar-info">
          <h3 class="user-name">{{ userInfo.username }}</h3>
          <span class="user-role-tag" :class="userInfo.role === 'TRAINER' ? 'role-trainer' : 'role-user'">
            {{ userInfo.role === 'TRAINER' ? '教练' : 'VIP会员' }}
          </span>
        </div>
      </div>

      <div class="form-section">
        <div class="form-group">
          <label class="form-label">用户名</label>
          <el-input 
            v-model="userInfo.username" 
            disabled 
            class="custom-input"
            placeholder="用户名"
          />
        </div>

        <div class="form-group">
          <label class="form-label">邮箱</label>
          <el-input 
            v-model="userInfo.email" 
            class="custom-input"
            placeholder="请输入邮箱"
          />
        </div>

        <div class="form-group">
          <label class="form-label">手机号</label>
          <el-input 
            v-model="userInfo.phone" 
            class="custom-input"
            placeholder="请输入手机号"
          />
        </div>

        <div class="form-group">
          <label class="form-label">选择教练</label>
          <el-select 
            v-model="selectedTrainer" 
            placeholder="请选择教练" 
            :loading="loading"
            class="custom-select"
          >
            <el-option 
              v-for="trainer in trainers" 
              :key="trainer.id" 
              :label="trainer.username" 
              :value="trainer"
            ></el-option>
          </el-select>
        </div>

        <div class="form-group">
          <label class="form-label">当前角色</label>
          <div class="role-display">
            <span 
              class="role-tag" 
              :class="{ 
                'tag-success': userInfo.role === 'TRAINER', 
                'tag-info': userInfo.role !== 'TRAINER' 
              }"
            >
              {{ userInfo.role === 'TRAINER' ? '教练' : '普通用户' }}
            </span>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">申请教练</label>
          <div class="application-section">
            <template v-if="userInfo.coachApplicationStatus === 'PENDING'">
              <span class="status-tag tag-info">审核中</span>
              <span class="status-detail">申请时间: {{ userInfo.coachApplicationTime }}</span>
            </template>
            <template v-else-if="userInfo.coachApplicationStatus === 'APPROVED'">
              <span class="status-tag tag-success">已通过</span>
            </template>
            <template v-else-if="userInfo.coachApplicationStatus === 'REJECTED'">
              <span class="status-tag tag-danger">已拒绝</span>
              <span class="status-detail">申请理由: {{ userInfo.coachApplicationReason }}</span>
            </template>
            <template v-else>
              <button class="apply-btn" @click="applicationVisible = true">
                <i class="el-icon-user-plus"></i>
                申请教练
              </button>
            </template>
          </div>
        </div>

        <div class="form-actions">
          <button class="btn-primary" @click="updateProfile">
            <i class="el-icon-save"></i>
            保存修改
          </button>
          <button class="btn-secondary" @click="updateTrainer">
            <i class="el-icon-user-check"></i>
            保存教练选择
          </button>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="applicationVisible"
      title="提交教练申请"
      width="500px"
      :close-on-click-modal="false"
      class="custom-dialog"
    >
      <div class="dialog-content">
        <el-form :model="coachApplication" label-width="100px">
          <el-form-item label="申请理由">
            <el-input
              v-model="coachApplication.reason"
              type="textarea"
              :rows="4"
              placeholder="请详细说明您申请成为教练的理由、资质和相关经验"
              class="custom-textarea"
            ></el-input>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn-cancel" @click="applicationVisible = false">取消</button>
          <button class="btn-submit" @click="submitCoachApplication">提交申请</button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="avatarDialogVisible"
      title="设置头像"
      width="400px"
      :close-on-click-modal="false"
      class="custom-dialog"
    >
      <div class="avatar-dialog-content">
        <img 
          :src="avatarFile ? URL.createObjectURL(avatarFile) : (userInfo.avatar || 'https://randomuser.me/api/portraits/men/32.jpg')" 
          alt="avatar" 
          class="preview-avatar" 
        />
        <el-upload
          class="avatar-uploader"
          action="#"
          :auto-upload="false"
          :on-change="handleAvatarChange"
          :show-file-list="false"
          accept="image/*"
        >
          <button class="btn-primary">选择头像</button>
        </el-upload>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn-cancel" @click="closeAvatarDialog">取消</button>
          <button class="btn-submit" @click="uploadAvatar">保存</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.profile-page {
  min-height: 100%;
  padding-bottom: 40px;
}

.page-header {
  margin-bottom: 32px;
}

.page-title {
  font-size: 28px;
  font-weight: 800;
  margin: 0 0 8px 0;
}

.page-subtitle {
  color: var(--text-secondary);
  font-size: 14px;
}

.profile-card {
  padding: 32px;
  border-radius: 20px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--border-color);
  margin-bottom: 24px;
}

.avatar-wrapper {
  position: relative;
}

.avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid var(--primary-color);
  box-shadow: var(--shadow-glow);
}

.avatar-overlay {
  position: absolute;
  bottom: 0;
  right: 0;
  background: var(--gradient-primary);
  border-radius: 50%;
  padding: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.avatar-overlay:hover {
  transform: scale(1.1);
  box-shadow: 0 0 20px rgba(255, 107, 53, 0.5);
}

.avatar-btn {
  background: transparent;
  border: none;
  color: white;
  cursor: pointer;
  font-size: 16px;
}

.avatar-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-name {
  font-size: 22px;
  font-weight: 700;
  margin: 0;
}

.user-role-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.role-user {
  background: rgba(255, 107, 53, 0.15);
  color: var(--primary-color);
}

.role-trainer {
  background: rgba(255, 217, 100, 0.15);
  color: var(--warning-color);
}

.form-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
}

.custom-input,
.custom-select {
  background: var(--background-glass);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  color: var(--text-primary);
}

:deep(.el-input__wrapper) {
  background: transparent !important;
  box-shadow: none !important;
  border: none;
}

:deep(.el-input__inner) {
  background: transparent;
  color: var(--text-primary);
}

:deep(.el-select__wrapper) {
  background: transparent !important;
}

:deep(.el-select-dropdown) {
  background: var(--background-secondary);
  border: 1px solid var(--border-color);
}

:deep(.el-select-dropdown__item) {
  color: var(--text-primary);
}

:deep(.el-select-dropdown__item:hover) {
  background: rgba(255, 107, 53, 0.1);
}

.role-display {
  padding: 12px 16px;
  background: var(--background-glass);
  border-radius: 12px;
}

.role-tag,
.status-tag {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
}

.tag-success {
  background: rgba(0, 217, 165, 0.15);
  color: var(--success-color);
}

.tag-info {
  background: rgba(108, 92, 231, 0.15);
  color: var(--info-color);
}

.tag-danger {
  background: rgba(255, 71, 87, 0.15);
  color: var(--danger-color);
}

.application-section {
  padding: 12px 16px;
  background: var(--background-glass);
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.status-detail {
  font-size: 12px;
  color: var(--text-muted);
}

.apply-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: var(--gradient-primary);
  border: none;
  border-radius: 10px;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: var(--shadow-glow);
}

.apply-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 0 20px rgba(255, 107, 53, 0.5);
}

.form-actions {
  grid-column: 1 / -1;
  display: flex;
  gap: 16px;
  padding-top: 16px;
}

.btn-primary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: var(--gradient-primary);
  border: none;
  border-radius: 12px;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: var(--shadow-glow);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 0 25px rgba(255, 107, 53, 0.5);
}

.btn-secondary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: transparent;
  border: 2px solid var(--primary-color);
  border-radius: 12px;
  color: var(--primary-color);
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-secondary:hover {
  background: var(--primary-color);
  color: white;
  transform: translateY(-2px);
}

.custom-dialog {
  background: var(--background-secondary);
  border: 1px solid var(--border-color);
  border-radius: 20px;
}

:deep(.el-dialog__header) {
  background: var(--background-secondary);
  border-bottom: 1px solid var(--border-color);
}

:deep(.el-dialog__title) {
  color: var(--text-primary);
  font-weight: 700;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

.dialog-content {
  background: var(--background-glass);
  border-radius: 12px;
  padding: 16px;
}

.custom-textarea {
  background: var(--background-glass);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  color: var(--text-primary);
}

.avatar-dialog-content {
  text-align: center;
  padding: 16px;
}

.preview-avatar {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 20px;
  border: 3px solid var(--primary-color);
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.btn-cancel {
  padding: 10px 24px;
  background: transparent;
  border: 1px solid var(--border-color);
  border-radius: 10px;
  color: var(--text-secondary);
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-cancel:hover {
  background: var(--background-glass);
  color: var(--text-primary);
}

.btn-submit {
  padding: 10px 24px;
  background: var(--gradient-primary);
  border: none;
  border-radius: 10px;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-submit:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow);
}

@media (max-width: 768px) {
  .profile-card {
    padding: 24px;
  }

  .avatar-section {
    flex-direction: column;
    text-align: center;
  }

  .form-section {
    grid-template-columns: 1fr;
  }

  .form-actions {
    flex-direction: column;
  }

  .btn-primary,
  .btn-secondary {
    width: 100%;
    justify-content: center;
  }
}
</style>
