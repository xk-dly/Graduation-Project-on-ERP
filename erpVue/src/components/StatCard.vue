<template>
  <div class="stat-card">
    <div class="card-icon" :style="{ background: gradient }">
      <el-icon :size="24" color="#fff">
        <component :is="icon" />
      </el-icon>
    </div>
    <div class="card-info">
      <span class="card-label">{{ label }}</span>
      <span class="card-value" :style="{ color: color }">{{ value }}</span>
      <span class="card-unit">{{ unit }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  icon: { type: [String, Object], required: true },
  label: { type: String, required: true },
  value: { type: [Number, String], default: 0 },
  unit: { type: String, default: '' },
  gradient: { type: String, default: 'linear-gradient(135deg, #6c5ce7, #a29bfe)' },
  color: { type: String, default: '#6c5ce7' },
})
</script>

<style scoped>
.stat-card {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 18px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.03);
  transition: all 0.3s ease;
}
.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.08);
}
.card-icon {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.card-info {
  display: flex;
  flex-direction: column;
}
.card-label {
  font-size: 13px;
  color: #909399;
}
.card-value {
  font-size: 30px;
  font-weight: 700;
  line-height: 1.2;
}
.card-unit {
  font-size: 12px;
  color: #b0b3bb;
  margin-top: 2px;
}
</style>
