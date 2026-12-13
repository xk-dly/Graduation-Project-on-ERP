<template>
  <div class="coming-page">
    <el-result icon="info" :title="title" sub-title="该模块将在后续阶段实现，当前已完成系统管理模块">
      <template #extra>
        <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const title = computed(() => route.meta?.title || '功能建设中')
</script>

<style scoped>
.coming-page {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-radius: var(--radius-lg);
}
</style>
