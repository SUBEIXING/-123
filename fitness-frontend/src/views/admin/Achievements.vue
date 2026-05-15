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
          <el-button type="primary" @click="openAddDialog">
            发布成就
          </el-button>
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