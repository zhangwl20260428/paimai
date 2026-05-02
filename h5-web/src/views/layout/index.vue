<template>
  <div class="layout-container">
    <router-view />

    <van-tabbar v-model="active" route>
      <van-tabbar-item name="/home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item name="/user" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const active = ref('/home')

watch(
  () => route.path,
  (path) => {
    if (path === '/' || path === '/home') {
      active.value = '/home'
    } else if (path === '/user') {
      active.value = '/user'
    }
  },
  { immediate: true }
)
</script>

<style scoped lang="scss">
.layout-container {
  min-height: 100vh;
  padding-bottom: 50px;
}

:deep(.van-tabbar-item--active) {
  color: #667eea;
}
</style>
