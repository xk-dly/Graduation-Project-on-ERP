<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>库存查询</h2>
        <p>按仓库、物料查看实时库存与安全库存预警</p>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="物料编码 / 名称" clearable style="width: 200px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="query.warehouseId" clearable placeholder="全部" style="width: 160px">
            <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="仅看预警">
          <el-switch v-model="query.alertOnly" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe row-key="id">
        <el-table-column prop="itemCode" label="物料编码" min-width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="warehouseName" label="仓库" min-width="120" />
        <el-table-column prop="locationCode" label="库位" width="110" />
        <el-table-column prop="batchNo" label="批次" width="100" />
        <el-table-column label="库存数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.quantity) }}</template>
        </el-table-column>
        <el-table-column label="预留数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.reservedQuantity) }}</template>
        </el-table-column>
        <el-table-column label="可用数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.availableQuantity) }}</template>
        </el-table-column>
        <el-table-column label="安全库存" width="110" align="right">
          <template #default="{ row }">{{ qty(row.safetyStock) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.alert" type="danger" size="small">低于安全库存</el-tag>
            <el-tag v-else type="success" size="small">正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" width="70" align="center" />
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
import { useRoute } from 'vue-router'
import { Search, Refresh } from '@element-plus/icons-vue'
import { pageStock } from '@/api/inventory'
import { pageWarehouses } from '@/api/masterdata'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', warehouseId: null, alertOnly: false })
const route = useRoute()
query.alertOnly = route.query.alertOnly === 'true'
const warehouseOptions = ref([])

const qty = (value) => Number(value || 0).toFixed(4)

async function load() {
  loading.value = true
  try {
    const data = await pageStock({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      warehouseId: query.warehouseId ?? undefined,
      alertOnly: query.alertOnly || undefined,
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
  query.warehouseId = null
  query.alertOnly = false
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  load()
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
