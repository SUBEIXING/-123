<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put, del } from '../../utils/axios'
import Player from 'xgplayer'
import 'xgplayer/dist/index.min.css'

const videos = ref<any[]>([])
const loading = ref(false)
const initLoading = ref(false)
const selectedVideo = ref<any>(null)
const dialogVisible = ref(false)
const player = ref<any>(null)

const uploadDialogVisible = ref(false)
const uploadLoading = ref(false)
const uploadForm = ref({
  exerciseName: '',
  videoTitle: '',
  description: '',
  difficultyLevel: '初级',
  targetMuscles: '',
  duration: 0
})
const videoFile = ref<File | null>(null)
const fileList = ref<any[]>([])

const difficultyOptions = ['初级', '中级', '高级']

const loadVideos = async () => {
  try {
    loading.value = true
    const response = await get('/api/multimedia/videos')
    videos.value = response.data || response || []
  } catch (error: any) {
    console.error('获取视频失败:', error)
  } finally {
    loading.value = false
  }
}

const initVideos = async () => {
  try {
    initLoading.value = true
    await post('/api/multimedia/videos/init?force=true', {})
    ElMessage.success('视频初始化成功（已替换为真实训练视频）')
    await loadVideos()
  } catch (error: any) {
    ElMessage.error('初始化视频失败: ' + (error.message || '未知错误'))
  } finally {
    initLoading.value = false
  }
}

const viewVideo = async (video: any) => {
  selectedVideo.value = video
  dialogVisible.value = true
  try {
    await post(`/api/multimedia/videos/${video.id}/view`, {})
    video.viewCount = (video.viewCount || 0) + 1
  } catch (error) {
    console.error('增加观看次数失败:', error)
  }
}

const likeVideo = async (video: any) => {
  try {
    await post(`/api/multimedia/videos/${video.id}/like`, {})
    video.likeCount = (video.likeCount || 0) + 1
    ElMessage.success('点赞成功')
  } catch (error: any) {
    ElMessage.error('点赞失败: ' + (error.message || '未知错误'))
  }
}

const deleteVideo = async (video: any) => {
  try {
    await ElMessageBox.confirm('确定要删除该视频吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await del(`/api/multimedia/videos/${video.id}`)
    ElMessage.success('视频删除成功')
    await loadVideos()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + (error.message || '未知错误'))
    }
  }
}

const openUploadDialog = () => {
  uploadForm.value = {
    exerciseName: '',
    videoTitle: '',
    description: '',
    difficultyLevel: '初级',
    targetMuscles: '',
    duration: 0
  }
  videoFile.value = null
  fileList.value = []
  uploadDialogVisible.value = true
}

const handleFileChange = (file: any) => {
  videoFile.value = file.raw
}

const handleUpload = async () => {
  if (!videoFile.value) {
    ElMessage.warning('请选择视频文件')
    return
  }
  if (!uploadForm.value.exerciseName) {
    ElMessage.warning('请输入动作名称')
    return
  }
  if (!uploadForm.value.videoTitle) {
    ElMessage.warning('请输入视频标题')
    return
  }
  if (!uploadForm.value.targetMuscles) {
    ElMessage.warning('请输入目标肌群')
    return
  }

  try {
    uploadLoading.value = true
    const formData = new FormData()
    formData.append('file', videoFile.value)
    formData.append('exerciseName', uploadForm.value.exerciseName)
    formData.append('videoTitle', uploadForm.value.videoTitle)
    formData.append('description', uploadForm.value.description || '')
    formData.append('difficultyLevel', uploadForm.value.difficultyLevel)
    formData.append('targetMuscles', uploadForm.value.targetMuscles)
    formData.append('duration', String(uploadForm.value.duration || 0))

    await post('/api/multimedia/videos/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    ElMessage.success('视频上传成功')
    uploadDialogVisible.value = false
    await loadVideos()
  } catch (error: any) {
    ElMessage.error('上传失败: ' + (error.message || '未知错误'))
  } finally {
    uploadLoading.value = false
  }
}

const getDifficultyType = (level: string) => {
  const types: Record<string, string> = {
    '初级': 'success',
    '中级': 'warning',
    '高级': 'danger'
  }
  return types[level] || 'info'
}

const formatDuration = (seconds: number) => {
  if (!seconds) return '0分0秒'
  const minutes = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${minutes}分${secs}秒`
}

const initPlayer = () => {
  if (!selectedVideo.value) return

  if (player.value) {
    player.value.destroy()
  }

  const playerContainer = document.getElementById('video-player')
  if (!playerContainer) return

  const parentContainer = playerContainer.parentElement
  const containerWidth = parentContainer ? parentContainer.offsetWidth : playerContainer.offsetWidth
  const playerHeight = Math.round(containerWidth * 9 / 16)

  player.value = new Player({
    id: 'video-player',
    url: selectedVideo.value.videoUrl || `https://www.w3schools.com/html/mov_bbb.mp4`,
    width: '100%',
    height: playerHeight,
    autoplay: false,
    volume: 0.6,
    playbackRate: [0.5, 0.75, 1, 1.25, 1.5, 2],
    lang: 'zh-CN',
    ignores: ['fullscreen'],
    controls: true,
    fluid: true,
    responsive: true
  })

  setTimeout(() => {
    if (player.value) {
      player.value.play()
    }
  }, 500)
}

