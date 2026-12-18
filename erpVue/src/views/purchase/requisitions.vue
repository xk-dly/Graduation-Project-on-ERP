<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>采购申请</h2>
        <p>需求申请、提交审批与转采购订单</p>
      </div>
      <el-button v-permission="'purchase:requisition:add'" type="primary" :icon="Plus" @click="openCreate">
        新增采购申请
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="申请单号" clearable style="width: 200px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请部门">
          <el-select v-model="query.deptId" clearable filterable placeholder="全部" style="width: 160px">
            <el-option v-for="item in deptOptions" :key="item.value" :label="item.label" :value="item.value" />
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
        <el-table-column prop="requisitionNo" label="申请单号" min-width="140" />
        <el-table-column prop="deptName" label="申请部门" min-width="110" />
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="applyDate" label="申请日期" width="120" />
        <el-table-column prop="requiredDate" label="需求日期" width="120" />
        <el-table-column label="预估金额" width="120" align="right">
          <template #default="{ row }">{{ money(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ row.statusText || statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0 || row.status === 3"
              v-permission="'purchase:requisition:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 3"
              v-permission="'purchase:requisition:submit'"
              link
              type="warning"
              @click="submitRow(row)"
            >
              提交
            </el-button>
            <el-button
              v-if="row.status === 1"
              v-permission="'purchase:requisition:audit'"
              link
              type="success"
              @click="openAudit(row)"
            >
              审批
            </el-button>
            <el-button
              v-if="row.status === 2"
              v-permission="'purchase:order:add'"
              link
              type="primary"
              @click="openConvert(row)"
            >
              转采购订单
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 3 || row.status === 5"
              v-permission="'purchase:requisition:delete'"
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑采购申请' : '新增采购申请'" width="min(1100px, 94vw)" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="申请部门">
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
            <el-form-item label="申请人">
              <el-select v-model="form.applicantId" clearable filterable style="width: 100%">
                <el-option v-for="item in employeeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="申请日期" prop="applyDate">
              <el-date-picker v-model="form.applyDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="需求日期">
              <el-date-picker v-model="form.requiredDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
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
        <span>申请明细</span>
        <el-button size="small" type="primary" plain @click="addDetail">添加物料</el-button>
      </div>
      <el-table :data="form.items" border size="small" row-key="key">
        <el-table-column label="物料" min-width="240">
          <template #default="{ row }">
            <el-select v-model="row.itemId" filterable style="width: 100%">
              <el-option v-for="item in itemOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="155">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.quantity" :min="0.0001" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="预估单价" width="155">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.estimatedPrice" :min="0" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="预估金额" width="110" align="right">
          <template #default="{ row }">{{ money((row.quantity || 0) * (row.estimatedPrice || 0)) }}</template>
        </el-table-column>
        <el-table-column label="用途" min-width="140">
          <template #default="{ row }"><el-input v-model="row.purpose" size="small" /></template>
        </el-table-column>
        <el-table-column label="备注" min-width="120">
          <template #default="{ row }"><el-input v-model="row.remark" size="small" /></template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center" fixed="right">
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

    <el-dialog v-model="detailVisible" title="采购申请详情" width="min(1100px, 94vw)" destroy-on-close>
      <el-descriptions :column="3" border size="small">
        <el-descriptions-item label="申请单号">{{ detail.requisitionNo }}</el-descriptions-item>
        <el-descriptions-item label="申请部门">{{ detail.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detail.applicantName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ detail.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="需求日期">{{ detail.requiredDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ detail.auditedByName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ formatTime(detail.auditedAt) }}</el-descriptions-item>
        <el-descriptions-item label="审批意见">{{ detail.auditRemark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="3">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border size="small" style="margin-top: 14px">
        <el-table-column prop="itemCode" label="物料编码" width="140" />
        <el-table-column prop="itemName" label="物料名称" min-width="160" />
        <el-table-column prop="quantity" label="数量" width="100" align="right" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column label="预估单价" width="110" align="right">
          <template #default="{ row }">{{ money(row.estimatedPrice) }}</template>
        </el-table-column>
        <el-table-column label="预估金额" width="110" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途" min-width="140" />
      </el-table>
    </el-dialog>

    <el-dialog v-model="auditVisible" title="审批采购申请" width="460px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="审批结果">
          <el-radio-group v-model="auditForm.approved">
            <el-radio :value="true">通过</el-radio>
            <el-radio :value="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="auditForm.approved" label="转采购订单">
          <el-checkbox v-model="auditForm.createOrder">通过后生成采购订单草稿</el-checkbox>
        </el-form-item>
        <el-form-item v-if="auditForm.approved && auditForm.createOrder" label="供应商">
          <el-select v-model="auditForm.supplierId" filterable style="width: 100%">
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="auditForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitAudit">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="convertVisible" title="转采购订单" width="520px" destroy-on-close>
      <el-form ref="convertFormRef" :model="convertForm" :rules="convertRules" label-width="100px">
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="convertForm.supplierId" filterable style="width: 100%">
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="下单日期">
          <el-date-picker v-model="convertForm.orderDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预计到货">
          <el-date-picker v-model="convertForm.expectedDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="convertForm.remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="convertVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitConvert">生成订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  auditRequisition,
  convertRequisition,
  createRequisition,
  deleteRequisition,
  getRequisition,
  pageRequisitions,
  submitRequisition,
  updateRequisition,
} from '@/api/purchase'
import { pageItems, pageSuppliers } from '@/api/masterdata'
import { pageEmployees } from '@/api/hr'
import { getDeptTree } from '@/api/system'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', status: null, deptId: null })
const route = useRoute()
if (route.query.status !== undefined) query.status = Number(route.query.status)

const itemOptions = ref([])
const employeeOptions = ref([])
const deptTree = ref([])
const deptOptions = ref([])
const supplierOptions = ref([])

const statusOptions = [
  { value: 0, label: '草稿' },
  { value: 1, label: '待审批' },
  { value: 2, label: '已审批' },
  { value: 3, label: '已拒绝' },
  { value: 4, label: '已转订单' },
  { value: 5, label: '已取消' },
]
const statusText = (value) => statusOptions.find((item) => item.value === value)?.label || '-'
const statusTag = (value) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: 'primary', 5: 'info' }[value] || 'info')
const money = (value) => Number(value || 0).toFixed(2)
const formatTime = (value) => (value ? String(value).replace('T', ' ').slice(0, 19) : '-')

async function load() {
  loading.value = true
  try {
    const data = await pageRequisitions({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      status: query.status ?? undefined,
      deptId: query.deptId ?? undefined,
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
  query.deptId = null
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
  deptId: null,
  applicantId: null,
  applyDate: today(),
  requiredDate: null,
  remark: '',
  items: [],
})
const rules = {
  applyDate: [{ required: true, message: '请选择申请日期', trigger: 'change' }],
}

function resetForm() {
  Object.assign(form, {
    deptId: null,
    applicantId: null,
    applyDate: today(),
    requiredDate: null,
    remark: '',
    items: [],
  })
}
function addDetail() {
  form.items.push({ key: detailKey++, itemId: null, quantity: 1, estimatedPrice: 0, purpose: '', remark: '' })
}
function openCreate() {
  isEdit.value = false
  editId.value = null
  resetForm()
  addDetail()
  dialogVisible.value = true
}
async function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  const detail = await getRequisition(row.id)
  Object.assign(form, {
    deptId: detail.deptId,
    applicantId: detail.applicantId,
    applyDate: detail.applyDate,
    requiredDate: detail.requiredDate,
    remark: detail.remark || '',
    items: (detail.items || []).map((item) => ({
      key: detailKey++,
      itemId: item.itemId,
      quantity: item.quantity,
      estimatedPrice: item.estimatedPrice,
      purpose: item.purpose,
      remark: item.remark,
    })),
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  if (!form.items.length) {
    ElMessage.warning('请至少添加一条采购明细')
    return
  }
  if (form.items.some((item) => !item.itemId)) {
    ElMessage.warning('请选择所有明细的物料')
    return
  }
  submitting.value = true
  try {
    const payload = {
      deptId: form.deptId || undefined,
      applicantId: form.applicantId || undefined,
      applyDate: form.applyDate,
      requiredDate: form.requiredDate || undefined,
      remark: form.remark,
      items: form.items.map((item) => ({
        itemId: item.itemId,
        quantity: item.quantity,
        estimatedPrice: item.estimatedPrice,
        purpose: item.purpose,
        remark: item.remark,
      })),
    }
    if (isEdit.value) {
      await updateRequisition(editId.value, payload)
      ElMessage.success('采购申请已更新')
    } else {
      await createRequisition(payload)
      ElMessage.success('采购申请已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除采购申请“${row.requisitionNo}”吗？`, '提示', { type: 'warning' })
  await deleteRequisition(row.id)
  ElMessage.success('采购申请已删除')
  load()
}
async function submitRow(row) {
  await ElMessageBox.confirm(`确定提交采购申请“${row.requisitionNo}”审批吗？`, '提示', { type: 'warning' })
  await submitRequisition(row.id)
  ElMessage.success('已提交审批')
  load()
}

const detailVisible = ref(false)
const detail = ref({})
async function openDetail(row) {
  detail.value = await getRequisition(row.id)
  detailVisible.value = true
}

const auditVisible = ref(false)
const auditId = ref(null)
const auditForm = reactive({ approved: true, remark: '', createOrder: false, supplierId: null })
function openAudit(row) {
  auditId.value = row.id
  auditForm.approved = true
  auditForm.remark = ''
  auditForm.createOrder = false
  auditForm.supplierId = null
  auditVisible.value = true
}
async function submitAudit() {
  if (auditForm.approved && auditForm.createOrder && !auditForm.supplierId) {
    ElMessage.warning('请选择转采购订单的供应商')
    return
  }
  submitting.value = true
  try {
    await auditRequisition(auditId.value, {
      approved: auditForm.approved,
      remark: auditForm.remark,
      createOrder: auditForm.approved && auditForm.createOrder,
      supplierId: auditForm.supplierId || undefined,
    })
    ElMessage.success(auditForm.approved && auditForm.createOrder
      ? '审批通过，采购订单草稿已生成'
      : '审批完成')
    auditVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const convertVisible = ref(false)
const convertRow = ref({})
const convertFormRef = ref()
const convertForm = reactive({ supplierId: null, orderDate: null, expectedDate: null, remark: '' })
const convertRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
}
function openConvert(row) {
  convertRow.value = row
  Object.assign(convertForm, {
    supplierId: null,
    orderDate: new Date().toISOString().slice(0, 10),
    expectedDate: null,
    remark: '',
  })
  convertVisible.value = true
}
async function submitConvert() {
  await convertFormRef.value.validate()
  submitting.value = true
  try {
    const order = await convertRequisition(convertRow.value.id, {
      supplierId: convertForm.supplierId,
      orderDate: convertForm.orderDate || undefined,
      expectedDate: convertForm.expectedDate || undefined,
      remark: convertForm.remark || undefined,
    })
    ElMessage.success(`采购订单 ${order.orderNo} 已生成（草稿）`)
    convertVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

function flattenDept(nodes, result = []) {
  for (const node of nodes || []) {
    result.push({ value: node.id, label: node.deptName })
    if (node.children?.length) flattenDept(node.children, result)
  }
  return result
}

function applyShortagePrefill() {
  if (route.query.createFromShortage !== '1') return false
  const raw = sessionStorage.getItem('erp_requisition_prefill')
  sessionStorage.removeItem('erp_requisition_prefill')
  if (!raw) return false
  try {
    const data = JSON.parse(raw)
    if (!data.items?.length) return false
    openCreate()
    form.remark = data.remark || ''
    form.items = data.items.map((item) => ({
      key: detailKey++,
      itemId: item.itemId,
      quantity: Number(item.quantity || 0),
      estimatedPrice: Number(item.estimatedPrice || 0),
      purpose: item.purpose || '出库缺料预测',
      remark: item.remark || '',
    }))
    ElMessage.info('已按缺料预测预填采购申请，请确认或编辑后点击保存创建')
    return true
  } catch (e) {
    return false
  }
}
watch(() => route.query.createFromShortage, (value) => {
  if (value === '1') applyShortagePrefill()
})

onMounted(async () => {
  const [items, employees, depts, suppliers] = await Promise.all([
    pageItems({ page: 1, pageSize: 1000 }),
    pageEmployees({ page: 1, pageSize: 1000 }),
    getDeptTree(),
    pageSuppliers({ page: 1, pageSize: 500 }),
  ])
  itemOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
  }))
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  deptTree.value = depts || []
  deptOptions.value = flattenDept(depts || [])
  supplierOptions.value = (suppliers.list || []).map((item) => ({
    value: item.id,
    label: `${item.supplierCode} - ${item.supplierName}`,
  }))
  load()
  applyShortagePrefill()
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
