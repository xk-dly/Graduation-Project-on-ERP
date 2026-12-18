<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>出库管理</h2>
        <p>生产领料、销售出库与其他出库，支持部分出库与缺料预测</p>
      </div>
      <div class="page-actions">
        <el-button type="warning" plain @click="openShortage">缺料预测</el-button>
        <el-button v-permission="'inventory:outbound:add'" type="primary" :icon="Plus" @click="openCreate">
          新增出库单
        </el-button>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="出库单号 / 来源单号" clearable style="width: 210px" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" clearable placeholder="全部" style="width: 150px">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="query.warehouseId" clearable placeholder="全部" style="width: 160px">
            <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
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
        <el-table-column prop="outboundNo" label="出库单号" min-width="150" />
        <el-table-column prop="outboundTypeText" label="类型" width="120" />
        <el-table-column prop="warehouseName" label="仓库" min-width="120" />
        <el-table-column prop="sourceOrderNo" label="来源单号" min-width="140" />
        <el-table-column prop="outboundDate" label="出库日期" width="115" />
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">{{ money(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="95" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'inventory:outbound:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1 || row.status === 4"
              v-permission="'inventory:outbound:complete'"
              link
              type="success"
              @click="openComplete(row)"
            >
              完成出库
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1 || row.status === 4"
              v-permission="'inventory:outbound:complete'"
              link
              type="warning"
              @click="cancelRow(row)"
            >
              {{ row.status === 4 ? '取消剩余' : '取消' }}
            </el-button>
            <el-button
              v-if="row.status === 0 || (row.status === 3 && !hasShipped(row))"
              v-permission="'inventory:outbound:delete'"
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑出库单' : '新增出库单'" width="min(1100px, 94vw)" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="出库类型" prop="outboundType">
              <el-select v-model="form.outboundType" style="width: 100%">
                <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="出库仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" style="width: 100%" @change="onWarehouseChange">
                <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="出库日期" prop="outboundDate">
              <el-date-picker v-model="form.outboundDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="操作员">
              <el-select v-model="form.operatorId" clearable filterable style="width: 100%">
                <el-option v-for="item in employeeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="来源单号">
              <el-input v-model="form.sourceOrderNo" placeholder="可选，如工单/销售单" />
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
        <span>出库明细</span>
        <el-button size="small" type="primary" plain :disabled="!form.warehouseId" @click="addDetail">添加物料</el-button>
      </div>
      <el-table :data="form.items" border size="small" row-key="key">
        <el-table-column label="物料" min-width="210">
          <template #default="{ row }">
            <el-select v-model="row.itemId" filterable style="width: 100%" @change="loadRowStock(row)">
              <el-option v-for="item in itemOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="库位" min-width="150">
          <template #default="{ row }">
            <el-select v-model="row.locationId" filterable style="width: 100%" @change="recalcAvailable(row)">
              <el-option v-for="item in locationOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="批次" width="110">
          <template #default="{ row }"><el-input v-model="row.batchNo" size="small" @change="recalcAvailable(row)" /></template>
        </el-table-column>
        <el-table-column label="可用库存" width="110" align="right">
          <template #default="{ row }">{{ qty(row.available) }}</template>
        </el-table-column>
        <el-table-column label="数量" width="140">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.quantity" :min="0.0001" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="单位成本" width="150">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.unitCost" :min="0" :precision="4" size="small" style="width: 100%" />
          </template>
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

    <el-dialog v-model="detailVisible" title="出库单详情" width="min(1100px, 94vw)" destroy-on-close>
      <el-descriptions :column="3" border size="small">
        <el-descriptions-item label="出库单号">{{ detail.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ detail.outboundTypeText }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="出库日期">{{ detail.outboundDate }}</el-descriptions-item>
        <el-descriptions-item label="来源单号">{{ detail.sourceOrderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作员">{{ detail.operatorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border size="small" style="margin-top: 14px">
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="locationCode" label="库位" width="110" />
        <el-table-column prop="batchNo" label="批次" width="100" />
        <el-table-column prop="quantity" label="单据数量" width="100" align="right" />
        <el-table-column prop="shippedQuantity" label="已出数量" width="100" align="right" />
        <el-table-column prop="remainingQuantity" label="未出数量" width="100" align="right" />
        <el-table-column label="单位成本" width="110" align="right">
          <template #default="{ row }">{{ money(row.unitCost) }}</template>
        </el-table-column>
        <el-table-column label="金额" width="110" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="shortageVisible" title="出库缺料预测" width="min(1080px, 94vw)" destroy-on-close>
      <div class="shortage-bar">
        <span>统计范围：未完成/未取消出库单的剩余待出数量，按“仓库 + 物料”对比可用库存；在途采购仅作参考、不抵扣缺口。</span>
        <el-select v-model="shortageWarehouseId" clearable placeholder="全部仓库" style="width: 190px" @change="loadShortage">
          <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </div>
      <el-table
        ref="shortageTableRef"
        v-loading="shortageLoading"
        :data="shortageRows"
        border
        size="small"
        row-key="rowKey"
        empty-text="当前无明显缺料"
        @selection-change="onShortageSelection"
      >
        <el-table-column type="selection" width="45" />
        <el-table-column prop="warehouseName" label="仓库" min-width="110" />
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="140" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column label="剩余待出" width="100" align="right">
          <template #default="{ row }">{{ qty(row.remainingDemand) }}</template>
        </el-table-column>
        <el-table-column label="可用库存" width="100" align="right">
          <template #default="{ row }">{{ qty(row.availableQuantity) }}</template>
        </el-table-column>
        <el-table-column label="在途采购（参考）" width="145" align="right">
          <template #default="{ row }">{{ qty(row.inTransitQuantity) }}</template>
        </el-table-column>
        <el-table-column label="缺口数量" width="160">
          <template #default="{ row }">
            <el-input-number
              controls-position="right"
              v-model="row.shortageQuantity"
              :min="0"
              :max="row.rawShortage"
              :precision="4"
              size="small"
              style="width: 100%"
            />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <span class="shortage-tip">已选 {{ shortageSelection.length }} 项，同一物料跨仓库将合并缺口数量，预填到采购申请新增弹窗，保存后才创建草稿。</span>
        <el-button @click="shortageVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" :disabled="!shortageSelection.length" @click="generateRequisition">
          生成采购申请
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="completeVisible" title="完成出库" width="min(1080px, 94vw)" destroy-on-close>
      <el-descriptions :column="4" border size="small">
        <el-descriptions-item label="出库单号">{{ completeRowData.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ completeRowData.outboundTypeText }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ completeRowData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ completeRowData.statusText }}</el-descriptions-item>
      </el-descriptions>
      <el-alert
        v-if="completeShortage"
        type="warning"
        :closable="false"
        show-icon
        title="部分明细当前可用库存不足：本次可先按实际拿取数量出库，剩余数量保留在单据中，后续可再次点击“完成出库”。"
        style="margin: 12px 0"
      />
      <el-table :data="completeItems" border size="small" style="margin-top: 12px">
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="140" />
        <el-table-column prop="locationCode" label="库位" width="100" />
        <el-table-column prop="batchNo" label="批次" width="90" />
        <el-table-column label="单据数量" width="100" align="right">
          <template #default="{ row }">{{ qty(row.quantity) }}</template>
        </el-table-column>
        <el-table-column label="已出数量" width="100" align="right">
          <template #default="{ row }">{{ qty(row.shippedQuantity) }}</template>
        </el-table-column>
        <el-table-column label="剩余未出" width="100" align="right">
          <template #default="{ row }">{{ qty(row.remaining) }}</template>
        </el-table-column>
        <el-table-column label="当前可用库存" width="120" align="right">
          <template #default="{ row }">
            <span :class="{ 'stock-short': row.available < row.remaining }">{{ qty(row.available) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="本次实出数量" width="160">
          <template #default="{ row }">
            <el-input-number
              controls-position="right"
              v-model="row.actualQuantity"
              :min="0"
              :max="row.maxActual"
              :precision="4"
              :disabled="row.remaining <= 0 || row.available <= 0"
              size="small"
              style="width: 100%"
            />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="completeVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitComplete">确认出库</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  cancelOutbound,
  completeOutbound,
  createOutbound,
  deleteOutbound,
  getOutbound,
  getOutboundShortage,
  listStock,
  pageOutbounds,
  updateOutbound,
} from '@/api/inventory'
import { pageEmployees } from '@/api/hr'
import { pageItems, pageLocations, pageWarehouses } from '@/api/masterdata'

const loading = ref(false)
const list = ref([])
const router = useRouter()
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', type: null, warehouseId: null, status: null })

const warehouseOptions = ref([])
const employeeOptions = ref([])
const itemOptions = ref([])
const itemMap = ref({})
const locationOptions = ref([])

const typeOptions = [
  { value: 1, label: '生产领料' },
  { value: 2, label: '销售出库' },
  { value: 3, label: '其他出库' },
]
const statusOptions = [
  { value: 0, label: '草稿' },
  { value: 1, label: '待审核' },
  { value: 2, label: '已完成' },
  { value: 3, label: '已取消' },
  { value: 4, label: '部分出库' },
]
const statusTag = (value) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'info', 4: 'primary' }[value] || 'info')
const money = (value) => Number(value || 0).toFixed(2)
const qty = (value) => Number(value || 0).toFixed(4)
const hasShipped = (row) => (row.items || []).some((item) => Number(item.shippedQuantity || 0) > 0)

async function load() {
  loading.value = true
  try {
    const data = await pageOutbounds({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      type: query.type ?? undefined,
      warehouseId: query.warehouseId ?? undefined,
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
  query.type = null
  query.warehouseId = null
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
  outboundType: 1,
  warehouseId: null,
  outboundDate: today(),
  operatorId: null,
  sourceOrderNo: '',
  remark: '',
  items: [],
})
const rules = {
  outboundType: [{ required: true, message: '请选择出库类型', trigger: 'change' }],
  warehouseId: [{ required: true, message: '请选择出库仓库', trigger: 'change' }],
  outboundDate: [{ required: true, message: '请选择出库日期', trigger: 'change' }],
}

function resetForm() {
  Object.assign(form, {
    outboundType: 1,
    warehouseId: null,
    outboundDate: today(),
    operatorId: null,
    sourceOrderNo: '',
    remark: '',
    items: [],
  })
  locationOptions.value = []
}
function addDetail() {
  form.items.push({
    key: detailKey++,
    itemId: null,
    locationId: null,
    batchNo: '',
    quantity: 1,
    unitCost: 0,
    available: 0,
    stocks: [],
  })
}
async function loadRowStock(row) {
  const item = itemMap.value[row.itemId]
  if (item) {
    row.unitCost = Number(item.costPrice || item.purchasePrice || 0)
  }
  if (!form.warehouseId || !row.itemId) {
    row.stocks = []
    row.available = 0
    return
  }
  row.stocks = await listStock({ warehouseId: form.warehouseId, itemId: row.itemId })
  recalcAvailable(row)
}
function recalcAvailable(row) {
  const matched = (row.stocks || []).filter((stock) =>
    (!row.locationId || stock.locationId === row.locationId)
    && (row.batchNo === undefined || row.batchNo === '' || stock.batchNo === row.batchNo))
  row.available = matched.reduce((sum, stock) => sum + Number(stock.availableQuantity || 0), 0)
}
async function onWarehouseChange() {
  form.items.forEach((row) => {
    row.locationId = null
    row.available = 0
    row.stocks = []
  })
  await loadLocations(form.warehouseId)
}
async function loadLocations(warehouseId) {
  if (!warehouseId) {
    locationOptions.value = []
    return
  }
  const data = await pageLocations({ page: 1, pageSize: 500, warehouseId })
  locationOptions.value = (data.list || []).map((item) => ({
    value: item.id,
    label: `${item.locationCode} - ${item.locationName}`,
  }))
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
  const data = await getOutbound(row.id)
  await loadLocations(data.warehouseId)
  Object.assign(form, {
    outboundType: data.outboundType,
    warehouseId: data.warehouseId,
    outboundDate: data.outboundDate,
    operatorId: data.operatorId,
    sourceOrderNo: data.sourceOrderNo || '',
    remark: data.remark || '',
    items: (data.items || []).map((item) => ({
      key: detailKey++,
      itemId: item.itemId,
      locationId: item.locationId,
      batchNo: item.batchNo,
      quantity: item.quantity,
      unitCost: item.unitCost,
      available: 0,
      stocks: [],
    })),
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  if (!form.items.length) {
    ElMessage.warning('请至少添加一条出库明细')
    return
  }
  if (form.items.some((item) => !item.itemId || !item.locationId)) {
    ElMessage.warning('请选择所有明细的物料和库位')
    return
  }
  submitting.value = true
  try {
    const payload = {
      outboundType: form.outboundType,
      warehouseId: form.warehouseId,
      outboundDate: form.outboundDate,
      operatorId: form.operatorId || undefined,
      sourceOrderNo: form.sourceOrderNo || undefined,
      remark: form.remark,
      items: form.items.map((item) => ({
        itemId: item.itemId,
        locationId: item.locationId,
        batchNo: item.batchNo,
        quantity: item.quantity,
        unitCost: item.unitCost,
      })),
    }
    if (isEdit.value) {
      await updateOutbound(editId.value, payload)
      ElMessage.success('出库单已更新')
    } else {
      await createOutbound(payload)
      ElMessage.success('出库单已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
const shortageVisible = ref(false)
const shortageLoading = ref(false)
const shortageWarehouseId = ref(null)
const shortageRows = ref([])
const shortageSelection = ref([])
const shortageTableRef = ref()
async function openShortage() {
  shortageWarehouseId.value = null
  shortageVisible.value = true
  await loadShortage()
}
async function loadShortage() {
  shortageLoading.value = true
  try {
    const data = await getOutboundShortage({
      warehouseId: shortageWarehouseId.value ?? undefined,
    })
    shortageRows.value = (data || []).map((row) => ({
      ...row,
      rowKey: `${row.warehouseId}-${row.itemId}`,
      rawShortage: Number(row.shortageQuantity || 0),
      shortageQuantity: Number(row.shortageQuantity || 0),
    }))
    shortageSelection.value = []
    await nextTick()
    shortageTableRef.value?.clearSelection()
    shortageRows.value.forEach((row) => shortageTableRef.value?.toggleRowSelection(row, true))
  } finally {
    shortageLoading.value = false
  }
}
function onShortageSelection(rows) {
  shortageSelection.value = rows
}
function generateRequisition() {
  const merged = new Map()
  for (const row of shortageSelection.value) {
    const quantity = Number(row.shortageQuantity || 0)
    if (quantity <= 0) continue
    if (!merged.has(row.itemId)) {
      merged.set(row.itemId, {
        itemId: row.itemId,
        quantity: 0,
        estimatedPrice: Number(row.referencePrice || 0),
        purpose: '出库缺料预测',
        remark: '',
      })
    }
    merged.get(row.itemId).quantity += quantity
  }
  if (!merged.size) {
    ElMessage.warning('所选缺料行的缺口数量均为 0，请调整后再生成')
    return
  }
  sessionStorage.setItem('erp_requisition_prefill', JSON.stringify({
    remark: '由出库缺料预测自动填充',
    items: Array.from(merged.values()),
  }))
  shortageVisible.value = false
  router.push({ path: '/purchase/requisitions', query: { createFromShortage: '1' } })
}

const completeVisible = ref(false)
const completeRowData = ref({})
const completeItems = ref([])
const completeShortage = computed(() =>
  completeItems.value.some((item) => item.remaining > 0 && item.available < item.remaining),
)
async function openComplete(row) {
  const data = await getOutbound(row.id)
  completeRowData.value = data
  const rows = []
  for (const item of data.items || []) {
    const shipped = Number(item.shippedQuantity || 0)
    const remaining = Math.max(0, Number(item.quantity || 0) - shipped)
    let available = 0
    if (remaining > 0) {
      const stocks = await listStock({ warehouseId: data.warehouseId, itemId: item.itemId })
      available = (stocks || [])
        .filter((stock) => stock.locationId === item.locationId
          && (stock.batchNo || '') === (item.batchNo || ''))
        .reduce((sum, stock) => sum + Number(stock.availableQuantity || 0), 0)
      available = Math.max(0, available)
    }
    const maxActual = Math.min(remaining, available)
    rows.push({
      ...item,
      quantity: Number(item.quantity || 0),
      shippedQuantity: shipped,
      remaining,
      available,
      maxActual,
      actualQuantity: maxActual,
    })
  }
  completeItems.value = rows
  completeVisible.value = true
}
async function submitComplete() {
  if (!completeItems.value.some((item) => Number(item.actualQuantity || 0) > 0)) {
    ElMessage.warning('至少一行本次实出数量必须大于 0')
    return
  }
  if (completeItems.value.some((item) => Number(item.actualQuantity || 0) > item.maxActual + 1e-9)) {
    ElMessage.warning('本次实出数量不能超过可用库存或剩余未出数量')
    return
  }
  submitting.value = true
  try {
    const result = await completeOutbound(completeRowData.value.id, {
      items: completeItems.value.map((item) => ({
        outboundItemId: item.id,
        quantity: Number(item.actualQuantity || 0),
      })),
    })
    if (result.status === 2) {
      ElMessage.success('出库已完成')
    } else {
      ElMessage.success('已完成部分出库，剩余数量可后续继续完成出库')
    }
    completeVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function cancelRow(row) {
  const message = row.status === 4
    ? `确定取消出库“${row.outboundNo}”的剩余未出数量吗？已出库数量与库存流水会保留。`
    : `确定取消出库“${row.outboundNo}”吗？`
  await ElMessageBox.confirm(message, '提示', { type: 'warning' })
  await cancelOutbound(row.id)
  ElMessage.success('出库已取消')
  load()
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除出库单“${row.outboundNo}”吗？`, '提示', { type: 'warning' })
  await deleteOutbound(row.id)
  ElMessage.success('出库单已删除')
  load()
}

const detailVisible = ref(false)
const detail = ref({})
async function openDetail(row) {
  detail.value = await getOutbound(row.id)
  detailVisible.value = true
}

onMounted(async () => {
  const [warehouses, employees, items] = await Promise.all([
    pageWarehouses({ page: 1, pageSize: 200 }),
    pageEmployees({ page: 1, pageSize: 1000 }),
    pageItems({ page: 1, pageSize: 1000 }),
  ])
  warehouseOptions.value = (warehouses.list || []).map((item) => ({
    value: item.id,
    label: `${item.warehouseCode} - ${item.warehouseName}`,
  }))
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  itemOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
  }))
  itemMap.value = Object.fromEntries((items.list || []).map((item) => [item.id, item]))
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
.page-actions {
  display: flex;
  gap: 10px;
}
.shortage-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
  color: var(--txt-secondary);
  font-size: 13px;
}
.shortage-tip {
  float: left;
  color: var(--txt-secondary);
  font-size: 12px;
  line-height: 32px;
}
.detail-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 18px 0 10px;
  font-weight: 600;
  color: var(--txt-primary);
}
.stock-short {
  color: var(--danger);
  font-weight: 600;
}
</style>
