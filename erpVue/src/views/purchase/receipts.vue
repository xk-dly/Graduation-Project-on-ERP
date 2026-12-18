<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>到货验收</h2>
        <p>到货登记、合格/不合格数量验收与订单到货进度</p>
      </div>
      <el-button v-permission="'purchase:receipt:add'" type="primary" :icon="Plus" @click="openCreate">
        登记到货
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="验收单号" clearable style="width: 200px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="query.warehouseId" clearable placeholder="全部" style="width: 170px">
            <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px">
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
        <el-table-column prop="receiptNo" label="验收单号" min-width="150" />
        <el-table-column prop="orderNo" label="采购单号" min-width="150" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="warehouseName" label="入库仓库" min-width="120" />
        <el-table-column prop="receiptDate" label="到货日期" width="120" />
        <el-table-column prop="receiverName" label="验收人" width="100" />
        <el-table-column prop="itemCount" label="明细数" width="80" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ row.statusText || statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="290" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 2 && !row.inboundGenerated"
              v-permission="'inventory:inbound:add'"
              link
              type="success"
              @click="toInbound(row)"
            >
              生成入库单
            </el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'purchase:receipt:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'purchase:receipt:complete'"
              link
              type="success"
              @click="completeRow(row)"
            >
              完成验收
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'purchase:receipt:complete'"
              link
              type="warning"
              @click="cancelRow(row)"
            >
              取消
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 3"
              v-permission="'purchase:receipt:delete'"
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑到货验收' : '登记到货'" width="min(1100px, 94vw)" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="采购订单" prop="orderId">
              <el-select v-model="form.orderId" filterable :disabled="isEdit" style="width: 100%" @change="onOrderChange">
                <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="入库仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" filterable style="width: 100%">
                <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="到货日期" prop="receiptDate">
              <el-date-picker v-model="form.receiptDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="验收人">
              <el-select v-model="form.receiverId" clearable filterable style="width: 100%">
                <el-option v-for="item in employeeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="16">
            <el-form-item label="备注">
              <el-input v-model="form.remark" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div class="detail-head">
        <span>验收明细</span>
        <span class="hint">合格数量 + 不合格数量必须等于到货数量</span>
      </div>
      <el-table :data="form.items" border size="small" row-key="key">
        <el-table-column label="物料" min-width="220">
          <template #default="{ row }">{{ row.itemCode }} - {{ row.itemName }}</template>
        </el-table-column>
        <el-table-column label="订购数量" width="100" align="right">
          <template #default="{ row }">{{ row.quantity }}</template>
        </el-table-column>
        <el-table-column label="已收数量" width="100" align="right">
          <template #default="{ row }">{{ row.receivedQuantity || 0 }}</template>
        </el-table-column>
        <el-table-column label="到货数量" width="150">
          <template #default="{ row }">
            <el-input-number controls-position="right"
              v-model="row.receivedQty"
              :min="0"
              :precision="4"
              size="small"
              style="width: 100%"
              @change="onReceivedChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="合格数量" width="150">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.qualifiedQty" :min="0" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="不合格数量" width="150">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.rejectedQty" :min="0" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="140">
          <template #default="{ row }"><el-input v-model="row.remark" size="small" /></template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="到货验收详情" width="min(1180px, 94vw)" destroy-on-close>
      <el-descriptions :column="3" border size="small">
        <el-descriptions-item label="验收单号">{{ detail.receiptNo }}</el-descriptions-item>
        <el-descriptions-item label="采购单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="入库仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="到货日期">{{ detail.receiptDate }}</el-descriptions-item>
        <el-descriptions-item label="验收人">{{ detail.receiverName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border size="small" style="margin-top: 14px">
        <el-table-column prop="itemCode" label="物料编码" width="140" />
        <el-table-column prop="itemName" label="物料名称" min-width="160" />
        <el-table-column prop="receivedQty" label="到货数量" width="110" align="right" />
        <el-table-column prop="qualifiedQty" label="合格数量" width="110" align="right" />
        <el-table-column prop="rejectedQty" label="不合格数量" width="120" align="right" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="remark" label="备注" min-width="140" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  cancelReceipt,
  completeReceipt,
  createReceipt,
  deleteReceipt,
  getOrder,
  getReceipt,
  pageOrders,
  pageReceipts,
  updateReceipt,
} from '@/api/purchase'
import { pageWarehouses } from '@/api/masterdata'
import { createInboundFromReceipt } from '@/api/inventory'
import { pageEmployees } from '@/api/hr'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', status: null, warehouseId: null })
const route = useRoute()
if (route.query.status !== undefined) query.status = Number(route.query.status)

const warehouseOptions = ref([])
const employeeOptions = ref([])
const orderOptions = ref([])

const statusOptions = [
  { value: 0, label: '待验收' },
  { value: 1, label: '验收中' },
  { value: 2, label: '已完成' },
  { value: 3, label: '已取消' },
]
const statusText = (value) => statusOptions.find((item) => item.value === value)?.label || '-'
const statusTag = (value) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'info' }[value] || 'info')

