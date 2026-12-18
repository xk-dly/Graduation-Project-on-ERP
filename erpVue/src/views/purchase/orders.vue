<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>采购订单</h2>
        <p>下单、确认、订单变更与状态跟踪</p>
      </div>
      <el-button v-permission="'purchase:order:add'" type="primary" :icon="Plus" @click="openCreate">
        新增采购订单
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="采购单号" clearable style="width: 200px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="query.supplierId" clearable filterable placeholder="全部" style="width: 180px">
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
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
      <el-table v-loading="loading" :data="list" stripe row-key="id" class="orders-table">
        <el-table-column prop="orderNo" label="采购单号" min-width="160" class-name="nowrap-col" />
        <el-table-column prop="supplierName" label="供应商" min-width="105" />
        <el-table-column prop="requisitionNo" label="来源申请" min-width="95" />
        <el-table-column prop="orderDate" label="下单日期" width="130" class-name="nowrap-col" />
        <el-table-column prop="expectedDate" label="预计到货" width="130" class-name="nowrap-col" />
        <el-table-column label="订单金额" width="105" align="right" class-name="nowrap-col">
          <template #default="{ row }">{{ money(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="85" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ row.statusText || statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'purchase:order:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'purchase:order:confirm'"
              link
              type="success"
              @click="confirmRow(row)"
            >
              确认
            </el-button>
            <el-button
              v-if="row.status === 1 || row.status === 2"
              v-permission="'purchase:receipt:add'"
              link
              type="primary"
              @click="openInbound(row)"
            >
              入库
            </el-button>
            <el-button
              v-if="row.canGeneratePayable"
              v-permission="'finance:payable:add'"
              link
              type="success"
              @click="generatePayable(row)"
            >
              生成应付
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'purchase:order:change'"
              link
              type="warning"
              @click="openChange(row)"
            >
              变更
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'purchase:order:confirm'"
              link
              type="danger"
              @click="cancelRow(row)"
            >
              取消
            </el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'purchase:order:delete'"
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑采购订单' : '新增采购订单'" width="min(1100px, 94vw)" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="form.supplierId" filterable style="width: 100%">
                <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="来源申请">
              <el-select
                v-model="form.requisitionId"
                clearable
                filterable
                :disabled="isEdit"
                style="width: 100%"
                @change="onRequisitionChange"
              >
                <el-option v-for="item in requisitionOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="采购部门">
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
            <el-form-item label="下单日期" prop="orderDate">
              <el-date-picker v-model="form.orderDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="预计到货">
              <el-date-picker v-model="form.expectedDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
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

      <div class="detail-head">
        <span>订单明细</span>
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
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">{{ money((row.quantity || 0) * (row.unitPrice || 0)) }}</template>
        </el-table-column>
        <el-table-column label="备注" min-width="150">
          <template #default="{ row }"><el-input v-model="row.remark" size="small" /></template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center" fixed="right">
          <template #default="{ $index }">
            <el-button link type="danger" size="small" @click="form.items.splice($index, 1)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="total-line">订单总金额：{{ money(formTotal) }}</div>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="采购订单详情" width="min(1100px, 94vw)" destroy-on-close>
      <el-descriptions :column="3" border size="small">
        <el-descriptions-item label="采购单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detail.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="来源申请">{{ detail.requisitionNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下单日期">{{ detail.orderDate }}</el-descriptions-item>
        <el-descriptions-item label="预计到货">{{ detail.expectedDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">{{ money(detail.totalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="已入库金额">{{ money(detail.inboundAmount) }}</el-descriptions-item>
        <el-descriptions-item label="应付账款">
          {{ detail.payableId ? `${money(detail.payableAmount)}（已付 ${money(detail.payablePaidAmount)}）` : '未生成' }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
        <el-descriptions-item label="采购部门">{{ detail.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作员">{{ detail.operatorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="3">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div class="detail-head"><span>订单明细</span></div>
      <el-table :data="detail.items || []" border size="small">
        <el-table-column prop="itemCode" label="物料编码" width="140" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="quantity" label="订购数量" width="110" align="right" />
        <el-table-column prop="receivedQuantity" label="已收数量" width="110" align="right" />
        <el-table-column label="单价" width="100" align="right">
          <template #default="{ row }">{{ money(row.unitPrice) }}</template>
        </el-table-column>
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" width="70" />
      </el-table>

      <div class="detail-head"><span>变更记录</span></div>
      <el-table :data="detail.changes || []" border size="small" empty-text="暂无变更记录">
        <el-table-column prop="changeNo" label="变更单号" width="140" />
        <el-table-column prop="changeTypeText" label="类型" width="100" />
        <el-table-column prop="changeReason" label="变更原因" min-width="150" />
        <el-table-column label="变更内容" min-width="230">
          <template #default="{ row }">
            <div v-for="(diff, index) in diffItems(row)" :key="index" class="diff-line">
              <span class="diff-label">{{ diff.label }}</span>
              <span class="diff-before">{{ diff.before }}</span>
              <span class="diff-arrow">→</span>
              <span class="diff-after">{{ diff.after }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="changeTag(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button v-permission="'purchase:order:change'" link type="success" @click="auditChange(row, true)">
                通过
              </el-button>
              <el-button v-permission="'purchase:order:change'" link type="danger" @click="auditChange(row, false)">
                拒绝
              </el-button>
            </template>
            <span v-else>{{ row.auditedByName || '-' }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="inboundVisible" title="采购订单入库" width="min(960px, 94vw)" destroy-on-close>
      <el-descriptions :column="3" border size="small">
        <el-descriptions-item label="采购单号">{{ inboundOrderRow.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ inboundOrderRow.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="已入库金额">{{ money(inboundOrderRow.inboundAmount) }}</el-descriptions-item>
      </el-descriptions>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="确认后自动完成到货验收并生成本次采购入库草稿（全部按合格入库），请到库存管理 → 入库管理点击“完成入库”后库存才增加；可分批多次入库。"
        style="margin: 12px 0"
      />
      <el-form label-width="90px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="入库仓库" required>
              <el-select v-model="inboundForm.warehouseId" filterable style="width: 100%">
                <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="入库日期" required>
              <el-date-picker v-model="inboundForm.inboundDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="备注">
              <el-input v-model="inboundForm.remark" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <el-table :data="inboundItems" border size="small" row-key="poItemId">
        <el-table-column prop="itemCode" label="物料编码" width="120" />
        <el-table-column prop="itemName" label="物料名称" min-width="120" />
        <el-table-column prop="unit" label="单位" width="55" />
        <el-table-column label="订购数量" width="95" align="right">
          <template #default="{ row }">{{ qty(row.quantity) }}</template>
        </el-table-column>
        <el-table-column label="已收数量" width="95" align="right">
          <template #default="{ row }">{{ qty(row.receivedQuantity) }}</template>
        </el-table-column>
        <el-table-column label="剩余未入库" width="105" align="right">
          <template #default="{ row }">{{ qty(row.remain) }}</template>
        </el-table-column>
        <el-table-column label="本次入库数量" width="160">
          <template #default="{ row }">
            <el-input-number
              controls-position="right"
              v-model="row.inboundQty"
              :min="0"
              :max="row.remain"
              :precision="4"
              :disabled="row.remain <= 0"
              size="small"
              style="width: 100%"
            />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="inboundVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitInbound">确认入库</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="changeVisible" title="采购订单变更" width="560px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="变更类型">
          <el-select v-model="changeForm.changeType" style="width: 100%">
            <el-option label="数量变更" :value="1" />
            <el-option label="单价变更" :value="2" />
            <el-option label="交期变更" :value="3" />
            <el-option label="供应商变更" :value="4" />
            <el-option label="其他变更" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="changeForm.changeType === 1 || changeForm.changeType === 2" label="物料明细">
          <el-select v-model="changeForm.poItemId" style="width: 100%">
            <el-option
              v-for="item in changeOrderItems"
              :key="item.id"
              :label="`${item.itemCode} - ${item.itemName}（订购 ${item.quantity}）`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="changeForm.changeType === 1" label="新数量">
          <el-input-number controls-position="right" v-model="changeForm.quantity" :min="0.0001" :precision="4" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="changeForm.changeType === 2" label="新单价">
          <el-input-number controls-position="right" v-model="changeForm.unitPrice" :min="0" :precision="4" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="changeForm.changeType === 3" label="新交期">
          <el-date-picker v-model="changeForm.expectedDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="changeForm.changeType === 4" label="新供应商">
          <el-select v-model="changeForm.supplierId" filterable style="width: 100%">
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="变更原因">
          <el-input v-model="changeForm.changeReason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="changeVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitChange">提交变更</el-button>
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
  auditOrderChange,
  cancelOrder,
  confirmOrder,
  createOrder,
  createOrderChange,
  deleteOrder,
  getOrder,
  getRequisition,
  inboundOrder,
  pageOrders,
  pageRequisitions,
  updateOrder,
} from '@/api/purchase'
import { createPayableFromPurchaseInbound } from '@/api/finance'
import { pageItems, pageSuppliers, pageWarehouses } from '@/api/masterdata'
import { pageEmployees } from '@/api/hr'
import { getDeptTree } from '@/api/system'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', status: null, supplierId: null })
const route = useRoute()
if (route.query.status !== undefined) query.status = Number(route.query.status)

const itemOptions = ref([])
const supplierOptions = ref([])
const employeeOptions = ref([])
const warehouseOptions = ref([])
const requisitionOptions = ref([])
const deptTree = ref([])

const statusOptions = [
  { value: 0, label: '待确认' },
  { value: 1, label: '已确认' },
  { value: 2, label: '部分到货' },
  { value: 3, label: '已完成' },
  { value: 4, label: '已取消' },
]
const statusText = (value) => statusOptions.find((item) => item.value === value)?.label || '-'
const statusTag = (value) => ({ 0: 'info', 1: 'primary', 2: 'warning', 3: 'success', 4: 'info' }[value] || 'info')
const changeTag = (value) => ({ 0: 'warning', 1: 'success', 2: 'danger' }[value] || 'info')
const money = (value) => Number(value || 0).toFixed(2)
const qty = (value) => Number(value || 0).toFixed(4)

async function generatePayable(row) {
  await ElMessageBox.confirm(
    `将按累计已完成采购入库金额 ${money(row.inboundAmount)} 生成/更新应付账款，是否继续？`,
    '生成应付',
    { type: 'warning' },
  )
  const payable = await createPayableFromPurchaseInbound(row.id)
  ElMessage.success(`应付账款已生成/更新：${payable.payableNo}，金额 ${money(payable.amount)}`)
  load()
}

const inboundVisible = ref(false)
const inboundOrderRow = ref({})
const inboundItems = ref([])
const inboundForm = reactive({ warehouseId: null, inboundDate: new Date().toISOString().slice(0, 10), remark: '' })
async function openInbound(row) {
  const detail = await getOrder(row.id)
  inboundOrderRow.value = detail
  inboundForm.warehouseId = warehouseOptions.value[0]?.value || null
  inboundForm.inboundDate = today()
  inboundForm.remark = ''
  inboundItems.value = (detail.items || []).map((item) => {
    const remain = Math.max(0, Number(item.quantity || 0) - Number(item.receivedQuantity || 0))
    return {
      poItemId: item.id,
      itemCode: item.itemCode,
      itemName: item.itemName,
      unit: item.unit,
      quantity: item.quantity,
      receivedQuantity: item.receivedQuantity,
      remain,
      inboundQty: remain,
    }
  })
  inboundVisible.value = true
}
async function submitInbound() {
  if (!inboundForm.warehouseId) {
    ElMessage.warning('请选择入库仓库')
    return
  }
  if (!inboundForm.inboundDate) {
    ElMessage.warning('请选择入库日期')
    return
  }
  const items = inboundItems.value.filter((item) => Number(item.inboundQty || 0) > 0)
  if (!items.length) {
    ElMessage.warning('至少需要一条本次入库数量大于 0 的明细')
    return
  }
  if (items.some((item) => Number(item.inboundQty) > Number(item.remain))) {
    ElMessage.warning('本次入库数量不能超过剩余未入库数量')
    return
  }
  submitting.value = true
  try {
    const inbound = await inboundOrder(inboundOrderRow.value.id, {
      warehouseId: inboundForm.warehouseId,
      inboundDate: inboundForm.inboundDate,
      remark: inboundForm.remark || undefined,
      items: items.map((item) => ({ poItemId: item.poItemId, quantity: item.inboundQty })),
    })
    ElMessage.success(`采购入库草稿 ${inbound.inboundNo} 已生成，请到入库管理完成入库`)
    inboundVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

async function load() {
  loading.value = true
  try {
    const data = await pageOrders({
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
let detailKey = 1

const today = () => new Date().toISOString().slice(0, 10)
const form = reactive({
  supplierId: null,
  requisitionId: null,
  deptId: null,
  operatorId: null,
  orderDate: today(),
  expectedDate: null,
  remark: '',
  items: [],
})
const rules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  orderDate: [{ required: true, message: '请选择下单日期', trigger: 'change' }],
}
const formTotal = computed(() =>
  form.items.reduce((sum, item) => sum + Number(item.quantity || 0) * Number(item.unitPrice || 0), 0),
)

function resetForm() {
  Object.assign(form, {
    supplierId: null,
    requisitionId: null,
    deptId: null,
    operatorId: null,
    orderDate: today(),
    expectedDate: null,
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
  addDetail()
  dialogVisible.value = true
}
async function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  const detail = await getOrder(row.id)
  Object.assign(form, {
    supplierId: detail.supplierId,
    requisitionId: detail.requisitionId,
    deptId: detail.deptId,
    operatorId: detail.operatorId,
    orderDate: detail.orderDate,
    expectedDate: detail.expectedDate,
    remark: detail.remark || '',
    items: (detail.items || []).map((item) => ({
      key: detailKey++,
      itemId: item.itemId,
      quantity: item.quantity,
      unitPrice: item.unitPrice,
      remark: item.remark,
    })),
  })
  dialogVisible.value = true
}
async function onRequisitionChange(id) {
  if (!id) return
  const requisition = await getRequisition(id)
  form.items = (requisition.items || []).map((item) => ({
    key: detailKey++,
    itemId: item.itemId,
    quantity: item.quantity,
    unitPrice: item.estimatedPrice || 0,
    remark: item.purpose || '',
  }))
  if (!form.deptId) form.deptId = requisition.deptId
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
  submitting.value = true
  try {
    const payload = {
      supplierId: form.supplierId,
      requisitionId: form.requisitionId || undefined,
      deptId: form.deptId || undefined,
      operatorId: form.operatorId || undefined,
      orderDate: form.orderDate,
      expectedDate: form.expectedDate || undefined,
      remark: form.remark,
      items: form.items.map((item) => ({
        itemId: item.itemId,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
        remark: item.remark,
      })),
    }
    if (isEdit.value) {
      await updateOrder(editId.value, payload)
      ElMessage.success('采购订单已更新')
    } else {
      await createOrder(payload)
      ElMessage.success('采购订单已创建')
    }
    dialogVisible.value = false
    load()
    loadRequisitions()
  } finally {
    submitting.value = false
  }
}
async function confirmRow(row) {
  let generatePayable = false
  try {
    await ElMessageBox.confirm(
      `确定确认采购订单“${row.orderNo}”吗？确认后会记录历史价格。`,
      '确认采购订单',
      {
        confirmButtonText: '确认并生成应付',
        cancelButtonText: '仅确认',
        distinguishCancelAndClose: true,
        type: 'warning',
      },
    )
    generatePayable = true
  } catch (action) {
    if (action !== 'cancel') return
  }
  await confirmOrder(row.id, generatePayable)
  ElMessage.success(generatePayable ? '采购订单已确认，应付账款已生成' : '采购订单已确认')
  load()
}
async function cancelRow(row) {
  await ElMessageBox.confirm(`确定取消采购订单“${row.orderNo}”吗？`, '提示', { type: 'warning' })
  await cancelOrder(row.id)
  ElMessage.success('采购订单已取消')
  load()
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除采购订单“${row.orderNo}”吗？`, '提示', { type: 'warning' })
  await deleteOrder(row.id)
  ElMessage.success('采购订单已删除')
  load()
  loadRequisitions()
}

const detailVisible = ref(false)
const detail = ref({})
async function openDetail(row) {
  detail.value = await getOrder(row.id)
  detailVisible.value = true
}

const changeVisible = ref(false)
const changeOrder = ref({})
const changeOrderItems = ref([])
const changeForm = reactive({
  changeType: 1,
  poItemId: null,
  quantity: 1,
  unitPrice: 0,
  expectedDate: null,
  supplierId: null,
  changeReason: '',
})
function openChange(row) {
  changeOrder.value = row
  changeOrderItems.value = []
  changeForm.changeType = 1
  changeForm.poItemId = null
  changeForm.quantity = 1
  changeForm.unitPrice = 0
  changeForm.expectedDate = null
  changeForm.supplierId = row.supplierId
  changeForm.changeReason = ''
  changeVisible.value = true
  getOrder(row.id).then((data) => {
    changeOrderItems.value = data.items || []
  })
}
async function submitChange() {
  const order = changeOrder.value
  let beforeData = {}
  let afterData = {}
  if (changeForm.changeType === 1 || changeForm.changeType === 2) {
    const item = changeOrderItems.value.find((row) => row.id === changeForm.poItemId)
    if (!item) {
      ElMessage.warning('请选择要变更的物料明细')
      return
    }
    if (changeForm.changeType === 1) {
      beforeData = { itemId: item.itemId, quantity: item.quantity }
      afterData = { itemId: item.itemId, quantity: changeForm.quantity }
    } else {
      beforeData = { itemId: item.itemId, unitPrice: item.unitPrice }
      afterData = { itemId: item.itemId, unitPrice: changeForm.unitPrice }
    }
  } else if (changeForm.changeType === 3) {
    if (!changeForm.expectedDate) {
      ElMessage.warning('请选择新的交期')
      return
    }
    beforeData = { expectedDate: order.expectedDate || null }
    afterData = { expectedDate: changeForm.expectedDate }
  } else if (changeForm.changeType === 4) {
    if (!changeForm.supplierId) {
      ElMessage.warning('请选择新的供应商')
      return
    }
    beforeData = { supplierId: order.supplierId }
    afterData = { supplierId: changeForm.supplierId }
  } else {
    beforeData = { note: order.remark || '' }
    afterData = { note: changeForm.changeReason }
  }
  submitting.value = true
  try {
    await createOrderChange({
      orderId: order.id,
      changeType: changeForm.changeType,
      beforeData: JSON.stringify(beforeData),
      afterData: JSON.stringify(afterData),
      changeReason: changeForm.changeReason,
    })
    ElMessage.success('变更单已提交，等待审批')
    changeVisible.value = false
    load()
    if (detailVisible.value) detail.value = await getOrder(order.id)
  } finally {
    submitting.value = false
  }
}
const changeFieldLabels = {
  quantity: '数量',
  unitPrice: '单价',
  expectedDate: '交期',
  supplierId: '供应商',
  note: '说明',
}
function parseChange(json) {
  try {
    return JSON.parse(json || '{}')
  } catch {
    return {}
  }
}
function diffItems(row) {
  const before = parseChange(row.beforeData)
  const after = parseChange(row.afterData)
  return Object.keys(after)
    .filter((key) => key !== 'itemId')
    .map((key) => ({
      label: changeFieldLabels[key] || key,
      before: before[key] ?? '-',
      after: after[key] ?? '-',
    }))
}

async function auditChange(row, approved) {
  let remark = ''
  if (!approved) {
    const result = await ElMessageBox.prompt('请输入拒绝原因', '拒绝变更', { inputValue: '变更不符合要求' })
    remark = result.value
  }
  await auditOrderChange(row.id, { approved, remark })
  ElMessage.success(approved ? '变更已通过并生效' : '变更已拒绝')
  const orderId = detail.value.id
  detail.value = await getOrder(orderId)
  load()
}

async function loadRequisitions() {
  const data = await pageRequisitions({ page: 1, pageSize: 200, status: 2 })
  requisitionOptions.value = (data.list || []).map((item) => ({
    value: item.id,
    label: `${item.requisitionNo}（${item.deptName || '-'}）`,
  }))
}

onMounted(async () => {
  const [items, suppliers, employees, depts, warehouses] = await Promise.all([
    pageItems({ page: 1, pageSize: 1000 }),
    pageSuppliers({ page: 1, pageSize: 1000 }),
    pageEmployees({ page: 1, pageSize: 1000 }),
    getDeptTree(),
    pageWarehouses({ page: 1, pageSize: 200 }),
  ])
  warehouseOptions.value = (warehouses.list || []).map((item) => ({
    value: item.id,
    label: `${item.warehouseCode} - ${item.warehouseName}`,
  }))
  itemOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
  }))
  supplierOptions.value = (suppliers.list || []).map((item) => ({
    value: item.id,
    label: `${item.supplierCode} - ${item.supplierName}`,
  }))
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  deptTree.value = depts || []
  await loadRequisitions()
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
.diff-line {
  display: flex;
  gap: 6px;
  font-size: 13px;
  line-height: 1.8;
}
.diff-label {
  color: var(--txt-secondary);
  min-width: 40px;
}
.diff-before {
  color: #f56c6c;
  text-decoration: line-through;
}
.diff-arrow {
  color: var(--txt-secondary);
}
.diff-after {
  color: #67c23a;
  font-weight: 600;
}
.total-line {
  margin-top: 12px;
  text-align: right;
  font-weight: 600;
  color: var(--txt-primary);
}
.orders-table :deep(.nowrap-col .cell) {
  white-space: nowrap;
}
.orders-table :deep(td .el-button + .el-button) {
  margin-left: 8px;
}
</style>
