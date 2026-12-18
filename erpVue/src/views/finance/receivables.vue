<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>应收管理</h2>
        <p>销售应收登记、收款核销与逾期跟踪</p>
      </div>
      <div class="page-actions">
        <el-button @click="openAging">账龄分析</el-button>
        <el-button v-permission="'finance:receivable:add'" type="primary" :icon="Plus" @click="openCreate">
          新增应收
        </el-button>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="应收单号" clearable style="width: 180px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="客户">
          <el-select v-model="query.customerId" clearable filterable placeholder="全部" style="width: 200px">
            <el-option v-for="item in customerOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px">
            <el-option label="未收" :value="0" />
            <el-option label="部分收款" :value="1" />
            <el-option label="已收清" :value="2" />
            <el-option label="逾期" :value="3" />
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
        <el-table-column prop="receivableNo" label="应收单号" min-width="140" />
        <el-table-column prop="salesOrderNo" label="销售订单" min-width="140" />
        <el-table-column prop="customerName" label="客户" min-width="150" />
        <el-table-column label="应收金额" width="120" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column label="已收金额" width="120" align="right">
          <template #default="{ row }">{{ money(row.receivedAmount) }}</template>
        </el-table-column>
        <el-table-column label="应收余额" width="120" align="right">
          <template #default="{ row }">{{ money(row.balanceAmount) }}</template>
        </el-table-column>
        <el-table-column prop="dueDate" label="到期日期" width="115" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.statusText)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="Number(row.balanceAmount) > 0"
              v-permission="'finance:payment:add'"
              link
              type="success"
              @click="openReceive(row)"
            >
              收款
            </el-button>
            <el-button
              v-if="Number(row.receivedAmount) === 0"
              v-permission="'finance:receivable:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="Number(row.receivedAmount) === 0"
              v-permission="'finance:receivable:delete'"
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑应收' : '新增应收'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="销售订单" prop="salesOrderId">
          <el-select v-model="form.salesOrderId" filterable style="width: 100%" @change="onOrderChange">
            <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="客户" prop="customerId">
          <el-select v-model="form.customerId" filterable style="width: 100%">
            <el-option v-for="item in customerOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="应收金额" prop="amount">
          <el-input-number controls-position="right" v-model="form.amount" :min="0.01" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="到期日期">
          <el-date-picker v-model="form.dueDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="部门">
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
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="receiveVisible" title="登记收款" width="520px" destroy-on-close>
      <el-descriptions :column="2" border size="small" style="margin-bottom: 14px">
        <el-descriptions-item label="应收单号">{{ receiveRow.receivableNo }}</el-descriptions-item>
        <el-descriptions-item label="应收余额">{{ money(receiveRow.balanceAmount) }}</el-descriptions-item>
      </el-descriptions>
      <el-form ref="receiveFormRef" :model="receiveForm" :rules="receiveRules" label-width="100px">
        <el-form-item label="收款金额" prop="amount">
          <el-input-number controls-position="right" v-model="receiveForm.amount" :min="0.01" :max="Number(receiveRow.balanceAmount || 0)" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="收款日期" prop="paymentDate">
          <el-date-picker v-model="receiveForm.paymentDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="收款方式">
          <el-select v-model="receiveForm.paymentMethod" style="width: 100%">
            <el-option label="银行转账" value="银行转账" />
            <el-option label="现金" value="现金" />
            <el-option label="承兑汇票" value="承兑汇票" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="外部流水号">
          <el-input v-model="receiveForm.referenceNo" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="receiveForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="receiveVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReceive">确认收款</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="agingVisible" title="应收账龄分析" width="760px" destroy-on-close @closed="disposeAgingChart">
      <p class="aging-total">未收余额合计：<b>{{ money(aging.total) }}</b></p>
      <div ref="agingChartRef" class="aging-chart"></div>
      <el-table :data="aging.buckets || []" border size="small">
        <el-table-column prop="label" label="账龄区间" min-width="160" />
        <el-table-column prop="count" label="笔数" width="100" align="center" />
        <el-table-column label="金额" width="160" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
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
  createPayment,
  createReceivable,
  deleteReceivable,
  getCustomerRefs,
  getReceivableAging,
  getSalesOrderRefs,
  pageReceivables,
  updateReceivable,
} from '@/api/finance'
import { getDeptTree } from '@/api/system'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', status: null, customerId: null })
const customerOptions = ref([])
const salesOrders = ref([])
const orderOptions = ref([])
const deptTree = ref([])

const money = (value) => Number(value || 0).toFixed(2)
const statusTag = (text) => ({ 未收: 'info', 部分收款: 'warning', 已收清: 'success', 逾期: 'danger' }[text] || 'info')

