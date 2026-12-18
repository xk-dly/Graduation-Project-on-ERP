<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>经营收支</h2>
        <p>收入、支出流水与月度经营情况</p>
      </div>
      <el-button v-permission="'finance:transaction:add'" type="primary" :icon="Plus" @click="openCreate">
        新增收支
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="收支单号 / 类别" clearable style="width: 200px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" clearable placeholder="全部" style="width: 110px">
            <el-option label="收入" :value="1" />
            <el-option label="支出" :value="2" />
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
        <el-table-column prop="transactionNo" label="收支单号" min-width="140" />
        <el-table-column label="类型" width="85" align="center">
          <template #default="{ row }">
            <el-tag :type="row.transactionType === 1 ? 'success' : 'danger'" size="small">{{ row.transactionTypeText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="类别" min-width="130" />
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="transactionDate" label="日期" width="115" />
        <el-table-column prop="deptName" label="部门" min-width="110" />
        <el-table-column prop="operatorName" label="操作员" width="100" />
        <el-table-column label="来源" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.paymentRecordId" type="info" size="small">收付款自动</el-tag>
            <el-tag v-else type="warning" size="small">手工</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <template v-if="!row.paymentRecordId">
              <el-button v-permission="'finance:transaction:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button v-permission="'finance:transaction:delete'" link type="danger" @click="removeRow(row)">删除</el-button>
            </template>
            <span v-else>-</span>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑收支' : '新增收支'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="类型" prop="transactionType">
              <el-select v-model="form.transactionType" style="width: 100%">
                <el-option label="收入" :value="1" />
                <el-option label="支出" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类别" prop="category">
              <el-input v-model="form.category" placeholder="如：销售回款 / 采购付款 / 制造费用" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="金额" prop="amount">
              <el-input-number controls-position="right" v-model="form.amount" :min="0.01" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="日期" prop="transactionDate">
              <el-date-picker v-model="form.transactionDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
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
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作员">
              <el-select v-model="form.operatorId" clearable filterable style="width: 100%">
                <el-option v-for="item in employeeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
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
import {
  createTransaction,
  deleteTransaction,
  pageTransactions,
  updateTransaction,
} from '@/api/finance'
import { pageEmployees } from '@/api/hr'
import { getDeptTree } from '@/api/system'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const dateRange = ref(null)
const query = reactive({ keyword: '', type: null })
const deptTree = ref([])
const employeeOptions = ref([])

const money = (value) => Number(value || 0).toFixed(2)

async function load() {
  loading.value = true
  try {
    const data = await pageTransactions({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      type: query.type ?? undefined,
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
  query.type = null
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
  transactionType: 1,
  category: '',
  amount: 0,
  transactionDate: today(),
  deptId: null,
  operatorId: null,
  remark: '',
})
const rules = {
  transactionType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  category: [{ required: true, message: '请输入类别', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  transactionDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
}

function openCreate() {
  isEdit.value = false
  editId.value = null
  Object.assign(form, {
    transactionType: 1,
    category: '',
    amount: 0,
    transactionDate: today(),
    deptId: null,
    operatorId: null,
    remark: '',
  })
  dialogVisible.value = true
}
function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  Object.assign(form, {
    transactionType: row.transactionType,
    category: row.category,
    amount: row.amount,
    transactionDate: row.transactionDate,
    deptId: row.deptId,
    operatorId: row.operatorId,
    remark: row.remark || '',
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      transactionType: form.transactionType,
      category: form.category,
      amount: form.amount,
      transactionDate: form.transactionDate,
      deptId: form.deptId || undefined,
      operatorId: form.operatorId || undefined,
      remark: form.remark,
    }
    if (isEdit.value) {
      await updateTransaction(editId.value, payload)
      ElMessage.success('收支已更新')
    } else {
      await createTransaction(payload)
      ElMessage.success('收支已登记')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除收支“${row.transactionNo}”吗？`, '提示', { type: 'warning' })
  await deleteTransaction(row.id)
  ElMessage.success('收支已删除')
  load()
}

onMounted(async () => {
  const [depts, employees] = await Promise.all([
    getDeptTree(),
    pageEmployees({ page: 1, pageSize: 1000 }),
  ])
  deptTree.value = depts || []
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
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
</style>
