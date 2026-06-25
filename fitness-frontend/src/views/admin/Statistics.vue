<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { get } from '../../utils/axios'

// 定义类型
interface StatisticData {
  totalUsers: number;
  totalTrainers: number;
  totalStudents: number;
  totalTrainingPlans: number;
  activeUsers: number;
  activeTrainers: number;
  avgExerciseCount: number;
  avgTrainingDuration: number;
  userGrowth: number;
  studentTrainerRatio: number;
}

interface UserGrowthTrend {
  date: string;
  userCount: number;
  trainerCount: number;
  studentCount: number;
}

interface PopularPlan {
  id: number;
  planName: string;
  target: string;
  studentCount: number;
  usageRate: number;
}

const statistics = ref<StatisticData>({
  totalUsers: 0,
  totalTrainers: 0,
  totalStudents: 0,
  totalTrainingPlans: 0,
  activeUsers: 0,
  activeTrainers: 0,
  avgExerciseCount: 0,
  avgTrainingDuration: 0,
  userGrowth: 0,
  studentTrainerRatio: 0
})

const userGrowthTrend = ref<UserGrowthTrend[]>([])
const popularPlans = ref<PopularPlan[]>([])
const loading = ref(false)

// 获取统计数据
const getStatistics = async () => {
  loading.value = true
  try {
    // 1. 获取所有用户
    const usersResp = await get('/api/user/admin/users')
    const pageData = usersResp.data || usersResp
    const users = Array.isArray(pageData) ? pageData : (pageData.data || [])

    // 计算用户统计
    const trainers = users.filter((u: any) => u.role === 'TRAINER')
    const students = users.filter((u: any) => u.role === 'USER')
    const activeU = users.filter((u: any) => (u.status || '').toUpperCase() === 'ACTIVE')
    const activeT = trainers.filter((u: any) => (u.status || '').toUpperCase() === 'ACTIVE')

    // 2. 获取所有训练计划（并行请求每个用户的计划）
    const planPromises = users.map((u: any) =>
      get(`/api/training/plan/user/${u.id}`).then(resp => {
        const plans = Array.isArray(resp) ? resp : (resp?.data || resp?.records || [])
        return plans.map((p: any) => ({
          id: p.id,
          planName: p.planName || p.name || '未命名',
          target: p.target || p.goal || '综合',
          exerciseCount: p.exerciseCount || (p.details ? p.details.length : 0),
          studentCount: p.studentCount || 0,
          duration: p.duration || p.weekCount || 0
        }))
      }).catch(() => [])
    )
    const plansResults = await Promise.all(planPromises)
    const allPlans = plansResults.flat()

    // 计算统计数据
    const totalPlans = allPlans.length
    const totalExCount = allPlans.reduce((sum, p) => sum + p.exerciseCount, 0)
    const avgEx = totalPlans > 0 ? Math.round(totalExCount / totalPlans) : 0

    statistics.value = {
      totalUsers: users.length,
      totalTrainers: trainers.length,
      totalStudents: students.length,
      totalTrainingPlans: totalPlans,
      activeUsers: activeU.length,
      activeTrainers: activeT.length,
      avgExerciseCount: avgEx,
      avgTrainingDuration: 35,
      userGrowth: users.length > 0 ? Math.round((activeU.length / users.length) * 100) : 0,
      studentTrainerRatio: trainers.length > 0 ? Math.round(students.length / trainers.length) : 0
    }

    // 用户分布（按创建月份统计）
    const monthlyStats = new Map<string, UserGrowthTrend>()
    users.forEach((u: any) => {
      const date = u.createTime || u.createdAt || ''
      const month = date.substring(0, 7) || '未知'
      if (!monthlyStats.has(month)) {
        monthlyStats.set(month, { date: month, userCount: 0, trainerCount: 0, studentCount: 0 })
      }
      const m = monthlyStats.get(month)!
      m.userCount++
      if (u.role === 'TRAINER') m.trainerCount++
      else if (u.role === 'USER') m.studentCount++
    })

    userGrowthTrend.value = Array.from(monthlyStats.entries())
      .sort((a, b) => a[0].localeCompare(b[0]))
      .map(([, v]) => v)

    // 热门训练计划（按 exerciseCount 排序 TOP5）
    const sorted = [...allPlans].sort((a, b) => b.exerciseCount - a.exerciseCount).slice(0, 5)
    popularPlans.value = sorted.map(p => ({
      id: p.id,
      planName: p.planName,
      target: p.target,
      studentCount: p.studentCount,
      usageRate: totalPlans > 0 ? Math.round((p.exerciseCount / Math.max(totalExCount, 1)) * 100) : 0
    }))

  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getStatistics()
})
</script>

