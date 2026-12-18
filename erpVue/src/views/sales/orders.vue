<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>销售订单</h2>
        <p>客户下单、订单明细、确认与应收生成</p>
      </div>
      <div class="page-actions">
        <el-button @click="openProfitTrend">利润趋势</el-button>
        <el-button v-permission="'sales:order:add'" type="primary" :icon="Plus" @click="openCreate">
          新增销售订单
        </el-button>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="销售单号" clearable style="width: 190px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="客户">
          <el-select v-model="query.customerId" clearable filterable placeholder="全部" style="width: 200px">
            <el-option v-for="item in customerOptions" :key="item.value" :label="item.label" :value="item.value" />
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
        <el-table-column prop="orderNo" label="销售单号" min-width="150" />
        <el-table-column prop="customerName" label="客户" min-width="180" />
        <el-table-column prop="orderDate" label="下单日期" width="115" />
        <el-table-column prop="expectedDate" label="预计发货" width="115" />
        <el-table-column label="订单金额" width="120" align="right">
          <template #default="{ row }">{{ money(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column prop="itemCount" label="明细数" width="85" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="380" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'sales:order:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'sales:order:confirm'"
              link
              type="success"
              @click="confirmRow(row)"
            >
              确认
            </el-button>
            <el-button
              v-if="row.status === 1 || row.status === 2"
              v-permission="'sales:order:confirm'"
              link
              type="warning"
              @click="openShip(row)"
            >
              发货
            </el-button>
            <el-button
              v-if="row.status !== 4"
              v-permission="'finance:receivable:add'"
              link
              type="warning"
              @click="toReceivable(row)"
            >
              生成应收
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'sales:order:confirm'"
              link
              type="danger"
              @click="cancelRow(row)"
            >
              取消
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 4"
              v-permission="'sales:order:delete'"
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑销售订单' : '新增销售订单'" width="min(1180px, 94vw)" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="客户" prop="customerId">
              <el-select v-model="form.customerId" filterable style="width: 100%">
                <el-option v-for="item in customerOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="下单日期" prop="orderDate">
              <el-date-picker v-model="form.orderDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="预计发货">
              <el-date-picker v-model="form.expectedDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="销售部门">
              <el-tree-select
                v-model="form.deptId"
                :data="deptTree"
                :props="{ label: 'deptName', children: 'children' }"
                node-key="id"
                check-strictly
                clearable
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="销售员">
              <el-select v-model="form.operatorId" clearable filterable style="width: 100%">
                <el-option v-for="item in employeeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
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
        <span>订单明细</span>
        <el-button size="small" type="primary" plain @click="addDetail">添加物料</el-button>
      </div>
      <el-table :data="form.items" border size="small" row-key="key">
        <el-table-column label="物料" min-width="180">
          <template #default="{ row }">
            <el-select v-model="row.itemId" filterable style="width: 100%">
              <el-option v-for="item in itemOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="150">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.quantity" :min="0.0001" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="单价" width="150">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.unitPrice" :min="0" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="金额" width="100" align="right">
          <template #default="{ row }">{{ money((row.quantity || 0) * (row.unitPrice || 0)) }}</template>
        </el-table-column>
        <el-table-column label="预估成本" width="100" align="right">
          <template #default="{ $index }">
            <el-tooltip :content="lineAt($index).note || '按 BOM 成本估算'" placement="top">
              <span>{{ money(lineAt($index).estimatedCost) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="预估毛利" width="100" align="right">
          <template #default="{ $index }">
            <span :class="marginClass(lineAt($index).grossMarginRate)">{{ money(lineAt($index).grossProfit) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="毛利率" width="80" align="right">
          <template #default="{ $index }">
            <span :class="marginClass(lineAt($index).grossMarginRate)">{{ rateText(lineAt($index).grossMarginRate) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="130">
          <template #default="{ row }"><el-input v-model="row.remark" size="small" /></template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center" fixed="right">
          <template #default="{ $index }">
            <el-button link type="danger" size="small" @click="form.items.splice($index, 1)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="total-line">
        订单总金额：{{ money(formTotal) }}
        <template v-if="estimate">
          <span class="estimate-item">预估成本 {{ money(estimate.estimatedCost) }}</span>
          <span class="estimate-item">
            预估毛利
            <span :class="marginClass(estimate.grossMarginRate)">{{ money(estimate.grossProfit) }}</span>
          </span>
          <span class="estimate-item">
            预估毛利率
            <span :class="marginClass(estimate.grossMarginRate)">{{ rateText(estimate.grossMarginRate) }}</span>
          </span>
        </template>
      </div>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="销售订单详情" width="min(1100px, 94vw)" destroy-on-close>
      <el-descriptions :column="4" border size="small">
        <el-descriptions-item label="销售单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="客户">{{ detail.customerName }}</el-descriptions-item>
        <el-descriptions-item label="下单日期">{{ detail.orderDate }}</el-descriptions-item>
        <el-descriptions-item label="预计发货">{{ detail.expectedDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">{{ money(detail.totalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
        <el-descriptions-item label="销售员">{{ detail.operatorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="销售部门">{{ detail.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="4">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detailEstimate" class="detail-estimate">
        <span>预估收入 {{ money(detailEstimate.revenue) }}</span>
        <span>预估成本 {{ money(detailEstimate.estimatedCost) }}</span>
        <span>
          预估毛利
          <b :class="marginClass(detailEstimate.grossMarginRate)">{{ money(detailEstimate.grossProfit) }}</b>
        </span>
        <span>
          毛利率
          <b :class="marginClass(detailEstimate.grossMarginRate)">{{ rateText(detailEstimate.grossMarginRate) }}</b>
        </span>
      </div>
      <el-table :data="detail.items || []" border size="small" style="margin-top: 14px">
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="quantity" label="数量" width="100" align="right" />
        <el-table-column prop="shippedQuantity" label="已发数量" width="110" align="right" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column label="单价" width="110" align="right">
          <template #default="{ row }">{{ money(row.unitPrice) }}</template>
        </el-table-column>
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="shipVisible" title="销售订单发货" width="min(760px, 94vw)" destroy-on-close>
      <el-descriptions :column="2" border size="small" style="margin-bottom: 14px">
        <el-descriptions-item label="销售单号">{{ shipOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="客户">{{ shipOrder.customerName }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="shipItems" border size="small">
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column label="订购数量" width="110" align="right">
          <template #default="{ row }">{{ Number(row.quantity || 0).toFixed(4) }}</template>
        </el-table-column>
        <el-table-column label="已发数量" width="110" align="right">
          <template #default="{ row }">{{ Number(row.shippedQuantity || 0).toFixed(4) }}</template>
        </el-table-column>
        <el-table-column label="本次发货" width="150">
          <template #default="{ row }">
            <el-input-number controls-position="right"
              v-model="row.shipQty"
              :min="0"
              :max="Number(row.quantity || 0) - Number(row.shippedQuantity || 0)"
              :precision="4"
              size="small"
              style="width: 100%"
            />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitShip">确认发货</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="trendVisible" title="销售订单利润趋势（近 6 个月）" width="820px" destroy-on-close @closed="disposeTrendChart">
      <div ref="trendChartRef" class="trend-chart"></div>
      <el-table :data="trendList" border size="small">
        <el-table-column prop="period" label="期间" width="110" />
        <el-table-column label="收入" align="right">
          <template #default="{ row }">{{ money(row.revenue) }}</template>
        </el-table-column>
        <el-table-column label="预估成本" align="right">
          <template #default="{ row }">{{ money(row.estimatedCost) }}</template>
        </el-table-column>
        <el-table-column label="预估毛利" align="right">
          <template #default="{ row }">
            <span :class="Number(row.grossProfit) < 0 ? 'margin-loss' : 'margin-good'">{{ money(row.grossProfit) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="毛利率" width="100" align="right">
          <template #default="{ row }">{{ Number(row.grossMarginRate || 0).toFixed(2) }}%</template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数" width="80" align="center" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  cancelSalesOrder,
  confirmSalesOrder,
  createSalesOrder,
  deleteSalesOrder,
  estimateSalesOrder,
  getSalesOrder,
  getSalesProfitTrend,
  pageCustomers,
  pageSalesOrders,
  shipSalesOrder,
  updateSalesOrder,
} from '@/api/sales'
import { pageItems } from '@/api/masterdata'
import { pageEmployees } from '@/api/hr'
import { getDeptTree } from '@/api/system'
import { createReceivable } from '@/api/finance'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', customerId: null, status: null })
const route = useRoute()
if (route.query.status !== undefined) query.status = Number(route.query.status)
const customerOptions = ref([])
const itemOptions = ref([])
const employeeOptions = ref([])
const deptTree = ref([])

const statusOptions = [
  { value: 0, label: '待确认' },
  { value: 1, label: '已确认' },
  { value: 2, label: '部分发货' },
  { value: 3, label: '已完成' },
  { value: 4, label: '已取消' },
]
const statusTag = (value) => ({ 0: 'info', 1: 'primary', 2: 'warning', 3: 'success', 4: 'info' }[value] || 'info')
const money = (value) => Number(value || 0).toFixed(2)

async function load() {
  loading.value = true
  try {
    const data = await pageSalesOrders({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      customerId: query.customerId ?? undefined,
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
  query.customerId = null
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
  customerId: null,
  orderDate: today(),
  expectedDate: null,
  deptId: null,
  operatorId: null,
  remark: '',
  items: [],
})
const rules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  orderDate: [{ required: true, message: '请选择下单日期', trigger: 'change' }],
}
const formTotal = computed(() =>
  form.items.reduce((sum, item) => sum + Number(item.quantity || 0) * Number(item.unitPrice || 0), 0),
)
const estimate = ref(null)
let estimateTimer = null
watch(
  () => form.items.map((item) => [item.itemId, item.quantity, item.unitPrice]),
  () => {
    clearTimeout(estimateTimer)
    estimateTimer = setTimeout(loadEstimate, 300)
  },
  { deep: true },
)
async function loadEstimate() {
  const items = form.items.filter((item) => item.itemId && Number(item.quantity) > 0)
  if (!items.length) {
    estimate.value = null
    return
  }
  try {
    estimate.value = await estimateSalesOrder({
      items: items.map((item) => ({
        itemId: item.itemId,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
      })),
    })
  } catch {
    estimate.value = null
  }
}
function lineAt(index) {
  return estimate.value?.lines?.[index] || {}
}
function rateText(value) {
  return `${Number(value || 0).toFixed(2)}%`
}
function marginClass(value) {
  const rate = Number(value || 0)
  if (rate < 0) return 'margin-loss'
  if (rate < 10) return 'margin-warn'
  return 'margin-good'
}

function resetForm() {
  Object.assign(form, {
    customerId: null,
    orderDate: today(),
    expectedDate: null,
    deptId: null,
    operatorId: null,
    remark: '',
    items: [],
  })
}
function addDetail() {
  form.items.push({ key: detailKey++, itemId: null, quantity: 1, unitPrice: 0, remark: '' })
}
function openCreate() {
  isEdit.value = false
  editId.value = null
  resetForm()
  estimate.value = null
  addDetail()
  dialogVisible.value = true
}
async function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  const data = await getSalesOrder(row.id)
  Object.assign(form, {
    customerId: data.customerId,
    orderDate: data.orderDate,
    expectedDate: data.expectedDate,
    deptId: data.deptId,
    operatorId: data.operatorId,
    remark: data.remark || '',
    items: (data.items || []).map((item) => ({
      key: detailKey++,
      itemId: item.itemId,
      quantity: item.quantity,
      unitPrice: item.unitPrice,
      remark: item.remark,
    })),
  })
  dialogVisible.value = true
  loadEstimate()
}
async function submit() {
  await formRef.value.validate()
  if (!form.items.length) {
    ElMessage.warning('请至少添加一条订单明细')
    return
  }
  if (form.items.some((item) => !item.itemId)) {
    ElMessage.warning('请选择所有明细的物料')
    return
  }
  if (estimate.value && Number(estimate.value.grossMarginRate) < 10) {
    const rate = rateText(estimate.value.grossMarginRate)
    await ElMessageBox.confirm(
      `当前预估毛利率为 ${rate}，确定保存该订单吗？`,
      Number(estimate.value.grossMarginRate) < 0 ? '亏损提示' : '毛利提示',
      { type: Number(estimate.value.grossMarginRate) < 0 ? 'error' : 'warning' },
    )
  }
  submitting.value = true
  try {
    const payload = {
      customerId: form.customerId,
      orderDate: form.orderDate,
      expectedDate: form.expectedDate || undefined,
      deptId: form.deptId || undefined,
      operatorId: form.operatorId || undefined,
      remark: form.remark,
      items: form.items.map((item) => ({
        itemId: item.itemId,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
        remark: item.remark,
      })),
    }
    if (isEdit.value) {
      await updateSalesOrder(editId.value, payload)
      ElMessage.success('销售订单已更新')
    } else {
      await createSalesOrder(payload)
      ElMessage.success('销售订单已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function confirmRow(row) {
  let generateReceivable = false
  try {
    await ElMessageBox.confirm(
      `确定确认销售订单“${row.orderNo}”吗？`,
      '确认销售订单',
      {
        confirmButtonText: '确认并生成应收',
        cancelButtonText: '仅确认',
        distinguishCancelAndClose: true,
        type: 'warning',
      },
    )
    generateReceivable = true
  } catch (action) {
    if (action !== 'cancel') return
  }
  await confirmSalesOrder(row.id, generateReceivable)
  ElMessage.success(generateReceivable ? '销售订单已确认，应收账款已生成' : '销售订单已确认')
  load()
}
async function cancelRow(row) {
  await ElMessageBox.confirm(`确定取消销售订单“${row.orderNo}”吗？`, '提示', { type: 'warning' })
  await cancelSalesOrder(row.id)
  ElMessage.success('销售订单已取消')
  load()
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除销售订单“${row.orderNo}”吗？`, '提示', { type: 'warning' })
  await deleteSalesOrder(row.id)
  ElMessage.success('销售订单已删除')
  load()
}
async function toReceivable(row) {
  const result = await ElMessageBox.prompt('请输入应收到期日期（yyyy-MM-dd）', '生成应收', {
    inputValue: new Date(Date.now() + 30 * 86400000).toISOString().slice(0, 10),
  })
  await createReceivable({
    salesOrderId: row.id,
    customerId: row.customerId,
    amount: row.totalAmount,
    dueDate: result.value,
    remark: `由销售订单 ${row.orderNo} 生成`,
  })
  ElMessage.success('应收账已生成，请到成本财务 → 应收管理查看')
}

const detailVisible = ref(false)
const detail = ref({})
const detailEstimate = ref(null)
async function openDetail(row) {
  detail.value = await getSalesOrder(row.id)
  detailEstimate.value = null
  if (detail.value.items?.length) {
    try {
      detailEstimate.value = await estimateSalesOrder({
        items: detail.value.items.map((item) => ({
          itemId: item.itemId,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
        })),
      })
    } catch {
      detailEstimate.value = null
    }
  }
  detailVisible.value = true
}

const shipVisible = ref(false)
const shipOrder = ref({})
const shipItems = ref([])
async function openShip(row) {
  const detail = await getSalesOrder(row.id)
  shipOrder.value = detail
  shipItems.value = (detail.items || []).map((item) => ({
    ...item,
    shipQty: Math.max(0, Number(item.quantity || 0) - Number(item.shippedQuantity || 0)),
  }))
  shipVisible.value = true
}
async function submitShip() {
  const rows = shipItems.value.filter((item) => Number(item.shipQty || 0) > 0)
  if (!rows.length) {
    ElMessage.warning('请填写至少一条发货数量')
    return
  }
  submitting.value = true
  try {
    await shipSalesOrder(shipOrder.value.id, {
      items: rows.map((item) => ({ itemId: item.itemId, quantity: item.shipQty })),
    })
    ElMessage.success('发货已登记')
    shipVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const trendVisible = ref(false)
const trendList = ref([])
const trendChartRef = ref()
let trendChart = null
async function openProfitTrend() {
  trendList.value = await getSalesProfitTrend(6)
  trendVisible.value = true
  await nextTick()
  renderTrendChart()
}
function renderTrendChart() {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  const rows = trendList.value || []
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['收入', '预估成本', '预估毛利'], top: 0 },
    grid: { left: 65, right: 25, top: 45, bottom: 35 },
    xAxis: { type: 'category', data: rows.map((row) => row.period) },
    yAxis: { type: 'value' },
    series: [
      { name: '收入', type: 'bar', barWidth: 18, itemStyle: { color: '#409eff' }, data: rows.map((row) => Number(row.revenue || 0)) },
      { name: '预估成本', type: 'bar', barWidth: 18, itemStyle: { color: '#e6a23c' }, data: rows.map((row) => Number(row.estimatedCost || 0)) },
      { name: '预估毛利', type: 'line', smooth: true, itemStyle: { color: '#67c23a' }, data: rows.map((row) => Number(row.grossProfit || 0)) },
    ],
  })
  trendChart.resize()
}
function disposeTrendChart() {
  trendChart?.dispose()
  trendChart = null
}
onUnmounted(disposeTrendChart)

onMounted(async () => {
  const [customers, items, employees, depts] = await Promise.all([
    pageCustomers({ page: 1, pageSize: 500, status: 1 }),
    pageItems({ page: 1, pageSize: 1000 }),
    pageEmployees({ page: 1, pageSize: 1000 }),
    getDeptTree(),
  ])
  customerOptions.value = (customers.list || []).map((item) => ({
    value: item.id,
    label: `${item.customerCode} - ${item.customerName}`,
  }))
  itemOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
  }))
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  deptTree.value = depts || []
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
.total-line {
  margin-top: 12px;
  text-align: right;
  font-weight: 600;
  color: var(--txt-primary);
}
.estimate-item {
  margin-left: 16px;
  font-weight: 400;
  font-size: 13px;
  color: var(--txt-secondary);
}
.detail-estimate {
  display: flex;
  gap: 24px;
  margin-top: 12px;
  padding: 10px 14px;
  border-radius: 6px;
  background: #f5f7fa;
  font-size: 13px;
  color: var(--txt-secondary);
}
.margin-good {
  color: #67c23a;
}
.margin-warn {
  color: #e6a23c;
}
.margin-loss {
  color: #f56c6c;
}
.page-actions {
  display: flex;
  gap: 10px;
}
.trend-chart {
  height: 280px;
  margin-bottom: 14px;
}
</style>
