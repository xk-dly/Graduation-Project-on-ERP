<template>
  <div class="sales-dashboard">
    <!-- 头部 -->
    <AppHeader
      title="销售订单"
      subtitle="订单管理 · 客户跟踪 · 销售分析"
      :icon="ShoppingCart"
      gradient="#409EFF"
    />

    <!-- 统计卡片 -->
    <section class="stats-grid">
      <div
        v-for="(card, idx) in statCards"
        :key="card.key"
        class="stat-card-item"
        :style="{ animationDelay: idx * 0.1 + 's' }"
      >
        <div class="stat-card" @click="handleStatClick(card.key)">
          <div class="card-icon" :style="{ background: card.gradient }">
            <el-icon :size="24" color="#fff">
              <component :is="card.icon" />
            </el-icon>
          </div>
          <div class="card-info">
            <span class="card-label">{{ card.label }}</span>
            <span class="card-value" :style="{ color: card.color }">{{ card.displayValue }}</span>
            <span class="card-unit">{{ card.unit }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新建订单</el-button>
        <el-button :icon="Refresh" @click="loadData">刷新</el-button>
        <span class="record-count">
          <el-icon><Document /></el-icon> {{ filteredOrders.length }} 条订单
        </span>
      </div>
      <div class="toolbar-right">
        <el-input
          v-model="searchQuery"
          placeholder="搜索订单号、客户、公司名或产品…"
          clearable
          :prefix-icon="Search"
          class="search-input"
          @input="currentPage = 1"
        />
      </div>
    </div>

    <!-- 加载态 -->
    <LoadingSkeleton v-if="loading && orders.length === 0" type="table" :cols="9" :count="5" />

    <!-- 空数据态 -->
    <EmptyState
      v-else-if="!loading && orders.length === 0"
      title="暂无销售订单"
      description="还没有创建任何销售订单，点击下方按钮新建"
      action-text="新建订单"
      @action="handleAdd"
    />

    <!-- 搜索无结果 -->
    <div v-else-if="!loading && filteredOrders.length === 0" class="empty-search">
      <el-empty description="没有匹配的订单" />
    </div>

    <!-- 订单主表 -->
    <div v-else class="table-container">
      <el-table
        :data="pageData"
        row-key="orderKey"
        border
        stripe
        v-loading="loading"
        :expand-row-keys="expandRowKeys"
        @row-click="handleRowClick"
        @expand-change="handleExpandChange"
        class="sales-table"
      >
        <!-- 展开行：子表（手风琴效果，每次只展开一行的子表） -->
        <el-table-column type="expand" width="50">
          <template #default="{ row }">
            <div class="sub-table-wrap" @click.stop>
              <div class="sub-table-header">
                <el-icon :size="16"><List /></el-icon>
                <span>订单明细 — {{ row.items.length }} 项</span>
                <el-button
                  size="small"
                  type="primary"
                  :icon="Plus"
                  @click="handleAddItem(row)"
                  style="margin-left: auto;"
                >添加产品</el-button>
              </div>
              <el-table :data="row.items" size="small" class="sub-table" :show-header="true">
                <el-table-column prop="productName" label="产品名称" min-width="160" show-overflow-tooltip />
                <el-table-column label="单价" width="110" align="right">
                  <template #default="{ row: item }">
                    <span class="mono">¥{{ Number(item.unitPrice || 0).toFixed(2) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="小计金额" width="130" align="right">
                  <template #default="{ row: item }">
                    <span class="mono">¥{{ Number(item.subtotalAmount || item.amount || 0).toLocaleString() }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="quantity" label="数量" width="80" align="center" />
                <el-table-column prop="shippedQuantity" label="已发货" width="80" align="center" />
                <el-table-column label="操作" width="140" align="center">
                  <template #default="{ row: item }">
                    <el-button link type="primary" size="small" @click.stop="handleEditItem(item)">编辑</el-button>
                    <el-button link type="danger" size="small" @click.stop="handleDeleteItem(item)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>

        <!-- 主表列 -->
        <el-table-column prop="orderNo" label="订单号" width="160" sortable />
        <el-table-column prop="companyName" label="公司名" min-width="90" show-overflow-tooltip />
        <el-table-column prop="customerName" label="客户" min-width="65" show-overflow-tooltip />
        <el-table-column prop="customerPhone" label="客户电话" width="145" />
        <el-table-column label="下单日期" width="130" align="center">
          <template #default="{ row }">{{ fmtDate(row.orderDate) }}</template>
        </el-table-column>
        <el-table-column label="预计交货" width="130" align="center">
          <template #default="{ row }">{{ fmtDate(row.expectedDate) }}</template>
        </el-table-column>
        <el-table-column label="总金额" width="130" align="right" sortable prop="totalAmount">
          <template #default="{ row }">
            <span class="mono">¥{{ Number(row.totalAmount || 0).toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="115" align="center" prop="orderStatus">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.orderStatus)" size="small" effect="light">
              {{ row.orderStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="salesEmployeeName" label="销售员" width="110" show-overflow-tooltip />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click.stop="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click.stop="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="filteredOrders.length"
        :page-sizes="[10, 15, 20, 30, 50]"
        layout="total, sizes, prev, pager, next"
        background
      />
      <span class="order-footer-stats">
        共 {{ orders.length }} 单 · {{ totalItemCount }} 项产品
        <template v-if="expandRowKeys.length"> · 当前查看 #{{expandedOrderNo}}</template>
      </span>
    </div>

    <!-- ─── 订单表单弹窗（新建/编辑共用） ─── -->
    <el-dialog
      v-model="orderDialogVisible"
      :title="isEdit ? '编辑订单' : '新建订单'"
      width="980px"
      destroy-on-close
      class="form-dialog"
    >
      <el-form :model="orderForm" label-width="100px" class="order-form">
        <div class="dialog-section-title">订单信息</div>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="订单号">
              <el-input v-model="orderForm.orderNo" :placeholder="isEdit ? '' : '留空自动生成'" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户">
              <el-select v-model="orderForm.customerId" placeholder="请选择客户" filterable style="width: 100%">
                <el-option v-for="c in customerOptions" :key="c.customerId" :label="c.customerName" :value="c.customerId" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="下单日期">
              <el-date-picker v-model="orderForm.orderDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计发货">
              <el-date-picker v-model="orderForm.expectedDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="销售员">
              <el-select v-model="orderForm.operatorId" placeholder="请选择销售员" filterable clearable style="width: 100%">
                <el-option v-for="e in employeeOptions" :key="e.employeeId" :label="e.name" :value="e.employeeId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-select v-model="orderForm.status" style="width: 100%">
                <el-option :value="0" label="待确认" />
                <el-option :value="1" label="待发货" />
                <el-option :value="2" label="已发货" />
                <el-option :value="3" label="已完成" />
                <el-option :value="4" label="已取消" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="总金额">
              <div class="total-display">¥{{ formTotal.toFixed(2) }}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="orderForm.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>

        <div class="dialog-section-title">
          产品明细
          <el-button size="small" type="primary" :icon="Plus" @click="pushFormItem" style="margin-left: 12px;">添加产品</el-button>
        </div>
        <el-table :data="orderForm.items" size="small" class="dialog-items-table" :show-header="true" border>
          <el-table-column label="产品" min-width="200">
            <template #default="{ row, $index }">
              <el-select v-model="row.itemId" placeholder="选择产品" filterable style="width: 100%" @change="(id) => onItemSelect($index, id)">
                <el-option v-for="p in productOptions" :key="p.itemId" :label="`${p.itemName} (${p.itemCode})`" :value="p.itemId" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="150">
            <template #default="{ row }">
              <el-input-number v-model="row.unitPrice" :min="0" :precision="2" controls-position="right" style="width: 100%" @change="recalcItem(row)" />
            </template>
          </el-table-column>
          <el-table-column label="数量" width="160">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" :precision="0" controls-position="right" style="width: 100%" @change="recalcItem(row)" />
            </template>
          </el-table-column>
          <el-table-column label="小计金额" width="130" align="right">
            <template #default="{ row }">
              <span class="subtotal-display">¥{{ row.amount?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="已发货" width="160">
            <template #default="{ row }">
              <el-input-number v-model="row.shippedQuantity" :min="0" :precision="0" controls-position="right" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" align="center">
            <template #default="{ row, $index }">
              <el-button link type="danger" size="small" @click="removeFormItem($index, row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="orderForm.items.length === 0" class="items-empty-hint">{{ isEdit ? '暂无产品明细' : '请点击「添加产品」增加订单明细' }}</div>
      </el-form>
      <template #footer>
        <el-button @click="orderDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="orderSubmitting" @click="submitOrder">确定</el-button>
      </template>
    </el-dialog>

    <!-- ─── 编辑明细弹窗 ─── -->
    <el-dialog
      v-model="editItemDialogVisible"
      title="编辑产品明细"
      width="480px"
      destroy-on-close
      class="form-dialog"
    >
      <el-form :model="editItemForm" label-width="100px">
        <el-form-item label="订单号">{{ editItemOrderNo }}</el-form-item>
        <el-form-item label="产品">
          <el-select v-model="editItemForm.itemId" placeholder="选择产品" filterable style="width: 100%">
            <el-option
              v-for="p in productOptions"
              :key="p.itemId"
              :label="`${p.itemName} (${p.itemCode})`"
              :value="p.itemId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="单价">
          <el-input-number v-model="editItemForm.unitPrice" :min="0" :precision="2" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="editItemForm.quantity" :min="0" :precision="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="小计金额">
          <el-input-number v-model="editItemForm.amount" :min="0" :precision="2" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="已发货">
          <el-input-number v-model="editItemForm.shippedQuantity" :min="0" :precision="0" controls-position="right" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editItemDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editItemSubmitting" @click="submitEditItem">确定</el-button>
      </template>
    </el-dialog>

    <!-- ─── 为当前展开行添加产品弹窗 ─── -->
    <el-dialog
      v-model="addItemDialogVisible"
      title="添加产品到订单"
      width="480px"
      destroy-on-close
      class="form-dialog"
    >
      <el-form :model="addItemForm" label-width="100px">
        <el-form-item label="订单号">{{ addItemOrderNo }}</el-form-item>
        <el-form-item label="产品">
          <el-select v-model="addItemForm.itemId" placeholder="选择产品" filterable style="width: 100%">
            <el-option
              v-for="p in productOptions"
              :key="p.itemId"
              :label="`${p.itemName} (${p.itemCode})`"
              :value="p.itemId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="单价">
          <el-input-number v-model="addItemForm.unitPrice" :min="0" :precision="2" controls-position="right" style="width: 100%" @change="recalcAddItemForm" />
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="addItemForm.quantity" :min="1" :precision="0" controls-position="right" style="width: 100%" @change="recalcAddItemForm" />
        </el-form-item>
        <el-form-item label="小计金额">
          <div class="total-display" style="font-size:16px;line-height:32px;">¥{{ (addItemForm.amount || 0).toFixed(2) }}</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addItemDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="addItemSubmitting" @click="submitAddItem">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ShoppingCart, Plus, Refresh, Search, Document, List } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import AppHeader from '@/components/AppHeader.vue'
import LoadingSkeleton from '@/components/LoadingSkeleton.vue'
import EmptyState from '@/components/EmptyState.vue'
import {
  getSalesOrderList,
  addSalesOrder,
  updateSalesOrder,
  deleteSalesOrder,
  addSoItem,
  updateSoItem,
  deleteSoItem,
  getCustomerList,
  getItemList,
  getEmployeeList,
} from '@/api'

// ──── 状态: 数据 ────

const loading = ref(false)
const rawItems = ref([])

const searchQuery = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(15)

// 手风琴展开
const expandRowKeys = ref([])

// ──── 工具函数 ────

function statusTagType(s) {
  if (!s) return 'info'
  if (s.includes('待')) return 'warning'
  if (s.includes('已确认')) return 'primary'
  if (s.includes('已发货')) return ''
  if (s.includes('已完成')) return 'success'
  if (s.includes('已取消')) return 'info'
  return 'info'
}

function fmtDate(dateStr) {
  if (!dateStr) return ''
  const d = dateStr.slice(0, 10)
  return d.replace(/-/g, '/')
}

function isInThisMonth(dateStr) {
  if (!dateStr) return false
  const now = new Date()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  return dateStr.startsWith(`${now.getFullYear()}-${m}`)
}

function isPendingStatus(s) {
  return s && s.includes('待')
}

// ──── 数据分组: 扁平 items → orders ────

const orders = computed(() => {
  const map = new Map()
  for (const item of rawItems.value) {
    const key = item.orderId
    if (!map.has(key)) {
      map.set(key, {
        orderKey: `order_${key}`,
        orderId: item.orderId,
        orderNo: item.orderNo,
        companyName: item.companyName,
        customerName: item.customerName,
        customerPhone: item.customerPhone,
        customerId: item.customerId,
        orderDate: item.orderDate,
        expectedDate: item.expectedDate,
        totalAmount: item.totalAmount,
        orderStatus: item.orderStatus,
        salesEmployeeName: item.salesEmployeeName,
        remark: item.remark,
        operatorId: item.operatorId,
        items: [],
      })
    }
    map.get(key).items.push(item)
  }
  return Array.from(map.values())
})

const filteredOrders = computed(() => {
  let result = orders.value
  const q = searchQuery.value.toLowerCase().trim()
  if (q) {
    result = result.filter(
      (o) =>
        o.orderNo?.toLowerCase().includes(q) ||
        o.customerName?.toLowerCase().includes(q) ||
        o.companyName?.toLowerCase().includes(q) ||
        o.customerPhone?.includes(q) ||
        o.items.some((i) => i.productName?.toLowerCase().includes(q)),
    )
  }
  return result
})

const pageData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredOrders.value.slice(start, start + pageSize.value)
})

const totalItemCount = computed(() =>
  orders.value.reduce((sum, o) => sum + o.items.length, 0),
)

// ──── 统计卡片 (5张) ────

const statCards = computed(() => {
  const total = orders.value.length
  const thisMonth = orders.value.filter((o) => isInThisMonth(o.orderDate))
  const totalAmt = orders.value.reduce((s, o) => s + (Number(o.totalAmount) || 0), 0)
  const monthAmt = thisMonth.reduce((s, o) => s + (Number(o.totalAmount) || 0), 0)
  const pending = orders.value.filter((o) => isPendingStatus(o.orderStatus)).length

  const fmt = (v) => `¥${Number(v).toLocaleString(undefined, { minimumFractionDigits: 0, maximumFractionDigits: 0 })}`

  return [
    {
      key: 'total',
      label: '订单总数',
      displayValue: total,
      value: total,
      unit: '单',
      icon: Document,
      gradient: '#409EFF',
      color: '#2563EB',
    },
    {
      key: 'monthly',
      label: '本月新增',
      displayValue: thisMonth.length,
      value: thisMonth.length,
      unit: '单',
      icon: ShoppingCart,
      gradient: '#0EA5E9',
      color: '#0284C7',
    },
    {
      key: 'totalAmount',
      label: '所有订单总金额',
      displayValue: fmt(totalAmt),
      value: totalAmt,
      unit: '元',
      icon: List,
      gradient: '#6366F1',
      color: '#4F46E5',
    },
    {
      key: 'monthlyAmount',
      label: '本月销售额',
      displayValue: fmt(monthAmt),
      value: monthAmt,
      unit: '元',
      icon: Refresh,
      gradient: '#14B8A6',
      color: '#0D9488',
    },
    {
      key: 'pending',
      label: '待处理订单',
      displayValue: pending,
      value: pending,
      unit: '单',
      icon: Document,
      gradient: '#8B5CF6',
      color: '#7C3AED',
    },
  ]
})

// ──── 展开行: 手风琴 ────

const expandedOrderNo = computed(() => {
  if (expandRowKeys.value.length === 0) return ''
  const order = orders.value.find((o) => o.orderKey === expandRowKeys.value[0])
  return order ? order.orderNo : ''
})

function handleRowClick(row, column) {
  // 点击展开列自带箭头时由 Element Plus 处理，避免冲突
  if (column?.type === 'expand') return
  toggleExpandRow(row)
}

function handleExpandChange(row) {
  // 手风琴：展开一行时确保其他行折叠
  if (expandRowKeys.value.includes(row.orderKey)) {
    expandRowKeys.value = [row.orderKey]
  }
}

function toggleExpandRow(row) {
  const key = row.orderKey
  const same = expandRowKeys.value.length === 1 && expandRowKeys.value[0] === key
  expandRowKeys.value = same ? [] : [key]
  if (!same) {
    const idx = filteredOrders.value.findIndex((o) => o.orderKey === key)
    if (idx >= 0) {
      currentPage.value = Math.floor(idx / pageSize.value) + 1
    }
  }
}

// ──── 数据加载 ────

async function loadData() {
  loading.value = true
  try {
    const data = await getSalesOrderList()
    rawItems.value = data || []
    currentPage.value = 1
  } catch (e) {
    ElMessage.error('加载销售订单失败，请检查网络')
    console.error(e)
  } finally {
    loading.value = false
  }
}

// ──── 下拉选项 ────

const customerOptions = ref([])
const productOptions = ref([])
const employeeOptions = ref([])

async function loadOptions() {
  try {
    const [customers, items, employees] = await Promise.all([
      getCustomerList(), getItemList(), getEmployeeList(),
    ])
    customerOptions.value = customers || []
    productOptions.value = items || []
    employeeOptions.value = employees || []
  } catch {
    /* ignore */
  }
}

// ──── 统计卡片点击：快速筛选 ────

function handleStatClick(key) {
  if (key === 'pending') {
    searchQuery.value = ''
    currentPage.value = 1
    // 待处理订单筛选通过外部逻辑做不了搜索字段，先清搜索
    ElMessage.info('显示全部待处理订单 — 可通过状态列排序查看')
  }
}

// ──── 订单表单（新建/编辑共用） ────

const orderDialogVisible = ref(false)
const orderSubmitting = ref(false)
const orderDialogMode = ref('add')     // 'add' | 'edit'
const isEdit = computed(() => orderDialogMode.value === 'edit')
const deletedItemIds = ref([])          // 编辑模式删除的明细 ID 集合

const getEmptyOrderForm = () => ({
  orderId: null,
  orderNo: '',
  customerId: null,
  operatorId: null,
  orderDate: '',
  expectedDate: '',
  totalAmount: 0,
  status: 0,
  remark: '',
  items: [],
})

const orderForm = ref(getEmptyOrderForm())

const formTotal = computed(() =>
  Math.round(orderForm.value.items.reduce((s, i) => s + (i.amount || 0), 0) * 100) / 100,
)

function generateOrderNo() {
  const d = new Date()
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const prefix = `SO${y}${m}${day}`
  let maxSeq = 0
  for (const o of orders.value) {
    if (o.orderNo && o.orderNo.startsWith(prefix)) {
      const seq = parseInt(o.orderNo.slice(-3), 10)
      if (seq > maxSeq) maxSeq = seq
    }
  }
  return prefix + String(maxSeq + 1).padStart(3, '0')
}

function openOrderDialog(mode, row) {
  orderDialogMode.value = mode
  deletedItemIds.value = []
  loadOptions()

  if (mode === 'add') {
    orderForm.value = getEmptyOrderForm()
    orderForm.value.orderNo = generateOrderNo()
  } else {
    orderForm.value = {
      orderId: row.orderId,
      orderNo: row.orderNo || '',
      customerId: row.customerId || null,
      operatorId: row.operatorId || null,
      orderDate: row.orderDate || '',
      expectedDate: row.expectedDate || '',
      totalAmount: row.totalAmount || 0,
      status: statusToNumber(row.orderStatus),
      remark: row.remark || '',
      items: (row.items || []).map((i) => ({
        soItemId: i.orderItemId,
        itemId: i.productId,
        unitPrice: i.unitPrice ?? 0,
        quantity: i.quantity ?? 1,
        amount: i.subtotalAmount ?? 0,
        shippedQuantity: i.shippedQuantity ?? 0,
      })),
    }
  }
  orderDialogVisible.value = true
}

function handleAdd() {
  openOrderDialog('add')
}

function handleEdit(row) {
  openOrderDialog('edit', row)
}

function recalcItem(row) {
  row.amount = Math.round((row.unitPrice || 0) * (row.quantity || 0) * 100) / 100
}

function pushFormItem() {
  orderForm.value.items.push({
    soItemId: null,
    itemId: null,
    unitPrice: 0,
    quantity: 1,
    amount: 0,
    shippedQuantity: 0,
  })
}

function removeFormItem(index, row) {
  if (row.soItemId) deletedItemIds.value.push(row.soItemId)
  orderForm.value.items.splice(index, 1)
}

function onItemSelect(index, itemId) {
  const product = productOptions.value.find((p) => p.itemId === itemId)
  if (product) {
    // 可选：自填单价等
  }
}

function statusToNumber(s) {
  if (!s) return 0
  if (s.includes('待确认')) return 0
  if (s.includes('待发货')) return 1
  if (s.includes('已发货')) return 2
  if (s.includes('已完成')) return 3
  if (s.includes('已取消')) return 4
  return 0
}

async function submitOrder() {
  if (!orderForm.value.customerId) {
    ElMessage.warning('请选择客户')
    return
  }
  if (orderForm.value.items.length === 0) {
    ElMessage.warning('请至少添加一项产品明细')
    return
  }
  orderSubmitting.value = true
  try {
    const total = formTotal.value

    if (isEdit.value) {
      // === 编辑模式 ===
      const orderId = orderForm.value.orderId

      // 1. 删除标记的明细
      for (const id of deletedItemIds.value) {
        try { await deleteSoItem(id) } catch { /* 忽略 */ }
      }

      // 2. 更新订单头
      await updateSalesOrder({
        orderId,
        orderNo: orderForm.value.orderNo,
        customerId: orderForm.value.customerId,
        operatorId: orderForm.value.operatorId,
        orderDate: orderForm.value.orderDate,
        expectedDate: orderForm.value.expectedDate,
        totalAmount: total,
        status: orderForm.value.status,
        remark: orderForm.value.remark,
      })

      // 3. 添加新明细 / 更新已有明细
      for (const item of orderForm.value.items) {
        if (!item.itemId) continue
        if (item.soItemId) {
          await updateSoItem({
            soItemId: item.soItemId,
            itemId: item.itemId,
            unitPrice: item.unitPrice,
            quantity: item.quantity,
            amount: item.amount,
            shippedQuantity: item.shippedQuantity,
          })
        } else {
          await addSoItem({
            orderId,
            itemId: item.itemId,
            unitPrice: item.unitPrice,
            quantity: item.quantity,
            amount: item.amount,
            shippedQuantity: item.shippedQuantity || 0,
            remark: '',
          })
        }
      }

      await loadData()
      ElMessage.success('订单更新成功')
    } else {
      // === 新增模式 ===
      await addSalesOrder({
        orderNo: orderForm.value.orderNo,
        customerId: orderForm.value.customerId,
        operatorId: orderForm.value.operatorId,
        orderDate: orderForm.value.orderDate,
        expectedDate: orderForm.value.expectedDate,
        totalAmount: total,
        status: orderForm.value.status,
        remark: orderForm.value.remark,
      })
      await loadData()
      const match = orders.value.find((o) => o.orderNo === orderForm.value.orderNo)
      if (match) {
        for (const item of orderForm.value.items) {
          if (!item.itemId) continue
          await addSoItem({
            orderId: match.orderId,
            itemId: item.itemId,
            unitPrice: item.unitPrice,
            quantity: item.quantity,
            amount: item.amount,
            shippedQuantity: item.shippedQuantity,
            remark: '',
          })
        }
        await loadData()
        expandRowKeys.value = [match.orderKey]
      }
      ElMessage.success('订单创建成功')
    }

    orderDialogVisible.value = false
  } catch (e) {
    ElMessage.error(isEdit.value ? '更新订单失败' : '创建订单失败')
    console.error(e)
  } finally {
    orderSubmitting.value = false
  }
}

// ──── 删除订单 ────

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确认删除订单「${row.orderNo}」（含 ${row.items.length} 项明细）？`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' },
    )
    await deleteSalesOrder(row.orderId)
    ElMessage.success('订单已删除')
    expandRowKeys.value = []
    await loadData()
  } catch {
    /* ignore */
  }
}

// ──── 添加产品到已有订单（子表内按钮） ────

const addItemDialogVisible = ref(false)
const addItemSubmitting = ref(false)
const addItemOrderNo = ref('')
const addItemTargetOrderId = ref(null)
const addItemForm = ref({ itemId: null, unitPrice: 0, quantity: 1, amount: 0 })

function recalcAddItemForm() {
  addItemForm.value.amount = Math.round((addItemForm.value.unitPrice || 0) * (addItemForm.value.quantity || 0) * 100) / 100
}

function handleAddItem(order) {
  addItemTargetOrderId.value = order.orderId
  addItemOrderNo.value = order.orderNo
  addItemForm.value = { itemId: null, unitPrice: 0, quantity: 1, amount: 0 }
  loadOptions()
  addItemDialogVisible.value = true
}

async function submitAddItem() {
  if (!addItemForm.value.itemId) {
    ElMessage.warning('请选择产品')
    return
  }
  addItemSubmitting.value = true
  try {
    const amount = addItemForm.value.amount
    await addSoItem({
      orderId: addItemTargetOrderId.value,
      itemId: addItemForm.value.itemId,
      unitPrice: addItemForm.value.unitPrice,
      quantity: addItemForm.value.quantity,
      amount: amount,
      shippedQuantity: 0,
      remark: '',
    })
    await loadData()
    // 重新计算订单总金额并更新
    const updated = orders.value.find((o) => o.orderId === addItemTargetOrderId.value)
    if (updated) {
      const newTotal = Math.round(updated.items.reduce((s, i) => s + Number(i.subtotalAmount || i.amount || 0), 0) * 100) / 100
      await updateSalesOrder({
        orderId: updated.orderId,
        totalAmount: newTotal,
      })
      await loadData()
    }
    ElMessage.success('产品已添加')
    addItemDialogVisible.value = false
  } catch (e) {
    ElMessage.error('添加失败')
    console.error(e)
  } finally {
    addItemSubmitting.value = false
  }
}

// ──── 编辑明细 ────

const editItemDialogVisible = ref(false)
const editItemSubmitting = ref(false)
const editItemOrderNo = ref('')
const editItemForm = ref({
  soItemId: null,
  itemId: null,
  unitPrice: 0,
  quantity: 0,
  amount: 0,
  shippedQuantity: 0,
})

function handleEditItem(item) {
  editItemOrderNo.value = item.orderNo || ''
  editItemForm.value = {
    soItemId: item.orderItemId,
    itemId: item.productId,
    unitPrice: item.unitPrice ?? 0,
    quantity: item.quantity ?? 0,
    amount: item.subtotalAmount ?? 0,
    shippedQuantity: item.shippedQuantity ?? 0,
  }
  loadOptions()
  editItemDialogVisible.value = true
}

async function submitEditItem() {
  editItemSubmitting.value = true
  try {
    await updateSoItem({
      soItemId: editItemForm.value.soItemId,
      itemId: editItemForm.value.itemId,
      unitPrice: editItemForm.value.unitPrice,
      quantity: editItemForm.value.quantity,
      amount: editItemForm.value.amount,
      shippedQuantity: editItemForm.value.shippedQuantity,
    })
    ElMessage.success('明细更新成功')
    editItemDialogVisible.value = false
    await loadData()
  } catch (e) {
    ElMessage.error('更新失败')
    console.error(e)
  } finally {
    editItemSubmitting.value = false
  }
}

// ──── 删除明细 ────

async function handleDeleteItem(item) {
  try {
    await ElMessageBox.confirm(
      `确认删除产品「${item.productName}」？`,
      '删除确认',
      { type: 'warning' },
    )
    const orderId = item.orderId
    await deleteSoItem(item.orderItemId)
    await loadData()
    if (orderId) {
      const updated = orders.value.find((o) => o.orderId === orderId)
      if (updated) {
        const newTotal = Math.round(updated.items.reduce((s, i) => s + Number(i.subtotalAmount || i.amount || 0), 0) * 100) / 100
        await updateSalesOrder({ orderId, totalAmount: newTotal })
        await loadData()
      }
    }
    ElMessage.success('明细已删除')
  } catch {
    /* ignore */
  }
}

// ──── 生命周期 ────

onMounted(() => {
  loadData()
  loadOptions()
})
</script>

<style scoped>
/* ───── 容器 ───── */
.sales-dashboard {
  min-height: 100vh;
  padding: 20px 28px;
  font-family: 'Inter', 'Helvetica Neue', 'PingFang SC', sans-serif;
}

/* ───── 统计卡片 5列 ───── */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}
.stat-card-item {
  animation: fadeUp 0.4s ease both;
}
.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 18px 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  border: 1px solid #E0F2FE;
  cursor: pointer;
  transition: all 0.2s;
}
.stat-card:hover {
  box-shadow: 0 4px 12px rgba(14,165,233,0.12);
  border-color: #BAE6FD;
}
.card-icon {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.card-info {
  display: flex;
  flex-direction: column;
}
.card-label {
  font-size: 13px;
  color: #94A3B8;
}
.card-value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.3;
}
.card-unit {
  font-size: 12px;
  color: #94A3B8;
  margin-top: 1px;
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}

/* ───── 工具栏 ───── */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-radius: 10px;
  padding: 10px 16px;
  margin-bottom: 16px;
  border: 1px solid #E0F2FE;
  flex-wrap: wrap;
  gap: 10px;
}
.toolbar-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.toolbar-right {
  display: flex;
  align-items: center;
}
.search-input {
  width: 260px;
}
.record-count {
  display: flex;
  align-items: center;
  gap: 4px;
  background: #F0F9FF;
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 13px;
  color: #0EA5E9;
}

/* ───── 主表 ───── */
.table-container {
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid #E0F2FE;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.sales-table {
  border: none;
}
.sales-table :deep(.el-table__header th.el-table__cell) {
  background: #F0F9FF;
  color: #0C4A6E;
  font-weight: 600;
  font-size: 13px;
  border-bottom: 2px solid #BAE6FD;
}
.sales-table :deep(.el-table__row--striped) {
  background: #F8FAFC;
}
.sales-table :deep(.el-table__row:hover) {
  background: #F0F9FF !important;
}
.sales-table :deep(.el-table__expanded-cell) {
  padding: 12px 16px 16px 50px;
  background: #FAFBFC;
}

/* ───── 子表 ───── */
.sub-table-wrap {
  padding: 4px 0;
}
.sub-table-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #0EA5E9;
  margin-bottom: 8px;
}
.sub-table {
  border: 1px solid #E0F2FE;
  border-radius: 6px;
}
.sub-table :deep(th.el-table__cell) {
  background: #F0F9FF;
  color: #0C4A6E;
  font-weight: 500;
  font-size: 12px;
}

/* ───── 金额 ───── */
.mono {
  font-family: 'JetBrains Mono', 'Consolas', monospace;
  font-weight: 600;
  color: #1E293B;
}

/* ───── 弹窗 ───── */
.form-dialog :deep(.el-dialog__header) {
  background: #0EA5E9;
  margin: 0;
  padding: 14px 20px;
}
.form-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
}
.form-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: rgba(255,255,255,0.8);
}
.form-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: #fff;
}
.form-dialog :deep(.el-dialog__body) {
  padding: 20px;
}
.dialog-section-title {
  font-size: 14px;
  font-weight: 600;
  color: #0EA5E9;
  padding: 10px 0 6px;
  border-bottom: 2px solid #BAE6FD;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}
.total-display {
  font-family: 'JetBrains Mono', 'Consolas', monospace;
  font-weight: 700;
  font-size: 18px;
  color: #0EA5E9;
  line-height: 32px;
  padding: 0 4px;
}
.subtotal-display {
  font-family: 'JetBrains Mono', 'Consolas', monospace;
  font-weight: 600;
  font-size: 14px;
  color: #1E293B;
  padding-right: 4px;
}
.items-empty-hint {
  text-align: center;
  color: #94A3B8;
  font-size: 13px;
  padding: 20px 0;
}

/* ───── 分页 ───── */
.pagination-wrap {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 14px;
}
.order-footer-stats {
  font-size: 13px;
  color: #94A3B8;
}

/* ───── 空搜索 ───── */
.empty-search {
  background: #fff;
  border-radius: 12px;
  padding: 60px 0;
  border: 1px solid #E0F2FE;
}

/* ───── 响应式 ───── */
@media (max-width: 1400px) {
  .stats-grid { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 1200px) {
  .sales-dashboard { padding: 14px; }
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .search-input { width: 200px; }
}
@media (max-width: 768px) {
  .sales-dashboard { padding: 10px; }
  .toolbar { flex-direction: column; align-items: stretch; }
  .toolbar-left, .toolbar-right { width: 100%; }
  .toolbar-right .search-input { width: 100%; }
  .stats-grid { grid-template-columns: 1fr; }
}
</style>
