<template>
  <header class="app-header">
    <div class="header-left">
      <div class="logo-wrapper" :style="{ background: gradient }">
        <el-icon :size="26" color="#fff">
          <component :is="icon" />
        </el-icon>
      </div>
      <div class="header-text">
        <h1 class="title">{{ title }}</h1>
        <p class="subtitle">{{ subtitle }}</p>
      </div>
    </div>
    <div class="header-right">
      <span class="clock">{{ currentTime }}</span>
      <el-tag :type="loading ? 'warning' : 'success'" effect="dark" round size="small">
        <span class="pulse-dot" :class="{ active: loading }"></span>
        {{ loading ? loadingText : '实时数据' }}
      </el-tag>
    </div>
  </header>
</template>

<script setup>
import { useClock } from './composables/useClock.js'

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  icon: { type: [String, Object], required: true },
  gradient: { type: String, default: 'linear-gradient(135deg, #6c5ce7, #a29bfe)' },
  loading: { type: Boolean, default: false },
  loadingText: { type: String, default: '加载中…' },
})

const currentTime = useClock()
</script>

<style scoped>
.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 18px 28px;
  margin-bottom: 24px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.5);
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.logo-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(108, 92, 231, 0.3);
  flex-shrink: 0;
}
.header-text .title {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  color: #1e1e2f;
}
.header-text .subtitle {
  margin: 2px 0 0;
  font-size: 13px;
  color: #909399;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.clock {
  font-family: 'JetBrains Mono', monospace;
  font-size: 14px;
  color: #606266;
}
.pulse-dot {
  display: inline-block;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #67c23a;
  margin-right: 6px;
}
.pulse-dot.active {
  background: #e6a23c;
  animation: pulse 0.9s infinite;
}
@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}
</style>
