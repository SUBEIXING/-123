<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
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
  const icons: Record<string, string> = {
    'training': '🏋️',
    'nutrition': '🥗',
    'streak': '🔥',
    'coach': '👨‍🏫',
    'student': '👨‍🎓'
  }
  return icons[achievement.type] || '🏆'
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

const initCoachAchievements = async () => {
  try {
    loading.value = true
    // 创建50个教练成就
    const coachAchievements = [
      // 教练成就
      {
        achievementName: '新手上路',
        description: '成功注册为教练',
        type: 'coach',
        condition: '>=1',
        icon: '👨‍🏫'
      },
      {
        achievementName: '学员招募',
        description: '招募第一个学员',
        type: 'coach',
        condition: '>=1',
        icon: '👨‍🎓'
      },
      {
        achievementName: '学员管理',
        description: '管理5个学员',
        type: 'coach',
        condition: '>=5',
        icon: '👥'
      },
      {
        achievementName: '学员培养',
        description: '管理10个学员',
        type: 'coach',
        condition: '>=10',
        icon: '👪'
      },
      {
        achievementName: '学员专家',
        description: '管理20个学员',
        type: 'coach',
        condition: '>=20',
        icon: '👨‍💼'
      },
      {
        achievementName: '学员大师',
        description: '管理50个学员',
        type: 'coach',
        condition: '>=50',
        icon: '👑'
      },
      {
        achievementName: '计划创建',
        description: '创建第一个训练计划',
        type: 'coach',
        condition: '>=1',
        icon: '📋'
      },
      {
        achievementName: '计划管理',
        description: '创建5个训练计划',
        type: 'coach',
        condition: '>=5',
        icon: '📅'
      },
      {
        achievementName: '计划专家',
        description: '创建10个训练计划',
        type: 'coach',
        condition: '>=10',
        icon: '📊'
      },
      {
        achievementName: '计划大师',
        description: '创建20个训练计划',
        type: 'coach',
        condition: '>=20',
        icon: '📈'
      },
      {
        achievementName: '指导新手',
        description: '提供第一次在线指导',
        type: 'coach',
        condition: '>=1',
        icon: '💬'
      },
      {
        achievementName: '指导达人',
        description: '提供5次在线指导',
        type: 'coach',
        condition: '>=5',
        icon: '🔊'
      },
      {
        achievementName: '指导专家',
        description: '提供10次在线指导',
        type: 'coach',
        condition: '>=10',
        icon: '🎤'
      },
      {
        achievementName: '指导大师',
        description: '提供20次在线指导',
        type: 'coach',
        condition: '>=20',
        icon: '🎯'
      },
      {
        achievementName: '记录查看',
        description: '查看第一次训练记录',
        type: 'coach',
        condition: '>=1',
        icon: '📖'
      },
      {
        achievementName: '记录管理',
        description: '查看5次训练记录',
        type: 'coach',
        condition: '>=5',
        icon: '📚'
      },
      {
        achievementName: '记录专家',
        description: '查看10次训练记录',
        type: 'coach',
        condition: '>=10',
        icon: '📓'
      },
      {
        achievementName: '记录大师',
        description: '查看20次训练记录',
        type: 'coach',
        condition: '>=20',
        icon: '📔'
      },
      {
        achievementName: '评价新手',
        description: '收到第一个学员评价',
        type: 'coach',
        condition: '>=1',
        icon: '⭐'
      },
      {
        achievementName: '评价达人',
        description: '收到5个学员评价',
        type: 'coach',
        condition: '>=5',
        icon: '⭐⭐'
      },
      {
        achievementName: '评价专家',
        description: '收到10个学员评价',
        type: 'coach',
        condition: '>=10',
        icon: '⭐⭐⭐'
      },
      {
        achievementName: '评价大师',
        description: '收到20个学员评价',
        type: 'coach',
        condition: '>=20',
        icon: '⭐⭐⭐⭐'
      },
      {
        achievementName: '好评新手',
        description: '收到第一个好评',
        type: 'coach',
        condition: '>=1',
        icon: '👍'
      },
      {
        achievementName: '好评达人',
        description: '收到5个好评',
        type: 'coach',
        condition: '>=5',
        icon: '👍👍'
      },
      {
        achievementName: '好评专家',
        description: '收到10个好评',
        type: 'coach',
        condition: '>=10',
        icon: '👍👍👍'
      },
      {
        achievementName: '好评大师',
        description: '收到20个好评',
        type: 'coach',
        condition: '>=20',
        icon: '👍👍👍👍'
      },
      {
        achievementName: '打卡新手',
        description: '连续打卡1天',
        type: 'streak',
        condition: '>=1',
        icon: '🔥'
      },
      {
        achievementName: '打卡达人',
        description: '连续打卡3天',
        type: 'streak',
        condition: '>=3',
        icon: '🔥🔥'
      },
      {
        achievementName: '打卡专家',
        description: '连续打卡7天',
        type: 'streak',
        condition: '>=7',
        icon: '🔥🔥🔥'
      },
      {
        achievementName: '打卡大师',
        description: '连续打卡14天',
        type: 'streak',
        condition: '>=14',
        icon: '🔥🔥🔥🔥'
      },
      {
        achievementName: '打卡王者',
        description: '连续打卡30天',
        type: 'streak',
        condition: '>=30',
        icon: '🔥🔥🔥🔥🔥'
      },
      {
        achievementName: '训练指导',
        description: '指导学员完成1次训练',
        type: 'coach',
        condition: '>=1',
        icon: '🏋️'
      },
      {
        achievementName: '训练管理',
        description: '指导学员完成5次训练',
        type: 'coach',
        condition: '>=5',
        icon: '🏋️‍♂️'
      },
      {
        achievementName: '训练专家',
        description: '指导学员完成10次训练',
        type: 'coach',
        condition: '>=10',
        icon: '💪'
      },
      {
        achievementName: '训练大师',
        description: '指导学员完成20次训练',
        type: 'coach',
        condition: '>=20',
        icon: '💪‍♂️'
      },
      {
        achievementName: '营养指导',
        description: '提供第一次营养建议',
        type: 'coach',
        condition: '>=1',
        icon: '🥗'
      },
      {
        achievementName: '营养管理',
        description: '提供5次营养建议',
        type: 'coach',
        condition: '>=5',
        icon: '🥙'
      },
      {
        achievementName: '营养专家',
        description: '提供10次营养建议',
        type: 'coach',
        condition: '>=10',
        icon: '🥪'
      },
      {
        achievementName: '营养大师',
        description: '提供20次营养建议',
        type: 'coach',
        condition: '>=20',
        icon: '🍱'
      },
      {
        achievementName: '目标设定',
        description: '帮助学员设定第一个健身目标',
        type: 'coach',
        condition: '>=1',
        icon: '🎯'
      },
      {
        achievementName: '目标管理',
        description: '帮助学员设定5个健身目标',
        type: 'coach',
        condition: '>=5',
        icon: '🎯🎯'
      },
      {
        achievementName: '目标专家',
        description: '帮助学员设定10个健身目标',
        type: 'coach',
        condition: '>=10',
        icon: '🎯🎯🎯'
      },
      {
        achievementName: '目标大师',
        description: '帮助学员设定20个健身目标',
        type: 'coach',
        condition: '>=20',
        icon: '🎯🎯🎯🎯'
      },
      {
        achievementName: '进度跟踪',
        description: '跟踪学员第一次训练进度',
        type: 'coach',
        condition: '>=1',
        icon: '📈'
      },
      {
        achievementName: '进度管理',
        description: '跟踪学员5次训练进度',
        type: 'coach',
        condition: '>=5',
        icon: '📊'
      },
      {
        achievementName: '进度专家',
        description: '跟踪学员10次训练进度',
        type: 'coach',
        condition: '>=10',
        icon: '📉'
      },
      {
        achievementName: '进度大师',
        description: '跟踪学员20次训练进度',
        type: 'coach',
        condition: '>=20',
        icon: '📋'
      },
      {
        achievementName: '教练新手',
        description: '成为教练1个月',
        type: 'coach',
        condition: '>=1',
        icon: '👨‍🏫'
      },
      {
        achievementName: '教练达人',
        description: '成为教练3个月',
        type: 'coach',
        condition: '>=3',
        icon: '👨‍🏫👨‍🏫'
      },
      {
        achievementName: '教练专家',
        description: '成为教练6个月',
        type: 'coach',
        condition: '>=6',
        icon: '👨‍🏫👨‍🏫👨‍🏫'
      },
      {
        achievementName: '教练大师',
        description: '成为教练12个月',
        type: 'coach',
        condition: '>=12',
        icon: '👨‍🏫👨‍🏫👨‍🏫👨‍🏫'
      }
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

onMounted(() => {
  loadAchievements()
})
</script>

<template>
  <div class="achievements-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>成就管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="openAddDialog">
              发布成就
            </el-button>
            <el-button type="success" @click="initCoachAchievements" :loading="loading">
              初始化教练成就
            </el-button>
          </div>
        </div>
      </template>
      
      <el-skeleton v-if="loading" :rows="5" animated />
      
      <div v-else class="achievements-content">
        <el-empty v-if="achievements.length === 0" description="暂无成就数据" />
        
        <el-table v-else :data="achievements" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="图标" width="80">
            <template #default="{ row }">
              <span style="font-size: 24px;">{{ getAchievementIcon(row) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="achievementName" label="成就名称" />
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="type" label="类型" width="120">
            <template #default="{ row }">
              {{ getAchievementTypeName(row.type) }}
            </template>
          </el-table-column>
          <el-table-column prop="condition" label="解锁条件" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="openEditDialog(row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="deleteAchievement(row.id)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
    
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
.achievements-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.achievements-content {
  padding: 10px 0;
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
</style>