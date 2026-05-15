<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '../../utils/axios'
import Player from 'xgplayer'
import 'xgplayer/dist/index.min.css'

const videos = ref<any[]>([])
const loading = ref(false)
const initLoading = ref(false)
const selectedVideo = ref<any>(null)
const dialogVisible = ref(false)
const player = ref<any>(null)
const playerRef = ref<HTMLElement | null>(null)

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
    await post('/api/multimedia/videos/init', {})
    ElMessage.success('视频初始化成功')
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

// 初始化播放器
const initPlayer = () => {
  if (!selectedVideo.value) return
  
  // 销毁旧的播放器实例
  if (player.value) {
    player.value.destroy()
  }
  
  // 计算播放器高度，保持 16:9 的宽高比
  const playerContainer = document.getElementById('video-player')
  if (!playerContainer) return
  
  // 获取父容器的宽度，确保播放器占满整个容器
  const parentContainer = playerContainer.parentElement
  const containerWidth = parentContainer ? parentContainer.offsetWidth : playerContainer.offsetWidth
  const playerHeight = Math.round(containerWidth * 9 / 16)
  
  // 创建新的播放器实例
  player.value = new Player({
    id: 'video-player',
    url: selectedVideo.value.videoUrl || `https://vjs.zencdn.net/v/oceans.mp4`, // 使用实际视频URL或示例URL
    width: '100%',
    height: playerHeight,
    autoplay: false, // 关闭自动播放，避免浏览器限制
    volume: 0.6,
    playbackRate: [0.5, 0.75, 1, 1.25, 1.5, 2],
    lang: 'zh-CN',
    ignores: ['fullscreen'],
    controls: true,
    fluid: true, // 开启自适应，自动适配容器
    responsive: true // 响应式适配
  })
  
  // 手动触发播放
  setTimeout(() => {
    if (player.value) {
      player.value.play()
    }
  }, 500)
}

// 监听窗口变化，实时适配
const handleResize = () => {
  if (dialogVisible.value && selectedVideo.value) {
    nextTick(() => {
      initPlayer()
    })
  }
}

// 监听对话框可见性变化
watch(dialogVisible, (newVal) => {
  if (newVal && selectedVideo.value) {
    // 等待DOM更新后再初始化播放器
    nextTick(() => {
      initPlayer()
    })
  } else if (!newVal && player.value) {
    player.value.destroy()
    player.value = null
  }
})

// 监听选中视频变化
watch(selectedVideo, (newVal) => {
  if (newVal && dialogVisible.value) {
    // 等待DOM更新后再初始化播放器
    nextTick(() => {
      initPlayer()
    })
  }
})

// 页面加载时初始化
onMounted(() => {
  loadVideos()
  window.addEventListener('resize', handleResize)
})

// 页面卸载时清理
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
          <el-button type="primary" @click="initVideos" :loading="initLoading">
            初始化视频
          </el-button>
        </div>
      </template>
      
      <el-skeleton v-if="loading" :rows="5" animated />
      
      <div v-else class="video-content">
        <el-empty v-if="videos.length === 0" description="暂无视频数据">
          <el-button type="primary" @click="initVideos">
            初始化视频
          </el-button>
        </el-empty>
        
        <div v-else class="video-grid">
          <el-card 
            v-for="video in videos" 
            :key="video.id" 
            class="video-item"
            shadow="hover"
            @click="viewVideo(video)"
          >
            <div class="video-cover">
              <div class="cover-placeholder">
                <span class="play-icon">▶</span>
              </div>
              <div class="video-duration">{{ formatDuration(video.duration) }}</div>
            </div>
            <div class="video-info">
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
</style>
