<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>完工入库</h2>
        <p>完工数量登记后自动生成生产入库并增加库存</p>
      </div>
      <el-button v-permission="'production:completion:add'" type="primary" :icon="Plus" @click="openCreate">
        完工入库
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="完工单号" clearable style="width: 180px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="工单">
          <el-select v-model="query.workOrderId" clearable filterable placeholder="全部" style="width: 200px">
            <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value" />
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
        <el-table-column prop="completionNo" label="完工单号" min-width="150" />
        <el-table-column prop="orderNo" label="工单号" min-width="140" />
        <el-table-column prop="productCode" label="产品编码" min-width="130" />
        <el-table-column prop="productName" label="产品名称" min-width="150" />
        <el-table-column prop="warehouseName" label="入库仓库" min-width="120" />
        <el-table-column prop="locationCode" label="库位" width="100" />
        <el-table-column label="完工数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.quantity) }}</template>
        </el-table-column>
        <el-table-column label="合格数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.qualifiedQuantity) }}</template>
        </el-table-column>
        <el-table-column prop="completionDate" label="完工日期" width="115" />
        <el-table-column label="入库单" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.inboundOrderId" type="success" size="small">已入库</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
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

    <el-dialog v-model="dialogVisible" title="完工入库" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="105px">
        <el-form-item label="生产工单" prop="workOrderId">
          <el-select v-model="form.workOrderId" filterable style="width: 100%" @change="onOrderChange">
            <el-option v-for="item in orderOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-alert
          v-if="selectedOrder"
          type="info"
          :closable="false"
          show-icon
          :title="`计划 ${qty(selectedOrder.quantity)}，已完工 ${qty(selectedOrder.completedQuantity)}，剩余 ${qty(Number(selectedOrder.quantity || 0) - Number(selectedOrder.completedQuantity || 0))}`"
          style="margin-bottom: 14px"
        />
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="入库仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" style="width: 100%" @change="onWarehouseChange">
                <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入库库位" prop="locationId">
              <el-select v-model="form.locationId" filterable style="width: 100%">
                <el-option v-for="item in locationOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="完工数量" prop="quantity">
              <el-input-number controls-position="right" v-model="form.quantity" :min="0.0001" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合格数量">
              <el-input-number controls-position="right" v-model="form.qualifiedQuantity" :min="0" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="完工日期" prop="completionDate">
              <el-date-picker v-model="form.completionDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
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
        <el-button type="primary" :loading="submitting" @click="submit">确认完工入库</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="完工入库详情" width="620px" destroy-on-close>
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="完工单号">{{ detail.completionNo }}</el-descriptions-item>
        <el-descriptions-item label="工单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="产品">{{ detail.productCode }} - {{ detail.productName }}</el-descriptions-item>
        <el-descriptions-item label="完工日期">{{ detail.completionDate }}</el-descriptions-item>
        <el-descriptions-item label="入库仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="库位">{{ detail.locationCode }}</el-descriptions-item>
        <el-descriptions-item label="完工数量">{{ qty(detail.quantity) }}</el-descriptions-item>
        <el-descriptions-item label="合格数量">{{ qty(detail.qualifiedQuantity) }}</el-descriptions-item>
        <el-descriptions-item label="关联入库单">{{ detail.inboundOrderId ? `#${detail.inboundOrderId}` : '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  createCompletion,
  getCompletion,
  pageCompletions,
  pageWorkOrders,
} from '@/api/production'
import { pageLocations, pageWarehouses } from '@/api/masterdata'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const dateRange = ref(null)
const query = reactive({ keyword: '', workOrderId: null })
const orderOptions = ref([])
const workOrders = ref([])
const warehouseOptions = ref([])
const locationOptions = ref([])

const qty = (value) => Number(value || 0).toFixed(4)

async function load() {
  loading.value = true
  try {
    const data = await pageCompletions({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      workOrderId: query.workOrderId ?? undefined,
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
  dateRange.value = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  load()
}

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const today = () => new Date().toISOString().slice(0, 10)
const form = reactive({
  workOrderId: null,
  warehouseId: null,
  locationId: null,
  quantity: 1,
  qualifiedQuantity: 1,
  completionDate: today(),
  remark: '',
})
const rules = {
  workOrderId: [{ required: true, message: '请选择生产工单', trigger: 'change' }],
  warehouseId: [{ required: true, message: '请选择入库仓库', trigger: 'change' }],
  locationId: [{ required: true, message: '请选择入库库位', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入完工数量', trigger: 'blur' }],
  completionDate: [{ required: true, message: '请选择完工日期', trigger: 'change' }],
}
const selectedOrder = computed(() =>
  workOrders.value.find((item) => item.id === form.workOrderId),
)

function openCreate() {
  Object.assign(form, {
    workOrderId: null,
    warehouseId: null,
    locationId: null,
    quantity: 1,
    qualifiedQuantity: 1,
    completionDate: today(),
    remark: '',
  })
  locationOptions.value = []
  dialogVisible.value = true
}
function onOrderChange() {
  const order = selectedOrder.value
  if (order) {
    const remaining = Number(order.quantity || 0) - Number(order.completedQuantity || 0)
    form.quantity = remaining > 0 ? remaining : 0.0001
    form.qualifiedQuantity = form.quantity
  }
}
async function onWarehouseChange() {
  form.locationId = null
  if (!form.warehouseId) {
    locationOptions.value = []
    return
  }
  const data = await pageLocations({ page: 1, pageSize: 500, warehouseId: form.warehouseId })
  locationOptions.value = (data.list || []).map((item) => ({
    value: item.id,
    label: `${item.locationCode} - ${item.locationName}`,
  }))
  if (locationOptions.value.length) {
    form.locationId = locationOptions.value[0].value
  }
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    await createCompletion({
      workOrderId: form.workOrderId,
      warehouseId: form.warehouseId,
      locationId: form.locationId,
      quantity: form.quantity,
      qualifiedQuantity: form.qualifiedQuantity,
      completionDate: form.completionDate,
      remark: form.remark,
    })
    ElMessage.success('完工入库成功，库存已增加')
    dialogVisible.value = false
    load()
    loadOrders()
  } finally {
    submitting.value = false
  }
}

const detailVisible = ref(false)
const detail = ref({})
async function openDetail(row) {
  detail.value = await getCompletion(row.id)
  detailVisible.value = true
}

async function loadOrders() {
  const data = await pageWorkOrders({ page: 1, pageSize: 500 })
  workOrders.value = (data.list || []).filter((item) => item.status === 1 || item.status === 2)
  orderOptions.value = workOrders.value.map((item) => ({
    value: item.id,
    label: `${item.orderNo} - ${item.productName || ''}`,
  }))
}

onMounted(async () => {
  const warehouses = await pageWarehouses({ page: 1, pageSize: 200 })
  warehouseOptions.value = (warehouses.list || []).map((item) => ({
    value: item.id,
    label: `${item.warehouseCode} - ${item.warehouseName}`,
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
</style>
