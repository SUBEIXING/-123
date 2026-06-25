<script setup lang="ts">
// App.vue 作为路由容器
import ClickSpark from './components/ClickSpark.vue'
</script>

<template>
  <!-- 全局点击火花效果 -->
  <ClickSpark sparkColor="#7C6FF7" :sparkCount="6" :duration="400" />
  <!-- 路由视图，所有页面都会渲染到这里 -->
  <router-view />
</template>

<style>
/* 全局样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', 'Noto Sans SC', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  font-size: 14px;
  color: var(--text-primary);
  background-color: var(--background-primary);
}

.el-container {
  min-height: 100vh;
}
</style>
