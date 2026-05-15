<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElTable, ElTableColumn, ElPagination, ElButton, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElDatePicker, ElTag, ElProgress, ElCollapse, ElCollapseItem, ElTimeline, ElTimelineItem, ElEmpty } from 'element-plus'
import { get } from '../../utils/axios'
import { Timer, Loading } from '@element-plus/icons-vue'

// 定义类型
interface TrainingRecord {
  id: number;
  studentId: number;
  studentName: string;
  planId: number;
  planName: string;
  recordDate: string;
  duration: number;
  caloriesBurned: number;
  status: string;
  progress: number;
  notes: string;
  createdAt: string;
  planDetail?: any;
}

// 计划详情接口
interface PlanDetail {
  id?: number;
  dayOfWeek: number;
  exerciseContent?: string;
  todayMainExercise?: string;
  duration?: number;
  caloriesBurned?: number;
}

// 训练记录列表数据
const trainingRecords = ref<TrainingRecord[]>([])
// 加载状态
const loading = ref(false)
// 分页参数
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 搜索条件
const searchForm = ref({
  studentId: '',
  studentName: '',
  planId: '',
  dateRange: [] as string[],
  status: ''
})

// 对话框相关
const dialogVisible = ref(false)
const currentRecord = ref<TrainingRecord | null>(null)
const formTitle = ref('')
const activeNames = ref<string[]>([])
const showPlanDetail = ref(false)
const loadingPlanDetail = ref(false)
const planDetailList = ref<PlanDetail[]>([])

// 获取训练记录列表
const getTrainingRecords = async () => {
  loading.value = true
  try {
    // 调用后端API获取训练记录列表
    const response = await get('/api/training/record/list')
    console.log('获取训练记录响应:', response)
    
    if (response.data) {
      // 转换后端数据格式
      trainingRecords.value = response.data.map((record) => ({
        id: record.id,
        studentId: record.userId,
        studentName: `学员${record.userId}`, // 这里可以从用户服务获取真实姓名
        planId: record.planId,
        planName: `训练计划${record.planId}`, // 这里可以从计划服务获取真实名称
        recordDate: record.exerciseDate,
        duration: record.duration,
        caloriesBurned: record.caloriesBurned,
        status: record.completionRate === 100 ? 'completed' : 'in_progress',
        progress: record.completionRate,
        notes: record.notes || '无备注',
        createdAt: record.createTime
      }))
      total.value = trainingRecords.value.length
    }
  } catch (error) {
    console.error('获取训练记录失败:', error)
    // 发生错误时使用模拟数据
    trainingRecords.value = [
      {
        id: 1,
        studentId: 1,
        studentName: '学员1',
        planId: 1,
        planName: '增肌训练计划',
        recordDate: '2024-01-01',
        duration: 60,
        caloriesBurned: 500,
        status: 'completed',
        progress: 100,
        notes: '训练完成，表现良好',
        createdAt: '2024-01-01 15:00:00'
      },
      {
        id: 2,
        studentId: 2,
        studentName: '学员2',
        planId: 2,
        planName: '减脂训练计划',
        recordDate: '2024-01-01',
        duration: 45,
        caloriesBurned: 400,
        status: 'completed',
        progress: 90,
        notes: '训练完成，继续努力',
        createdAt: '2024-01-01 16:30:00'
      },
      {
        id: 3,
        studentId: 1,
        studentName: '学员1',
        planId: 1,
        planName: '增肌训练计划',
        recordDate: '2024-01-02',
        duration: 55,
        caloriesBurned: 480,
        status: 'completed',
        progress: 100,
        notes: '训练完成，状态不错',
        createdAt: '2024-01-02 15:00:00'
      }
    ]
    total.value = 3
  } finally {
    loading.value = false
  }
}

// 搜索训练记录
const searchTrainingRecords = () => {
  currentPage.value = 1
  getTrainingRecords()
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    studentId: '',
    studentName: '',
    planId: '',
    dateRange: [],
    status: ''
  }
  currentPage.value = 1
  getTrainingRecords()
}

// 打开训练记录详情对话框
const openRecordDialog = (record: TrainingRecord, title: string) => {
  dialogVisible.value = true
  formTitle.value = title
  currentRecord.value = record
  showPlanDetail.value = false
  activeNames.value = []
  planDetailList.value = []
}

