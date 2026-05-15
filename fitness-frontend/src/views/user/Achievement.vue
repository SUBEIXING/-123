<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '../../utils/axios'
import { useUserStore } from '../../store'

const userStore = useUserStore()
const allAchievements = ref<any[]>([])
const userAchievements = ref<any[]>([])
const loading = ref(false)
const initLoading = ref(false)

const loadAchievements = async () => {
  try {
    loading.value = true
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    const [allRes, userRes] = await Promise.all([
      get('/api/achievement'),
      get(`/api/achievement/user/${userId}`)
    ])
    
    allAchievements.value = allRes.data || allRes || []
    userAchievements.value = userRes.data || userRes || []
  } catch (error: any) {
    console.error('获取成就失败:', error)
  } finally {
    loading.value = false
  }
}

const initAchievements = async () => {
  try {
    initLoading.value = true
    // 创建50个不同的成就
    const defaultAchievements = [
      // 训练成就
      {
        achievementName: '初出茅庐',
        description: '完成第一次训练',
        type: 'training',
        condition: '>=1',
        icon: '🏋️'
      },
      {
        achievementName: '训练新手',
        description: '完成5次训练',
        type: 'training',
        condition: '>=5',
        icon: '🏋️‍♂️'
      },
      {
        achievementName: '训练达人',
        description: '完成10次训练',
        type: 'training',
        condition: '>=10',
        icon: '💪'
      },
      {
        achievementName: '训练专家',
        description: '完成20次训练',
        type: 'training',
        condition: '>=20',
        icon: '🔥'
      },
      {
        achievementName: '训练大师',
        description: '完成50次训练',
        type: 'training',
        condition: '>=50',
        icon: '👑'
      },
      {
        achievementName: '训练王者',
        description: '完成100次训练',
        type: 'training',
        condition: '>=100',
        icon: '🏆'
      },
      {
        achievementName: '力量新手',
        description: '完成5次力量训练',
        type: 'training',
        condition: '>=5',
        icon: '🏋️‍♀️'
      },
      {
        achievementName: '力量达人',
        description: '完成20次力量训练',
        type: 'training',
        condition: '>=20',
        icon: '💪‍♂️'
      },
      {
        achievementName: '耐力新手',
        description: '完成5次耐力训练',
        type: 'training',
        condition: '>=5',
        icon: '🏃'
      },
      {
        achievementName: '耐力达人',
        description: '完成20次耐力训练',
        type: 'training',
        condition: '>=20',
        icon: '🏃‍♀️'
      },
      {
        achievementName: '柔韧性新手',
        description: '完成5次柔韧性训练',
        type: 'training',
        condition: '>=5',
        icon: '🧘'
      },
      {
        achievementName: '柔韧性达人',
        description: '完成20次柔韧性训练',
        type: 'training',
        condition: '>=20',
        icon: '🧘‍♀️'
      },
      {
        achievementName: '平衡新手',
        description: '完成5次平衡训练',
        type: 'training',
        condition: '>=5',
        icon: '🤸'
      },
      {
        achievementName: '平衡达人',
        description: '完成20次平衡训练',
        type: 'training',
        condition: '>=20',
        icon: '🤸‍♀️'
      },
      {
        achievementName: '敏捷新手',
        description: '完成5次敏捷训练',
        type: 'training',
        condition: '>=5',
        icon: '⚡'
      },
      {
        achievementName: '敏捷达人',
        description: '完成20次敏捷训练',
        type: 'training',
        condition: '>=20',
        icon: '💨'
      },
      
      // 营养成就
      {
        achievementName: '营养新手',
        description: '记录5次饮食',
        type: 'nutrition',
        condition: '>=5',
        icon: '🥗'
      },
      {
        achievementName: '营养达人',
        description: '记录10次饮食',
        type: 'nutrition',
        condition: '>=10',
        icon: '🥙'
      },
      {
        achievementName: '营养专家',
        description: '记录20次饮食',
        type: 'nutrition',
        condition: '>=20',
        icon: '🥪'
      },
      {
        achievementName: '营养大师',
        description: '记录50次饮食',
        type: 'nutrition',
        condition: '>=50',
        icon: '🍱'
      },
      {
        achievementName: '营养王者',
        description: '记录100次饮食',
        type: 'nutrition',
        condition: '>=100',
        icon: '🍽️'
      },
      {
        achievementName: '蛋白质摄入达人',
        description: '连续5天蛋白质摄入达标',
        type: 'nutrition',
        condition: '>=5',
        icon: '🥩'
      },
      {
        achievementName: '碳水摄入达人',
        description: '连续5天碳水摄入达标',
        type: 'nutrition',
        condition: '>=5',
        icon: '🍞'
      },
      {
        achievementName: '脂肪摄入达人',
        description: '连续5天脂肪摄入达标',
        type: 'nutrition',
        condition: '>=5',
        icon: '🥑'
      },
      {
        achievementName: '维生素摄入达人',
        description: '连续5天维生素摄入达标',
        type: 'nutrition',
        condition: '>=5',
        icon: '🥦'
      },
      {
        achievementName: '矿物质摄入达人',
        description: '连续5天矿物质摄入达标',
        type: 'nutrition',
        condition: '>=5',
        icon: '🥜'
      },
      {
        achievementName: '水分摄入达人',
        description: '连续5天水分摄入达标',
        type: 'nutrition',
        condition: '>=5',
        icon: '💧'
      },
      
      // 连续打卡成就
      {
        achievementName: '坚持1天',
        description: '连续训练1天',
        type: 'streak',
        condition: '>=1',
        icon: '🔥'
      },
      {
        achievementName: '坚持3天',
        description: '连续训练3天',
        type: 'streak',
        condition: '>=3',
        icon: '🔥🔥'
      },
      {
        achievementName: '坚持7天',
        description: '连续训练7天',
        type: 'streak',
        condition: '>=7',
        icon: '🔥🔥🔥'
      },
      {
        achievementName: '坚持14天',
        description: '连续训练14天',
        type: 'streak',
        condition: '>=14',
        icon: '🌟'
      },
      {
        achievementName: '坚持30天',
        description: '连续训练30天',
        type: 'streak',
        condition: '>=30',
        icon: '🌟🌟'
      },
      {
        achievementName: '坚持60天',
        description: '连续训练60天',
        type: 'streak',
        condition: '>=60',
        icon: '🌟🌟🌟'
      },
      {
        achievementName: '坚持90天',
        description: '连续训练90天',
        type: 'streak',
        condition: '>=90',
        icon: '⭐'
      },
      {
        achievementName: '坚持180天',
        description: '连续训练180天',
        type: 'streak',
        condition: '>=180',
        icon: '⭐⭐'
      },
      {
        achievementName: '坚持365天',
        description: '连续训练365天',
        type: 'streak',
        condition: '>=365',
        icon: '⭐⭐⭐'
      },
      
      // 其他成就
      {
        achievementName: '健身初学者',
        description: '完成10个不同的训练动作',
        type: 'training',
        condition: '>=10',
        icon: '🏋️'
      },
      {
        achievementName: '健身爱好者',
        description: '完成20个不同的训练动作',
        type: 'training',
        condition: '>=20',
        icon: '💪'
      },
      {
        achievementName: '健身狂热者',
        description: '完成50个不同的训练动作',
        type: 'training',
        condition: '>=50',
        icon: '🔥'
      },
      {
        achievementName: '健身专家',
        description: '完成100个不同的训练动作',
        type: 'training',
        condition: '>=100',
        icon: '👑'
      },
      {
        achievementName: '营养初学者',
        description: '尝试10种不同的食物',
        type: 'nutrition',
        condition: '>=10',
        icon: '🥗'
      },
      {
        achievementName: '营养爱好者',
        description: '尝试20种不同的食物',
        type: 'nutrition',
        condition: '>=20',
        icon: '🍎'
      },
      {
        achievementName: '营养专家',
        description: '尝试50种不同的食物',
        type: 'nutrition',
        condition: '>=50',
        icon: '🥑'
      },
      {
        achievementName: '营养大师',
        description: '尝试100种不同的食物',
        type: 'nutrition',
        condition: '>=100',
        icon: '🍽️'
      },
      {
        achievementName: '打卡初学者',
        description: '累计打卡10天',
        type: 'streak',
        condition: '>=10',
        icon: '📅'
      },
      {
        achievementName: '打卡爱好者',
        description: '累计打卡30天',
        type: 'streak',
        condition: '>=30',
        icon: '📅📅'
      },
      {
        achievementName: '打卡专家',
        description: '累计打卡60天',
        type: 'streak',
        condition: '>=60',
        icon: '📅📅📅'
      },
      {
        achievementName: '打卡大师',
        description: '累计打卡100天',
        type: 'streak',
        condition: '>=100',
        icon: '📅📅📅📅'
      },
      {
        achievementName: '打卡王者',
        description: '累计打卡365天',
        type: 'streak',
        condition: '>=365',
        icon: '📅📅📅📅📅'
      }
    ]
    
    for (const achievement of defaultAchievements) {
      await post('/api/achievement', achievement)
    }
    
    ElMessage.success('成就初始化成功')
    await loadAchievements()
  } catch (error: any) {
    ElMessage.error('初始化成就失败: ' + (error.message || '未知错误'))
  } finally {
    initLoading.value = false
  }
}

