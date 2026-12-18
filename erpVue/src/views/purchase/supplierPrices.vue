<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>历史价格</h2>
        <p>按物料与供应商记录历次采购价格，供比价与成本核算参考</p>
      </div>
      <el-button v-permission="'purchase:price:add'" type="primary" :icon="Plus" @click="openCreate">
        新增价格
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="供应商">
          <el-select v-model="query.supplierId" clearable filterable placeholder="全部" style="width: 200px">
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="物料">
          <el-select v-model="query.itemId" clearable filterable placeholder="全部" style="width: 220px">
            <el-option v-for="item in itemOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="有效" :value="1" />
            <el-option label="失效" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe row-key="id">
        <el-table-column prop="supplierName" label="供应商" min-width="160" />
        <el-table-column prop="itemCode" label="物料编码" min-width="140" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column label="价格" width="110" align="right">
          <template #default="{ row }">{{ money(row.price) }}</template>
        </el-table-column>
        <el-table-column prop="currency" label="币种" width="80" align="center" />
        <el-table-column prop="effectiveDate" label="生效日期" width="120" />
        <el-table-column prop="expireDate" label="失效日期" width="120" />
        <el-table-column prop="sourceTypeText" label="来源" width="100" />
        <el-table-column prop="orderNo" label="来源订单" min-width="140" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '有效' : '失效' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openHistory(row)">历史</el-button>
            <el-button link type="primary" @click="openCompare(row)">比价</el-button>
            <el-button v-permission="'purchase:price:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-permission="'purchase:price:delete'" link type="danger" @click="removeRow(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑历史价格' : '新增历史价格'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" filterable style="width: 100%">
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="物料" prop="itemId">
          <el-select v-model="form.itemId" filterable style="width: 100%">
            <el-option v-for="item in itemOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number controls-position="right" v-model="form.price" :min="0" :precision="4" style="width: 100%" />
        </el-form-item>
        <el-form-item label="币种">
          <el-input v-model="form.currency" placeholder="CNY" />
        </el-form-item>
        <el-form-item label="生效日期">
          <el-date-picker v-model="form.effectiveDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="失效日期">
          <el-date-picker v-model="form.expireDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="historyVisible" title="物料历史价格" width="820px" destroy-on-close @closed="disposePriceChart">
      <p class="history-title">{{ historyTitle }}</p>
      <div ref="priceChartRef" class="price-chart"></div>
      <el-table :data="historyList" border size="small">
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column label="价格" width="110" align="right">
          <template #default="{ row }">{{ money(row.price) }}</template>
        </el-table-column>
        <el-table-column prop="currency" label="币种" width="80" align="center" />
        <el-table-column prop="effectiveDate" label="生效日期" width="120" />
        <el-table-column prop="expireDate" label="失效日期" width="120" />
        <el-table-column prop="sourceTypeText" label="来源" width="100" />
        <el-table-column prop="orderNo" label="来源订单" min-width="140" />
      </el-table>
    </el-dialog>

    <el-dialog v-model="compareVisible" title="供应商比价" width="620px" destroy-on-close>
      <p class="history-title">{{ compareTitle }}</p>
      <el-table :data="compareList" border size="small" empty-text="暂无价格数据">
        <el-table-column prop="supplierName" label="供应商" min-width="180" />
        <el-table-column label="最新价格" width="120" align="right">
          <template #default="{ row }">{{ money(row.price) }} {{ row.currency || '' }}</template>
        </el-table-column>
        <el-table-column prop="effectiveDate" label="生效日期" width="120" />
        <el-table-column label="对比" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.lowest" type="success" size="small">最低价</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { nextTick, onMounted, onUnmounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  compareSupplierPrices,
  createSupplierPrice,
  deleteSupplierPrice,
  getPriceHistory,
  pageSupplierPrices,
  updateSupplierPrice,
} from '@/api/purchase'
import { pageItems, pageSuppliers } from '@/api/masterdata'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ supplierId: null, itemId: null, status: null })

const supplierOptions = ref([])
const itemOptions = ref([])

const money = (value) => Number(value || 0).toFixed(2)

