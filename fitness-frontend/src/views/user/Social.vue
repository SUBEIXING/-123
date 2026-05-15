<script setup lang="ts">
// 社交主页面
</script>

<template>
  <div class="social-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>社交中心</span>
        </div>
      </template>
      <div class="card-body">
        <div class="social-menu">
          <el-card class="social-item" @click="$router.push('/user/chat-room')">
            <div class="social-item-content">
              <el-icon class="social-icon"><ChatLineSquare /></el-icon>
              <span>聊天房</span>
            </div>
          </el-card>
          <el-card class="social-item" @click="$router.push('/user/friend')">
            <div class="social-item-content">
              <el-icon class="social-icon"><UserFilled /></el-icon>
              <span>好友</span>
            </div>
          </el-card>
          <el-card class="social-item" @click="$router.push('/user/trainer-consult')">
            <div class="social-item-content">
              <el-icon class="social-icon"><MessageFilled /></el-icon>
              <span>教练咨询</span>
            </div>
          </el-card>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.social-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-body {
  padding: 20px;
}

.social-menu {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.social-item {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.social-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.social-item-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.social-icon {
  font-size: 48px;
  color: var(--primary-color);
}

.social-item-content span {
  font-size: 16px;
  font-weight: 500;
  color: var(--accent-color);
}
</style>