const checkAchievements = async () => {
  try {
    loading.value = true
    const userId = userStore.userInfo?.id || userStore.userInfo?.userId || localStorage.getItem('userId') || 1
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    // 模拟检查训练成就
    await post(`/api/achievement/check-and-unlock/${userId}?type=training&value=5`)
    // 模拟检查连续打卡成就
    await post(`/api/achievement/check-and-unlock/${userId}?type=streak&value=3`)
    // 模拟检查营养成就
    await post(`/api/achievement/check-and-unlock/${userId}?type=nutrition&value=8`)
    
    ElMessage.success('成就检查完成')
    await loadAchievements()
  } catch (error: any) {
    ElMessage.error('检查成就失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const isUnlocked = (achievementId: number) => {
  return userAchievements.value.some(
    (ua: any) => ua.achievementId === achievementId
  )
}

const getUnlockTime = (achievementId: number) => {
  const userAchievement = userAchievements.value.find(
    (ua: any) => ua.achievementId === achievementId
  )
  return userAchievement?.unlockTime || ''
}

const getAchievementIcon = (achievement: any) => {
  const icons: Record<string, string> = {
    'training': '🏋️',
    'nutrition': '🥗',
    'streak': '🔥'
  }
  return icons[achievement.type] || '🏆'
}

const getAchievementTypeName = (type: string) => {
  const types: Record<string, string> = {
    'training': '训练成就',
    'nutrition': '营养成就',
    'streak': '连续打卡'
  }
  return types[type] || '成就'
}

// 计算属性：排序成就列表（已解锁的排在前面）
const sortedAchievements = computed(() => {
  return [...allAchievements.value].sort((a, b) => {
    const aUnlocked = isUnlocked(a.id)
    const bUnlocked = isUnlocked(b.id)
    
    // 已解锁的排在前面
    if (aUnlocked && !bUnlocked) return -1
    if (!aUnlocked && bUnlocked) return 1
    
    // 已解锁的按解锁时间排序（最新的在前）
    if (aUnlocked && bUnlocked) {
      const aTime = new Date(getUnlockTime(a.id)).getTime()
      const bTime = new Date(getUnlockTime(b.id)).getTime()
      return bTime - aTime
    }
    
    // 未解锁的按ID排序
    return a.id - b.id
  })
})

// 筛选相关状态
const activeFilter = ref('all')
const hoveredAchievement = ref<number | null>(null)

// 计算属性：筛选后的成就列表
const filteredAchievements = computed(() => {
  if (activeFilter.value === 'all') return sortedAchievements.value
  if (activeFilter.value === 'unlocked') return sortedAchievements.value.filter(a => isUnlocked(a.id))
  return sortedAchievements.value.filter(a => !isUnlocked(a.id))
})

// 格式化日期
const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

onMounted(async () => {
  await loadAchievements()
  // 如果没有成就数据，自动初始化成就
  if (allAchievements.value.length === 0) {
    await initAchievements()
  }
})
</script>

<template>
  <div class="achievement-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2 class="page-title">成就中心</h2>
      <div class="header-actions">
        <el-button class="action-btn init-btn" @click="initAchievements" :loading="initLoading">
          <el-icon><Refresh /></el-icon>
          初始化成就
        </el-button>
        <el-button class="action-btn check-btn" @click="checkAchievements" :loading="loading">
          <el-icon><Trophy /></el-icon>
          检查成就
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
        <div class="stat-card unlocked-card">
          <div class="stat-icon">🏆</div>
          <div class="stat-value">{{ userAchievements.length }}</div>
          <div class="stat-label">已解锁成就</div>
          <div class="stat-bar">
            <div 
              class="stat-fill" 
              :style="{ width: (allAchievements.length > 0 ? (userAchievements.length / allAchievements.length) * 100 : 0) + '%' }"
            ></div>
          </div>
        </div>
        
        <div class="stat-card total-card">
          <div class="stat-icon">📊</div>
          <div class="stat-value">{{ allAchievements.length }}</div>
          <div class="stat-label">总成就数</div>
          <div class="stat-tags">
            <span class="tag">训练</span>
            <span class="tag">营养</span>
            <span class="tag">打卡</span>
          </div>
        </div>
        
        <div class="stat-card locked-card">
          <div class="stat-icon">🔒</div>
          <div class="stat-value">{{ allAchievements.length - userAchievements.length }}</div>
          <div class="stat-label">未解锁成就</div>
          <div class="unlock-tip">继续努力解锁更多！</div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-if="allAchievements.length === 0" class="empty-state">
        <div class="empty-icon-wrapper">
          <el-icon class="empty-icon">🏅</el-icon>
        </div>
        <p>暂无成就数据</p>
        <el-button class="empty-btn" @click="initAchievements">
          初始化成就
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
              :class="{ active: activeFilter === 'unlocked' }"
              @click="activeFilter = 'unlocked'"
            >
              已解锁
            </button>
            <button 
              class="filter-tab" 
              :class="{ active: activeFilter === 'locked' }"
              @click="activeFilter = 'locked'"
            >
              未解锁
            </button>
          </div>
        </div>
        
        <div class="achievements-grid">
          <div 
            v-for="achievement in filteredAchievements" 
            :key="achievement.id" 
            class="achievement-card"
            :class="{ 'unlocked': isUnlocked(achievement.id), 'locked': !isUnlocked(achievement.id) }"
            @mouseenter="hoveredAchievement = achievement.id"
            @mouseleave="hoveredAchievement = null"
          >
            <div class="achievement-icon-wrapper">
              <div class="achievement-icon">
                {{ achievement.icon || getAchievementIcon(achievement) }}
              </div>
              <div v-if="isUnlocked(achievement.id)" class="unlocked-badge">
                <el-icon><Check /></el-icon>
              </div>
            </div>
            
            <div class="achievement-info">
              <h4 class="achievement-name">{{ achievement.achievementName }}</h4>
              <p class="achievement-description">{{ achievement.description }}</p>
              <div class="achievement-meta">
                <span class="type-tag">{{ getAchievementTypeName(achievement.type) }}</span>
                <span class="condition-tag">{{ achievement.condition }}</span>
              </div>
              <div v-if="isUnlocked(achievement.id)" class="unlock-date">
                获得于 {{ formatDate(getUnlockTime(achievement.id)) }}
              </div>
            </div>
            
            <div v-if="hoveredAchievement === achievement.id && !isUnlocked(achievement.id)" class="unlock-hint">
              <el-icon><Lightbulb /></el-icon>
              <span>完成条件即可解锁</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.achievement-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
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
  color: #ffffff;
  margin: 0;
  text-shadow: 0 2px 10px rgba(255, 107, 53, 0.3);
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

.init-btn {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.init-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.check-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(255, 107, 53, 0.3);
}

.check-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4);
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
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 24px;
  text-align: center;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
}

