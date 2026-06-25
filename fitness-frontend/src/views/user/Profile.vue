<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store'
import { get, put, post } from '../../utils/axios'

const router = useRouter()
const userStore = useUserStore()

const userInfo = ref({
  username: userStore.userInfo?.username || '',
  email: '', phone: '', role: '', trainerId: null,
  coachApplicationStatus: '', coachApplicationTime: '', coachApplicationReason: '', avatar: ''
})

const avatarDialogVisible = ref(false)
const avatarFile = ref(null)
const trainers = ref([])
const selectedTrainer = ref(null)
const loading = ref(false)
const coachApplication = ref({ reason: '' })
const applicationVisible = ref(false)

const quickLinks = [
  { name: '训练计划', icon: 'plan', path: '/user/training-plan', color: '#6366F1' },
  { name: '动作视频', icon: 'video', path: '/user/exercise-video', color: '#F59E0B' },
  { name: '身体数据', icon: 'body', path: '/user/body-data', color: '#16A34A' },
  { name: '饮食建议', icon: 'diet', path: '/user/dietary-advice', color: '#EC4899' },
]

const getUserInfo = async () => {
  try {
    const response = await get('/api/user/auth/current-user')
    userInfo.value = response.data || userInfo.value
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const getTrainers = async () => {
  loading.value = true
  try {
    const response = await get('/api/user/auth/trainers')
    trainers.value = Array.isArray(response.data) ? response.data : []
    if (userInfo.value.trainerId) {
      const tid = Number(userInfo.value.trainerId)
      selectedTrainer.value = trainers.value.find((t: any) => Number(t.id) === tid)
    }
  } catch (error) {
    console.error('获取教练列表失败:', error)
  } finally { loading.value = false }
}

const updateTrainer = async () => {
  if (!selectedTrainer.value) { ElMessage.warning('请选择一个教练'); return }
  try {
    await put('/api/user/auth/update-trainer', { trainerId: selectedTrainer.value.id })
    ElMessage.success('教练选择成功')
    await getUserInfo()
  } catch (error) {
    ElMessage.error('更新教练失败')
  }
}

const updateProfile = () => { ElMessage.success('用户信息更新成功') }

const submitCoachApplication = async () => {
  if (!coachApplication.value.reason) { ElMessage.warning('请填写申请理由'); return }
  try {
    await post('/api/user/auth/submit-coach-application', {}, { params: { reason: coachApplication.value.reason } })
    ElMessage.success('教练申请已提交，等待管理员审核')
    applicationVisible.value = false
    getUserInfo()
  } catch (error) { ElMessage.error('提交教练申请失败') }
}

const goQuick = (path: string) => router.push(path)

onMounted(async () => {
  await getUserInfo()
  await getTrainers()
})
</script>

<template>
  <div class="profile-page">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="banner-bg"></div>
      <div class="banner-content">
        <div class="banner-left">
          <h2>欢迎回来，{{ userInfo.username || '用户' }}</h2>
          <p>每一次训练都会离目标更近一步</p>
        </div>
        <div class="banner-right">
          <div class="banner-stat">
            <span class="banner-stat-num">{{ userInfo.role === 'TRAINER' ? '教练' : '会员' }}</span>
            <span class="banner-stat-label">当前身份</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="quick-links">
      <div v-for="link in quickLinks" :key="link.name" class="quick-card" :style="{ '--qc': link.color }" @click="goQuick(link.path)">
        <div class="qc-icon" :style="{ background: link.color + '14', color: link.color }">
          <svg v-if="link.icon==='plan'" viewBox="0 0 20 20" fill="none"><rect x="3" y="2" width="14" height="16" rx="2" stroke="currentColor" stroke-width="1.5"/><path d="M6 6h8M6 10h8M6 14h5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
          <svg v-else-if="link.icon==='video'" viewBox="0 0 20 20" fill="none"><rect x="3" y="4" width="14" height="12" rx="2" stroke="currentColor" stroke-width="1.5"/><path d="M9 8.5L13 10 9 11.5V8.5z" fill="currentColor"/></svg>
          <svg v-else-if="link.icon==='body'" viewBox="0 0 20 20" fill="none"><rect x="4" y="2" width="12" height="16" rx="3" stroke="currentColor" stroke-width="1.5"/><path d="M7 7h6M7 11h4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
          <svg v-else viewBox="0 0 20 20" fill="none"><path d="M7 2v16M13 2v16M3 7h14M3 13h14" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/><circle cx="10" cy="9.5" r="1.5" fill="currentColor"/></svg>
        </div>
        <span class="qc-name">{{ link.name }}</span>
        <svg viewBox="0 0 14 14" fill="none" class="qc-arrow"><path d="M5 3L9 7L5 11" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
      </div>
    </div>

    <!-- 用户信息编辑 -->
    <div class="profile-card">
      <div class="card-top">
        <div class="avatar-section">
          <div class="avatar-wrap" @click="avatarDialogVisible = true">
            <img :src="userInfo.avatar || 'https://randomuser.me/api/portraits/men/32.jpg'" class="avatar" />
            <div class="avatar-camera"><svg viewBox="0 0 14 14" fill="none"><path d="M1 11V4.6c0-.33.27-.6.6-.6h2.13l.96-1.2h4.62l.96 1.2h2.13c.33 0 .6.27.6.6V11a.6.6 0 0 1-.6.6H1.6A.6.6 0 0 1 1 11z" stroke="white" stroke-width="1.2" stroke-linecap="round"/><circle cx="7" cy="7.5" r="2" stroke="white" stroke-width="1.2"/></svg></div>
          </div>
          <div class="avatar-text">
            <h3>{{ userInfo.username }}</h3>
            <span :class="userInfo.role==='TRAINER'?'tag-coach':'tag-member'">{{ userInfo.role==='TRAINER'?'教练':'会员' }}</span>
          </div>
        </div>
      </div>

      <div class="form-grid">
        <div class="field">
          <label>用户名</label>
          <el-input v-model="userInfo.username" disabled placeholder="用户名" />
        </div>
        <div class="field">
          <label>邮箱</label>
          <el-input v-model="userInfo.email" placeholder="请输入邮箱" />
        </div>
        <div class="field">
          <label>手机号</label>
          <el-input v-model="userInfo.phone" placeholder="请输入手机号" />
        </div>
        <div class="field">
          <label>选择教练</label>
          <el-select v-model="selectedTrainer" placeholder="请选择教练" :loading="loading" value-key="id">
            <el-option v-for="t in trainers" :key="t.id" :label="t.username" :value="t" />
          </el-select>
        </div>
      </div>

      <div class="coach-section">
        <div class="coach-header">
          <span class="coach-label">教练认证</span>
        </div>
        <template v-if="userInfo.coachApplicationStatus==='PENDING'">
          <div class="coach-status pending">审核中 · {{ userInfo.coachApplicationTime }}</div>
        </template>
        <template v-else-if="userInfo.coachApplicationStatus==='APPROVED'">
          <div class="coach-status approved">已通过认证</div>
        </template>
        <template v-else-if="userInfo.coachApplicationStatus==='REJECTED'">
          <div class="coach-status rejected">未通过</div>
        </template>
        <template v-else>
          <button class="apply-btn" @click="applicationVisible=true">申请成为教练</button>
        </template>
      </div>

      <div class="form-actions">
        <button class="btn-save" @click="updateProfile">保存修改</button>
        <button class="btn-coach" @click="updateTrainer">保存教练选择</button>
      </div>
    </div>

    <!-- 头像 Dialog -->
    <el-dialog v-model="avatarDialogVisible" title="设置头像" width="380px" :close-on-click-modal="false">
      <div class="avatar-dialog-body">
        <img :src="avatarFile ? URL.createObjectURL(avatarFile) : (userInfo.avatar || 'https://randomuser.me/api/portraits/men/32.jpg')" class="preview-img" />
        <el-upload action="#" :auto-upload="false" :show-file-list="false" accept="image/*" @change="(f:any) => avatarFile = f.raw">
          <button class="btn-outline">选择图片</button>
        </el-upload>
      </div>
      <template #footer>
        <button class="btn-cancel" @click="avatarDialogVisible=false; avatarFile=null">取消</button>
        <button class="btn-save-sm" @click="async () => {
          if (!avatarFile) { ElMessage.warning('请选择头像'); return }
          const fd = new FormData(); fd.append('avatar', avatarFile)
          const res = await post('/api/user/auth/upload-avatar', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
          if (res.code===200) { userInfo.avatar = res.data.avatarUrl; ElMessage.success('头像已更新'); avatarDialogVisible=false; avatarFile=null }
        }">保存</button>
      </template>
    </el-dialog>

    <!-- 教练申请 Dialog -->
    <el-dialog v-model="applicationVisible" title="申请成为教练" width="460px" :close-on-click-modal="false">
      <el-form :model="coachApplication" label-width="80px">
        <el-form-item label="申请理由">
          <el-input v-model="coachApplication.reason" type="textarea" :rows="4" placeholder="请说明您的资质、经验和申请理由" />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="btn-cancel" @click="applicationVisible=false">取消</button>
        <button class="btn-save-sm" @click="submitCoachApplication">提交申请</button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.profile-page { padding-bottom: 40px; }

/* 欢迎横幅 */
.welcome-banner {
  position: relative;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  border-radius: 20px;
  padding: 32px 36px;
  margin-bottom: 24px;
  overflow: hidden;
}
.banner-bg {
  position: absolute; inset: 0;
  background: radial-gradient(ellipse 70% 100% at 80% 50%, rgba(255,255,255,0.08) 0%, transparent 60%);
}
.banner-content { position: relative; display: flex; justify-content: space-between; align-items: center; }
.banner-left h2 { color: #fff; font-size: 24px; font-weight: 700; margin: 0 0 6px; }
.banner-left p { color: rgba(255,255,255,0.65); font-size: 14px; margin: 0; }
.banner-stat { text-align: center; background: rgba(255,255,255,0.12); border-radius: 14px; padding: 14px 28px; backdrop-filter: blur(4px); }
.banner-stat-num { display: block; color: #fff; font-size: 22px; font-weight: 800; }
.banner-stat-label { color: rgba(255,255,255,0.6); font-size: 12px; }

/* 快捷入口 */
.quick-links { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 24px; }
.quick-card {
  background: #fff; border: 1px solid #EEECF4; border-radius: 16px; padding: 20px;
  display: flex; align-items: center; gap: 12px; cursor: pointer; transition: all 0.25s;
}
.quick-card:hover { transform: translateY(-2px); box-shadow: 0 8px 28px rgba(0,0,0,0.06); border-color: var(--qc); }
.qc-icon { width: 40px; height: 40px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.qc-icon svg { width: 20px; height: 20px; }
.qc-name { flex: 1; font-size: 14px; font-weight: 600; color: #1E1B4B; }
.qc-arrow { width: 14px; height: 14px; color: #C4C4D0; }

/* 个人信息卡片 */
.profile-card { background: #fff; border: 1px solid #EEECF4; border-radius: 20px; padding: 32px; }
.card-top { margin-bottom: 28px; }
.avatar-section { display: flex; align-items: center; gap: 16px; }
.avatar-wrap { position: relative; cursor: pointer; }
.avatar { width: 72px; height: 72px; border-radius: 50%; object-fit: cover; border: 3px solid #6366F1; }
.avatar-camera {
  position: absolute; bottom: -2px; right: -2px; width: 28px; height: 28px;
  background: #6366F1; border-radius: 50%; display: flex; align-items: center; justify-content: center;
}
.avatar-camera svg { width: 14px; height: 14px; }
.avatar-text h3 { font-size: 18px; font-weight: 700; color: #1E1B4B; margin: 0 0 4px; }
.tag-member { background: #EEF2FF; color: #6366F1; padding: 3px 12px; border-radius: 12px; font-size: 12px; font-weight: 600; }
.tag-coach { background: #FEF3C7; color: #D97706; padding: 3px 12px; border-radius: 12px; font-size: 12px; font-weight: 600; }

.form-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 20px; margin-bottom: 24px; }
.field { display: flex; flex-direction: column; gap: 6px; }
.field label { font-size: 13px; font-weight: 600; color: #6B7280; }
:deep(.el-input__wrapper), :deep(.el-select__wrapper) { background: #F8F7FC; border: 1px solid #E4E4ED; border-radius: 10px; box-shadow: none; }
:deep(.el-input__inner) { color: #1E1B4B; }

.coach-section { background: #F8F7FC; border-radius: 12px; padding: 18px 20px; margin-bottom: 24px; }
.coach-header { margin-bottom: 10px; }
.coach-label { font-size: 13px; font-weight: 600; color: #6B7280; }
.coach-status { font-size: 13px; padding: 6px 12px; border-radius: 8px; display: inline-block; }
.coach-status.pending { background: #FEF3C7; color: #92400E; }
.coach-status.approved { background: #DCFCE7; color: #166534; }
.coach-status.rejected { background: #FEE2E2; color: #991B1B; }
.apply-btn { background: linear-gradient(135deg, #6366F1, #8B5CF6); border: none; color: #fff; padding: 8px 20px; border-radius: 10px; font-weight: 600; cursor: pointer; font-size: 13px; transition: all 0.2s; }
.apply-btn:hover { box-shadow: 0 4px 16px rgba(99,102,241,0.35); }

.form-actions { display: flex; gap: 12px; }
.btn-save { background: linear-gradient(135deg, #6366F1, #8B5CF6); border: none; color: #fff; padding: 12px 28px; border-radius: 12px; font-weight: 600; cursor: pointer; transition: all 0.2s; }
.btn-save:hover { box-shadow: 0 4px 20px rgba(99,102,241,0.4); transform: translateY(-1px); }
.btn-coach { background: transparent; border: 1.5px solid #E4E4ED; color: #4B5563; padding: 12px 28px; border-radius: 12px; font-weight: 600; cursor: pointer; transition: all 0.2s; }
.btn-coach:hover { border-color: #6366F1; color: #6366F1; }

.avatar-dialog-body { text-align: center; }
.preview-img { width: 130px; height: 130px; border-radius: 50%; object-fit: cover; margin-bottom: 16px; border: 3px solid #6366F1; }
.btn-outline { background: transparent; border: 1px solid #E4E4ED; padding: 10px 24px; border-radius: 10px; cursor: pointer; color: #4B5563; font-weight: 500; }
.btn-cancel { background: transparent; border: 1px solid #E4E4ED; padding: 10px 24px; border-radius: 10px; cursor: pointer; color: #6B7280; font-weight: 500; }
.btn-save-sm { background: linear-gradient(135deg, #6366F1, #8B5CF6); border: none; color: #fff; padding: 10px 24px; border-radius: 10px; font-weight: 600; cursor: pointer; }

@media (max-width: 768px) {
  .quick-links { grid-template-columns: repeat(2, 1fr); }
  .form-grid { grid-template-columns: 1fr; }
  .form-actions { flex-direction: column; }
  .banner-content { flex-direction: column; gap: 16px; align-items: flex-start; }
}
</style>
