<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>生产报工</h2>
        <p>按工序登记良品、废品与工时，自动计算人工成本</p>
      </div>
      <el-button v-permission="'production:report:add'" type="primary" :icon="Plus" @click="openCreate">
        新增报工
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="报工单号" clearable style="width: 180px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="工单">
          <el-select v-model="query.workOrderId" clearable filterable placeholder="全部" style="width: 200px">
            <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="员工">
          <el-select v-model="query.employeeId" clearable filterable placeholder="全部" style="width: 180px">
            <el-option v-for="item in employeeOptions" :key="item.value" :label="item.label" :value="item.value" />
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
        <el-table-column prop="reportNo" label="报工单号" min-width="140" />
        <el-table-column prop="orderNo" label="工单号" min-width="140" />
        <el-table-column prop="productName" label="产品" min-width="130" />
        <el-table-column prop="processName" label="工序" width="100" />
        <el-table-column prop="employeeName" label="报工员工" width="100" />
        <el-table-column prop="equipmentName" label="设备" min-width="120" />
        <el-table-column prop="reportDate" label="报工日期" width="115" />
        <el-table-column label="良品" width="95" align="right">
          <template #default="{ row }">{{ qty(row.goodQuantity) }}</template>
        </el-table-column>
        <el-table-column label="废品" width="95" align="right">
          <template #default="{ row }">{{ qty(row.badQuantity) }}</template>
        </el-table-column>
        <el-table-column label="工时" width="90" align="right">
          <template #default="{ row }">{{ qty(row.workHours) }}</template>
        </el-table-column>
        <el-table-column label="人工成本" width="110" align="right">
          <template #default="{ row }">{{ money(row.laborCost) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'production:report:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-permission="'production:report:delete'" link type="danger" @click="removeRow(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑报工' : '新增报工'" width="min(920px, 94vw)" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="生产工单" prop="workOrderId">
              <el-select v-model="form.workOrderId" filterable style="width: 100%">
                <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工序" prop="processId">
              <el-select v-model="form.processId" filterable style="width: 100%">
                <el-option v-for="item in processOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报工员工" prop="employeeId">
              <el-select v-model="form.employeeId" filterable style="width: 100%">
                <el-option v-for="item in employeeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="使用设备">
              <el-select v-model="form.equipmentId" clearable filterable style="width: 100%">
                <el-option v-for="item in equipmentOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报工日期" prop="reportDate">
              <el-date-picker v-model="form.reportDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="良品数量">
              <el-input-number controls-position="right" v-model="form.goodQuantity" :min="0" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="废品数量">
              <el-input-number controls-position="right" v-model="form.badQuantity" :min="0" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际工时">
              <el-input-number controls-position="right" v-model="form.workHours" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工时单价">
              <el-input-number controls-position="right" v-model="form.hourRate" :min="0" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="人工成本">
              <span class="cost">{{ money(Number(form.workHours || 0) * Number(form.hourRate || 0)) }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { createReport, deleteReport, pageReports, pageWorkOrders, updateReport } from '@/api/production'
import { pageProcesses } from '@/api/masterdata'
import { pageEmployees } from '@/api/hr'
import { pageEquipments } from '@/api/production'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const dateRange = ref(null)
const query = reactive({ keyword: '', workOrderId: null, employeeId: null })

const orderOptions = ref([])
const processOptions = ref([])
const employeeOptions = ref([])
const equipmentOptions = ref([])

const qty = (value) => Number(value || 0).toFixed(4)
const money = (value) => Number(value || 0).toFixed(2)

async function load() {
  loading.value = true
  try {
    const data = await pageReports({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      workOrderId: query.workOrderId ?? undefined,
      employeeId: query.employeeId ?? undefined,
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
  query.workOrderId = null
  query.employeeId = null
  dateRange.value = null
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
  workOrderId: null,
  processId: null,
  employeeId: null,
  equipmentId: null,
  reportDate: today(),
  goodQuantity: 0,
  badQuantity: 0,
  workHours: 0,
  hourRate: 0,
  remark: '',
})
const rules = {
  workOrderId: [{ required: true, message: '请选择生产工单', trigger: 'change' }],
  processId: [{ required: true, message: '请选择工序', trigger: 'change' }],
  employeeId: [{ required: true, message: '请选择报工员工', trigger: 'change' }],
  reportDate: [{ required: true, message: '请选择报工日期', trigger: 'change' }],
}

function resetForm() {
  Object.assign(form, {
    workOrderId: null,
    processId: null,
    employeeId: null,
    equipmentId: null,
    reportDate: today(),
    goodQuantity: 0,
    badQuantity: 0,
    workHours: 0,
    hourRate: 0,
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
    workOrderId: row.workOrderId,
    processId: row.processId,
    employeeId: row.employeeId,
    equipmentId: row.equipmentId,
    reportDate: row.reportDate,
    goodQuantity: row.goodQuantity,
    badQuantity: row.badQuantity,
    workHours: row.workHours,
    hourRate: row.hourRate,
    remark: row.remark || '',
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      workOrderId: form.workOrderId,
      processId: form.processId,
      employeeId: form.employeeId,
      equipmentId: form.equipmentId || undefined,
      reportDate: form.reportDate,
      goodQuantity: form.goodQuantity,
      badQuantity: form.badQuantity,
      workHours: form.workHours,
      hourRate: form.hourRate || undefined,
      remark: form.remark,
    }
    if (isEdit.value) {
      await updateReport(editId.value, payload)
      ElMessage.success('报工已更新')
    } else {
      await createReport(payload)
      ElMessage.success('报工已提交')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除报工“${row.reportNo}”吗？`, '提示', { type: 'warning' })
  await deleteReport(row.id)
  ElMessage.success('报工已删除')
  load()
}

onMounted(async () => {
  const [orders, processes, employees, equipments] = await Promise.all([
    pageWorkOrders({ page: 1, pageSize: 500 }),
    pageProcesses({ page: 1, pageSize: 500 }),
    pageEmployees({ page: 1, pageSize: 1000 }),
    pageEquipments({ page: 1, pageSize: 500 }),
  ])
  orderOptions.value = (orders.list || [])
    .filter((item) => item.status === 1 || item.status === 2)
    .map((item) => ({
      value: item.id,
      label: `${item.orderNo} - ${item.productName || ''}`,
    }))
  processOptions.value = (processes.list || []).map((item) => ({
    value: item.id,
    label: item.processName,
  }))
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  equipmentOptions.value = (equipments.list || []).map((item) => ({
    value: item.id,
    label: `${item.equipmentCode} - ${item.equipmentName}`,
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
.cost {
  font-weight: 600;
  color: var(--txt-primary);
}
</style>
