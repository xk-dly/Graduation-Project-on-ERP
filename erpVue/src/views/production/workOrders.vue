<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>生产工单</h2>
        <p>工单创建、BOM 展开物料需求、下达、开工、领料与状态跟踪</p>
      </div>
      <el-button v-permission="'production:workOrder:add'" type="primary" :icon="Plus" @click="openCreate">
        新增生产工单
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="工单号" clearable style="width: 180px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="产品">
          <el-select v-model="query.productId" clearable filterable placeholder="全部" style="width: 220px">
            <el-option v-for="item in productOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="query.priority" clearable placeholder="全部" style="width: 110px">
            <el-option label="普通" :value="1" />
            <el-option label="紧急" :value="2" />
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
        <el-table-column prop="orderNo" label="工单号" min-width="150" />
        <el-table-column prop="productCode" label="产品编码" min-width="130" />
        <el-table-column prop="productName" label="产品名称" min-width="150" />
        <el-table-column label="计划产量" width="100" align="right">
          <template #default="{ row }">{{ qty(row.quantity) }}</template>
        </el-table-column>
        <el-table-column label="完工数量" width="100" align="right">
          <template #default="{ row }">{{ qty(row.completedQuantity) }}</template>
        </el-table-column>
        <el-table-column label="进度" width="150">
          <template #default="{ row }">
            <el-progress :percentage="Math.min(100, Number(row.progressPct || 0))" :stroke-width="10" />
          </template>
        </el-table-column>
        <el-table-column prop="plannedStartDate" label="计划开始" width="115" />
        <el-table-column prop="plannedEndDate" label="计划结束" width="115" />
        <el-table-column label="优先级" width="85" align="center">
          <template #default="{ row }">
            <el-tag :type="row.priority === 2 ? 'danger' : 'info'" size="small">{{ row.priorityText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="330" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'production:workOrder:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'production:workOrder:release'"
              link
              type="warning"
              @click="releaseRow(row)"
            >
              下达
            </el-button>
            <el-button
              v-if="row.status === 1"
              v-permission="'production:workOrder:release'"
              link
              type="warning"
              @click="startRow(row)"
            >
              开始
            </el-button>
            <el-button
              v-if="row.status === 1 || row.status === 2"
              v-permission="'production:workOrder:issue'"
              link
              type="success"
              @click="openIssue(row)"
            >
              领料
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'production:workOrder:release'"
              link
              type="danger"
              @click="cancelRow(row)"
            >
              取消
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 4"
              v-permission="'production:workOrder:delete'"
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑生产工单' : '新增生产工单'" width="min(1000px, 94vw)" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="105px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="产品" prop="productId">
              <el-select v-model="form.productId" filterable style="width: 100%" @change="onProductChange">
                <el-option v-for="item in productOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="BOM">
              <el-select v-model="form.bomId" clearable filterable style="width: 100%" placeholder="不选则自动取产品启用 BOM">
                <el-option v-for="item in bomOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="计划产量" prop="quantity">
              <el-input-number controls-position="right" v-model="form.quantity" :min="0.0001" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="计划开始">
              <el-date-picker v-model="form.plannedStartDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="计划结束">
              <el-date-picker v-model="form.plannedEndDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="优先级">
              <el-select v-model="form.priority" style="width: 100%">
                <el-option label="普通" :value="1" />
                <el-option label="紧急" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="生产部门">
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
            <el-form-item label="负责人">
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
      <div class="quick-fill-bar">
        <span>可按已确认/部分发货销售订单的缺货情况自动带入产品与建议生产数量</span>
        <el-button size="small" type="primary" plain @click="openSalesShortage">按销售订单填充</el-button>
      </div>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="保存后按 BOM 自动展开工单物料需求；可在工单详情查看需求、库存与缺口。"
      />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="生产工单详情" width="min(1200px, 94vw)" destroy-on-close>
      <el-descriptions :column="4" border size="small">
        <el-descriptions-item label="工单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="产品">{{ detail.productCode }} - {{ detail.productName }}</el-descriptions-item>
        <el-descriptions-item label="BOM">{{ detail.bomCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
        <el-descriptions-item label="计划产量">{{ qty(detail.quantity) }}</el-descriptions-item>
        <el-descriptions-item label="完工数量">{{ qty(detail.completedQuantity) }}</el-descriptions-item>
        <el-descriptions-item label="良品/废品">{{ qty(detail.goodQuantity) }} / {{ qty(detail.badQuantity) }}</el-descriptions-item>
        <el-descriptions-item label="工时">{{ qty(detail.workHours) }}</el-descriptions-item>
        <el-descriptions-item label="计划开始">{{ detail.plannedStartDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="计划结束">{{ detail.plannedEndDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际开始">{{ detail.actualStartDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际结束">{{ detail.actualEndDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ detail.operatorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="生产部门">{{ detail.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div class="detail-head">
        <span>物料需求（BOM 展开）</span>
        <el-progress :percentage="Math.min(100, Number(detail.progressPct || 0))" :stroke-width="12" style="width: 220px" />
      </div>
      <el-table :data="detail.materials || []" border size="small" empty-text="该产品未配置 BOM 或无物料需求">
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column label="需求数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.requiredQuantity) }}</template>
        </el-table-column>
        <el-table-column label="已领数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.issuedQuantity) }}</template>
        </el-table-column>
        <el-table-column label="可用库存" width="110" align="right">
          <template #default="{ row }">{{ qty(row.availableQuantity) }}</template>
        </el-table-column>
        <el-table-column label="库存状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.shortage ? 'danger' : 'success'" size="small">{{ row.shortage ? '库存不足' : '库存充足' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="单位成本" width="110" align="right">
          <template #default="{ row }">{{ money(row.unitCost) }}</template>
        </el-table-column>
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="issueVisible" title="工单领料" width="460px" destroy-on-close>
      <p class="issue-tip">按工单剩余未领数量生成“生产领料”出库单（草稿），请到库存管理 → 出库管理完成出库。</p>
      <el-form label-width="90px">
        <el-form-item label="领料仓库">
          <el-select v-model="issueWarehouseId" style="width: 100%">
            <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="issueVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitIssue">生成领料单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="salesShortageVisible" title="按销售订单缺货填充" width="min(1200px, 94vw)" destroy-on-close append-to-body>
      <p class="issue-tip">
        缺货数量 = 订单未发数量 − 可用成品库存 − 在制未完工数量（待下达/已下达/生产中），仅列出建议生产数量大于 0 的已确认/部分发货销售订单行。
      </p>
      <el-table
        v-loading="salesShortageLoading"
        :data="salesShortageRows"
        border
        size="small"
        empty-text="当前没有缺货的销售订单行"
      >
        <el-table-column prop="salesOrderNo" label="销售订单" width="130" />
        <el-table-column prop="customerName" label="客户" min-width="110" />
        <el-table-column prop="itemCode" label="产品编码" width="105" />
        <el-table-column prop="itemName" label="产品名称" min-width="110" />
        <el-table-column prop="unit" label="单位" width="70" />
        <el-table-column label="订单数量" width="100" align="right">
          <template #default="{ row }">{{ qty(row.orderQuantity) }}</template>
        </el-table-column>
        <el-table-column label="已发货" width="85" align="right">
          <template #default="{ row }">{{ qty(row.shippedQuantity) }}</template>
        </el-table-column>
        <el-table-column label="可用成品库存" width="95" align="right">
          <template #default="{ row }">{{ qty(row.availableStock) }}</template>
        </el-table-column>
        <el-table-column label="在制未完工" width="95" align="right">
          <template #default="{ row }">{{ qty(row.inProductionQuantity) }}</template>
        </el-table-column>
        <el-table-column label="建议生产数量" width="115" align="right">
          <template #default="{ row }">
            <b class="suggest-qty">{{ qty(row.suggestedQuantity) }}</b>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="85" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="fillFromShortage(row)">填充</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="salesShortageVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  cancelWorkOrder,
  createWorkOrder,
  deleteWorkOrder,
  getWorkOrder,
  getSalesShortage,
  issueMaterials,
  pageWorkOrders,
  releaseWorkOrder,
  startWorkOrder,
  updateWorkOrder,
} from '@/api/production'
import { pageBoms, pageItems, pageWarehouses } from '@/api/masterdata'
import { pageEmployees } from '@/api/hr'
import { getDeptTree } from '@/api/system'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', productId: null, status: null, priority: null })
const route = useRoute()
if (route.query.status !== undefined) query.status = Number(route.query.status)

const productOptions = ref([])
const bomList = ref([])
const employeeOptions = ref([])
const warehouseOptions = ref([])
const deptTree = ref([])

const statusOptions = [
  { value: 0, label: '待下达' },
  { value: 1, label: '已下达' },
  { value: 2, label: '生产中' },
  { value: 3, label: '已完工' },
  { value: 4, label: '已取消' },
]
const statusTag = (value) => ({ 0: 'info', 1: 'primary', 2: 'warning', 3: 'success', 4: 'info' }[value] || 'info')
const qty = (value) => Number(value || 0).toFixed(4)
const money = (value) => Number(value || 0).toFixed(2)

const bomOptions = computed(() =>
  bomList.value
    .filter((bom) => !form.productId || bom.parentItemId === form.productId)
    .map((bom) => ({
      value: bom.id,
      label: `${bom.bomCode}（${bom.version}）`,
    })),
)

async function load() {
  loading.value = true
  try {
    const data = await pageWorkOrders({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      productId: query.productId ?? undefined,
      status: query.status ?? undefined,
      priority: query.priority ?? undefined,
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
  query.productId = null
  query.status = null
  query.priority = null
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
  productId: null,
  bomId: null,
  quantity: 1,
  plannedStartDate: today(),
  plannedEndDate: null,
  priority: 1,
  deptId: null,
  operatorId: null,
  remark: '',
})
const rules = {
  productId: [{ required: true, message: '请选择产品', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入计划产量', trigger: 'blur' }],
}

function resetForm() {
  Object.assign(form, {
    productId: null,
    bomId: null,
    quantity: 1,
    plannedStartDate: today(),
    plannedEndDate: null,
    priority: 1,
    deptId: null,
    operatorId: null,
    remark: '',
  })
}
function onProductChange() {
  form.bomId = null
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
  const data = await getWorkOrder(row.id)
  Object.assign(form, {
    productId: data.productId,
    bomId: data.bomId,
    quantity: data.quantity,
    plannedStartDate: data.plannedStartDate,
    plannedEndDate: data.plannedEndDate,
    priority: data.priority,
    deptId: data.deptId,
    operatorId: data.operatorId,
    remark: data.remark || '',
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      productId: form.productId,
      bomId: form.bomId || undefined,
      quantity: form.quantity,
      plannedStartDate: form.plannedStartDate || undefined,
      plannedEndDate: form.plannedEndDate || undefined,
      priority: form.priority,
      deptId: form.deptId || undefined,
      operatorId: form.operatorId || undefined,
      remark: form.remark,
    }
    if (isEdit.value) {
      await updateWorkOrder(editId.value, payload)
      ElMessage.success('生产工单已更新，物料需求已按 BOM 重新展开')
    } else {
      await createWorkOrder(payload)
      ElMessage.success('生产工单已创建，物料需求已按 BOM 展开')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function releaseRow(row) {
  await ElMessageBox.confirm(`确定下达工单“${row.orderNo}”吗？`, '提示', { type: 'warning' })
  await releaseWorkOrder(row.id)
  ElMessage.success('工单已下达')
  load()
}
async function startRow(row) {
  await startWorkOrder(row.id)
  ElMessage.success('工单已开始生产')
  load()
}
async function cancelRow(row) {
  await ElMessageBox.confirm(`确定取消工单“${row.orderNo}”吗？`, '提示', { type: 'warning' })
  await cancelWorkOrder(row.id)
  ElMessage.success('工单已取消')
  load()
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除工单“${row.orderNo}”吗？`, '提示', { type: 'warning' })
  await deleteWorkOrder(row.id)
  ElMessage.success('工单已删除')
  load()
}

const detailVisible = ref(false)
const detail = ref({})
async function openDetail(row) {
  detail.value = await getWorkOrder(row.id)
  detailVisible.value = true
}

const issueVisible = ref(false)
const issueOrder = ref({})
const issueWarehouseId = ref(null)
function openIssue(row) {
  issueOrder.value = row
  issueWarehouseId.value = warehouseOptions.value[0]?.value || null
  issueVisible.value = true
}
async function submitIssue() {
  if (!issueWarehouseId.value) {
    ElMessage.warning('请选择领料仓库')
    return
  }
  submitting.value = true
  try {
    const outbound = await issueMaterials(issueOrder.value.id, issueWarehouseId.value)
    ElMessage.success(`领料单 ${outbound.outboundNo} 已生成（草稿），请到出库管理完成出库`)
    issueVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const salesShortageVisible = ref(false)
const salesShortageLoading = ref(false)
const salesShortageRows = ref([])
async function openSalesShortage() {
  salesShortageVisible.value = true
  salesShortageLoading.value = true
  try {
    salesShortageRows.value = await getSalesShortage()
  } finally {
    salesShortageLoading.value = false
  }
}
function fillFromShortage(row) {
  form.productId = row.itemId
  form.bomId = null
  form.quantity = Number(row.suggestedQuantity || 0)
  if (!form.remark) {
    form.remark = `来源销售订单 ${row.salesOrderNo}`
  }
  salesShortageVisible.value = false
  ElMessage.success('已填充产品与建议生产数量，可调整后保存')
}

onMounted(async () => {
  const [items, boms, employees, warehouses, depts] = await Promise.all([
    pageItems({ page: 1, pageSize: 1000 }),
    pageBoms({ page: 1, pageSize: 1000 }),
    pageEmployees({ page: 1, pageSize: 1000 }),
    pageWarehouses({ page: 1, pageSize: 200 }),
    getDeptTree(),
  ])
  productOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
  }))
  bomList.value = boms.list || []
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  warehouseOptions.value = (warehouses.list || []).map((item) => ({
    value: item.id,
    label: `${item.warehouseCode} - ${item.warehouseName}`,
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
.issue-tip {
  margin: 0 0 14px;
  color: var(--txt-secondary);
  font-size: 13px;
  line-height: 1.6;
}
.quick-fill-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  margin-bottom: 12px;
  border-radius: var(--radius-md);
  background: var(--primary-bg);
  color: var(--txt-secondary);
  font-size: 13px;
}
.suggest-qty {
  color: var(--danger);
}
</style>