async function load() {
  loading.value = true
  try {
    const data = await pageReceivables({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      status: query.status ?? undefined,
      customerId: query.customerId ?? undefined,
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
  query.customerId = null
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
  salesOrderId: null,
  customerId: null,
  amount: 0,
  dueDate: null,
  deptId: null,
  remark: '',
})
const rules = {
  salesOrderId: [{ required: true, message: '请选择销售订单', trigger: 'change' }],
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  amount: [{ required: true, message: '请输入应收金额', trigger: 'blur' }],
}

function openCreate() {
  isEdit.value = false
  editId.value = null
  Object.assign(form, { salesOrderId: null, customerId: null, amount: 0, dueDate: null, deptId: null, remark: '' })
  dialogVisible.value = true
}
function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  Object.assign(form, {
    salesOrderId: row.salesOrderId,
    customerId: row.customerId,
    amount: row.amount,
    dueDate: row.dueDate,
    deptId: row.deptId,
    remark: row.remark || '',
  })
  dialogVisible.value = true
}
function onOrderChange() {
  const order = salesOrders.value.find((item) => item.id === form.salesOrderId)
  if (order) {
    form.customerId = order.customerId
    if (!form.amount) form.amount = Number(order.totalAmount || 0)
  }
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      salesOrderId: form.salesOrderId,
      customerId: form.customerId,
      amount: form.amount,
      dueDate: form.dueDate || undefined,
      deptId: form.deptId || undefined,
      remark: form.remark,
    }
    if (isEdit.value) {
      await updateReceivable(editId.value, payload)
      ElMessage.success('应收账已更新')
    } else {
      await createReceivable(payload)
      ElMessage.success('应收账已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除应收账“${row.receivableNo}”吗？`, '提示', { type: 'warning' })
  await deleteReceivable(row.id)
  ElMessage.success('应收账已删除')
  load()
}

const agingVisible = ref(false)
const aging = ref({ total: 0, buckets: [] })
const agingChartRef = ref()
let agingChart = null
async function openAging() {
  aging.value = await getReceivableAging()
  agingVisible.value = true
  await nextTick()
  renderAgingChart()
}
function renderAgingChart() {
  if (!agingChartRef.value) return
  if (!agingChart) agingChart = echarts.init(agingChartRef.value)
  const buckets = aging.value.buckets || []
  agingChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 60, right: 20, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: buckets.map((item) => item.label) },
    yAxis: { type: 'value', name: '金额' },
    series: [
      {
        name: '应收余额',
        type: 'bar',
        barWidth: 30,
        itemStyle: { color: '#e6a23c' },
        label: { show: true, position: 'top', formatter: (p) => money(p.value) },
        data: buckets.map((item) => Number(item.amount || 0)),
      },
    ],
  })
  agingChart.resize()
}
function disposeAgingChart() {
  agingChart?.dispose()
  agingChart = null
}
onUnmounted(disposeAgingChart)

const receiveVisible = ref(false)
const receiveRow = ref({})
const receiveFormRef = ref()
const receiveForm = reactive({ amount: 0, paymentDate: today(), paymentMethod: '银行转账', referenceNo: '', remark: '' })
const receiveRules = {
  amount: [{ required: true, message: '请输入收款金额', trigger: 'blur' }],
  paymentDate: [{ required: true, message: '请选择收款日期', trigger: 'change' }],
}
function openReceive(row) {
  receiveRow.value = row
  Object.assign(receiveForm, {
    amount: Number(row.balanceAmount || 0),
    paymentDate: today(),
    paymentMethod: '银行转账',
    referenceNo: '',
    remark: '',
  })
  receiveVisible.value = true
}
async function submitReceive() {
  await receiveFormRef.value.validate()
  submitting.value = true
  try {
    await createPayment({
      paymentType: 1,
      receivableId: receiveRow.value.id,
      amount: receiveForm.amount,
      paymentDate: receiveForm.paymentDate,
      paymentMethod: receiveForm.paymentMethod,
      referenceNo: receiveForm.referenceNo,
      remark: receiveForm.remark,
    })
    ElMessage.success('收款已登记，应收余额已更新')
    receiveVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  const [orders, customers, depts] = await Promise.all([
    getSalesOrderRefs(),
    getCustomerRefs(),
    getDeptTree(),
  ])
  salesOrders.value = orders || []
  orderOptions.value = (orders || []).map((item) => ({
    value: item.id,
    label: `${item.orderNo}（${money(item.totalAmount)}）`,
  }))
  customerOptions.value = (customers || []).map((item) => ({
    value: item.id,
    label: `${item.customerCode} - ${item.customerName}`,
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
.page-actions {
  display: flex;
  gap: 10px;
}
.aging-total {
  margin: 0 0 10px;
  color: var(--txt-secondary);
}
.aging-chart {
  height: 260px;
  margin-bottom: 14px;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
