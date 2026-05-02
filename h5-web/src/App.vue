<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  width: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.page-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 50px;
}

.page-content {
  padding: 12px;
}

.van-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
}
</style>
