<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>应付管理</h2>
        <p>采购应付登记、付款核销与逾期跟踪</p>
      </div>
      <el-button v-permission="'finance:payable:add'" type="primary" :icon="Plus" @click="openCreate">
        新增应付
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="应付单号" clearable style="width: 180px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="query.supplierId" clearable filterable placeholder="全部" style="width: 200px">
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px">
            <el-option label="未付" :value="0" />
            <el-option label="部分付款" :value="1" />
            <el-option label="已付清" :value="2" />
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
        <el-table-column prop="payableNo" label="应付单号" min-width="140" />
        <el-table-column prop="purchaseOrderNo" label="采购订单" min-width="140" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column label="应付金额" width="120" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column label="已付金额" width="120" align="right">
          <template #default="{ row }">{{ money(row.paidAmount) }}</template>
        </el-table-column>
        <el-table-column label="应付余额" width="120" align="right">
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
              @click="openPay(row)"
            >
              付款
            </el-button>
            <el-button
              v-if="Number(row.paidAmount) === 0"
              v-permission="'finance:payable:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="Number(row.paidAmount) === 0"
              v-permission="'finance:payable:delete'"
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑应付' : '新增应付'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="采购订单" prop="purchaseOrderId">
          <el-select v-model="form.purchaseOrderId" filterable style="width: 100%" @change="onOrderChange">
            <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" disabled style="width: 100%">
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="应付金额" prop="amount">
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

    <el-dialog v-model="payVisible" title="登记付款" width="520px" destroy-on-close>
      <el-descriptions :column="2" border size="small" style="margin-bottom: 14px">
        <el-descriptions-item label="应付单号">{{ payRow.payableNo }}</el-descriptions-item>
        <el-descriptions-item label="应付余额">{{ money(payRow.balanceAmount) }}</el-descriptions-item>
      </el-descriptions>
      <el-form ref="payFormRef" :model="payForm" :rules="payRules" label-width="100px">
        <el-form-item label="付款金额" prop="amount">
          <el-input-number controls-position="right" v-model="payForm.amount" :min="0.01" :max="Number(payRow.balanceAmount || 0)" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="付款日期" prop="paymentDate">
          <el-date-picker v-model="payForm.paymentDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="付款方式">
          <el-select v-model="payForm.paymentMethod" style="width: 100%">
            <el-option label="银行转账" value="银行转账" />
            <el-option label="现金" value="现金" />
            <el-option label="承兑汇票" value="承兑汇票" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="外部流水号">
          <el-input v-model="payForm.referenceNo" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="payForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitPay">确认付款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  createPayable,
  createPayment,
  deletePayable,
  pagePayables,
  updatePayable,
} from '@/api/finance'
import { pageOrders } from '@/api/purchase'
import { pageSuppliers } from '@/api/masterdata'
import { getDeptTree } from '@/api/system'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', status: null, supplierId: null })
const supplierOptions = ref([])
const orderOptions = ref([])
const purchaseOrders = ref([])
const deptTree = ref([])

const money = (value) => Number(value || 0).toFixed(2)
const statusTag = (text) => ({ 未付: 'info', 部分付款: 'warning', 已付清: 'success', 逾期: 'danger' }[text] || 'info')

async function load() {
  loading.value = true
  try {
    const data = await pagePayables({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      status: query.status ?? undefined,
      supplierId: query.supplierId ?? undefined,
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
  query.supplierId = null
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
  purchaseOrderId: null,
  supplierId: null,
  amount: 0,
  dueDate: null,
  deptId: null,
  remark: '',
})
const rules = {
  purchaseOrderId: [{ required: true, message: '请选择采购订单', trigger: 'change' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  amount: [{ required: true, message: '请输入应付金额', trigger: 'blur' }],
}

function openCreate() {
  isEdit.value = false
  editId.value = null
  Object.assign(form, { purchaseOrderId: null, supplierId: null, amount: 0, dueDate: null, deptId: null, remark: '' })
  dialogVisible.value = true
}
function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  Object.assign(form, {
    purchaseOrderId: row.purchaseOrderId,
    supplierId: row.supplierId,
    amount: row.amount,
    dueDate: row.dueDate,
    deptId: row.deptId,
    remark: row.remark || '',
  })
  dialogVisible.value = true
}
function onOrderChange() {
  const order = purchaseOrders.value.find((item) => item.id === form.purchaseOrderId)
  if (order) {
    form.supplierId = order.supplierId
    if (!form.amount) form.amount = Number(order.totalAmount || 0)
    if (!form.dueDate) {
      const base = new Date()
      base.setDate(base.getDate() + 30)
      form.dueDate = base.toISOString().slice(0, 10)
    }
  }
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      purchaseOrderId: form.purchaseOrderId,
      supplierId: form.supplierId,
      amount: form.amount,
      dueDate: form.dueDate || undefined,
      deptId: form.deptId || undefined,
      remark: form.remark,
    }
    if (isEdit.value) {
      await updatePayable(editId.value, payload)
      ElMessage.success('应付账已更新')
    } else {
      await createPayable(payload)
      ElMessage.success('应付账已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除应付账“${row.payableNo}”吗？`, '提示', { type: 'warning' })
  await deletePayable(row.id)
  ElMessage.success('应付账已删除')
  load()
}

const payVisible = ref(false)
const payRow = ref({})
const payFormRef = ref()
const payForm = reactive({ amount: 0, paymentDate: today(), paymentMethod: '银行转账', referenceNo: '', remark: '' })
const payRules = {
  amount: [{ required: true, message: '请输入付款金额', trigger: 'blur' }],
  paymentDate: [{ required: true, message: '请选择付款日期', trigger: 'change' }],
}
function openPay(row) {
  payRow.value = row
  Object.assign(payForm, {
    amount: Number(row.balanceAmount || 0),
    paymentDate: today(),
    paymentMethod: '银行转账',
    referenceNo: '',
    remark: '',
  })
  payVisible.value = true
}
async function submitPay() {
  await payFormRef.value.validate()
  submitting.value = true
  try {
    await createPayment({
      paymentType: 2,
      payableId: payRow.value.id,
      amount: payForm.amount,
      paymentDate: payForm.paymentDate,
      paymentMethod: payForm.paymentMethod,
      referenceNo: payForm.referenceNo,
      remark: payForm.remark,
    })
    ElMessage.success('付款已登记，应付余额已更新')
    payVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  const [orders, suppliers, depts] = await Promise.all([
    pageOrders({ page: 1, pageSize: 500 }),
    pageSuppliers({ page: 1, pageSize: 500 }),
    getDeptTree(),
  ])
  purchaseOrders.value = (orders.list || []).filter((item) => item.status !== 4)
  orderOptions.value = purchaseOrders.value.map((item) => ({
    value: item.id,
    label: `${item.orderNo}（${item.supplierName || ''} / ${money(item.totalAmount)}）`,
  }))
  supplierOptions.value = (suppliers.list || []).map((item) => ({
    value: item.id,
    label: `${item.supplierCode} - ${item.supplierName}`,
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
</style>