async function load() {
  loading.value = true
  try {
    const data = await pageReceipts({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      status: query.status ?? undefined,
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
  query.keyword = ''
  query.status = null
  query.warehouseId = null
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
  orderId: null,
  warehouseId: null,
  receiptDate: today(),
  receiverId: null,
  remark: '',
  items: [],
})
const rules = {
  orderId: [{ required: true, message: '请选择采购订单', trigger: 'change' }],
  warehouseId: [{ required: true, message: '请选择入库仓库', trigger: 'change' }],
  receiptDate: [{ required: true, message: '请选择到货日期', trigger: 'change' }],
}

function resetForm() {
  Object.assign(form, {
    orderId: null,
    warehouseId: null,
    receiptDate: today(),
    receiverId: null,
    remark: '',
    items: [],
  })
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
  const detail = await getReceipt(row.id)
  const order = await getOrder(detail.orderId)
  form.orderId = detail.orderId
  form.warehouseId = detail.warehouseId
  form.receiptDate = detail.receiptDate
  form.receiverId = detail.receiverId
  form.remark = detail.remark || ''
  form.items = (detail.items || []).map((item) => {
    const poItem = (order.items || []).find((po) => po.id === item.poItemId) || {}
    return {
      key: detailKey++,
      poItemId: item.poItemId,
      itemId: item.itemId,
      itemCode: item.itemCode,
      itemName: item.itemName,
      quantity: poItem.quantity,
      receivedQuantity: poItem.receivedQuantity,
      receivedQty: item.receivedQty,
      qualifiedQty: item.qualifiedQty,
      rejectedQty: item.rejectedQty,
      remark: item.remark,
    }
  })
  dialogVisible.value = true
}
async function onOrderChange(id) {
  if (!id) {
    form.items = []
    return
  }
  const order = await getOrder(id)
  form.items = (order.items || []).map((item) => {
    const remain = Number(item.quantity || 0) - Number(item.receivedQuantity || 0)
    return {
      key: detailKey++,
      poItemId: item.id,
      itemId: item.itemId,
      itemCode: item.itemCode,
      itemName: item.itemName,
      quantity: item.quantity,
      receivedQuantity: item.receivedQuantity,
      receivedQty: remain > 0 ? remain : 0,
      qualifiedQty: remain > 0 ? remain : 0,
      rejectedQty: 0,
      remark: '',
    }
  })
}
function onReceivedChange(row) {
  row.qualifiedQty = row.receivedQty
  row.rejectedQty = 0
}
async function submit() {
  await formRef.value.validate()
  if (!form.items.length) {
    ElMessage.warning('采购订单没有可验收的明细')
    return
  }
  const rows = form.items.filter((item) => Number(item.receivedQty || 0) > 0)
  if (!rows.length) {
    ElMessage.warning('请至少填写一条到货数量')
    return
  }
  for (const row of rows) {
    const totalQty = Number(row.qualifiedQty || 0) + Number(row.rejectedQty || 0)
    if (Math.abs(totalQty - Number(row.receivedQty || 0)) > 0.00001) {
      ElMessage.warning(`物料“${row.itemName}”的合格 + 不合格数量必须等于到货数量`)
      return
    }
  }
  submitting.value = true
  try {
    const payload = {
      orderId: form.orderId,
      warehouseId: form.warehouseId,
      receiptDate: form.receiptDate,
      receiverId: form.receiverId || undefined,
      remark: form.remark,
      items: rows.map((row) => ({
        poItemId: row.poItemId,
        itemId: row.itemId,
        receivedQty: row.receivedQty,
        qualifiedQty: row.qualifiedQty,
        rejectedQty: row.rejectedQty,
        remark: row.remark,
      })),
    }
    if (isEdit.value) {
      await updateReceipt(editId.value, payload)
      ElMessage.success('到货验收已更新')
    } else {
      await createReceipt(payload)
      ElMessage.success('到货验收已登记')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function completeRow(row) {
  let createInbound = false
  try {
    await ElMessageBox.confirm(
      `确定完成验收“${row.receiptNo}”吗？可选择同时生成采购入库草稿。`,
      '完成验收',
      {
        confirmButtonText: '完成并生成入库',
        cancelButtonText: '仅完成',
        distinguishCancelAndClose: true,
        type: 'warning',
      },
    )
    createInbound = true
  } catch (action) {
    if (action !== 'cancel') return
  }
  await completeReceipt(row.id)
  if (createInbound) {
    try {
      const inbound = await createInboundFromReceipt(row.id)
      ElMessage.success(`验收已完成；入库草稿 ${inbound.inboundNo} 已生成，请到库存管理完成入库`)
    } catch (error) {
      ElMessage.warning(`验收已完成，但入库草稿生成失败：${error?.message || '请稍后手动生成'}`)
    }
  } else {
    ElMessage.success('验收已完成')
  }
  load()
}
async function cancelRow(row) {
  await ElMessageBox.confirm(`确定取消验收“${row.receiptNo}”吗？`, '提示', { type: 'warning' })
  await cancelReceipt(row.id)
  ElMessage.success('验收已取消')
  load()
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除验收单“${row.receiptNo}”吗？`, '提示', { type: 'warning' })
  await deleteReceipt(row.id)
  ElMessage.success('验收单已删除')
  load()
}

async function toInbound(row) {
  await ElMessageBox.confirm(
    `确定由验收单“${row.receiptNo}”生成采购入库单吗？生成后请到“库存管理 → 入库管理”完成入库。`,
    '提示',
    { type: 'warning' },
  )
  const inbound = await createInboundFromReceipt(row.id)
  ElMessage.success(`入库单 ${inbound.inboundNo} 已生成，请在入库管理中完成入库`)
}

const detailVisible = ref(false)
const detail = ref({})
async function openDetail(row) {
  detail.value = await getReceipt(row.id)
  detailVisible.value = true
}

async function loadOrders() {
  const data = await pageOrders({ page: 1, pageSize: 200 })
  orderOptions.value = (data.list || [])
    .filter((item) => item.status === 1 || item.status === 2)
    .map((item) => ({
      value: item.id,
      label: `${item.orderNo}（${item.supplierName || '-'}）`,
    }))
}

onMounted(async () => {
  const [warehouses, employees] = await Promise.all([
    pageWarehouses({ page: 1, pageSize: 200 }),
    pageEmployees({ page: 1, pageSize: 1000 }),
  ])
  warehouseOptions.value = (warehouses.list || []).map((item) => ({
    value: item.id,
    label: `${item.warehouseCode} - ${item.warehouseName}`,
  }))
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  await loadOrders()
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
.hint {
  font-weight: 400;
  font-size: 12px;
  color: var(--txt-secondary);
}
</style>
