<template>
  <div class="items-dashboard">
    <!-- 头部 -->
    <AppHeader
      title="物料管理"
      subtitle="产品物料 · 分类维护 · 库存跟踪"
      :icon="Goods"
      :loading="loading"
      loading-text="同步中…"
    />

    <!-- 通用表格 -->
    <AppTable
      ref="appTableRef"
      :columns="tableColumns"
      :data="pageData"
      :total="total"
      :current-page="currentPage"
      :page-size="pageSize"
      :page-sizes="[10, 15, 20, 30, 50]"
      :loading="loading"
      row-key="itemId"
      :search-placeholder="'搜索物料名称/编码…'"
      @refresh="loadData"
      @search="handleSearch"
      @update:current-page="currentPage = $event"
      @update:page-size="(size) => { pageSize = size; currentPage = 1 }"
      @row-click="handleRowClick"
    >
      <!-- 第一行按钮 -->
      <template #toolbar-buttons>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增物料</el-button>
      </template>
      <!-- 分类列：el-tag -->
      <template #column-category="{ row }">
        <el-tag effect="light" size="small" round>
          {{ row.category }}
        </el-tag>
      </template>

      <!-- 状态列：el-tag -->
      <template #column-status="{ row }">
        <el-tag v-if="row.status === 1" type="success" size="small" effect="plain">启用</el-tag>
        <el-tag v-else type="warning" size="small" effect="plain">停用</el-tag>
      </template>

      <!-- 操作列 -->
      <template #column-actions="{ row }">
        <el-button link type="primary" size="small" @click.stop="handleEdit(row)">编辑</el-button>
        <el-button link type="danger" size="small" @click.stop="handleDelete(row)">删除</el-button>
      </template>
    </AppTable>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑物料' : '新增物料'"
      width="520px"
      destroy-on-close
      class="items-dialog"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="物料名称">
          <el-input v-model="form.itemName" placeholder="请输入物料名称" />
        </el-form-item>
        <el-form-item label="物料编码">
          <el-input v-model="form.itemCode" placeholder="请输入物料编码" />
        </el-form-item>

        <!-- 分类：el-autocomplete 推荐已有分类 -->
        <el-form-item label="分类">
          <el-autocomplete
            v-model="form.category"
            :fetch-suggestions="(q, cb) => cb([])"
            placeholder="请输入或选择分类"
            clearable
            style="width: 100%"
          />
        </el-form-item>

        <!-- 类别：el-autocomplete 推荐已有类别 -->
        <el-form-item label="类别">
          <el-autocomplete
            v-model="form.clazz"
            :fetch-suggestions="(q, cb) => cb([])"
            placeholder="请输入或选择类别"
            clearable
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="规格">
          <el-input v-model="form.specification" placeholder="请输入规格" />
        </el-form-item>

        <!-- 单位：el-autocomplete 推荐已有单位 -->
        <el-form-item label="单位">
          <el-autocomplete
            v-model="form.unit"
            :fetch-suggestions="(q, cb) => cb([])"
            placeholder="请输入或选择单位"
            clearable
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { Goods, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import AppHeader from '@/components/AppHeader.vue'
import AppTable from '@/components/AppTable.vue'
import { getItemList, addItem, updateItem, deleteItem } from '@/api/items'

// ──── 状态 ────

const loading = ref(false)
const rawData = ref([])
const searchQuery = ref('')

// ──── 分页 ────
const currentPage = ref(1)
const pageSize = ref(15)

// ──── 计算属性 ────

/** 经过搜索后的数据 */
const filteredData = computed(() => {
  let result = rawData.value
  const q = searchQuery.value.toLowerCase()
  if (q) {
    result = result.filter(
      (d) =>
        d.itemName?.toLowerCase().includes(q) ||
        d.itemCode?.toLowerCase().includes(q),
    )
  }
  return result
})

const total = computed(() => filteredData.value.length)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)

/** 当前页数据 */
const pageData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredData.value.slice(start, end)
})


/** 表格列定义 */
const tableColumns = [
  { prop: 'itemName', label: '物料名称', minWidth: 150, sortable: true },
  { prop: 'itemCode', label: '物料编码', width: 130, sortable: true },
  { prop: 'category', label: '分类', width: 100, align: 'center' },
  { prop: 'clazz', label: '类别', width: 100, align: 'center' },
  { prop: 'specification', label: '规格', minWidth: 140, showOverflowTooltip: true },
  { prop: 'unit', label: '单位', width: 100, align: 'center' },
  { prop: 'status', label: '状态', width: 90, align: 'center' },
]

// ──── 数据加载 ────

async function loadData() {
  loading.value = true
  try {
    const data = await getItemList()
    rawData.value = data || []
    currentPage.value = 1
  } catch (e) {
    ElMessage.error('数据加载失败，请检查网络')
    console.error(e)
  } finally {
    loading.value = false
  }
}

function handleSearch(query) {
  searchQuery.value = query
  currentPage.value = 1
}

// ──── 增删改 ────

const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const appTableRef = ref(null)

const getDefaultForm = () => ({
  itemName: '',
  itemCode: '',
  category: '',
  clazz: '',
  specification: '',
  unit: '',
  status: 1,
})

const form = ref(getDefaultForm())

function handleAdd() {
  isEditing.value = false
  editingId.value = null
  form.value = getDefaultForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEditing.value = true
  editingId.value = row.itemId
  form.value = {
    itemName: row.itemName || '',
    itemCode: row.itemCode || '',
    category: row.category || '',
    clazz: row.clazz || '',
    specification: row.specification || '',
    unit: row.unit || '',
    status: row.status ?? 1,
  }
  dialogVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确认删除该物料？', '删除确认', { type: 'warning' })
    await deleteItem(row.itemId)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    /* ignore */
  }
}

async function submitForm() {
  const payload = {
    itemName: form.value.itemName,
    itemCode: form.value.itemCode,
    category: form.value.category,
    clazz: form.value.clazz,
    specification: form.value.specification,
    unit: form.value.unit,
    status: form.value.status,
  }
  try {
    if (editingId.value) {
      payload.itemId = editingId.value
      await updateItem(payload)
      ElMessage.success('更新成功')
    } else {
      await addItem(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
    console.error(e)
  }
}

function handleRowClick(row) {
  // 保留行点击功能
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.items-dashboard {
  min-height: 100vh;
  background: #f5f7fb;
  padding: 24px 32px;
  font-family: 'Inter', 'Helvetica Neue', 'PingFang SC', sans-serif;
  width: 100%;
  box-sizing: border-box;
}

.toolbar-refresh-btn {
  transition: all 0.3s;
}
.toolbar-refresh-btn:hover {
  transform: rotate(15deg);
}

/* ── 弹窗 ── */
:deep(.items-dialog .el-dialog__header) {
  padding: 20px 24px 0;
  font-weight: 600;
}

:deep(.items-dialog .el-dialog__body) {
  padding: 20px 24px;
}

:deep(.items-dialog .el-dialog__footer) {
  padding: 0 24px 20px;
  border-top: 1px solid #f0f2f5;
  padding-top: 16px;
}

:deep(.items-dialog .el-form-item) {
  margin-bottom: 18px;
}

:deep(.items-dialog .el-form-item__label) {
  font-weight: 500;
  color: #303133;
}

@media (max-width: 1200px) {
  .items-dashboard {
    padding: 16px;
  }
}

@media (max-width: 768px) {
  .items-dashboard {
    padding: 16px;
  }
}
</style>
