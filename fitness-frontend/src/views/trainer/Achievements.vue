<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Trophy, Check, Edit, Delete, Plus } from '@element-plus/icons-vue'
import { get, post, put, del } from '../../utils/axios'

const achievements = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const editMode = ref(false)
const currentAchievement = ref({
  id: null,
  achievementName: '',
  description: '',
  type: 'training',
  condition: '',
  icon: '🏆'
})

const loadAchievements = async () => {
  try {
    loading.value = true
    const response = await get('/api/achievement')
    achievements.value = response.data || response || []
  } catch (error: any) {
    console.error('获取成就失败:', error)
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => {
  editMode.value = false
  currentAchievement.value = {
    id: null,
    achievementName: '',
    description: '',
    type: 'training',
    condition: '',
    icon: '🏆'
  }
  dialogVisible.value = true
}

const openEditDialog = (achievement: any) => {
  editMode.value = true
  currentAchievement.value = { ...achievement }
  dialogVisible.value = true
}

const saveAchievement = async () => {
  if (!currentAchievement.value.achievementName || !currentAchievement.value.description || !currentAchievement.value.condition) {
    ElMessage.warning('请填写完整的成就信息')
    return
  }

  try {
    if (editMode.value) {
      await put(`/api/achievement/${currentAchievement.value.id}`, currentAchievement.value)
      ElMessage.success('成就更新成功')
    } else {
      await post('/api/achievement', currentAchievement.value)
      ElMessage.success('成就发布成功')
    }
    dialogVisible.value = false
    await loadAchievements()
  } catch (error: any) {
    ElMessage.error('保存成就失败: ' + (error.message || '未知错误'))
  }
}

const deleteAchievement = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这个成就吗？', '删除成就', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await del(`/api/achievement/${id}`)
    ElMessage.success('成就删除成功')
    await loadAchievements()
  } catch (error: any) {
    if (error.message !== 'cancel') {
      ElMessage.error('删除成就失败: ' + (error.message || '未知错误'))
    }
  }
}

const getAchievementIcon = (achievement: any) => {
  return achievement.icon || '🏆'
}

const getAchievementTypeName = (type: string) => {
  const types: Record<string, string> = {
    'training': '训练成就',
    'nutrition': '营养成就',
    'streak': '连续打卡',
    'coach': '教练成就',
    'student': '学员成就'
  }
  return types[type] || '成就'
}

const getTypeCount = (type: string) => {
  return achievements.value.filter(a => a.type === type).length
}

