<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>工单成本</h2>
        <p>材料成本 + 人工成本 + 制造费用分摊，自动核算工单成本</p>
      </div>
      <div class="actions">
        <el-button v-permission="'finance:workOrderCost:generate'" type="primary" :icon="Refresh" @click="generateAll">
          批量核算
        </el-button>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="工单号" clearable style="width: 200px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe row-key="id">
        <el-table-column prop="orderNo" label="工单号" min-width="140" />
        <el-table-column prop="productName" label="产品" min-width="150" />
        <el-table-column label="材料成本" width="120" align="right">
          <template #default="{ row }">{{ money(row.materialCost) }}</template>
        </el-table-column>
        <el-table-column label="人工成本" width="120" align="right">
          <template #default="{ row }">{{ money(row.laborCost) }}</template>
        </el-table-column>
        <el-table-column label="制造费用" width="120" align="right">
          <template #default="{ row }">{{ money(row.overheadCost) }}</template>
        </el-table-column>
        <el-table-column label="总成本" width="120" align="right">
          <template #default="{ row }"><b>{{ money(row.totalCost) }}</b></template>
        </el-table-column>
        <el-table-column label="单位成本" width="110" align="right">
          <template #default="{ row }">{{ money(row.unitCost) }}</template>
        </el-table-column>
        <el-table-column label="完工数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.completedQuantity) }}</template>
        </el-table-column>
        <el-table-column prop="calcDate" label="核算日期" width="115" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'finance:workOrderCost:generate'" link type="primary" @click="generateRow(row)">
              重新核算
            </el-button>
          </template>
        </el-table-column>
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
import {
  generateAllWorkOrderCosts,
  generateWorkOrderCost,
  pageWorkOrderCosts,
} from '@/api/finance'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '' })

const money = (value) => Number(value || 0).toFixed(2)
const qty = (value) => Number(value || 0).toFixed(4)

async function load() {
  loading.value = true
  try {
    const data = await pageWorkOrderCosts({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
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
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  load()
}
async function generateRow(row) {
  await ElMessageBox.confirm(`确定重新核算工单“${row.orderNo}”的成本吗？`, '提示', { type: 'warning' })
  await generateWorkOrderCost(row.workOrderId)
  ElMessage.success('工单成本已重新核算')
  load()
}
async function generateAll() {
  await ElMessageBox.confirm('确定批量核算所有已下达/生产/完工工单的成本吗？', '提示', { type: 'warning' })
  const count = await generateAllWorkOrderCosts()
  ElMessage.success(`已核算 ${count} 个工单成本`)
  load()
}

onMounted(load)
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
.actions {
  display: flex;
  gap: 10px;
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