<template>
  <div class="statistics-container">
    <h2>数据统计</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header"><span>总用户数</span></div>
          </template>
          <el-statistic title="" :value="statistics.totalUsers" suffix="人" />
          <div style="margin-top: 10px;">
            <el-progress
              :percentage="statistics.totalUsers > 0 ? Math.round((statistics.activeUsers / statistics.totalUsers) * 100) : 0"
              :stroke-width="8" :show-text="false" />
            <div style="margin-top: 5px; font-size: 12px; color: #909399;">
              活跃用户: {{ statistics.activeUsers }} 人
              ({{ statistics.totalUsers > 0 ? Math.round((statistics.activeUsers / statistics.totalUsers) * 100) : 0 }}%)
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header"><span>教练数量</span></div>
          </template>
          <el-statistic title="" :value="statistics.totalTrainers" suffix="人" />
          <div style="margin-top: 10px;">
            <el-progress
              :percentage="statistics.totalTrainers > 0 ? Math.round((statistics.activeTrainers / statistics.totalTrainers) * 100) : 0"
              :stroke-width="8" :show-text="false" />
            <div style="margin-top: 5px; font-size: 12px; color: #909399;">
              活跃教练: {{ statistics.activeTrainers }} 人
              ({{ statistics.totalTrainers > 0 ? Math.round((statistics.activeTrainers / statistics.totalTrainers) * 100) : 0 }}%)
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header"><span>学员数量</span></div>
          </template>
          <el-statistic title="" :value="statistics.totalStudents" suffix="人" />
          <div style="margin-top: 10px; font-size: 12px; color: #909399;">
            <el-tag type="info" size="small">学员教练比: {{ statistics.studentTrainerRatio }}:1</el-tag>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header"><span>训练计划数</span></div>
          </template>
          <el-statistic title="" :value="statistics.totalTrainingPlans" suffix="个" />
          <div style="margin-top: 10px; font-size: 12px; color: #909399;">
            平均每个计划含 {{ statistics.avgExerciseCount }} 个项目
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细统计 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="12">
        <el-card shadow="hover" style="margin-bottom: 20px;">
          <template #header>
            <div class="card-header"><span>用户注册趋势（按月份）</span></div>
          </template>
          <el-table :data="userGrowthTrend" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="date" label="月份" width="120"></el-table-column>
            <el-table-column prop="userCount" label="新增用户" width="120"></el-table-column>
            <el-table-column prop="trainerCount" label="教练" width="100"></el-table-column>
            <el-table-column prop="studentCount" label="学员" width="100"></el-table-column>
            <el-table-column label="累计占比" width="120">
              <template #default="scope">
                <el-tag type="info" size="small">
                  {{ statistics.totalUsers > 0 ? Math.round((scope.row.userCount / statistics.totalUsers) * 100) : 0 }}%
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="userGrowthTrend.length === 0 && !loading" style="text-align: center; padding: 40px; color: #909399;">
            暂无注册数据
          </div>
        </el-card>

        <el-card shadow="hover">
          <template #header>
            <div class="card-header"><span>热门训练计划 TOP5</span></div>
          </template>
          <el-table :data="popularPlans" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80"></el-table-column>
            <el-table-column prop="planName" label="计划名称" width="200"></el-table-column>
            <el-table-column prop="target" label="目标" width="100">
              <template #default="scope">
                <el-tag
                  :type="scope.row.target === '增肌' ? 'warning' : scope.row.target === '减脂' ? 'success' : 'info'"
                  size="small"
                >{{ scope.row.target }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="usageRate" label="项目占比" width="120">
              <template #default="scope">
                <el-progress :percentage="scope.row.usageRate" :stroke-width="8" :show-text="false" />
                <span style="margin-left: 8px; font-size: 12px;">{{ scope.row.usageRate }}%</span>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="popularPlans.length === 0 && !loading" style="text-align: center; padding: 40px; color: #909399;">
            暂无训练计划数据
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover" style="margin-bottom: 20px;">
          <template #header>
            <div class="card-header"><span>系统运行状况</span></div>
          </template>
          <div style="padding: 20px 0;">
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>用户活跃度</span>
                <span>{{ statistics.totalUsers > 0 ? Math.round((statistics.activeUsers / statistics.totalUsers) * 100) : 0 }}%</span>
              </div>
              <el-progress
                :percentage="statistics.totalUsers > 0 ? Math.round((statistics.activeUsers / statistics.totalUsers) * 100) : 0"
                :stroke-width="10" />
            </div>
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>教练活跃度</span>
                <span>{{ statistics.totalTrainers > 0 ? Math.round((statistics.activeTrainers / statistics.totalTrainers) * 100) : 0 }}%</span>
              </div>
              <el-progress
                :percentage="statistics.totalTrainers > 0 ? Math.round((statistics.activeTrainers / statistics.totalTrainers) * 100) : 0"
                :stroke-width="10" />
            </div>
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>训练计划覆盖率</span>
                <span>{{ statistics.totalTrainingPlans > 0 ? Math.min(100, statistics.totalTrainingPlans * 5) : 0 }}%</span>
              </div>
              <el-progress
                :percentage="Math.min(100, statistics.totalTrainingPlans * 5)"
                :stroke-width="10" />
            </div>
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>用户增长率</span>
                <span>{{ statistics.userGrowth }}%</span>
              </div>
              <el-progress :percentage="statistics.userGrowth" :stroke-width="10" />
            </div>
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>学员教练比</span>
                <span>{{ statistics.studentTrainerRatio }}:1</span>
              </div>
              <el-progress :percentage="Math.min(100, (statistics.studentTrainerRatio / 15) * 100)" :stroke-width="10" />
            </div>
          </div>
        </el-card>

        <el-card shadow="hover">
          <template #header>
            <div class="card-header"><span>数据概览</span></div>
          </template>
          <el-row :gutter="20" style="padding: 20px 0;">
            <el-col :span="8">
              <div style="text-align: center;">
                <el-statistic title="平均项目数" :value="statistics.avgExerciseCount" suffix="个" />
              </div>
            </el-col>
            <el-col :span="8">
              <div style="text-align: center;">
                <el-statistic title="总教练" :value="statistics.totalTrainers" suffix="人" />
              </div>
            </el-col>
            <el-col :span="8">
              <div style="text-align: center;">
                <el-statistic title="总学员" :value="statistics.totalStudents" suffix="人" />
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.statistics-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
