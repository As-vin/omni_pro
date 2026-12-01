<!--
 * @Author: sjw
 * @Date: 2025-12-12 19:55:04
 * @LastEditTime: 2025-12-13 21:48:24
 * @Description: 
 * @FilePath: \omniscient-frontend\src\App.vue
-->
<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue' // 组件渲染完成后执行代码,常用初始化数据、DOM操作、API请求
import { useAuthStore } from '@/stores/auth'  // 管理应用状态（认证相关），常用用户信息、登录状态、权限管理

const authStore = useAuthStore()

onMounted(() => {
  // 可以在这里执行一些初始化操作
})
</script>

<style lang="scss">
body {
  width: 100vw;
  height: 100vh;
  padding: 0;
  margin: 0;
}
#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  width: 100vw;
  height: 100vh;
  margin: 0;
  padding: 0;
  text-align: center;
  overflow: hidden; // 可选，避免容器内滚动
}
::-webkit-scrollbar {
  width: 0 !important;
}
::-webkit-scrollbar {
  width: 0 !important;height: 0;
}
</style>