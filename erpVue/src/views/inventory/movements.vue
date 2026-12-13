<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>库存流水</h2>
        <p>入库、出库、盘盈盘亏等库存变动的完整记录</p>
      </div>
      <el-button v-permission="'inventory:movement:list'" :icon="Download" @click="exportMovements">导出</el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="来源单号 / 备注" clearable style="width: 190px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.movementType" clearable placeholder="全部" style="width: 140px">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="query.warehouseId" clearable placeholder="全部" style="width: 160px">
            <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始"
            end-placeholder="结束"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe row-key="id">
        <el-table-column label="时间" width="165">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="itemCode" label="物料编码" min-width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="140" />
        <el-table-column prop="warehouseName" label="仓库" min-width="110" />
        <el-table-column prop="locationCode" label="库位" width="100" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.movementType)" size="small">{{ row.movementTypeText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="100" align="right">
          <template #default="{ row }">{{ qty(row.quantity) }}</template>
        </el-table-column>
        <el-table-column label="变动前" width="100" align="right">
          <template #default="{ row }">{{ qty(row.beforeQuantity) }}</template>
        </el-table-column>
        <el-table-column label="变动后" width="100" align="right">
          <template #default="{ row }">{{ qty(row.afterQuantity) }}</template>
        </el-table-column>
        <el-table-column prop="referenceNo" label="来源单号" min-width="140" />
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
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
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import { pageMovements } from '@/api/inventory'
import { exportCsv } from '@/utils/export'
import { pageWarehouses } from '@/api/masterdata'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const dateRange = ref(null)
const query = reactive({ keyword: '', movementType: null, warehouseId: null })
const warehouseOptions = ref([])

const typeOptions = [
  { value: 1, label: '采购入库' },
  { value: 2, label: '生产入库' },
  { value: 3, label: '其他入库' },
  { value: 4, label: '生产领料' },
  { value: 5, label: '销售出库' },
  { value: 6, label: '其他出库' },
  { value: 7, label: '盘盈' },
  { value: 8, label: '盘亏' },
  { value: 9, label: '调整' },
]
const typeTag = (type) => (type <= 3 ? 'success' : type <= 6 ? 'warning' : 'danger')
const qty = (value) => Number(value || 0).toFixed(4)
const formatTime = (value) => (value ? String(value).replace('T', ' ').slice(0, 19) : '-')

async function load() {
  loading.value = true
  try {
    const data = await pageMovements({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      movementType: query.movementType ?? undefined,
      warehouseId: query.warehouseId ?? undefined,
      startDate: dateRange.value?.[0] || undefined,
      endDate: dateRange.value?.[1] || undefined,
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
  query.keyword = ''
  query.movementType = null
  query.warehouseId = null
  dateRange.value = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  load()
}
async function exportMovements() {
  const data = await pageMovements({
    page: 1,
    pageSize: 5000,
    keyword: query.keyword || undefined,
    movementType: query.movementType ?? undefined,
    warehouseId: query.warehouseId ?? undefined,
    startDate: dateRange.value?.[0] || undefined,
    endDate: dateRange.value?.[1] || undefined,
  })
  exportCsv('库存流水.csv', [
    { label: '时间', value: (row) => formatTime(row.createdAt) },
    { label: '物料编码', prop: 'itemCode' },
    { label: '物料名称', prop: 'itemName' },
    { label: '仓库', prop: 'warehouseName' },
    { label: '库位', prop: 'locationCode' },
    { label: '类型', prop: 'movementTypeText' },
    { label: '数量', value: (row) => qty(row.quantity) },
    { label: '变动前', value: (row) => qty(row.beforeQuantity) },
    { label: '变动后', value: (row) => qty(row.afterQuantity) },
    { label: '来源单号', prop: 'referenceNo' },
    { label: '操作人', prop: 'operatorName' },
    { label: '备注', prop: 'remark' },
  ], data.list || [])
}

onMounted(async () => {
  const warehouses = await pageWarehouses({ page: 1, pageSize: 200 })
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
