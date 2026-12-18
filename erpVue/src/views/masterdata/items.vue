<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>物料管理</h2>
        <p>原材料、半成品、成品、包装材料等物料主数据</p>
      </div>
      <div class="page-actions">
        <el-button
          v-permission="'masterdata:item:edit'"
          :disabled="!selectedIds.length"
          @click="batchStatus(1)"
        >
          批量启用
        </el-button>
        <el-button
          v-permission="'masterdata:item:edit'"
          :disabled="!selectedIds.length"
          @click="batchStatus(0)"
        >
          批量停用
        </el-button>
        <el-button
          v-permission="'masterdata:item:delete'"
          type="danger"
          plain
          :disabled="!selectedIds.length"
          @click="batchDelete"
        >
          批量删除
        </el-button>
        <el-button
          v-permission="'masterdata:item:import'"
          :icon="Upload"
          @click="importVisible = true"
        >
          批量导入
        </el-button>
        <el-button
          v-permission="'masterdata:item:add'"
          type="primary"
          :icon="Plus"
          @click="openCreate"
        >
          新增物料
        </el-button>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="物料编码 / 名称"
            clearable
            style="width: 220px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-tree-select
            v-model="query.categoryId"
            :data="categories"
            :props="{ label: 'categoryName', children: 'children' }"
            node-key="id"
            clearable
            placeholder="全部"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.itemType" clearable placeholder="全部" style="width: 140px">
            <el-option
              v-for="item in itemTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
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
        <el-table-column prop="itemCode" label="物料编码" min-width="140" />
        <el-table-column prop="itemName" label="物料名称" min-width="160" />
        <el-table-column prop="categoryName" label="分类" min-width="120" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">{{ itemTypeText(row.itemType) }}</template>
        </el-table-column>
        <el-table-column prop="specification" label="规格型号" min-width="140" show-overflow-tooltip />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="purchasePrice" label="采购价" width="100" />
        <el-table-column prop="salePrice" label="销售价" width="100" />
        <el-table-column prop="safetyStock" label="安全库存" width="110" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              v-permission="'masterdata:item:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-permission="'masterdata:item:delete'"
              link
              type="danger"
              @click="removeItem(row)"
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
          @current-change="loadItems"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑物料' : '新增物料'"
      width="640px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="物料编码" prop="itemCode">
              <el-input v-model="form.itemCode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物料名称" prop="itemName">
              <el-input v-model="form.itemName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物料分类">
              <el-tree-select
                v-model="form.categoryId"
                :data="categories"
                :props="{ label: 'categoryName', children: 'children' }"
                node-key="id"
                clearable
                placeholder="选择分类"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物料类型" prop="itemType">
              <el-select v-model="form.itemType" style="width: 100%">
                <el-option
                  v-for="item in itemTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格型号">
              <el-input v-model="form.specification" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计量单位" prop="unit">
              <el-input v-model="form.unit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="参考采购价">
              <el-input-number controls-position="right" v-model="form.purchasePrice" :min="0" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="参考销售价">
              <el-input-number controls-position="right" v-model="form.salePrice" :min="0" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="当前成本">
              <el-input-number controls-position="right" v-model="form.costPrice" :min="0" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="安全库存">
              <el-input-number controls-position="right" v-model="form.safetyStock" :min="0" :precision="4" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="importVisible" title="批量导入物料" width="640px" destroy-on-close>
      <div class="import-tip">
        1. 先下载模板；2. 按模板填写；3. 上传 .xlsx 文件。导入会按物料编码新增或更新。
      </div>
      <div class="import-actions">
        <el-button :icon="Download" @click="handleDownloadTemplate">下载模板</el-button>
        <el-upload
          :auto-upload="false"
          :limit="1"
          accept=".xlsx"
          :file-list="importFileList"
          :on-change="handleFileChange"
          :on-remove="handleFileRemove"
        >
          <el-button type="primary" :icon="Upload">选择 Excel</el-button>
        </el-upload>
        <el-button type="success" :loading="importLoading" @click="handleImport">开始导入</el-button>
      </div>
      <el-alert
        v-if="importResult"
        :title="`导入完成：总计 ${importResult.total}，成功 ${importResult.success}，失败 ${importResult.fail}`"
        :type="importResult.fail === 0 ? 'success' : 'warning'"
        :closable="false"
        show-icon
      />
      <div v-if="importResult?.errors?.length" class="import-errors">
        <div v-for="error in importResult.errors" :key="error" class="import-error">{{ error }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Upload, Download } from '@element-plus/icons-vue'
import {
  batchDeleteItems,
  batchStatusItems,
  createItem,
  deleteItem,
  downloadItemTemplate,
  getCategoryTree,
  importItems,
  pageItems,
  updateItem,
} from '@/api/masterdata'

