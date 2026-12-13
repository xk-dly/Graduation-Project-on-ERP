<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>出库管理</h2>
        <p>生产领料、销售出库与其他出库，完成前校验可用库存</p>
      </div>
      <el-button v-permission="'inventory:outbound:add'" type="primary" :icon="Plus" @click="openCreate">
        新增出库单
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="出库单号 / 来源单号" clearable style="width: 210px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" clearable placeholder="全部" style="width: 150px">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="query.warehouseId" clearable placeholder="全部" style="width: 160px">
            <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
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
        <el-table-column prop="outboundNo" label="出库单号" min-width="150" />
        <el-table-column prop="outboundTypeText" label="类型" width="120" />
        <el-table-column prop="warehouseName" label="仓库" min-width="120" />
        <el-table-column prop="sourceOrderNo" label="来源单号" min-width="140" />
        <el-table-column prop="outboundDate" label="出库日期" width="115" />
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">{{ money(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="95" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'inventory:outbound:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'inventory:outbound:complete'"
              link
              type="success"
              @click="completeRow(row)"
            >
              完成出库
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'inventory:outbound:complete'"
              link
              type="warning"
              @click="cancelRow(row)"
            >
              取消
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 3"
              v-permission="'inventory:outbound:delete'"
              link
              type="danger"
              @click="removeRow(row)"
            >
              删除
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑出库单' : '新增出库单'" width="1020px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="出库类型" prop="outboundType">
              <el-select v-model="form.outboundType" style="width: 100%">
                <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="出库仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" style="width: 100%" @change="onWarehouseChange">
                <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="出库日期" prop="outboundDate">
              <el-date-picker v-model="form.outboundDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="操作员">
              <el-select v-model="form.operatorId" clearable filterable style="width: 100%">
                <el-option v-for="item in employeeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="来源单号">
              <el-input v-model="form.sourceOrderNo" placeholder="可选，如工单/销售单" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="备注">
              <el-input v-model="form.remark" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div class="detail-head">
        <span>出库明细</span>
        <el-button size="small" type="primary" plain :disabled="!form.warehouseId" @click="addDetail">添加物料</el-button>
      </div>
      <el-table :data="form.items" border size="small" row-key="key">
        <el-table-column label="物料" min-width="210">
          <template #default="{ row }">
            <el-select v-model="row.itemId" filterable style="width: 100%" @change="loadRowStock(row)">
              <el-option v-for="item in itemOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="库位" min-width="150">
          <template #default="{ row }">
            <el-select v-model="row.locationId" filterable style="width: 100%" @change="recalcAvailable(row)">
              <el-option v-for="item in locationOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="批次" width="110">
          <template #default="{ row }"><el-input v-model="row.batchNo" size="small" @change="recalcAvailable(row)" /></template>
        </el-table-column>
        <el-table-column label="可用库存" width="110" align="right">
          <template #default="{ row }">{{ qty(row.available) }}</template>
        </el-table-column>
        <el-table-column label="数量" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="0.0001" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="单位成本" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.unitCost" :min="0" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="70" align="center">
          <template #default="{ $index }">
            <el-button link type="danger" size="small" @click="form.items.splice($index, 1)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="出库单详情" width="900px" destroy-on-close>
      <el-descriptions :column="3" border size="small">
        <el-descriptions-item label="出库单号">{{ detail.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ detail.outboundTypeText }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="出库日期">{{ detail.outboundDate }}</el-descriptions-item>
        <el-descriptions-item label="来源单号">{{ detail.sourceOrderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作员">{{ detail.operatorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border size="small" style="margin-top: 14px">
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="locationCode" label="库位" width="110" />
        <el-table-column prop="batchNo" label="批次" width="100" />
        <el-table-column prop="quantity" label="数量" width="100" align="right" />
        <el-table-column label="单位成本" width="110" align="right">
          <template #default="{ row }">{{ money(row.unitCost) }}</template>
        </el-table-column>
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  cancelOutbound,
  completeOutbound,
  createOutbound,
  deleteOutbound,
  getOutbound,
  listStock,
  pageOutbounds,
  updateOutbound,
} from '@/api/inventory'
import { pageEmployees } from '@/api/hr'
import { pageItems, pageLocations, pageWarehouses } from '@/api/masterdata'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', type: null, warehouseId: null, status: null })

const warehouseOptions = ref([])
const employeeOptions = ref([])
const itemOptions = ref([])
const itemMap = ref({})
const locationOptions = ref([])

const typeOptions = [
  { value: 1, label: '生产领料' },
  { value: 2, label: '销售出库' },
  { value: 3, label: '其他出库' },
]
const statusOptions = [
  { value: 0, label: '草稿' },
  { value: 1, label: '待审核' },
  { value: 2, label: '已完成' },
  { value: 3, label: '已取消' },
]
const statusTag = (value) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'info' }[value] || 'info')
const money = (value) => Number(value || 0).toFixed(2)
const qty = (value) => Number(value || 0).toFixed(4)

