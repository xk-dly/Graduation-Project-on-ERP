<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>BOM 管理</h2>
        <p>BOM 主表 + 明细分离，维护父件、版本、子件用量与工序</p>
      </div>
      <div class="page-actions">
        <el-button :icon="Search" @click="openCompare">版本对比</el-button>
        <el-button
          v-permission="'masterdata:bom:delete'"
          type="danger"
          plain
          :disabled="!selectedIds.length"
          @click="batchDelete"
        >
          批量删除
        </el-button>
        <el-button v-permission="'masterdata:bom:add'" type="primary" :icon="Plus" @click="openCreate">
          新增 BOM
        </el-button>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="BOM 编码 / 父件编码 / 名称"
            clearable
            style="width: 260px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe row-key="id" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="48" />
        <el-table-column prop="bomCode" label="BOM 编码" min-width="150" />
        <el-table-column prop="parentItemCode" label="父件编码" min-width="140" />
        <el-table-column prop="parentItemName" label="父件名称" min-width="160" />
        <el-table-column prop="version" label="版本" width="90" align="center" />
        <el-table-column label="产出" width="120">
          <template #default="{ row }">{{ row.outputQty }} {{ row.outputUnit || '' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="effectiveDate" label="生效日期" width="120" />
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'masterdata:bom:add'" link type="primary" @click="openCopy(row)">
              复制
            </el-button>
            <el-button v-permission="'masterdata:bom:edit'" link type="primary" @click="openEdit(row)">
              编辑
            </el-button>
            <el-button v-permission="'masterdata:bom:delete'" link type="danger" @click="removeBom(row)">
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
          @current-change="loadBoms"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑 BOM' : '新增 BOM'"
      width="min(1100px, 94vw)"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="BOM 编码" prop="bomCode">
              <el-input v-model="form.bomCode" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="父件物料" prop="parentItemId">
              <el-select v-model="form.parentItemId" filterable style="width: 100%">
                <el-option
                  v-for="item in itemOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="版本" prop="version">
              <el-input v-model="form.version" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="产出数量">
              <el-input-number controls-position="right" v-model="form.outputQty" :min="0" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="产出单位">
              <el-input v-model="form.outputUnit" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option
                  v-for="item in statusOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="生效日期">
              <el-date-picker
                v-model="form.effectiveDate"
                type="date"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="失效日期">
              <el-date-picker
                v-model="form.expireDate"
                type="date"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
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
        <span>BOM 明细</span>
        <el-button size="small" type="primary" plain @click="addDetail">添加子件</el-button>
      </div>
      <el-table :data="form.items" border size="small" row-key="key">
        <el-table-column label="子件物料" min-width="220">
          <template #default="{ row }">
            <el-select v-model="row.childItemId" filterable style="width: 100%">
              <el-option
                v-for="item in itemOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="用量" width="140">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.quantity" :min="0" :precision="4" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="损耗率%" width="140">
          <template #default="{ row }">
            <el-input-number controls-position="right" v-model="row.lossRate" :min="0" :precision="2" size="small" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="工序" width="180">
          <template #default="{ row }">
            <el-select v-model="row.processId" clearable filterable size="small" style="width: 100%">
              <el-option
                v-for="process in processOptions"
                :key="process.value"
                :label="process.label"
                :value="process.value"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="140">
          <template #default="{ row }">
            <el-input v-model="row.remark" size="small" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center" fixed="right">
          <template #default="{ $index }">
            <el-button link type="danger" size="small" @click="removeDetail($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="compareVisible" title="BOM 版本对比" width="min(1100px, 94vw)" destroy-on-close>
      <div class="compare-bar">
        <el-select v-model="compareA" filterable placeholder="选择版本 A" style="width: 260px">
          <el-option v-for="item in bomOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <span>对比</span>
        <el-select v-model="compareB" filterable placeholder="选择版本 B" style="width: 260px">
          <el-option v-for="item in bomOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" :disabled="!compareA || !compareB" @click="runCompare">对比</el-button>
      </div>
      <el-table v-if="compareRows.length" :data="compareRows" border size="small">
        <el-table-column prop="itemLabel" label="子件物料" min-width="200" />
        <el-table-column label="版本 A 用量" width="130" align="right">
          <template #default="{ row }">
            <span :class="row.changed ? 'diff-old' : ''">{{ row.aQty ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="版本 B 用量" width="130" align="right">
          <template #default="{ row }">
            <span :class="row.changed ? 'diff-new' : ''">{{ row.bQty ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="A 损耗率%" width="110" align="right">
          <template #default="{ row }">{{ row.aLoss ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="B 损耗率%" width="110" align="right">
          <template #default="{ row }">{{ row.bLoss ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="差异" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.changed" type="warning" size="small">有差异</el-tag>
            <el-tag v-else type="info" size="small">一致</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="请选择两个版本并点击对比" :image-size="60" />
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  batchDeleteBoms,
  createBom,
  deleteBom,
  getBom,
  pageBoms,
  pageItems,
  pageProcesses,
  updateBom,
} from '@/api/masterdata'

const loading = ref(false)
const selectedIds = ref([])
const bomList = ref([])
const compareVisible = ref(false)
const compareA = ref(null)
const compareB = ref(null)
const compareRows = ref([])
const bomOptions = computed(() =>
  bomList.value.map((item) => ({
    value: item.id,
    label: `${item.bomCode}（${item.parentItemName || ''} / ${item.version}）`,
  })),
)
function onSelectionChange(rows) {
  selectedIds.value = rows.map((row) => row.id)
}
async function batchDelete() {
  if (!selectedIds.value.length) return
  await ElMessageBox.confirm(`确定批量删除选中的 ${selectedIds.value.length} 个 BOM 吗？`, '提示', { type: 'warning' })
  await batchDeleteBoms(selectedIds.value)
  ElMessage.success('批量删除成功')
  loadBoms()
}
async function loadBomOptions() {
  const data = await pageBoms({ page: 1, pageSize: 1000 })
  bomList.value = data.list || []
}
function openCompare() {
  compareRows.value = []
  compareVisible.value = true
  loadBomOptions()
}
async function runCompare() {
  if (!compareA.value || !compareB.value) return
  const [a, b] = await Promise.all([getBom(compareA.value), getBom(compareB.value)])
  const mapA = new Map((a.items || []).map((item) => [item.childItemId, item]))
  const mapB = new Map((b.items || []).map((item) => [item.childItemId, item]))
  const ids = new Set([...mapA.keys(), ...mapB.keys()])
  const rows = []
  for (const id of ids) {
    const left = mapA.get(id)
    const right = mapB.get(id)
    const aQty = left ? Number(left.quantity) : null
    const bQty = right ? Number(right.quantity) : null
    const aLoss = left ? Number(left.lossRate || 0) : null
    const bLoss = right ? Number(right.lossRate || 0) : null
    rows.push({
      itemLabel: `${left?.childItemCode || right?.childItemCode || ''} - ${left?.childItemName || right?.childItemName || ''}`,
      aQty,
      bQty,
      aLoss,
      bLoss,
      changed: aQty !== bQty || aLoss !== bLoss,
    })
  }
  compareRows.value = rows.sort((x, y) => x.itemLabel.localeCompare(y.itemLabel))
}
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', status: null })
const itemOptions = ref([])
const processOptions = ref([])

const statusOptions = [
  { value: 0, label: '草稿' },
  { value: 1, label: '启用' },
  { value: 2, label: '停用' },
]
const statusText = (value) => statusOptions.find((item) => item.value === value)?.label || '-'
const statusTag = (value) => ({ 0: 'info', 1: 'success', 2: 'warning' }[value] || 'info')
const formatDate = (value) => (value ? String(value).replace('T', ' ').slice(0, 19) : '-')

async function loadBoms() {
  loading.value = true
  try {
    const data = await pageBoms({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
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
  loadBoms()
}
function resetQuery() {
  query.keyword = ''
  query.status = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  loadBoms()
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()
let detailKey = 1
const form = reactive({
  bomCode: '',
  parentItemId: null,
  version: '1.0',
  outputQty: 1,
  outputUnit: '个',
  status: 0,
  effectiveDate: null,
  expireDate: null,
  remark: '',
  items: [],
})
const rules = {
  bomCode: [{ required: true, message: '请输入 BOM 编码', trigger: 'blur' }],
  parentItemId: [{ required: true, message: '请选择父件物料', trigger: 'change' }],
  version: [{ required: true, message: '请输入版本号', trigger: 'blur' }],
}

function resetForm() {
  Object.assign(form, {
    bomCode: '',
    parentItemId: null,
    version: '1.0',
    outputQty: 1,
    outputUnit: '个',
    status: 0,
    effectiveDate: null,
    expireDate: null,
    remark: '',
    items: [],
  })
}
function addDetail() {
  form.items.push({
    key: detailKey++,
    childItemId: null,
    quantity: 1,
    lossRate: 0,
    processId: null,
    sortOrder: form.items.length,
    remark: '',
  })
}
function removeDetail(index) {
  form.items.splice(index, 1)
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
  const detail = await getBom(row.id)
  Object.assign(form, {
    bomCode: detail.bomCode,
    parentItemId: detail.parentItemId,
    version: detail.version,
    outputQty: detail.outputQty,
    outputUnit: detail.outputUnit,
    status: detail.status,
    effectiveDate: detail.effectiveDate,
    expireDate: detail.expireDate,
    remark: detail.remark || '',
    items: (detail.items || []).map((item) => ({
      key: detailKey++,
      childItemId: item.childItemId,
      quantity: item.quantity,
      lossRate: item.lossRate,
      processId: item.processId,
      sortOrder: item.sortOrder,
      remark: item.remark,
    })),
  })
  dialogVisible.value = true
}
async function openCopy(row) {
  const detail = await getBom(row.id)
  isEdit.value = false
  editId.value = null
  Object.assign(form, {
    bomCode: `${detail.bomCode}-COPY`,
    parentItemId: detail.parentItemId,
    version: detail.version,
    outputQty: detail.outputQty,
    outputUnit: detail.outputUnit,
    status: 0,
    effectiveDate: detail.effectiveDate,
    expireDate: detail.expireDate,
    remark: detail.remark || '',
    items: (detail.items || []).map((item) => ({
      key: detailKey++,
      childItemId: item.childItemId,
      quantity: item.quantity,
      lossRate: item.lossRate,
      processId: item.processId,
      sortOrder: item.sortOrder,
      remark: item.remark,
    })),
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  if (!form.items.length) {
    ElMessage.warning('BOM 至少需要一个子件')
    return
  }
  if (form.items.some((item) => !item.childItemId)) {
    ElMessage.warning('请选择所有明细的子件物料')
    return
  }
  submitting.value = true
  try {
    const payload = {
      bomCode: form.bomCode,
      parentItemId: form.parentItemId,
      version: form.version,
      outputQty: form.outputQty,
      outputUnit: form.outputUnit,
      status: form.status,
      effectiveDate: form.effectiveDate || undefined,
      expireDate: form.expireDate || undefined,
      remark: form.remark,
      items: form.items.map((item) => ({
        childItemId: item.childItemId,
        quantity: item.quantity,
        lossRate: item.lossRate,
        processId: item.processId || undefined,
        sortOrder: item.sortOrder,
        remark: item.remark,
      })),
    }
    if (isEdit.value) {
      await updateBom(editId.value, payload)
      ElMessage.success('BOM 已更新')
    } else {
      await createBom(payload)
      ElMessage.success('BOM 已创建')
    }
    dialogVisible.value = false
    loadBoms()
  } finally {
    submitting.value = false
  }
}
async function removeBom(row) {
  await ElMessageBox.confirm(`确定删除 BOM“${row.bomCode}”吗？`, '提示', { type: 'warning' })
  await deleteBom(row.id)
  ElMessage.success('BOM 已删除')
  loadBoms()
}

onMounted(async () => {
  const [items, processes] = await Promise.all([
    pageItems({ page: 1, pageSize: 1000 }),
    pageProcesses({ page: 1, pageSize: 1000 }),
  ])
  itemOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
  }))
  processOptions.value = (processes.list || []).map((item) => ({
    value: item.id,
    label: item.processName,
  }))
  loadBoms()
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
.compare-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}
.diff-old {
  color: #f56c6c;
  text-decoration: line-through;
}
.diff-new {
  color: #67c23a;
  font-weight: 600;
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
