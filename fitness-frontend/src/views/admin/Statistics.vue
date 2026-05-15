<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElCard, ElRow, ElCol, ElStatistic, ElProgress, ElTag, ElTable, ElTableColumn, ElPagination } from 'element-plus'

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

// 统计数据
const statistics = ref<StatisticData>({
  totalUsers: 100,
  totalTrainers: 10,
  totalStudents: 90,
  totalTrainingPlans: 20,
  activeUsers: 85,
  activeTrainers: 8,
  avgExerciseCount: 12,
  avgTrainingDuration: 35,
  userGrowth: 15,
  studentTrainerRatio: 9
})

// 用户增长趋势数据
const userGrowthTrend = ref<UserGrowthTrend[]>([])

// 热门训练计划数据
const popularPlans = ref<PopularPlan[]>([])

// 加载状态
const loading = ref(false)

// 获取统计数据
const getStatistics = () => {
  loading.value = true
  // 这里需要调用后端API获取统计数据
  // 暂时模拟数据
  setTimeout(() => {
    // 模拟用户增长趋势数据
    userGrowthTrend.value = [
      { date: '2024-01', userCount: 50, trainerCount: 5, studentCount: 45 },
      { date: '2024-02', userCount: 60, trainerCount: 6, studentCount: 54 },
      { date: '2024-03', userCount: 70, trainerCount: 7, studentCount: 63 },
      { date: '2024-04', userCount: 80, trainerCount: 8, studentCount: 72 },
      { date: '2024-05', userCount: 90, trainerCount: 9, studentCount: 81 },
      { date: '2024-06', userCount: 100, trainerCount: 10, studentCount: 90 }
    ]
    
    // 模拟热门训练计划数据
    popularPlans.value = [
      { id: 1, planName: '增肌训练计划', target: '增肌', studentCount: 30, usageRate: 33.3 },
      { id: 2, planName: '减脂训练计划', target: '减脂', studentCount: 25, usageRate: 27.8 },
      { id: 3, planName: '康复训练计划', target: '康复', studentCount: 15, usageRate: 16.7 },
      { id: 4, planName: '力量训练计划', target: '力量', studentCount: 10, usageRate: 11.1 },
      { id: 5, planName: '综合训练计划', target: '综合', studentCount: 10, usageRate: 11.1 }
    ]
    
    loading.value = false
  }, 500)
}

