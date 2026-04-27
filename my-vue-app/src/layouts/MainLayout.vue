<template>
  <div class="main-layout">
    <AppHeader />
    <div class="content">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import AppHeader from '@/components/AppHeader.vue'
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  background-color: transparent;
}
.content {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}
</style>