<template>
  <div class="page-container">
    <AppHeader
      title="产品信息"
      subtitle="产品资料 · 规格管理 · 产品分类"
      :icon="Box"
      gradient="linear-gradient(135deg, #0984e3, #74b9ff)"
    />

    <div class="toolbar">
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增产品</el-button>
    </div>

    <LoadingSkeleton v-if="loading && rawData.length === 0" type="table" :cols="7" :count="5" />
    <EmptyState
      v-else-if="!loading && rawData.length === 0"
      title="暂无产品信息"
      description="还没有添加产品资料"
      action-text="新增产品"
      @action="handleAdd"
    />

    <AppTable
      v-else
      :columns="tableColumns"
      :data="pageData"
      :total="total"
      :current-page="currentPage"
      :page-size="pageSize"
      :loading="loading"
      row-key="productId"
      @update:current-page="currentPage = $event"
      @update:page-size="(s) => { pageSize = s; currentPage = 1 }"
    >
      <template #column-actions="{ row }">
        <el-button link type="primary" size="small" @click.stop="handleEdit(row)">编辑</el-button>
        <el-button link type="success" size="small" @click.stop="handleView(row)">详情</el-button>
      </template>
    </AppTable>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Box, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

import AppHeader from '@/components/AppHeader.vue'
import AppTable from '@/components/AppTable.vue'
import LoadingSkeleton from '@/components/LoadingSkeleton.vue'
import EmptyState from '@/components/EmptyState.vue'
import { getItemList } from '@/api/items'

const loading = ref(false)
const rawData = ref([])
const currentPage = ref(1)
const pageSize = ref(15)

const tableColumns = [
  { prop: 'itemCode', label: '产品编码', width: 130, sortable: true },
  { prop: 'itemName', label: '产品名称', minWidth: 150, sortable: true },
  { prop: 'category', label: '分类', width: 100, align: 'center' },
  { prop: 'clazz', label: '类别', width: 100, align: 'center' },
  { prop: 'specification', label: '规格', minWidth: 140 },
  { prop: 'unit', label: '单位', width: 80, align: 'center' },
]

const total = computed(() => rawData.value.length)
const pageData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return rawData.value.slice(start, start + pageSize.value)
})

function handleAdd() { ElMessage.info('新增产品功能即将推出') }
function handleEdit(row) { ElMessage.info(`编辑产品: ${row.itemName}`) }
function handleView(row) { ElMessage.info(`查看产品详情: ${row.itemName}`) }

async function loadData() {
  loading.value = true
  try {
    const data = await getItemList()
    rawData.value = data || []
    currentPage.value = 1
  } catch (e) {
    ElMessage.error('加载产品数据失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { padding: 24px 32px; min-height: 100vh; background: var(--bg-page); font-family: var(--font-family); width: 100%; box-sizing: border-box; }
.toolbar { display: flex; align-items: center; gap: 10px; margin-bottom: 20px; }
@media (max-width: 1200px) { .page-container { padding: 16px; } }
</style>
