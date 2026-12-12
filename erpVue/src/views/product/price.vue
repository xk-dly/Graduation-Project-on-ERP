<template>
  <div class="page-container">
    <AppHeader
      title="产品销售价格表"
      subtitle="定价管理 · 价格历史 · 调价记录"
      :icon="Coin"
      gradient="linear-gradient(135deg, #e67e22, #fdcb6e)"
    />

    <div style="margin-bottom: 16px;">
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增价格</el-button>
    </div>

    <LoadingSkeleton v-if="loading && rawData.length === 0" type="table" :cols="7" :count="5" />
    <EmptyState
      v-else-if="!loading && rawData.length === 0"
      title="暂无价格数据"
      description="还没有添加产品价格信息"
      action-text="新增价格"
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
      :show-search="false"
      row-key="priceId"
      @update:current-page="currentPage = $event"
      @update:page-size="(s) => { pageSize = s; currentPage = 1 }"
    >
      <template #column-actions="{ row }">
        <el-button link type="primary" size="small" @click.stop="handleEdit(row)">编辑</el-button>
        <el-button link type="danger" size="small" @click.stop="handleDelete(row)">删除</el-button>
      </template>
    </AppTable>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Coin, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import AppHeader from '@/components/AppHeader.vue'
import AppTable from '@/components/AppTable.vue'
import LoadingSkeleton from '@/components/LoadingSkeleton.vue'
import EmptyState from '@/components/EmptyState.vue'

const loading = ref(false)
const rawData = ref([])
const currentPage = ref(1)
const pageSize = ref(15)

const tableColumns = [
  { prop: 'productCode', label: '产品编码', width: 130 },
  { prop: 'productName', label: '产品名称', minWidth: 150, sortable: true },
  { prop: 'unitPrice', label: '单价', width: 130, align: 'right' },
  { prop: 'wholesalePrice', label: '批发价', width: 130, align: 'right' },
  { prop: 'retailPrice', label: '零售价', width: 130, align: 'right' },
  { prop: 'effectiveDate', label: '生效日期', width: 110, align: 'center' },
  { prop: 'status', label: '状态', width: 90, align: 'center' },
]

const total = computed(() => rawData.value.length)
const pageData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return rawData.value.slice(start, start + pageSize.value)
})

function handleAdd() { ElMessage.info('新增价格功能即将推出') }
function handleEdit(row) { ElMessage.info(`编辑产品价格: ${row.productName}`) }
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确认删除该价格记录？', '删除确认', { type: 'warning' })
    ElMessage.success('删除成功')
  } catch { /* ignore */ }
}

async function loadData() {
  loading.value = true
  try {
    rawData.value = []
    currentPage.value = 1
  } catch (e) {
    ElMessage.error('加载价格数据失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { padding: 24px 32px; min-height: 100vh; background: var(--bg-page); font-family: var(--font-family); width: 100%; box-sizing: border-box; }
@media (max-width: 1200px) { .page-container { padding: 16px; } }
</style>
