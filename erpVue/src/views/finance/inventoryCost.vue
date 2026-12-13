<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>库存价值</h2>
        <p>按物料与仓库核算库存数量、平均成本与库存总价值</p>
      </div>
      <el-button v-permission="'finance:inventoryCost:generate'" type="primary" :icon="Refresh" @click="generate">
        重新核算
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="物料">
          <el-select v-model="query.itemId" clearable filterable placeholder="全部" style="width: 220px">
            <el-option v-for="item in itemOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="query.warehouseId" clearable placeholder="全部" style="width: 180px">
            <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe row-key="id" show-summary :summary-method="summary">
        <el-table-column prop="itemCode" label="物料编码" min-width="140" />
        <el-table-column prop="itemName" label="物料名称" min-width="160" />
        <el-table-column prop="warehouseName" label="仓库" min-width="130" />
        <el-table-column label="库存数量" width="120" align="right">
          <template #default="{ row }">{{ qty(row.quantity) }}</template>
        </el-table-column>
        <el-table-column label="平均成本" width="120" align="right">
          <template #default="{ row }">{{ money(row.avgCost) }}</template>
        </el-table-column>
        <el-table-column label="库存总成本" width="140" align="right">
          <template #default="{ row }">{{ money(row.totalCost) }}</template>
        </el-table-column>
        <el-table-column prop="lastCalcDate" label="核算日期" width="120" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="load"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { generateInventoryCosts, pageInventoryCosts } from '@/api/finance'
import { pageItems, pageWarehouses } from '@/api/masterdata'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ itemId: null, warehouseId: null })
const itemOptions = ref([])
const warehouseOptions = ref([])

const money = (value) => Number(value || 0).toFixed(2)
const qty = (value) => Number(value || 0).toFixed(4)

async function load() {
  loading.value = true
  try {
    const data = await pageInventoryCosts({
      page: page.value,
      pageSize: pageSize.value,
      itemId: query.itemId ?? undefined,
      warehouseId: query.warehouseId ?? undefined,
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}
function search() {
  page.value = 1
  load()
}
function resetQuery() {
  query.itemId = null
  query.warehouseId = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  load()
}
function summary({ columns, data }) {
  const sums = []
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }
    if (column.label === '库存总成本') {
      sums[index] = money(data.reduce((sum, row) => sum + Number(row.totalCost || 0), 0))
      return
    }
    sums[index] = ''
  })
  return sums
}
async function generate() {
  await ElMessageBox.confirm('确定按当前库存与物料成本价重新核算库存价值吗？', '提示', { type: 'warning' })
  const count = await generateInventoryCosts()
  ElMessage.success(`库存价值已重新核算，共 ${count} 条`)
  load()
}

onMounted(async () => {
  const [items, warehouses] = await Promise.all([
    pageItems({ page: 1, pageSize: 1000 }),
    pageWarehouses({ page: 1, pageSize: 200 }),
  ])
  itemOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
  }))
  warehouseOptions.value = (warehouses.list || []).map((item) => ({
    value: item.id,
    label: `${item.warehouseCode} - ${item.warehouseName}`,
  }))
  load()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
}
.page-head h2 {
  margin: 0;
  color: var(--txt-primary);
}
.page-head p {
  margin: 6px 0 0;
  color: var(--txt-secondary);
  font-size: 13px;
}
.filter-card :deep(.el-form-item) {
  margin-bottom: 0;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
