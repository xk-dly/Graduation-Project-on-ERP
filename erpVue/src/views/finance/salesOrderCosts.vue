<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>销售订单成本</h2>
        <p>销售订单收入、成本归集与毛利率核算</p>
      </div>
      <el-button v-permission="'finance:salesOrderCost:add'" type="primary" :icon="Plus" @click="openCreate">
        新增订单成本
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="销售订单号" clearable style="width: 200px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe row-key="id">
        <el-table-column prop="salesOrderNo" label="销售订单" min-width="140" />
        <el-table-column prop="customerName" label="客户" min-width="150" />
        <el-table-column label="收入" width="120" align="right">
          <template #default="{ row }">{{ money(row.revenueAmount) }}</template>
        </el-table-column>
        <el-table-column label="材料成本" width="110" align="right">
          <template #default="{ row }">{{ money(row.materialCost) }}</template>
        </el-table-column>
        <el-table-column label="人工成本" width="110" align="right">
          <template #default="{ row }">{{ money(row.laborCost) }}</template>
        </el-table-column>
        <el-table-column label="制造费用" width="110" align="right">
          <template #default="{ row }">{{ money(row.overheadCost) }}</template>
        </el-table-column>
        <el-table-column label="总成本" width="110" align="right">
          <template #default="{ row }">{{ money(row.totalCost) }}</template>
        </el-table-column>
        <el-table-column label="毛利" width="110" align="right">
          <template #default="{ row }">{{ money(row.grossProfit) }}</template>
        </el-table-column>
        <el-table-column label="毛利率" width="100" align="right">
          <template #default="{ row }">
            <span :class="Number(row.grossMarginRate) < 0 ? 'neg' : 'pos'">{{ Number(row.grossMarginRate).toFixed(2) }}%</span>
          </template>
        </el-table-column>
        <el-table-column prop="calcDate" label="核算日期" width="115" />
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'finance:salesOrderCost:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-permission="'finance:salesOrderCost:delete'" link type="danger" @click="removeRow(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑订单成本' : '新增订单成本'" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="105px">
        <el-form-item label="销售订单" prop="salesOrderId">
          <el-select v-model="form.salesOrderId" filterable style="width: 100%" @change="onOrderChange">
            <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="收入金额">
              <el-input-number controls-position="right" v-model="form.revenueAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="核算日期">
              <el-date-picker v-model="form.calcDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="材料成本">
              <el-input-number controls-position="right" v-model="form.materialCost" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="人工成本">
              <el-input-number controls-position="right" v-model="form.laborCost" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="制造费用">
              <el-input-number controls-position="right" v-model="form.overheadCost" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毛利 / 毛利率">
              <span class="calc">{{ money(grossProfit) }} / {{ marginText }}</span>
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  createSalesOrderCost,
  deleteSalesOrderCost,
  getSalesOrderRefs,
  pageSalesOrderCosts,
  updateSalesOrderCost,
} from '@/api/finance'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '' })
const orderOptions = ref([])
const salesOrders = ref([])

const money = (value) => Number(value || 0).toFixed(2)

const totalCost = computed(
  () => Number(form.materialCost || 0) + Number(form.laborCost || 0) + Number(form.overheadCost || 0),
)
const grossProfit = computed(() => Number(form.revenueAmount || 0) - totalCost.value)
const marginText = computed(() => {
  const revenue = Number(form.revenueAmount || 0)
  if (revenue <= 0) return '0.00%'
  return `${((grossProfit.value / revenue) * 100).toFixed(2)}%`
})

async function load() {
  loading.value = true
  try {
    const data = await pageSalesOrderCosts({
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

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()
const today = () => new Date().toISOString().slice(0, 10)
const form = reactive({
  salesOrderId: null,
  revenueAmount: 0,
  materialCost: 0,
  laborCost: 0,
  overheadCost: 0,
  calcDate: today(),
  remark: '',
})
const rules = {
  salesOrderId: [{ required: true, message: '请选择销售订单', trigger: 'change' }],
}

function openCreate() {
  isEdit.value = false
  editId.value = null
  Object.assign(form, {
    salesOrderId: null,
    revenueAmount: 0,
    materialCost: 0,
    laborCost: 0,
    overheadCost: 0,
    calcDate: today(),
    remark: '',
  })
  dialogVisible.value = true
}
function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  Object.assign(form, {
    salesOrderId: row.salesOrderId,
    revenueAmount: row.revenueAmount,
    materialCost: row.materialCost,
    laborCost: row.laborCost,
    overheadCost: row.overheadCost,
    calcDate: row.calcDate,
    remark: row.remark || '',
  })
  dialogVisible.value = true
}
function onOrderChange() {
  const order = salesOrders.value.find((item) => item.id === form.salesOrderId)
  if (order && !form.revenueAmount) {
    form.revenueAmount = Number(order.totalAmount || 0)
  }
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      salesOrderId: form.salesOrderId,
      revenueAmount: form.revenueAmount,
      materialCost: form.materialCost,
      laborCost: form.laborCost,
      overheadCost: form.overheadCost,
      calcDate: form.calcDate || undefined,
      remark: form.remark,
    }
    if (isEdit.value) {
      await updateSalesOrderCost(editId.value, payload)
      ElMessage.success('订单成本已更新')
    } else {
      await createSalesOrderCost(payload)
      ElMessage.success('订单成本已核算')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除销售订单“${row.salesOrderNo}”的成本记录吗？`, '提示', { type: 'warning' })
  await deleteSalesOrderCost(row.id)
  ElMessage.success('订单成本已删除')
  load()
}

onMounted(async () => {
  const orders = await getSalesOrderRefs()
  salesOrders.value = orders || []
  orderOptions.value = (orders || []).map((item) => ({
    value: item.id,
    label: `${item.orderNo}（${money(item.totalAmount)}）`,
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
.calc {
  font-weight: 600;
  color: var(--txt-primary);
}
.pos {
  color: #67c23a;
}
.neg {
  color: #f56c6c;
}
</style>