.unlocked-card {
  border-color: rgba(103, 194, 58, 0.3);
}

.unlocked-card .stat-icon {
  color: #67c23a;
}

.unlocked-card .stat-value {
  color: #67c23a;
}

.total-card {
  border-color: rgba(255, 107, 53, 0.3);
}

.total-card .stat-icon {
  color: #ff6b35;
}

.total-card .stat-value {
  color: #ff6b35;
}

.locked-card {
  border-color: rgba(144, 147, 153, 0.3);
}

.locked-card .stat-icon {
  color: #909399;
}

.locked-card .stat-value {
  color: #909399;
}

.stat-icon {
  font-size: 32px;
  margin-bottom: 12px;
}

.stat-value {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 16px;
}

.stat-bar {
  height: 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  overflow: hidden;
}

.stat-fill {
  height: 100%;
  background: linear-gradient(90deg, #67c23a 0%, #85ce61 100%);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.stat-tags {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.tag {
  padding: 4px 12px;
  background: rgba(255, 107, 53, 0.2);
  color: #ff6b35;
  border-radius: 20px;
  font-size: 12px;
}

.unlock-tip {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin-top: 8px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon-wrapper {
  width: 80px;
  height: 80px;
  background: rgba(255, 107, 53, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  border: 2px solid rgba(255, 107, 53, 0.3);
}

.empty-icon {
  font-size: 40px;
}

.empty-state p {
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 20px;
}

.empty-btn {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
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
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.filter-tabs {
  display: flex;
  gap: 10px;
}

.filter-tab {
  padding: 8px 20px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter-tab:hover {
  background: rgba(255, 255, 255, 0.15);
}

.filter-tab.active {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 100%);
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
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px;
  transition: all 0.3s ease;
  overflow: hidden;
}

.achievement-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
}

.achievement-card.unlocked {
  border-color: rgba(103, 194, 58, 0.4);
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.1) 0%, rgba(255, 255, 255, 0.05) 100%);
}

.achievement-card.locked {
  opacity: 0.7;
}

.achievement-card.locked .achievement-icon {
  filter: grayscale(1);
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

.unlocked-badge {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
  box-shadow: 0 4px 10px rgba(103, 194, 58, 0.4);
}

.achievement-info {
  position: relative;
  z-index: 1;
}

.achievement-name {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 8px 0;
}

.achievement-description {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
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
  background: rgba(255, 107, 53, 0.2);
  color: #ff6b35;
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

.unlock-date {
  font-size: 12px;
  color: #67c23a;
}

.unlock-hint {
  position: absolute;
  bottom: 20px;
  left: 20px;
  right: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: rgba(250, 173, 20, 0.2);
  border-radius: 10px;
  color: #faad14;
  font-size: 13px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .achievements-grid {
    grid-template-columns: 1fr;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
}
</style>
