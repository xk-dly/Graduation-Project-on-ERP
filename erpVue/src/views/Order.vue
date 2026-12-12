<template>
  <div class="page-container">
    <!-- 头部 -->
    <AppHeader
      title="订单管理"
      subtitle="采购订单 · 供应商管理 · 到货跟踪"
      :icon="Tickets"
      gradient="linear-gradient(135deg, #d63031, #fd79a8)"
    />

    <!-- 工具栏 -->
    <div class="toolbar">
      <el-button type="primary" :icon="Plus" @click="handleAdd">新建订单</el-button>
    </div>

    <!-- 表格 -->
    <LoadingSkeleton v-if="loading && rawData.length === 0" type="table" :cols="7" :count="5" />
    <EmptyState
      v-else-if="!loading && rawData.length === 0"
      title="暂无订单"
      description="还没有创建任何订单"
      action-text="新建订单"
      @action="handleAdd"
    />

    <AppTable
      v-else
      :columns="tableColumns"
      :data="pageData"
      :total="total"
      :current-page="currentPage"
      :page-size="pageSize"
      :loading="loading"
      :show-search="false"
      row-key="orderId"
      @update:current-page="currentPage = $event"
      @update:page-size="(s) => { pageSize = s; currentPage = 1 }"
    >
      <template #column-status="{ row }">
        <el-tag :type="statusTag(row.status)" size="small" effect="light">
          {{ statusText(row.status) }}
        </el-tag>
      </template>

      <template #column-amount="{ row }">
        <span class="amount-value">¥{{ row.amount?.toLocaleString() }}</span>
      </template>

      <template #column-actions="{ row }">
        <el-button link type="primary" size="small" @click.stop="handleEdit(row)">编辑</el-button>
        <el-button link type="success" size="small" @click.stop="handleApprove(row)">审核</el-button>
      </template>
    </AppTable>

    <!-- 新建/编辑弹窗 -->
    <FormDialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑订单' : '新建订单'"
      :submit-handler="submitForm"
      width="560px"
    >
      <template #default="{ model }">
        <el-form-item label="供应商">
          <el-input v-model="model.supplier" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="订单类型">
          <el-select v-model="model.type" style="width: 100%">
            <el-option label="采购订单" value="purchase" />
            <el-option label="销售订单" value="sales" />
            <el-option label="加工订单" value="processing" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单金额">
          <el-input-number
            v-model="model.amount"
            :min="0"
            :precision="2"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="model.remark" type="textarea" :rows="3" placeholder="备注信息" />
        </el-form-item>
      </template>
    </FormDialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Tickets, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

import AppHeader from '@/components/AppHeader.vue'
import AppTable from '@/components/AppTable.vue'
import EmptyState from '@/components/EmptyState.vue'
import FormDialog from '@/components/FormDialog.vue'

const loading = ref(false)
const rawData = ref([])

// 分页
const currentPage = ref(1)
const pageSize = ref(15)

// 弹窗
const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const formModel = ref({
  supplier: '',
  type: 'purchase',
  amount: 0,
  remark: '',
})

const tableColumns = [
  { prop: 'orderNo', label: '订单号', width: 130, sortable: true },
  { prop: 'type', label: '类型', width: 100, align: 'center' },
  { prop: 'supplier', label: '供应商', minWidth: 150 },
  { prop: 'amount', label: '金额', width: 130, align: 'right' },
  { prop: 'status', label: '状态', width: 90, align: 'center' },
  { prop: 'createdAt', label: '创建日期', width: 110, align: 'center' },
]

const orderList = computed(() => rawData.value)
const total = computed(() => rawData.value.length)

const pageData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return rawData.value.slice(start, start + pageSize.value)
})

function statusTag(status) {
  const map = { pending: 'warning', approved: 'primary', procuring: '', received: 'success', completed: 'success' }
  return map[status] || 'info'
}

function statusText(status) {
  const map = { pending: '待审核', approved: '已批准', procuring: '采购中', received: '已到货', completed: '已完成' }
  return map[status] || status
}

function handleAdd() {
  isEditing.value = false
  editingId.value = null
  formModel.value = { supplier: '', type: 'purchase', amount: 0, remark: '' }
  dialogVisible.value = true
}

function handleEdit(row) {
  isEditing.value = true
  editingId.value = row.orderId
  formModel.value = { ...row }
  dialogVisible.value = true
}

function handleApprove(row) {
  ElMessage.success(`订单 ${row.orderNo} 已审核通过`)
}

async function submitForm() {
  // 模拟保存
  ElMessage.success(isEditing.value ? '更新成功' : '新建成功')
  dialogVisible.value = false
  await loadData()
}

async function loadData() {
  loading.value = true
  try {
    rawData.value = []
    currentPage.value = 1
  } catch (e) {
    ElMessage.error('加载订单数据失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  padding: 24px 32px;
  min-height: 100vh;
  background: var(--bg-page);
  font-family: var(--font-family);
  width: 100%;
  box-sizing: border-box;
}

.amount-value {
  font-family: var(--font-mono);
  font-weight: 600;
  color: var(--txt-body);
}

@media (max-width: 1200px) {
  .page-container {
    padding: 16px;
  }
}

@media (max-width: 768px) {
  .page-container {
    padding: 16px;
  }
  .filter-bar {
    flex-direction: column;
  }
  .filter-left,
  .filter-right {
    width: 100%;
  }
  .search-input {
    width: 100%;
  }
}
</style>
