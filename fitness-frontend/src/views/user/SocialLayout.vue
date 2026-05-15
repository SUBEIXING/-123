<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store'

const router = useRouter()
const userStore = useUserStore()

const goBack = () => {
  router.push('/user/profile')
}

const logout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <div style="width: 100%; min-width: 1200px; display: flex; justify-content: center; background-color: var(--background-light); min-height: 100vh; overflow-x: auto;">
    <el-container style="width: 100%; max-width: 1600px; background-color: var(--secondary-color); border-left: none; border-right: none; min-height: 100vh;">
      <el-header style="display: flex; justify-content: space-between; align-items: center; background-color: var(--secondary-color); box-shadow: var(--shadow-sm); border-bottom: 1px solid var(--border-color); height: 70px; padding: 0 20px; flex-wrap: nowrap; min-width: 1200px;">
        <div style="display: flex; align-items: center; gap: 20px; flex-shrink: 0;">
          <div style="font-size: 18px; font-weight: 600; color: var(--primary-color); white-space: nowrap;">
            健身计划系统 - 社交中心
          </div>
        </div>
        <div style="display: flex; align-items: center; gap: 15px; flex-shrink: 0;">
          <el-button type="text" @click="goBack" style="color: var(--accent-color);">
            返回首页
          </el-button>
          <el-button type="text" @click="logout" style="color: var(--accent-color);">
            退出登录
          </el-button>
        </div>
      </el-header>
      <el-main style="background-color: var(--background-light); padding: 20px; min-height: calc(100vh - 70px);">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
</style>