const initCoachAchievements = async () => {
  try {
    loading.value = true
    const coachAchievements = [
      { achievementName: '新手上路', description: '成功注册为教练', type: 'coach', condition: '>=1', icon: '👨‍🏫' },
      { achievementName: '学员招募', description: '招募第一个学员', type: 'coach', condition: '>=1', icon: '👨‍🎓' },
      { achievementName: '学员管理', description: '管理5个学员', type: 'coach', condition: '>=5', icon: '👥' },
      { achievementName: '学员培养', description: '管理10个学员', type: 'coach', condition: '>=10', icon: '👪' },
      { achievementName: '学员专家', description: '管理20个学员', type: 'coach', condition: '>=20', icon: '👨‍💼' },
      { achievementName: '学员大师', description: '管理50个学员', type: 'coach', condition: '>=50', icon: '👑' },
      { achievementName: '计划创建', description: '创建第一个训练计划', type: 'coach', condition: '>=1', icon: '📋' },
      { achievementName: '计划管理', description: '创建5个训练计划', type: 'coach', condition: '>=5', icon: '📅' },
      { achievementName: '计划专家', description: '创建10个训练计划', type: 'coach', condition: '>=10', icon: '📊' },
      { achievementName: '计划大师', description: '创建20个训练计划', type: 'coach', condition: '>=20', icon: '📈' },
      { achievementName: '指导新手', description: '提供第一次在线指导', type: 'coach', condition: '>=1', icon: '💬' },
      { achievementName: '指导达人', description: '提供5次在线指导', type: 'coach', condition: '>=5', icon: '🔊' },
      { achievementName: '指导专家', description: '提供10次在线指导', type: 'coach', condition: '>=10', icon: '🎤' },
      { achievementName: '指导大师', description: '提供20次在线指导', type: 'coach', condition: '>=20', icon: '🎯' },
      { achievementName: '记录查看', description: '查看第一次训练记录', type: 'coach', condition: '>=1', icon: '📖' },
      { achievementName: '记录管理', description: '查看5次训练记录', type: 'coach', condition: '>=5', icon: '📚' },
      { achievementName: '记录专家', description: '查看10次训练记录', type: 'coach', condition: '>=10', icon: '📓' },
      { achievementName: '记录大师', description: '查看20次训练记录', type: 'coach', condition: '>=20', icon: '📔' },
      { achievementName: '评价新手', description: '收到第一个学员评价', type: 'coach', condition: '>=1', icon: '⭐' },
      { achievementName: '评价达人', description: '收到5个学员评价', type: 'coach', condition: '>=5', icon: '⭐⭐' },
      { achievementName: '评价专家', description: '收到10个学员评价', type: 'coach', condition: '>=10', icon: '⭐⭐⭐' },
      { achievementName: '评价大师', description: '收到20个学员评价', type: 'coach', condition: '>=20', icon: '⭐⭐⭐⭐' },
      { achievementName: '好评新手', description: '收到第一个好评', type: 'coach', condition: '>=1', icon: '👍' },
      { achievementName: '好评达人', description: '收到5个好评', type: 'coach', condition: '>=5', icon: '👍👍' },
      { achievementName: '好评专家', description: '收到10个好评', type: 'coach', condition: '>=10', icon: '👍👍👍' },
      { achievementName: '好评大师', description: '收到20个好评', type: 'coach', condition: '>=20', icon: '👍👍👍👍' },
      { achievementName: '打卡新手', description: '连续打卡1天', type: 'streak', condition: '>=1', icon: '🔥' },
      { achievementName: '打卡达人', description: '连续打卡3天', type: 'streak', condition: '>=3', icon: '🔥🔥' },
      { achievementName: '打卡专家', description: '连续打卡7天', type: 'streak', condition: '>=7', icon: '🔥🔥🔥' },
      { achievementName: '打卡大师', description: '连续打卡14天', type: 'streak', condition: '>=14', icon: '🔥🔥🔥🔥' },
      { achievementName: '打卡王者', description: '连续打卡30天', type: 'streak', condition: '>=30', icon: '🔥🔥🔥🔥🔥' },
      { achievementName: '训练指导', description: '指导学员完成1次训练', type: 'coach', condition: '>=1', icon: '🏋️' },
      { achievementName: '训练管理', description: '指导学员完成5次训练', type: 'coach', condition: '>=5', icon: '🏋️‍♂️' },
      { achievementName: '训练专家', description: '指导学员完成10次训练', type: 'coach', condition: '>=10', icon: '💪' },
      { achievementName: '训练大师', description: '指导学员完成20次训练', type: 'coach', condition: '>=20', icon: '💪‍♂️' },
      { achievementName: '营养指导', description: '提供第一次营养建议', type: 'coach', condition: '>=1', icon: '🥗' },
      { achievementName: '营养管理', description: '提供5次营养建议', type: 'coach', condition: '>=5', icon: '🥙' },
      { achievementName: '营养专家', description: '提供10次营养建议', type: 'coach', condition: '>=10', icon: '🥪' },
      { achievementName: '营养大师', description: '提供20次营养建议', type: 'coach', condition: '>=20', icon: '🍱' },
      { achievementName: '目标设定', description: '帮助学员设定第一个健身目标', type: 'coach', condition: '>=1', icon: '🎯' },
      { achievementName: '目标管理', description: '帮助学员设定5个健身目标', type: 'coach', condition: '>=5', icon: '🎯🎯' },
      { achievementName: '目标专家', description: '帮助学员设定10个健身目标', type: 'coach', condition: '>=10', icon: '🎯🎯🎯' },
      { achievementName: '目标大师', description: '帮助学员设定20个健身目标', type: 'coach', condition: '>=20', icon: '🎯🎯🎯🎯' },
      { achievementName: '进度跟踪', description: '跟踪学员第一次训练进度', type: 'coach', condition: '>=1', icon: '📈' },
      { achievementName: '进度管理', description: '跟踪学员5次训练进度', type: 'coach', condition: '>=5', icon: '📊' },
      { achievementName: '进度专家', description: '跟踪学员10次训练进度', type: 'coach', condition: '>=10', icon: '📉' },
      { achievementName: '进度大师', description: '跟踪学员20次训练进度', type: 'coach', condition: '>=20', icon: '📋' },
      { achievementName: '教练新手', description: '成为教练1个月', type: 'coach', condition: '>=1', icon: '👨‍🏫' },
      { achievementName: '教练达人', description: '成为教练3个月', type: 'coach', condition: '>=3', icon: '👨‍🏫👨‍🏫' },
      { achievementName: '教练专家', description: '成为教练6个月', type: 'coach', condition: '>=6', icon: '👨‍🏫👨‍🏫👨‍🏫' },
      { achievementName: '教练大师', description: '成为教练12个月', type: 'coach', condition: '>=12', icon: '👨‍🏫👨‍🏫👨‍🏫👨‍🏫' }
    ]
    
    for (const achievement of coachAchievements) {
      await post('/api/achievement', achievement)
    }
    
    ElMessage.success('教练成就初始化成功')
    await loadAchievements()
  } catch (error: any) {
    ElMessage.error('初始化教练成就失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 筛选
const activeFilter = ref('all')
const hoveredAchievement = ref<number | null>(null)

const filteredAchievements = computed(() => {
  if (activeFilter.value === 'all') return achievements.value
  return achievements.value.filter(a => a.type === activeFilter.value)
})

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadAchievements()
})
</script>

<template>
  <div class="achievement-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2 class="page-title">成就管理</h2>
      <div class="header-actions">
        <el-button class="action-btn coach-btn" @click="initCoachAchievements" :loading="loading">
          <el-icon><Refresh /></el-icon>
          初始化教练成就
        </el-button>
        <el-button class="action-btn add-btn" @click="openAddDialog">
          <el-icon><Plus /></el-icon>
          发布成就
        </el-button>
      </div>
    </div>
    
    <!-- 骨架屏 -->
    <div v-if="loading" class="skeleton-container">
      <div class="stats-skeleton">
        <div class="stat-skeleton"></div>
        <div class="stat-skeleton"></div>
        <div class="stat-skeleton"></div>
      </div>
      <div class="grid-skeleton">
        <div v-for="i in 6" :key="i" class="item-skeleton"></div>
      </div>
    </div>
    
    <!-- 主内容 -->
    <div v-else class="achievement-content">
      <!-- 统计卡片 -->
      <div class="stats-grid">
        <div class="stat-card total-card">
          <div class="stat-icon">📊</div>
          <div class="stat-value">{{ achievements.length }}</div>
          <div class="stat-label">总成就数</div>
          <div class="stat-tags">
            <span class="tag">训练 {{ getTypeCount('training') }}</span>
            <span class="tag">营养 {{ getTypeCount('nutrition') }}</span>
            <span class="tag">打卡 {{ getTypeCount('streak') }}</span>
          </div>
        </div>
        
        <div class="stat-card coach-stat-card">
          <div class="stat-icon">👨‍🏫</div>
          <div class="stat-value">{{ getTypeCount('coach') }}</div>
          <div class="stat-label">教练成就</div>
          <div class="stat-bar">
            <div 
              class="stat-fill coach-fill" 
              :style="{ width: achievements.length > 0 ? (getTypeCount('coach') / achievements.length) * 100 + '%' : '0%' }"
            ></div>
          </div>
        </div>
        
        <div class="stat-card student-stat-card">
          <div class="stat-icon">👨‍🎓</div>
          <div class="stat-value">{{ getTypeCount('student') }}</div>
          <div class="stat-label">学员成就</div>
          <div class="stat-bar">
            <div 
              class="stat-fill student-fill" 
              :style="{ width: achievements.length > 0 ? (getTypeCount('student') / achievements.length) * 100 + '%' : '0%' }"
            ></div>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-if="achievements.length === 0" class="empty-state">
        <div class="empty-icon-wrapper">
          <span class="empty-emoji">🏅</span>
        </div>
        <p>暂无成就数据</p>
        <el-button class="empty-btn" @click="openAddDialog">
          发布第一个成就
        </el-button>
      </div>
      
      <!-- 成就列表 -->
      <div v-else class="achievements-section">
        <div class="section-header">
          <h3>成就列表</h3>
          <div class="filter-tabs">
            <button 
              class="filter-tab" 
              :class="{ active: activeFilter === 'all' }"
              @click="activeFilter = 'all'"
            >
              全部
            </button>
            <button 
              class="filter-tab" 
              :class="{ active: activeFilter === 'training' }"
              @click="activeFilter = 'training'"
            >
              训练
            </button>
            <button 
              class="filter-tab" 
              :class="{ active: activeFilter === 'nutrition' }"
              @click="activeFilter = 'nutrition'"
            >
              营养
            </button>
            <button 
              class="filter-tab" 
              :class="{ active: activeFilter === 'streak' }"
              @click="activeFilter = 'streak'"
            >
              打卡
            </button>
            <button 
              class="filter-tab" 
              :class="{ active: activeFilter === 'coach' }"
              @click="activeFilter = 'coach'"
            >
              教练
            </button>
          </div>
        </div>
        
        <div class="achievements-grid">
          <div 
            v-for="achievement in filteredAchievements" 
            :key="achievement.id" 
            class="achievement-card"
            @mouseenter="hoveredAchievement = achievement.id"
            @mouseleave="hoveredAchievement = null"
          >
            <div class="achievement-icon-wrapper">
              <div class="achievement-icon">
                {{ achievement.icon || getAchievementIcon(achievement) }}
              </div>
            </div>
            
            <div class="achievement-info">
              <h4 class="achievement-name">{{ achievement.achievementName }}</h4>
              <p class="achievement-description">{{ achievement.description }}</p>
              <div class="achievement-meta">
                <span class="type-tag">{{ getAchievementTypeName(achievement.type) }}</span>
                <span class="condition-tag">{{ achievement.condition }}</span>
              </div>
            </div>
            
            <div v-if="hoveredAchievement === achievement.id" class="card-actions">
              <button class="card-btn edit-btn" @click.stop="openEditDialog(achievement)">
                <el-icon><Edit /></el-icon>
                编辑
              </button>
              <button class="card-btn delete-btn" @click.stop="deleteAchievement(achievement.id)">
                <el-icon><Delete /></el-icon>
                删除
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 编辑/新增弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editMode ? '编辑成就' : '发布成就'" width="600px">
      <el-form :model="currentAchievement" label-width="120px">
        <el-form-item label="成就名称">
          <el-input v-model="currentAchievement.achievementName" placeholder="请输入成就名称" />
        </el-form-item>
        
        <el-form-item label="描述">
          <el-input
            v-model="currentAchievement.description"
            type="textarea"
            :rows="3"
            placeholder="请输入成就描述"
          />
        </el-form-item>
        
        <el-form-item label="类型">
          <el-select v-model="currentAchievement.type" placeholder="请选择成就类型">
            <el-option label="训练成就" value="training" />
            <el-option label="营养成就" value="nutrition" />
            <el-option label="连续打卡" value="streak" />
            <el-option label="教练成就" value="coach" />
            <el-option label="学员成就" value="student" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="解锁条件">
          <el-input v-model="currentAchievement.condition" placeholder="例如: >=10" />
          <div class="condition-hint">条件格式: >=10, >5, <=20, <30, ==15, 或直接输入数字</div>
        </el-form-item>
        
        <el-form-item label="图标">
          <el-input v-model="currentAchievement.icon" placeholder="请输入图标" />
          <div class="icon-hint">可以使用 emoji 作为图标，例如: 🏆, 🏋️, 🥗, 🔥</div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAchievement">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.achievement-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #FFFFFF 0%, #F8F9FB 50%, #F0EEFF 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1A1A2E;
  margin: 0;
  text-shadow: 0 2px 10px rgba(124, 111, 247, 0.3);
}