// 加载训练计划详情
const loadPlanDetails = async (planId: number) => {
  if (!planId) return

  loadingPlanDetail.value = true
  try {
    console.log('开始加载训练计划详情，计划ID:', planId)
    const response = await get(`/api/training/plan/${planId}/with-details`)
    console.log('训练计划详情接口返回数据:', response)

    if (response && response.data) {
      const data = response.data
      // 处理planDetails
      planDetailList.value = data.details || []
      console.log('planDetailList设置后:', planDetailList.value)
    } else if (response && response.details) {
      planDetailList.value = response.details || []
    }
  } catch (error) {
    console.error('加载训练计划详情失败:', error)
    planDetailList.value = []
  } finally {
    loadingPlanDetail.value = false
  }
}

// 切换计划详情显示
const togglePlanDetail = async () => {
  showPlanDetail.value = !showPlanDetail.value
  if (showPlanDetail.value) {
    activeNames.value = ['planDetail']
    // 如果还没有加载计划详情，则加载
    if (planDetailList.value.length === 0 && currentRecord.value?.planId) {
      await loadPlanDetails(currentRecord.value.planId)
    }
  } else {
    activeNames.value = []
  }
}

// 关闭对话框
const closeDialog = () => {
  dialogVisible.value = false
  currentRecord.value = null
}

// 初始化加载数据
onMounted(() => {
  getTrainingRecords()
})
</script>