// 初始化加载数据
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
            <div class="card-header">
              <span>总用户数</span>
            </div>
          </template>
          <el-statistic
            title=""
            :value="statistics.totalUsers"
            :precision="0"
            suffix="人"
          >
          </el-statistic>
          <div style="margin-top: 10px;">
            <el-progress :percentage="(statistics.activeUsers / statistics.totalUsers) * 100" :stroke-width="8" :show-text="false"></el-progress>
            <div style="margin-top: 5px; font-size: 12px; color: #909399;">
              活跃用户: {{ statistics.activeUsers }} 人 ({{ ((statistics.activeUsers / statistics.totalUsers) * 100).toFixed(1) }}%)
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>教练数量</span>
            </div>
          </template>
          <el-statistic
            title=""
            :value="statistics.totalTrainers"
            :precision="0"
            suffix="人"
          >
          </el-statistic>
          <div style="margin-top: 10px;">
            <el-progress :percentage="(statistics.activeTrainers / statistics.totalTrainers) * 100" :stroke-width="8" :show-text="false"></el-progress>
            <div style="margin-top: 5px; font-size: 12px; color: #909399;">
              活跃教练: {{ statistics.activeTrainers }} 人 ({{ ((statistics.activeTrainers / statistics.totalTrainers) * 100).toFixed(1) }}%)
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>学员数量</span>
            </div>
          </template>
          <el-statistic
            title=""
            :value="statistics.totalStudents"
            :precision="0"
            suffix="人"
          >
          </el-statistic>
          <div style="margin-top: 10px; font-size: 12px; color: #909399;">
            <el-tag type="info" size="small">学员教练比: {{ statistics.studentTrainerRatio }}:1</el-tag>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>训练计划数</span>
            </div>
          </template>
          <el-statistic
            title=""
            :value="statistics.totalTrainingPlans"
            :precision="0"
            suffix="个"
          >
          </el-statistic>
          <div style="margin-top: 10px; font-size: 12px; color: #909399;">
            平均每个计划包含 {{ statistics.avgExerciseCount }} 个训练项目
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 详细统计 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="12">
        <el-card shadow="hover" style="margin-bottom: 20px;">
          <template #header>
            <div class="card-header">
              <span>用户增长趋势</span>
            </div>
          </template>
          <el-table :data="userGrowthTrend" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="date" label="月份" width="100"></el-table-column>
            <el-table-column prop="userCount" label="总用户数" width="120"></el-table-column>
            <el-table-column prop="trainerCount" label="教练数" width="100"></el-table-column>
            <el-table-column prop="studentCount" label="学员数" width="100"></el-table-column>
            <el-table-column label="增长率" width="120">
              <template #default="scope">
                <el-tag type="success" size="small" v-if="scope.$index > 0">+{{ ((scope.row.userCount - userGrowthTrend[scope.$index - 1].userCount) / userGrowthTrend[scope.$index - 1].userCount * 100).toFixed(1) }}%</el-tag>
                <el-tag type="info" size="small" v-else>--</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
        
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>热门训练计划</span>
            </div>
          </template>
          <el-table :data="popularPlans" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="计划ID" width="80"></el-table-column>
            <el-table-column prop="planName" label="计划名称" width="180"></el-table-column>
            <el-table-column prop="target" label="计划目标" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.target === '增肌' ? 'warning' : scope.row.target === '减脂' ? 'success' : 'info'" size="small">
                  {{ scope.row.target }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="studentCount" label="使用人数" width="120"></el-table-column>
            <el-table-column prop="usageRate" label="使用率" width="120">
              <template #default="scope">
                <el-progress :percentage="scope.row.usageRate" :stroke-width="8" :show-text="false"></el-progress>
                <span style="margin-left: 10px; font-size: 12px;">{{ scope.row.usageRate }}%</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card shadow="hover" style="margin-bottom: 20px;">
          <template #header>
            <div class="card-header">
              <span>系统运行状况</span>
            </div>
          </template>
          <div style="padding: 20px 0;">
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>用户活跃度</span>
                <span>{{ ((statistics.activeUsers / statistics.totalUsers) * 100).toFixed(1) }}%</span>
              </div>
              <el-progress :percentage="(statistics.activeUsers / statistics.totalUsers) * 100" :stroke-width="10"></el-progress>
            </div>
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>教练活跃度</span>
                <span>{{ ((statistics.activeTrainers / statistics.totalTrainers) * 100).toFixed(1) }}%</span>
              </div>
              <el-progress :percentage="(statistics.activeTrainers / statistics.totalTrainers) * 100" :stroke-width="10"></el-progress>
            </div>
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>训练计划利用率</span>
                <span>85%</span>
              </div>
              <el-progress :percentage="85" :stroke-width="10"></el-progress>
            </div>
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>用户增长率</span>
                <span>{{ statistics.userGrowth }}%</span>
              </div>
              <el-progress :percentage="statistics.userGrowth" :stroke-width="10"></el-progress>
            </div>
            <div style="margin-bottom: 20px;">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>学员教练比</span>
                <span>{{ statistics.studentTrainerRatio }}:1</span>
              </div>
              <el-progress :percentage="(statistics.studentTrainerRatio / 15) * 100" :stroke-width="10"></el-progress>
            </div>
          </div>
        </el-card>
        
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>平均训练数据</span>
            </div>
          </template>
          <el-row :gutter="20" style="padding: 20px 0;">
            <el-col :span="12">
              <div style="text-align: center;">
                <el-statistic
                  title="平均训练项目数"
                  :value="statistics.avgExerciseCount"
                  suffix="个"
                ></el-statistic>
              </div>
            </el-col>
            <el-col :span="12">
              <div style="text-align: center;">
                <el-statistic
                  title="平均训练时长"
                  :value="statistics.avgTrainingDuration"
                  suffix="分钟"
                ></el-statistic>
              </div>
            </el-col>
            <el-col :span="12">
              <div style="text-align: center;">
                <el-statistic
                  title="周训练次数"
                  :value="3.5"
                  suffix="次"
                ></el-statistic>
              </div>
            </el-col>
            <el-col :span="12">
              <div style="text-align: center;">
                <el-statistic
                  title="月训练天数"
                  :value="20"
                  suffix="天"
                ></el-statistic>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
/* 数据统计页面样式 */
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