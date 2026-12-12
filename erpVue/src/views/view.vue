<template>
  <div class="page-container">
    <!-- 头部 -->
    <AppHeader
      title="数据看板"
      subtitle="业务分析 · 数据可视化"
      :icon="DataAnalysis"
      gradient="linear-gradient(135deg, #0984e3, #74b9ff)"
    />

    <LoadingSkeleton v-if="loading" type="card" :cols="4" :count="4" />
    <EmptyState
      v-else-if="error"
      title="数据加载失败"
      description="请检查网络连接后重试"
      action-text="重试"
      @action="loadData"
    />

    <EmptyState
      v-else
      title="数据看板"
      description="接入后端数据后将展示业务分析图表"
      :icon="DataAnalysis"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { DataAnalysis } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

import AppHeader from '@/components/AppHeader.vue'
import LoadingSkeleton from '@/components/LoadingSkeleton.vue'
import EmptyState from '@/components/EmptyState.vue'

const loading = ref(true)
const error = ref(false)

async function loadData() {
  loading.value = true
  error.value = false
  try {
    // TODO: 接入后端 API 后展示业务分析图表
    loading.value = false
  } catch (e) {
    error.value = true
    ElMessage.error('加载数据失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  padding: 24px 32px;
  min-height: 100vh;
  background: var(--bg-page);
  font-family: var(--font-family);
  width: 100%;
  box-sizing: border-box;
}

@media (max-width: 1200px) {
  .page-container {
    padding: 16px;
  }
}
</style>
