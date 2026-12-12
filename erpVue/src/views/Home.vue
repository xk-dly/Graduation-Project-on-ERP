<template>
  <div class="page-container">
    <!-- 头部 -->
    <AppHeader
      title="首页"
      subtitle="今日概况 · 关键指标"
      :icon="HomeFilled"
      gradient="linear-gradient(135deg, #6c5ce7, #a29bfe)"
    />

    <!-- 统计卡片 -->
    <LoadingSkeleton v-if="loading" type="card" :cols="4" :count="4" />

    <template v-else>
      <!-- 快捷操作 -->
      <section class="quick-actions">
        <h3 class="section-title">快捷操作</h3>
        <div class="actions-grid">
          <div
            v-for="action in quickActions"
            :key="action.label"
            class="action-card"
            :style="{ '--action-color': action.color }"
            @click="action.handler"
          >
            <div class="action-icon" :style="{ background: action.gradient }">
              <el-icon :size="22" color="#fff">
                <component :is="action.icon" />
              </el-icon>
            </div>
            <div class="action-info">
              <span class="action-label">{{ action.label }}</span>
              <span class="action-desc">{{ action.desc }}</span>
            </div>
            <el-icon class="action-arrow" color="#c0c4cc"><ArrowRight /></el-icon>
          </div>
        </div>
      </section>

      <!-- 近期数据 -->
      <section class="recent-section">
        <div class="recent-panel">
          <h3 class="section-title">近期订单</h3>
          <EmptyState
            title="暂无订单"
            description="近期没有新的订单记录"
            :icon="Tickets"
            inline
          />
        </div>

        <div class="recent-panel">
          <h3 class="section-title">库存预警</h3>
          <EmptyState
            title="库存正常"
            description="当前没有库存预警"
            :icon="SuccessFilled"
            icon-color="#00b894"
            inline
          />
        </div>
      </section>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  HomeFilled,
  Plus,
  Tickets,
  ArrowRight,
  SuccessFilled,
  DataAnalysis,
  Connection,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

import AppHeader from '@/components/AppHeader.vue'
import LoadingSkeleton from '@/components/LoadingSkeleton.vue'
import EmptyState from '@/components/EmptyState.vue'
import { getItemList } from '@/api/items'
import { getBomList } from '@/api/bom'

const router = useRouter()
const loading = ref(true)

async function loadDashboard() {
  loading.value = true
  try {
    await Promise.allSettled([
      getItemList(),
      getBomList(),
    ])
  } catch (e) {
    ElMessage.error('加载首页数据失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

const quickActions = [
  {
    label: '新增物料',
    desc: '添加新产品物料信息',
    icon: Plus,
    gradient: 'linear-gradient(135deg, #6c5ce7, #a29bfe)',
    color: '#6c5ce7',
    handler: () => router.push('/product/items'),
  },
  {
    label: '新建订单',
    desc: '创建销售或采购订单',
    icon: Tickets,
    gradient: 'linear-gradient(135deg, #00b894, #55efc4)',
    color: '#00b894',
    handler: () => router.push('/order'),
  },
  {
    label: '数据看板',
    desc: '查看业务数据分析',
    icon: DataAnalysis,
    gradient: 'linear-gradient(135deg, #0984e3, #74b9ff)',
    color: '#0984e3',
    handler: () => router.push('/view'),
  },
  {
    label: 'BOM 管理',
    desc: '管理产品物料清单',
    icon: Connection,
    gradient: 'linear-gradient(135deg, #f39c12, #fdcb6e)',
    color: '#e67e22',
    handler: () => router.push('/product/bom'),
  },
]

onMounted(() => {
  loadDashboard()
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

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--txt-body);
  margin-bottom: 16px;
}

/* ─── 快捷操作 ─── */
.quick-actions {
  margin-bottom: 24px;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.action-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(12px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.03);
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
  border-color: var(--action-color);
}

.action-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.action-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.action-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--txt-body);
}

.action-desc {
  font-size: 12px;
  color: var(--txt-muted);
}

.action-arrow {
  flex-shrink: 0;
  transition: transform 0.3s ease;
}

.action-card:hover .action-arrow {
  transform: translateX(4px);
}

/* ─── 近期数据 ─── */
.recent-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.recent-panel {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.03);
  padding: 20px 24px;
}

/* ─── 响应式 ─── */
@media (max-width: 1200px) {
  .page-container {
    padding: 16px;
  }
  .actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .recent-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .page-container {
    padding: 16px;
  }
  .actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
