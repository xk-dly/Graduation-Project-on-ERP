<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>盘点管理</h2>
        <p>按仓库生成盘点明细，录入实盘数量，完成后按差异调整库存</p>
      </div>
      <el-button v-permission="'inventory:count:add'" type="primary" :icon="Plus" @click="openCreate">
        新增盘点单
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="盘点单号" clearable style="width: 190px" @keyup.enter="search" />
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
        <el-table-column prop="countNo" label="盘点单号" min-width="150" />
        <el-table-column prop="warehouseName" label="仓库" min-width="130" />
        <el-table-column prop="countDate" label="盘点日期" width="120" />
        <el-table-column prop="itemCount" label="明细数" width="85" align="center" />
        <el-table-column label="差异行" width="85" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.diffCount > 0" type="warning" size="small">{{ row.diffCount }}</el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="330" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'inventory:count:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'inventory:count:edit'"
              link
              type="warning"
              @click="startRow(row)"
            >
              开始盘点
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'inventory:count:complete'"
              link
              type="success"
              @click="completeRow(row)"
            >
              完成盘点
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              v-permission="'inventory:count:complete'"
              link
              type="warning"
              @click="cancelRow(row)"
            >
              取消
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 4"
              v-permission="'inventory:count:delete'"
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

    <el-dialog v-model="createVisible" title="新增盘点单" width="560px" destroy-on-close>
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="100px">
        <el-form-item label="盘点仓库" prop="warehouseId">
          <el-select v-model="createForm.warehouseId" style="width: 100%">
            <el-option v-for="item in warehouseOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="盘点日期" prop="countDate">
          <el-date-picker v-model="createForm.countDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" />
        </el-form-item>
        <el-alert type="info" :closable="false" show-icon title="保存后会自动带出该仓库的库存明细，再编辑实盘数量即可。" />
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editVisible" title="盘点明细录入" width="min(1100px, 94vw)" destroy-on-close>
      <el-descriptions :column="4" border size="small">
        <el-descriptions-item label="盘点单号">{{ editData.countNo }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ editData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="盘点日期">{{ editData.countDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ editData.statusText }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="editItems" border size="small" style="margin-top: 14px" max-height="460">
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="locationCode" label="库位" width="105" />
        <el-table-column prop="batchNo" label="批次" width="90" />
        <el-table-column label="账面数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.bookQuantity) }}</template>
        </el-table-column>
        <el-table-column label="实盘数量" width="140">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.actualQuantity" :min="0" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="差异" width="110" align="right">
          <template #default="{ row }">
            <span :class="{ danger: diffQty(row) < 0, success: diffQty(row) > 0 }">{{ qty(diffQty(row)) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="单位成本" width="150">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.unitCost" :min="0" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="差异金额" width="110" align="right">
          <template #default="{ row }">{{ money(diffQty(row) * (row.unitCost || 0)) }}</template>
        </el-table-column>
        <el-table-column label="备注" min-width="120">
          <template #default="{ row }"><el-input v-model="row.remark" size="small" /></template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEdit">保存盘点明细</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="盘点单详情" width="min(1100px, 94vw)" destroy-on-close>
      <el-descriptions :column="4" border size="small">
        <el-descriptions-item label="盘点单号">{{ detail.countNo }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="盘点日期">{{ detail.countDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.statusText }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" border size="small" style="margin-top: 14px">
        <el-table-column prop="itemCode" label="物料编码" width="130" />
        <el-table-column prop="itemName" label="物料名称" min-width="150" />
        <el-table-column prop="locationCode" label="库位" width="105" />
        <el-table-column prop="batchNo" label="批次" width="90" />
        <el-table-column label="账面数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.bookQuantity) }}</template>
        </el-table-column>
        <el-table-column label="实盘数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.actualQuantity) }}</template>
        </el-table-column>
        <el-table-column label="差异" width="100" align="right">
          <template #default="{ row }">{{ qty(row.diffQuantity) }}</template>
        </el-table-column>
        <el-table-column label="差异金额" width="110" align="right">
          <template #default="{ row }">{{ money(row.diffAmount) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  cancelCount,
  completeCount,
  createCount,
  deleteCount,
  getCount,
  pageCounts,
  startCount,
  updateCount,
} from '@/api/inventory'
import { pageWarehouses } from '@/api/masterdata'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', warehouseId: null, status: null })
const warehouseOptions = ref([])

const statusOptions = [
  { value: 0, label: '草稿' },
  { value: 1, label: '盘点中' },
  { value: 2, label: '待审核' },
  { value: 3, label: '已完成' },
  { value: 4, label: '已取消' },
]
const statusTag = (value) => ({ 0: 'info', 1: 'warning', 2: 'warning', 3: 'success', 4: 'info' }[value] || 'info')
const money = (value) => Number(value || 0).toFixed(2)
const qty = (value) => Number(value || 0).toFixed(4)
const diffQty = (row) => Number(row.actualQuantity || 0) - Number(row.bookQuantity || 0)

async function load() {
  loading.value = true
  try {
    const data = await pageCounts({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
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
  query.warehouseId = null
  query.status = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  load()
}

const submitting = ref(false)
const createVisible = ref(false)
const createFormRef = ref()
const today = () => new Date().toISOString().slice(0, 10)
const createForm = reactive({ warehouseId: null, countDate: today(), remark: '' })
const createRules = {
  warehouseId: [{ required: true, message: '请选择盘点仓库', trigger: 'change' }],
  countDate: [{ required: true, message: '请选择盘点日期', trigger: 'change' }],
}
function openCreate() {
  createForm.warehouseId = null
  createForm.countDate = today()
  createForm.remark = ''
  createVisible.value = true
}
async function submitCreate() {
  await createFormRef.value.validate()
  submitting.value = true
  try {
    await createCount({
      warehouseId: createForm.warehouseId,
      countDate: createForm.countDate,
      remark: createForm.remark,
    })
    ElMessage.success('盘点单已创建，请编辑录入实盘数量')
    createVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const editVisible = ref(false)
const editData = ref({})
const editItems = ref([])
async function openEdit(row) {
  editData.value = await getCount(row.id)
  editItems.value = (editData.value.items || []).map((item) => ({
    itemId: item.itemId,
    locationId: item.locationId,
    batchNo: item.batchNo,
    bookQuantity: item.bookQuantity,
    actualQuantity: item.actualQuantity,
    unitCost: item.unitCost,
    remark: item.remark,
  }))
  editVisible.value = true
}
async function submitEdit() {
  submitting.value = true
  try {
    await updateCount(editData.value.id, {
      warehouseId: editData.value.warehouseId,
      countDate: editData.value.countDate,
      remark: editData.value.remark,
      items: editItems.value.map((item) => ({
        itemId: item.itemId,
        locationId: item.locationId,
        batchNo: item.batchNo,
        bookQuantity: item.bookQuantity,
        actualQuantity: item.actualQuantity,
        unitCost: item.unitCost,
        remark: item.remark,
      })),
    })
    ElMessage.success('盘点明细已保存')
    editVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function startRow(row) {
  await startCount(row.id)
  ElMessage.success('已开始盘点')
  load()
}
async function completeRow(row) {
  await ElMessageBox.confirm(
    `确定完成盘点“${row.countNo}”吗？完成后会按差异调整库存并写入盘盈/盘亏流水。`,
    '提示',
    { type: 'warning' },
  )
  await completeCount(row.id)
  ElMessage.success('盘点已完成，库存已调整')
  load()
}
async function cancelRow(row) {
  await ElMessageBox.confirm(`确定取消盘点“${row.countNo}”吗？`, '提示', { type: 'warning' })
  await cancelCount(row.id)
  ElMessage.success('盘点已取消')
  load()
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除盘点单“${row.countNo}”吗？`, '提示', { type: 'warning' })
  await deleteCount(row.id)
  ElMessage.success('盘点单已删除')
  load()
}

const detailVisible = ref(false)
const detail = ref({})
async function openDetail(row) {
  detail.value = await getCount(row.id)
  detailVisible.value = true
}

onMounted(async () => {
  const warehouses = await pageWarehouses({ page: 1, pageSize: 200 })
  warehouseOptions.value = (warehouses.list || []).map((item) => ({
    value: item.id,
    label: `${item.warehouseCode} - ${item.warehouseName}`,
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
.danger {
  color: #f56c6c;
}
.success {
  color: #67c23a;
}
</style>
