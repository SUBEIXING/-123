<script setup lang="ts">
// App.vue 作为路由容器
</script>

<template>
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
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  font-size: 14px;
  color: #333;
  background-color: #f5f7fa;
}

.el-container {
  min-height: 100vh;
}
</style>