.header-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  padding: 10px 20px;
  border-radius: 10px;
  font-weight: 600;
  transition: all 0.3s ease;
  border: none;
}

.coach-btn {
  background: rgba(0, 0, 0, 0.06);
  color: #1A1A2E;
  border: 1px solid rgba(124, 111, 247, 0.15);
}

.coach-btn:hover {
  background: rgba(124, 111, 247, 0.15);
}

.add-btn {
  background: linear-gradient(135deg, #7C6FF7 0%, #9B8FFF 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(124, 111, 247, 0.3);
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(124, 111, 247, 0.4);
}

/* 骨架屏 */
.skeleton-container {
  padding: 20px 0;
}

.stats-skeleton {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-skeleton {
  height: 160px;
  background: linear-gradient(90deg, rgba(255,255,255,0.05) 25%, rgba(255,255,255,0.1) 50%, rgba(255,255,255,0.05) 75%);
  background-size: 200% 100%;
  animation: skeleton 1.5s infinite;
  border-radius: 16px;
}

.grid-skeleton {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.item-skeleton {
  height: 140px;
  background: linear-gradient(90deg, rgba(255,255,255,0.05) 25%, rgba(255,255,255,0.1) 50%, rgba(255,255,255,0.05) 75%);
  background-size: 200% 100%;
  animation: skeleton 1.5s infinite;
  border-radius: 14px;
}

@keyframes skeleton {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: rgba(124, 111, 247, 0.05);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  padding: 24px;
  text-align: center;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.08);
}

.total-card {
  border-color: rgba(124, 111, 247, 0.3);
}

.coach-stat-card {
  border-color: rgba(64, 158, 255, 0.3);
}

.student-stat-card {
  border-color: rgba(103, 194, 58, 0.3);
}

.stat-icon {
  font-size: 32px;
  margin-bottom: 12px;
}

.stat-value {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 8px;
  color: #7C6FF7;
}

.coach-stat-card .stat-value {
  color: #409eff;
}

.student-stat-card .stat-value {
  color: #67c23a;
}

.stat-label {
  font-size: 14px;
  color: #8E8EA0;
  margin-bottom: 16px;
}

.stat-bar {
  height: 6px;
  background: rgba(0, 0, 0, 0.06);
  border-radius: 3px;
  overflow: hidden;
}

.stat-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.5s ease;
}

.coach-fill {
  background: linear-gradient(90deg, #409eff 0%, #66b1ff 100%);
}

.student-fill {
  background: linear-gradient(90deg, #67c23a 0%, #85ce61 100%);
}

.stat-tags {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.tag {
  padding: 4px 12px;
  background: rgba(124, 111, 247, 0.2);
  color: #7C6FF7;
  border-radius: 20px;
  font-size: 12px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon-wrapper {
  width: 80px;
  height: 80px;
  background: rgba(124, 111, 247, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  border: 2px solid rgba(124, 111, 247, 0.3);
}

.empty-emoji {
  font-size: 40px;
}

.empty-state p {
  color: #8E8EA0;
  margin-bottom: 20px;
}

.empty-btn {
  background: linear-gradient(135deg, #7C6FF7 0%, #9B8FFF 100%);
  border: none;
  color: white;
  padding: 12px 32px;
  border-radius: 25px;
  font-weight: 600;
}

/* 成就列表 */
.achievements-section {
  margin-top: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #1A1A2E;
  margin: 0;
}

.filter-tabs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-tab {
  padding: 8px 16px;
  background: rgba(124, 111, 247, 0.05);
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 20px;
  color: #5A6070;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter-tab:hover {
  background: rgba(124, 111, 247, 0.08);
}

.filter-tab.active {
  background: linear-gradient(135deg, #7C6FF7 0%, #9B8FFF 100%);
  border-color: transparent;
  color: white;
}

/* 成就卡片网格 */
.achievements-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.achievement-card {
  position: relative;
  background: rgba(124, 111, 247, 0.05);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  padding: 20px;
  transition: all 0.3s ease;
  overflow: hidden;
}

.achievement-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.08);
}

.achievement-icon-wrapper {
  position: relative;
  margin-bottom: 16px;
}

.achievement-icon {
  font-size: 48px;
  transition: transform 0.3s ease;
}

.achievement-card:hover .achievement-icon {
  transform: scale(1.1);
}

.achievement-info {
  position: relative;
  z-index: 1;
}

.achievement-name {
  font-size: 18px;
  font-weight: 600;
  color: #1A1A2E;
  margin: 0 0 8px 0;
}

.achievement-description {
  font-size: 14px;
  color: #5A6070;
  margin: 0 0 12px 0;
  line-height: 1.5;
}

.achievement-meta {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
}

.type-tag {
  padding: 4px 10px;
  background: rgba(124, 111, 247, 0.2);
  color: #7C6FF7;
  border-radius: 12px;
  font-size: 12px;
}

.condition-tag {
  padding: 4px 10px;
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
  border-radius: 12px;
  font-size: 12px;
}

/* 卡片悬停操作按钮 */
.card-actions {
  position: absolute;
  bottom: 20px;
  left: 20px;
  right: 20px;
  display: flex;
  gap: 10px;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.card-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px 14px;
  border: none;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: inherit;
}

.edit-btn {
  background: rgba(124, 111, 247, 0.15);
  color: #7C6FF7;
}

.edit-btn:hover {
  background: rgba(124, 111, 247, 0.3);
  transform: translateY(-1px);
}

.delete-btn {
  background: rgba(245, 108, 108, 0.15);
  color: #f56c6c;
}

.delete-btn:hover {
  background: rgba(245, 108, 108, 0.3);
  transform: translateY(-1px);
}

.condition-hint {
  margin-top: 5px;
  color: #909399;
  font-size: 12px;
}

.icon-hint {
  margin-top: 5px;
  color: #909399;
  font-size: 12px;
}

/* 响应式 */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .achievements-grid {
    grid-template-columns: 1fr;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
}
</style>