const loading = ref(false)
const selectedIds = ref([])
function onSelectionChange(rows) {
  selectedIds.value = rows.map((row) => row.id)
}
async function batchStatus(status) {
  if (!selectedIds.value.length) return
  await batchStatusItems(selectedIds.value, status)
  ElMessage.success(status === 1 ? '已批量启用' : '已批量停用')
  loadItems()
}
async function batchDelete() {
  if (!selectedIds.value.length) return
  await ElMessageBox.confirm(`确定批量删除选中的 ${selectedIds.value.length} 个物料吗？已引用物料会删除失败。`, '提示', { type: 'warning' })
  await batchDeleteItems(selectedIds.value)
  ElMessage.success('批量删除成功')
  loadItems()
}
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', categoryId: null, itemType: null, status: null })
const categories = ref([])

const itemTypeOptions = [
  { value: 1, label: '原材料' },
  { value: 2, label: '半成品' },
  { value: 3, label: '成品' },
  { value: 4, label: '包装材料' },
  { value: 5, label: '其他' },
]
const itemTypeText = (type) => itemTypeOptions.find((item) => item.value === type)?.label || '-'

async function loadCategories() {
  categories.value = await getCategoryTree()
}
async function loadItems() {
  loading.value = true
  try {
    const data = await pageItems({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      categoryId: query.categoryId || undefined,
      itemType: query.itemType ?? undefined,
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
  loadItems()
}
function resetQuery() {
  query.keyword = ''
  query.categoryId = null
  query.itemType = null
  query.status = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  loadItems()
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()
const form = reactive({
  itemCode: '',
  itemName: '',
  categoryId: null,
  itemType: 1,
  specification: '',
  unit: '',
  purchasePrice: 0,
  salePrice: 0,
  costPrice: 0,
  safetyStock: 0,
  status: 1,
  remark: '',
})
const rules = {
  itemCode: [{ required: true, message: '请输入物料编码', trigger: 'blur' }],
  itemName: [{ required: true, message: '请输入物料名称', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入计量单位', trigger: 'blur' }],
  itemType: [{ required: true, message: '请选择物料类型', trigger: 'change' }],
}

function resetForm() {
  Object.assign(form, {
    itemCode: '',
    itemName: '',
    categoryId: null,
    itemType: 1,
    specification: '',
    unit: '',
    purchasePrice: 0,
    salePrice: 0,
    costPrice: 0,
    safetyStock: 0,
    status: 1,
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
    itemCode: row.itemCode,
    itemName: row.itemName,
    categoryId: row.categoryId || null,
    itemType: row.itemType,
    specification: row.specification || '',
    unit: row.unit,
    purchasePrice: row.purchasePrice ?? 0,
    salePrice: row.salePrice ?? 0,
    costPrice: row.costPrice ?? 0,
    safetyStock: row.safetyStock ?? 0,
    status: row.status,
    remark: row.remark || '',
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = { ...form, categoryId: form.categoryId || undefined }
    if (isEdit.value) {
      await updateItem(editId.value, payload)
      ElMessage.success('物料已更新')
    } else {
      await createItem(payload)
      ElMessage.success('物料已创建')
    }
    dialogVisible.value = false
    loadItems()
  } finally {
    submitting.value = false
  }
}
async function removeItem(row) {
  await ElMessageBox.confirm(`确定删除物料“${row.itemName}”吗？`, '提示', { type: 'warning' })
  await deleteItem(row.id)
  ElMessage.success('物料已删除')
  loadItems()
}

const importVisible = ref(false)
const importLoading = ref(false)
const importFile = ref(null)
const importFileList = ref([])
const importResult = ref(null)

function handleFileChange(file) {
  importFile.value = file.raw
  importFileList.value = [file]
}
function handleFileRemove() {
  importFile.value = null
  importFileList.value = []
}
async function handleDownloadTemplate() {
  try {
    await downloadItemTemplate()
  } catch (e) {
    ElMessage.error(e.message || '下载模板失败')
  }
}
async function handleImport() {
  if (!importFile.value) {
    ElMessage.warning('请先选择 Excel 文件')
    return
  }
  importLoading.value = true
  try {
    importResult.value = await importItems(importFile.value)
    ElMessage.success('导入完成')
    loadItems()
  } finally {
    importLoading.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadItems()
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
.page-actions {
  display: flex;
  gap: 10px;
}
.filter-card :deep(.el-form-item) {
  margin-bottom: 0;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.import-tip {
  margin-bottom: 16px;
  color: var(--txt-secondary);
  font-size: 13px;
  line-height: 1.8;
}
.import-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.import-errors {
  margin-top: 12px;
  max-height: 220px;
  overflow: auto;
  padding: 10px;
  border-radius: 8px;
  background: #fff6f6;
}
.import-error {
  color: #c0392b;
  font-size: 12px;
  line-height: 1.8;
}
</style>
