<template>
  <div class="skeleton-wrapper" :style="{ padding: padding }">
    <!-- 卡片骨架 -->
    <template v-if="type === 'card'">
      <div class="skeleton-cards" :style="{ '--cols': cols }">
        <div v-for="i in count" :key="i" class="skeleton-card">
          <div class="skeleton-icon pulse" />
          <div class="skeleton-lines">
            <div class="skeleton-line w-40 pulse" />
            <div class="skeleton-line w-60 pulse" />
          </div>
        </div>
      </div>
    </template>

    <!-- 表格骨架 -->
    <template v-else-if="type === 'table'">
      <div class="skeleton-table">
        <div class="skeleton-table-header">
          <div v-for="i in cols" :key="i" class="skeleton-th pulse" />
        </div>
        <div v-for="i in count" :key="i" class="skeleton-tr">
          <div v-for="j in cols" :key="j" class="skeleton-td pulse" />
        </div>
      </div>
    </template>

    <!-- 列表骨架 -->
    <template v-else>
      <div v-for="i in count" :key="i" class="skeleton-row">
        <div class="skeleton-avatar pulse" v-if="showAvatar" />
        <div class="skeleton-content">
          <div class="skeleton-line w-60 pulse" />
          <div class="skeleton-line w-40 pulse" />
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
defineProps({
  type: { type: String, default: 'table', validator: (v) => ['card', 'table', 'list'].includes(v) },
  count: { type: Number, default: 4 },
  cols: { type: Number, default: 6 },
  showAvatar: { type: Boolean, default: false },
  padding: { type: String, default: '0' },
})
</script>

<style scoped>
.skeleton-wrapper {
  width: 100%;
}

/* 脉冲动画 */
.pulse {
  background: linear-gradient(90deg, #e8eaed 25%, #f2f3f5 50%, #e8eaed 75%);
  background-size: 200% 100%;
  animation: pulse 1.5s ease infinite;
  border-radius: 6px;
}

@keyframes pulse {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* 卡片骨架 */
.skeleton-cards {
  display: grid;
  grid-template-columns: repeat(var(--cols, 4), 1fr);
  gap: 20px;
}

.skeleton-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.6);
}

.skeleton-icon {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  flex-shrink: 0;
}

.skeleton-lines {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.skeleton-line {
  height: 14px;
}

.w-40 { width: 40%; }
.w-60 { width: 60%; }

/* 表格骨架 */
.skeleton-table {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  overflow: hidden;
}

.skeleton-table-header {
  display: flex;
  gap: 16px;
  padding: 14px 20px;
  border-bottom: 1px solid #f0f2f5;
  background: #f8f9fc;
}

.skeleton-th {
  height: 16px;
  flex: 1;
}

.skeleton-tr {
  display: flex;
  gap: 16px;
  padding: 12px 20px;
  border-bottom: 1px solid #f0f2f5;
}

.skeleton-tr:last-child {
  border-bottom: none;
}

.skeleton-td {
  height: 14px;
  flex: 1;
}

/* 列表骨架 */
.skeleton-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
}

.skeleton-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  flex-shrink: 0;
}

.skeleton-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

@media (max-width: 768px) {
  .skeleton-cards {
    --cols: 2 !important;
  }
}
</style>
