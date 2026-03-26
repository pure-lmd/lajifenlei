<template>
  <div class="app-container">
    <ParticlesBackground />
    <router-view />
  </div>
</template>

<script setup>
import ParticlesBackground from './components/ParticlesBackground.vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  width: 100%;
  height: 100%;
  overflow: hidden;
}

#app {
  width: 100%;
  height: 100%;
  background: linear-gradient(180deg, #0a0e27 0%, #050818 100%);
}

.app-container {
  width: 100%;
  height: 100%;
  overflow: auto;
}

/* 自定义滚动条 */
.app-container::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

.app-container::-webkit-scrollbar-track {
  background: #050818;
}

.app-container::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #00f5ff, #7b2ff7);
  border-radius: 4px;
}

.app-container::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #7b2ff7, #f72585);
}
</style>
