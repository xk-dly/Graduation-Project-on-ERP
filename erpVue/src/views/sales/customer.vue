<template>
  <div class="page-container">
    <AppHeader
      title="客户数据"
      subtitle="客户信息 · 信用管理 · 联系记录"
      :icon="UserFilled"
      gradient="linear-gradient(135deg, #00b894, #55efc4)"
    />

    <LoadingSkeleton v-if="loading && rawData.length === 0" type="table" :cols="7" :count="5" />
    <EmptyState
      v-else-if="!loading && rawData.length === 0"
      title="暂无客户数据"
      description="还没有添加客户信息"
      action-text="新增客户"
      @action="handleAdd"
    />

    <AppTable
      v-else
      ref="appTableRef"
      :columns="tableColumns"
      :data="pageData"
      :total="total"
      :current-page="currentPage"
      :page-size="pageSize"
      :page-sizes="[10, 15, 20, 30, 50]"
      :loading="loading"
      row-key="customerId"
      search-placeholder="搜索客户名称/编码…"
      @refresh="loadData"
      @search="handleSearch"
      @update:current-page="currentPage = $event"
      @update:page-size="(s) => { pageSize = s; currentPage = 1 }"
    >
      <template #toolbar-buttons>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增客户</el-button>
      </template>

      <template #column-creditLimit="{ row }">
        <span class="amount-value">¥{{ row.creditLimit?.toLocaleString() }}</span>
      </template>

      <template #column-status="{ row }">
        <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small" effect="light">
          {{ row.status === 1 ? '正常' : '禁用' }}
        </el-tag>
      </template>

      <template #column-actions="{ row }">
        <el-button link type="primary" size="small" @click.stop="handleEdit(row)">编辑</el-button>
        <el-button link type="danger" size="small" @click.stop="handleDelete(row)">删除</el-button>
      </template>
    </AppTable>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑客户' : '新增客户'"
      width="560px"
      destroy-on-close
      class="form-dialog-normal"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="客户编码">
          <el-input v-model="form.customerCode" placeholder="请输入客户编码" />
        </el-form-item>
        <el-form-item label="客户名称">
          <el-input v-model="form.customerName" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-autocomplete
            v-model="form.contactPerson"
            :fetch-suggestions="contactSuggestions"
            placeholder="请输入或选择已有联系人"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="联系邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="地址">
          <el-autocomplete
            v-model="form.address"
            :fetch-suggestions="addressSuggestions"
            placeholder="请输入或选择已有地址"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="信用额度">
          <el-input-number
            v-model="form.creditLimit"
            :min="0"
            :precision="2"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { UserFilled, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import AppHeader from '@/components/AppHeader.vue'
import AppTable from '@/components/AppTable.vue'
import LoadingSkeleton from '@/components/LoadingSkeleton.vue'
import EmptyState from '@/components/EmptyState.vue'
import { getCustomerList, addCustomer, updateCustomer, deleteCustomer } from '@/api'

const loading = ref(false)
const submitting = ref(false)
const rawData = ref([])
const searchQuery = ref('')

const currentPage = ref(1)
const pageSize = ref(15)

const tableColumns = [
  { prop: 'customerCode', label: '客户编码', width: 130 },
  { prop: 'customerName', label: '客户名称', minWidth: 150, sortable: true },
  { prop: 'contactPerson', label: '联系人', width: 100 },
  { prop: 'phone', label: '联系电话', width: 130 },
  { prop: 'email', label: '邮箱', minWidth: 160, showOverflowTooltip: true },
  { prop: 'address', label: '地址', minWidth: 180, showOverflowTooltip: true },
  { prop: 'creditLimit', label: '信用额度', width: 130, align: 'right' },
  { prop: 'status', label: '状态', width: 90, align: 'center' },
]

const filteredData = computed(() => {
  let result = rawData.value
  const q = searchQuery.value.toLowerCase()
  if (q) {
    result = result.filter(
      (d) =>
        d.customerName?.toLowerCase().includes(q) ||
        d.customerCode?.toLowerCase().includes(q),
    )
  }
  return result
})

const total = computed(() => filteredData.value.length)

const pageData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

function handleSearch(query) {
  searchQuery.value = query
  currentPage.value = 1
}

// ──── 自动补全建议 ────

const contactSuggestions = (query, cb) => {
  const list = [...new Set(rawData.value.map((d) => d.contactPerson).filter(Boolean))]
  const filtered = query
    ? list.filter((s) => s.toLowerCase().includes(query.toLowerCase()))
    : list
  cb(filtered.map((v) => ({ value: v })))
}

const addressSuggestions = (query, cb) => {
  const list = [...new Set(rawData.value.map((d) => d.address).filter(Boolean))]
  const filtered = query
    ? list.filter((s) => s.toLowerCase().includes(query.toLowerCase()))
    : list
  cb(filtered.map((v) => ({ value: v })))
}

// ──── 增删改 ────

const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const appTableRef = ref(null)

const getDefaultForm = () => ({
  customerCode: '',
  customerName: '',
  contactPerson: '',
  phone: '',
  email: '',
  address: '',
  creditLimit: 0,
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
  editingId.value = row.customerId
  form.value = {
    customerCode: row.customerCode || '',
    customerName: row.customerName || '',
    contactPerson: row.contactPerson || '',
    phone: row.phone || '',
    email: row.email || '',
    address: row.address || '',
    creditLimit: row.creditLimit ?? 0,
    status: row.status ?? 1,
  }
  dialogVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确认删除该客户？', '删除确认', { type: 'warning' })
    await deleteCustomer(row.customerId)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    /* ignore */
  }
}

async function submitForm() {
  submitting.value = true
  const payload = {
    customerCode: form.value.customerCode,
    customerName: form.value.customerName,
    contactPerson: form.value.contactPerson,
    phone: form.value.phone,
    email: form.value.email,
    address: form.value.address,
    creditLimit: form.value.creditLimit,
    status: form.value.status,
  }
  try {
    if (editingId.value) {
      await updateCustomer({ ...payload, customerId: editingId.value })
      ElMessage.success('更新成功')
    } else {
      await addCustomer(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
    console.error(e)
  } finally {
    submitting.value = false
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await getCustomerList()
    rawData.value = data || []
    currentPage.value = 1
  } catch (e) {
    ElMessage.error('加载失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { padding: 24px 32px; min-height: 100vh; background: var(--bg-page); font-family: var(--font-family); width: 100%; box-sizing: border-box; }
.amount-value { font-family: var(--font-mono); font-weight: 600; }
@media (max-width: 1200px) { .page-container { padding: 16px; } }
</style>