async function load() {
  loading.value = true
  try {
    const data = await pageOutbounds({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      type: query.type ?? undefined,
      warehouseId: query.warehouseId ?? undefined,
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
  query.keyword = ''
  query.type = null
  query.warehouseId = null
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
let detailKey = 1
const today = () => new Date().toISOString().slice(0, 10)
const form = reactive({
  outboundType: 1,
  warehouseId: null,
  outboundDate: today(),
  operatorId: null,
  sourceOrderNo: '',
  remark: '',
  items: [],
})
const rules = {
  outboundType: [{ required: true, message: '请选择出库类型', trigger: 'change' }],
  warehouseId: [{ required: true, message: '请选择出库仓库', trigger: 'change' }],
  outboundDate: [{ required: true, message: '请选择出库日期', trigger: 'change' }],
}

function resetForm() {
  Object.assign(form, {
    outboundType: 1,
    warehouseId: null,
    outboundDate: today(),
    operatorId: null,
    sourceOrderNo: '',
    remark: '',
    items: [],
  })
  locationOptions.value = []
}
function addDetail() {
  form.items.push({
    key: detailKey++,
    itemId: null,
    locationId: null,
    batchNo: '',
    quantity: 1,
    unitCost: 0,
    available: 0,
    stocks: [],
  })
}
async function loadRowStock(row) {
  const item = itemMap.value[row.itemId]
  if (item) {
    row.unitCost = Number(item.costPrice || item.purchasePrice || 0)
  }
  if (!form.warehouseId || !row.itemId) {
    row.stocks = []
    row.available = 0
    return
  }
  row.stocks = await listStock({ warehouseId: form.warehouseId, itemId: row.itemId })
  recalcAvailable(row)
}
function recalcAvailable(row) {
  const matched = (row.stocks || []).filter((stock) =>
    (!row.locationId || stock.locationId === row.locationId)
    && (row.batchNo === undefined || row.batchNo === '' || stock.batchNo === row.batchNo))
  row.available = matched.reduce((sum, stock) => sum + Number(stock.availableQuantity || 0), 0)
}
async function onWarehouseChange() {
  form.items.forEach((row) => {
    row.locationId = null
    row.available = 0
    row.stocks = []
  })
  await loadLocations(form.warehouseId)
}
async function loadLocations(warehouseId) {
  if (!warehouseId) {
    locationOptions.value = []
    return
  }
  const data = await pageLocations({ page: 1, pageSize: 500, warehouseId })
  locationOptions.value = (data.list || []).map((item) => ({
    value: item.id,
    label: `${item.locationCode} - ${item.locationName}`,
  }))
}
function openCreate() {
  isEdit.value = false
  editId.value = null
  resetForm()
  dialogVisible.value = true
}
async function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  const data = await getOutbound(row.id)
  await loadLocations(data.warehouseId)
  Object.assign(form, {
    outboundType: data.outboundType,
    warehouseId: data.warehouseId,
    outboundDate: data.outboundDate,
    operatorId: data.operatorId,
    sourceOrderNo: data.sourceOrderNo || '',
    remark: data.remark || '',
    items: (data.items || []).map((item) => ({
      key: detailKey++,
      itemId: item.itemId,
      locationId: item.locationId,
      batchNo: item.batchNo,
      quantity: item.quantity,
      unitCost: item.unitCost,
      available: 0,
      stocks: [],
    })),
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  if (!form.items.length) {
    ElMessage.warning('请至少添加一条出库明细')
    return
  }
  if (form.items.some((item) => !item.itemId || !item.locationId)) {
    ElMessage.warning('请选择所有明细的物料和库位')
    return
  }
  submitting.value = true
  try {
    const payload = {
      outboundType: form.outboundType,
      warehouseId: form.warehouseId,
      outboundDate: form.outboundDate,
      operatorId: form.operatorId || undefined,
      sourceOrderNo: form.sourceOrderNo || undefined,
      remark: form.remark,
      items: form.items.map((item) => ({
        itemId: item.itemId,
        locationId: item.locationId,
        batchNo: item.batchNo,
        quantity: item.quantity,
        unitCost: item.unitCost,
      })),
    }
    if (isEdit.value) {
      await updateOutbound(editId.value, payload)
      ElMessage.success('出库单已更新')
    } else {
      await createOutbound(payload)
      ElMessage.success('出库单已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function completeRow(row) {
  await ElMessageBox.confirm(`确定完成出库“${row.outboundNo}”吗？完成后会扣减库存并写入流水。`, '提示', { type: 'warning' })
  await completeOutbound(row.id)
  ElMessage.success('出库已完成')
  load()
}
async function cancelRow(row) {
  await ElMessageBox.confirm(`确定取消出库“${row.outboundNo}”吗？`, '提示', { type: 'warning' })
  await cancelOutbound(row.id)
  ElMessage.success('出库已取消')
  load()
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除出库单“${row.outboundNo}”吗？`, '提示', { type: 'warning' })
  await deleteOutbound(row.id)
  ElMessage.success('出库单已删除')
  load()
}

const detailVisible = ref(false)
const detail = ref({})
async function openDetail(row) {
  detail.value = await getOutbound(row.id)
  detailVisible.value = true
}

onMounted(async () => {
  const [warehouses, employees, items] = await Promise.all([
    pageWarehouses({ page: 1, pageSize: 200 }),
    pageEmployees({ page: 1, pageSize: 1000 }),
    pageItems({ page: 1, pageSize: 1000 }),
  ])
  warehouseOptions.value = (warehouses.list || []).map((item) => ({
    value: item.id,
    label: `${item.warehouseCode} - ${item.warehouseName}`,
  }))
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  itemOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
  }))
  itemMap.value = Object.fromEntries((items.list || []).map((item) => [item.id, item]))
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
.detail-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 18px 0 10px;
  font-weight: 600;
  color: var(--txt-primary);
}
</style>