async function load() {
  loading.value = true
  try {
    const data = await pageSupplierPrices({
      page: page.value,
      pageSize: pageSize.value,
      supplierId: query.supplierId ?? undefined,
      itemId: query.itemId ?? undefined,
      status: query.status ?? undefined,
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
  query.supplierId = null
  query.itemId = null
  query.status = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  load()
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()
const today = () => new Date().toISOString().slice(0, 10)
const form = reactive({
  supplierId: null,
  itemId: null,
  price: 0,
  currency: 'CNY',
  effectiveDate: today(),
  expireDate: null,
  status: 1,
  remark: '',
})
const rules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  itemId: [{ required: true, message: '请选择物料', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
}

function resetForm() {
  Object.assign(form, {
    supplierId: null,
    itemId: null,
    price: 0,
    currency: 'CNY',
    effectiveDate: today(),
    expireDate: null,
    status: 1,
    remark: '',
  })
}
function openCreate() {
  isEdit.value = false
  editId.value = null
  resetForm()
  dialogVisible.value = true
}
function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  Object.assign(form, {
    supplierId: row.supplierId,
    itemId: row.itemId,
    price: row.price,
    currency: row.currency || 'CNY',
    effectiveDate: row.effectiveDate,
    expireDate: row.expireDate,
    status: row.status,
    remark: row.remark || '',
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      supplierId: form.supplierId,
      itemId: form.itemId,
      price: form.price,
      currency: form.currency,
      effectiveDate: form.effectiveDate,
      expireDate: form.expireDate || undefined,
      status: form.status,
      remark: form.remark,
    }
    if (isEdit.value) {
      await updateSupplierPrice(editId.value, payload)
      ElMessage.success('价格已更新')
    } else {
      await createSupplierPrice(payload)
      ElMessage.success('价格已新增')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function removeRow(row) {
  await ElMessageBox.confirm('确定删除这条历史价格吗？', '提示', { type: 'warning' })
  await deleteSupplierPrice(row.id)
  ElMessage.success('已删除')
  load()
}

const compareVisible = ref(false)
const compareList = ref([])
const compareTitle = ref('')
async function openCompare(row) {
  compareTitle.value = `${row.itemCode} - ${row.itemName} 供应商比价（取各供应商最新价格）`
  compareList.value = await compareSupplierPrices(row.itemId)
  compareVisible.value = true
}

const historyVisible = ref(false)
const historyList = ref([])
const historyTitle = ref('')
const priceChartRef = ref()
let priceChart = null
async function openHistory(row) {
  historyTitle.value = `${row.itemCode} - ${row.itemName} 的历史价格`
  historyList.value = await getPriceHistory(row.supplierId, row.itemId)
  historyVisible.value = true
  await nextTick()
  renderPriceChart()
}
function renderPriceChart() {
  if (!priceChartRef.value) return
  if (!priceChart) priceChart = echarts.init(priceChartRef.value)
  const rows = [...(historyList.value || [])].sort((a, b) =>
    String(a.effectiveDate || '').localeCompare(String(b.effectiveDate || '')))
  priceChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const index = params[0]?.dataIndex ?? 0
        const row = rows[index] || {}
        return `${row.effectiveDate}<br/>${row.supplierName || ''}：${money(row.price)} ${row.currency || ''}`
      },
    },
    grid: { left: 60, right: 30, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: rows.map((item) => item.effectiveDate) },
    yAxis: { type: 'value', name: '价格' },
    series: [
      {
        name: '价格',
        type: 'line',
        smooth: true,
        symbolSize: 6,
        itemStyle: { color: '#6c5ce7' },
        areaStyle: { opacity: 0.12 },
        data: rows.map((item) => Number(item.price || 0)),
      },
    ],
  })
  priceChart.resize()
}
function disposePriceChart() {
  priceChart?.dispose()
  priceChart = null
}
onUnmounted(disposePriceChart)

onMounted(async () => {
  const [suppliers, items] = await Promise.all([
    pageSuppliers({ page: 1, pageSize: 1000 }),
    pageItems({ page: 1, pageSize: 1000 }),
  ])
  supplierOptions.value = (suppliers.list || []).map((item) => ({
    value: item.id,
    label: `${item.supplierCode} - ${item.supplierName}`,
  }))
  itemOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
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
.price-chart {
  height: 220px;
  margin-bottom: 12px;
}
.history-title {
  margin: 0 0 12px;
  color: var(--txt-secondary);
}
</style>