const handleResize = () => {
  if (dialogVisible.value && selectedVideo.value) {
    nextTick(() => {
      initPlayer()
    })
  }
}

watch(dialogVisible, (newVal) => {
  if (newVal && selectedVideo.value) {
    nextTick(() => {
      initPlayer()
    })
  } else if (!newVal && player.value) {
    player.value.destroy()
    player.value = null
  }
})

watch(selectedVideo, (newVal) => {
  if (newVal && dialogVisible.value) {
    nextTick(() => {
      initPlayer()
    })
  }
})

onMounted(() => {
  loadVideos()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (player.value) {
    player.value.destroy()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<template>
  <div class="exercise-video-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>动作视频库</span>
          <div class="header-actions">
            <el-button type="success" @click="openUploadDialog">
              上传视频
            </el-button>
            <el-button type="primary" @click="initVideos" :loading="initLoading">
              初始化视频
            </el-button>
          </div>
        </div>
      </template>

      <el-skeleton v-if="loading" :rows="5" animated />

      <div v-else class="video-content">
        <el-empty v-if="videos.length === 0" description="暂无视频数据，点击初始化加载真实训练视频">
          <el-button type="primary" @click="initVideos">
            加载训练视频
          </el-button>
        </el-empty>

        <div v-else class="video-grid">
          <el-card
            v-for="video in videos"
            :key="video.id"
            class="video-item"
            shadow="hover"
          >
            <div class="video-cover" @click="viewVideo(video)">
              <div class="cover-placeholder">
                <span class="play-icon">▶</span>
              </div>
              <div class="video-duration">{{ formatDuration(video.duration) }}</div>
            </div>
            <div class="video-info" @click="viewVideo(video)">
              <h4>{{ video.exerciseName }}</h4>
              <p class="video-title">{{ video.videoTitle }}</p>
              <div class="video-meta">
                <el-tag :type="getDifficultyType(video.difficultyLevel)" size="small">
                  {{ video.difficultyLevel }}
                </el-tag>
                <span class="target-muscles">{{ video.targetMuscles }}</span>
              </div>
              <div class="video-stats">
                <span><i class="el-icon-view"></i> {{ video.viewCount || 0 }}</span>
                <span><i class="el-icon-star-on"></i> {{ video.likeCount || 0 }}</span>
              </div>
            </div>
            <div class="video-actions">
              <el-button type="danger" size="small" @click.stop="deleteVideo(video)">
                删除
              </el-button>
            </div>
          </el-card>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="视频详情" width="80%" :fullscreen="false">
      <div v-if="selectedVideo" class="video-detail">
        <div class="video-player">
          <div id="video-player"></div>
        </div>
        <div class="detail-info">
          <h3>{{ selectedVideo.exerciseName }}</h3>
          <p class="detail-title">{{ selectedVideo.videoTitle }}</p>
          <div class="detail-meta">
            <el-tag :type="getDifficultyType(selectedVideo.difficultyLevel)">
              {{ selectedVideo.difficultyLevel }}
            </el-tag>
            <span>目标肌群: {{ selectedVideo.targetMuscles }}</span>
            <span>时长: {{ formatDuration(selectedVideo.duration) }}</span>
          </div>
          <div class="detail-stats">
            <span><i class="el-icon-view"></i> {{ selectedVideo.viewCount || 0 }} 次观看</span>
            <span><i class="el-icon-star-on"></i> {{ selectedVideo.likeCount || 0 }} 次点赞</span>
          </div>
          <div class="detail-desc">
            <h4>视频描述</h4>
            <p>{{ selectedVideo.description }}</p>
          </div>
          <div class="detail-actions">
            <el-button type="primary" @click="likeVideo(selectedVideo)">
              点赞
            </el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="uploadDialogVisible" title="上传训练视频" width="600px">
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="视频文件" required>
          <el-upload
            v-model:file-list="fileList"
            :limit="1"
            :auto-upload="false"
            accept="video/*"
            :on-change="handleFileChange"
            drag
          >
            <div class="upload-placeholder">
              <span class="upload-icon">+</span>
              <p>点击或拖拽视频文件到此处</p>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="动作名称" required>
          <el-input v-model="uploadForm.exerciseName" placeholder="如：深蹲、卧推" />
        </el-form-item>
        <el-form-item label="视频标题" required>
          <el-input v-model="uploadForm.videoTitle" placeholder="视频标题" />
        </el-form-item>
        <el-form-item label="视频描述">
          <el-input v-model="uploadForm.description" type="textarea" :rows="3" placeholder="视频描述（可选）" />
        </el-form-item>
        <el-form-item label="难度等级">
          <el-select v-model="uploadForm.difficultyLevel">
            <el-option v-for="d in difficultyOptions" :key="d" :label="d" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标肌群" required>
          <el-input v-model="uploadForm.targetMuscles" placeholder="如：胸肌、腿部" />
        </el-form-item>
        <el-form-item label="时长(秒)">
          <el-input-number v-model="uploadForm.duration" :min="0" placeholder="视频时长（秒）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpload" :loading="uploadLoading">
          上传
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.exercise-video-container {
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

.video-content {
  padding: 10px 0;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.video-item {
  cursor: pointer;
  transition: all 0.3s ease;
}

.video-item:hover {
  transform: translateY(-5px);
}

.video-cover {
  position: relative;
  height: 160px;
  background-color: #1a1a1a;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-placeholder {
  color: #fff;
  font-size: 48px;
  opacity: 0.8;
}

.play-icon {
  font-size: 48px;
  color: #fff;
}

.video-duration {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background-color: rgba(0, 0, 0, 0.7);
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.video-info {
  padding: 15px 0 0;
}

.video-info h4 {
  margin: 0 0 5px;
  color: var(--accent-color);
}

.video-title {
  margin: 0 0 10px;
  color: var(--accent-color);
  font-size: 14px;
}

.video-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.target-muscles {
  font-size: 12px;
  color: #909399;
}

.video-stats {
  display: flex;
  gap: 15px;
  color: #909399;
  font-size: 12px;
}

.video-stats span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.video-actions {
  padding-top: 10px;
  text-align: right;
  border-top: 1px solid #ebeef5;
}

.video-detail {
  padding: 10px 0;
}

.video-player {
  background-color: #1a1a1a;
  border-radius: 8px;
  width: 100%;
  aspect-ratio: 16 / 9;
  position: relative;
  overflow: hidden;
  margin-bottom: 20px;
}

#video-player {
  width: 100%;
  height: 100%;
  object-fit: contain;
  object-position: center center;
}

.player-placeholder {
  color: #fff;
  text-align: center;
}

.player-placeholder .play-icon {
  font-size: 72px;
  display: block;
  margin-bottom: 10px;
}

.player-placeholder p {
  margin: 0;
  font-size: 14px;
  opacity: 0.7;
}

.detail-info h3 {
  margin: 0 0 5px;
  color: var(--accent-color);
}

.detail-title {
  margin: 0 0 15px;
  color: var(--accent-color);
}

.detail-meta {
  display: flex;
  gap: 15px;
  align-items: center;
  margin-bottom: 15px;
  color: var(--accent-color);
  font-size: 14px;
}

.detail-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  color: #909399;
}

.detail-stats span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.detail-desc {
  margin-bottom: 20px;
}

.detail-desc h4 {
  margin: 0 0 10px;
  color: var(--accent-color);
}

.detail-desc p {
  margin: 0;
  color: var(--accent-color);
  line-height: 1.6;
}

.detail-actions {
  text-align: center;
}

.upload-placeholder {
  text-align: center;
  padding: 20px;
}

.upload-icon {
  font-size: 48px;
  color: #c0c4cc;
}

.upload-placeholder p {
  color: #909399;
  font-size: 14px;
}
</style>