<template>
  <div class="training-records-container">
    <h2>训练记录查看</h2>
    
    <!-- 搜索区域 -->
    <div class="search-area" style="margin-bottom: 20px; padding: 15px; background-color: #f5f7fa; border-radius: 4px;">
      <el-form :inline="true" :model="searchForm" label-position="left">
        <el-form-item label="学员ID">
          <el-input v-model="searchForm.studentId" placeholder="请输入学员ID"></el-input>
        </el-form-item>
        <el-form-item label="学员名称">
          <el-input v-model="searchForm.studentName" placeholder="请输入学员名称"></el-input>
        </el-form-item>
        <el-form-item label="计划ID">
          <el-input v-model="searchForm.planId" placeholder="请输入计划ID"></el-input>
        </el-form-item>
        <el-form-item label="记录日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 300px"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value=""></el-option>
            <el-option label="已完成" value="completed"></el-option>
            <el-option label="未完成" value="incomplete"></el-option>
            <el-option label="进行中" value="in_progress"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchTrainingRecords">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 训练记录列表 -->
    <el-table :data="trainingRecords" stripe style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="记录ID" width="80"></el-table-column>
      <el-table-column prop="studentId" label="学员ID" width="100"></el-table-column>
      <el-table-column prop="studentName" label="学员名称" width="120"></el-table-column>
      <el-table-column prop="planId" label="计划ID" width="100"></el-table-column>
      <el-table-column prop="planName" label="计划名称" width="150"></el-table-column>
      <el-table-column prop="recordDate" label="记录日期" width="120"></el-table-column>
      <el-table-column prop="duration" label="训练时长(分钟)" width="120"></el-table-column>
      <el-table-column prop="caloriesBurned" label="消耗卡路里" width="120"></el-table-column>
      <el-table-column prop="progress" label="完成进度" width="120">
        <template #default="scope">
          <el-progress :percentage="scope.row.progress" :stroke-width="8"></el-progress>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag 
            :type="scope.row.status === 'completed' ? 'success' : scope.row.status === 'in_progress' ? 'warning' : 'info'"
          >
            {{ scope.row.status === 'completed' ? '已完成' : scope.row.status === 'in_progress' ? '进行中' : '未完成' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openRecordDialog(scope.row, '查看训练记录')">查看详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination" style="margin-top: 20px; text-align: right;">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="getTrainingRecords"
        @current-change="getTrainingRecords"
      ></el-pagination>
    </div>
    
    <!-- 训练记录详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="formTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <div v-if="currentRecord" class="record-detail">
        <!-- 概括部分 -->
        <div class="summary-section">
          <h3 style="margin-bottom: 15px; color: #409EFF; font-size: 16px;">概括</h3>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="记录ID">{{ currentRecord.id }}</el-descriptions-item>
            <el-descriptions-item label="学员信息">{{ currentRecord.studentName }} (ID: {{ currentRecord.studentId }})</el-descriptions-item>
            <el-descriptions-item label="计划信息">{{ currentRecord.planName }} (ID: {{ currentRecord.planId }})</el-descriptions-item>
            <el-descriptions-item label="记录日期">{{ currentRecord.recordDate }}</el-descriptions-item>
            <el-descriptions-item label="训练时长">{{ currentRecord.duration }} 分钟</el-descriptions-item>
            <el-descriptions-item label="消耗卡路里">{{ currentRecord.caloriesBurned }} 卡路里</el-descriptions-item>
            <el-descriptions-item label="完成进度">
              <el-progress :percentage="currentRecord.progress" :stroke-width="10" style="margin-bottom: 10px;"></el-progress>
              <span>{{ currentRecord.progress }}%</span>
            </el-descriptions-item>
            <el-descriptions-item label="训练状态">
              <el-tag
                :type="currentRecord.status === 'completed' ? 'success' : currentRecord.status === 'in_progress' ? 'warning' : 'info'"
                size="large"
              >
                {{ currentRecord.status === 'completed' ? '已完成' : currentRecord.status === 'in_progress' ? '进行中' : '未完成' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="训练备注">{{ currentRecord.notes }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ currentRecord.createdAt }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 详情按钮 -->
        <div style="margin-top: 20px; text-align: center;">
          <el-button type="primary" @click="togglePlanDetail">
            {{ showPlanDetail ? '收起' : '展示' }}计划详情
            <el-icon style="margin-left: 5px;">
              {{ showPlanDetail ? 'ArrowUp' : 'ArrowDown' }}
            </el-icon>
          </el-button>
        </div>

        <!-- 计划详情展开区域 -->
        <el-collapse-transition>
          <div v-if="showPlanDetail" class="plan-detail-section">
            <h3 style="margin: 20px 0 15px 0; color: #67C23A; font-size: 16px;">详情</h3>

            <!-- 加载状态 -->
            <div v-if="loadingPlanDetail" style="text-align: center; padding: 20px;">
              <el-icon class="is-loading" style="font-size: 24px;"><Loading /></el-icon>
              <span style="margin-left: 10px;">加载计划详情中...</span>
            </div>

            <!-- 计划详情时间线 -->
            <div v-else-if="planDetailList.length > 0" class="training-timeline">
              <el-timeline>
                <el-timeline-item
                  v-for="(detail, index) in planDetailList"
                  :key="detail.id || index"
                  type="primary"
                  :icon="Timer"
                >
                  <template #dot>
                    <div class="timeline-dot">{{ detail.dayOfWeek }}</div>
                  </template>
                  <div class="timeline-content">
                    <h5 class="day-title">第 {{ detail.dayOfWeek }} 天</h5>
                    <div v-if="detail.todayMainExercise" class="main-exercise-info">
                      <span class="info-label">主要训练：</span>
                      <span class="info-value">{{ detail.todayMainExercise }}</span>
                    </div>
                    <div class="exercise-content" style="white-space: pre-wrap;">{{ detail.exerciseContent }}</div>
                    <div class="detail-info-row">
                      <div class="duration-info">
                        <el-icon><Timer /></el-icon>
                        <span>预计时长：{{ detail.duration || 0 }} 分钟</span>
                      </div>
                      <div v-if="detail.caloriesBurned" class="calories-info">
                        <span class="info-label">消耗热量：</span>
                        <span class="info-value">{{ detail.caloriesBurned }} 千卡</span>
                      </div>
                    </div>
                  </div>
                </el-timeline-item>
              </el-timeline>
            </div>

            <!-- 无详情数据 -->
            <el-empty v-else description="暂无计划详情" :image-size="80"></el-empty>
          </div>
        </el-collapse-transition>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeDialog">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
/* 训练记录页面样式 */
.training-records-container {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.record-detail {
  padding: 10px 0;
}

.summary-section {
  margin-bottom: 10px;
}

.plan-detail-section {
  margin-top: 15px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  border: 1px solid #ebeef5;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 时间线样式 */
.training-timeline {
  padding: 10px 0;
}

.timeline-dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: #409EFF;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
}

.timeline-content {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-left: 10px;
}

.day-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
}

.main-exercise-info {
  margin-bottom: 8px;
  font-size: 14px;
}

.info-label {
  color: #606266;
  font-weight: 500;
}

.info-value {
  color: #303133;
}

.exercise-content {
  margin: 10px 0;
  padding: 10px;
  background-color: white;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
}

.detail-info-row {
  display: flex;
  gap: 20px;
  margin-top: 10px;
  font-size: 13px;
  color: #606266;
}

.detail-info-row .el-icon {
  margin-right: 4px;
}
</style>