<template>
  <div class="home-page">
    <div class="welcome-card">
      <div>
        <h1>你好，{{ userStore.displayName }}</h1>
        <p>欢迎使用 ERP 管理系统。当前角色：{{ roleNames }}</p>
      </div>
      <div class="welcome-actions">
        <el-tag type="success" effect="dark">系统运行中</el-tag>
        <el-button :icon="Refresh" circle @click="loadDashboard" />
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="12" :sm="8" :md="6" v-for="card in kpiCards" :key="card.label">
        <el-card shadow="never" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :class="card.className">{{ card.value }}</div>
          <div class="stat-hint">{{ card.hint }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <div class="card-head">
          <span>待办中心</span>
          <span class="card-sub">共 {{ dashboard.kpi?.pendingTotal || 0 }} 项待处理</span>
        </div>
      </template>
      <div class="todo-grid">
        <div
          v-for="todo in visibleTodos"
          :key="todo.code"
          class="todo-item"
          :class="{ empty: todo.count === 0 }"
          @click="goTodo(todo)"
        >
          <span class="todo-count">{{ todo.count }}</span>
          <span class="todo-label">{{ todo.label }}</span>
        </div>
      </div>
    </el-card>

    <el-row :gutter="16">
      <el-col :md="14">
        <el-card shadow="never">
          <template #header>
            <div class="card-head">
              <span>近 6 个月收支</span>
              <span class="card-sub">蓝色为收支重叠，绿色盈利、红色亏损</span>
            </div>
          </template>
          <div ref="financeChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :md="10">
        <el-card shadow="never">
          <template #header>
            <div class="card-head">
              <span>库存安全预警</span>
              <span class="card-sub">可用数量低于安全库存</span>
            </div>
          </template>
          <el-table :data="dashboard.inventoryAlerts || []" size="small" max-height="300" empty-text="暂无预警">
            <el-table-column prop="itemName" label="物料" min-width="120" show-overflow-tooltip />
            <el-table-column prop="warehouseName" label="仓库" width="100" />
            <el-table-column label="可用/安全" width="120" align="right">
              <template #default="{ row }">
                <span class="danger">{{ qty(row.availableQuantity) }}</span>
                / {{ qty(row.safetyStock) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <div class="card-head">
          <span>工单进度 TOP5</span>
          <span class="card-sub">生产中优先</span>
        </div>
      </template>
      <el-table :data="dashboard.workOrderProgress || []" size="small" empty-text="暂无进行中的工单">
        <el-table-column prop="orderNo" label="工单号" min-width="140" />
        <el-table-column prop="productName" label="产品" min-width="140" />
        <el-table-column label="进度" min-width="200">
          <template #default="{ row }">
            <el-progress :percentage="Math.min(100, Number(row.progressPct || 0))" :stroke-width="10" />
          </template>
        </el-table-column>
        <el-table-column label="完工/计划" width="130" align="right">
          <template #default="{ row }">{{ qty(row.completedQuantity) }} / {{ qty(row.plannedQuantity) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'warning' : row.status === 3 ? 'success' : 'info'" size="small">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span>快捷入口</span>
      </template>
      <div class="quick-links">
        <el-button
          v-for="link in quickLinks"
          :key="link.path"
          v-permission="link.permission"
          type="primary"
          plain
          @click="$router.push(link.path)"
        >
          {{ link.label }}
        </el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span>当前账号</span>
      </template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="用户名">{{ user.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ user.realName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ user.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleNames }}</el-descriptions-item>
        <el-descriptions-item label="权限数量">{{ userStore.permissions.length }}</el-descriptions-item>
        <el-descriptions-item label="账号状态">
          {{ user.status === 1 ? '启用' : user.status === 0 ? '待审核' : '停用' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { Refresh } from '@element-plus/icons-vue'
import { getDashboardSummary } from '@/api/dashboard'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const router = useRouter()
const user = computed(() => userStore.user || {})
const roleNames = computed(
  () => (userStore.roles || []).map((role) => role.roleName).join('、') || '未分配',
)

const dashboard = reactive({
  todos: [],
  kpi: {},
  monthly: [],
  inventoryAlerts: [],
  workOrderProgress: [],
})
const financeChartRef = ref()
let financeChart = null

const qty = (value) => Number(value || 0).toFixed(2)
const money = (value) => Number(value || 0).toFixed(2)
const statusText = (status) => ({ 0: '待下达', 1: '已下达', 2: '生产中', 3: '已完工', 4: '已取消' }[status] || '-')

const kpiCards = computed(() => [
  { label: '本月收入', value: money(dashboard.kpi?.income), hint: '本月收入流水', className: 'good' },
  { label: '本月支出', value: money(dashboard.kpi?.expense), hint: '本月支出流水', className: 'warn' },
  {
    label: '本月净额',
    value: money(dashboard.kpi?.net),
    hint: '收入 - 支出',
    className: Number(dashboard.kpi?.net) < 0 ? 'danger' : 'good',
  },
  { label: '应收余额', value: money(dashboard.kpi?.receivableBalance), hint: '未收款金额', className: '' },
  { label: '应付余额', value: money(dashboard.kpi?.payableBalance), hint: '未付款金额', className: 'warn' },
  { label: '库存预警', value: dashboard.kpi?.inventoryAlertCount || 0, hint: '低于安全库存的物料', className: 'danger' },
  { label: '在制工单', value: dashboard.kpi?.workOrderInProgress || 0, hint: '状态为生产中的工单', className: 'warn' },
  { label: '待办总数', value: dashboard.kpi?.pendingTotal || 0, hint: '各模块待处理合计', className: '' },
])

function hasPermission(code) {
  if (!code) return true
  return (userStore.permissions || []).includes(code)
}
const visibleTodos = computed(() => (dashboard.todos || []).filter((todo) => hasPermission(todo.permission)))

function goTodo(todo) {
  if (!todo.count) return
  const target = todo.query ? `${todo.path}?${todo.query}` : todo.path
  router.push(target)
}

async function loadDashboard() {
  const data = await getDashboardSummary()
  dashboard.todos = data.todos || []
  dashboard.kpi = data.kpi || {}
  dashboard.monthly = data.monthly || []
  dashboard.inventoryAlerts = data.inventoryAlerts || []
  dashboard.workOrderProgress = data.workOrderProgress || []
  await nextTick()
  renderFinanceChart()
}

function renderFinanceChart() {
  if (!financeChartRef.value) return
  if (!financeChart) financeChart = echarts.init(financeChartRef.value)
  const months = dashboard.monthly || []
  const base = months.map((item) => Math.min(Number(item.income || 0), Number(item.expense || 0)))
  const profit = months.map((item) => Math.max(Number(item.income || 0) - Number(item.expense || 0), 0))
  const loss = months.map((item) => Math.max(Number(item.expense || 0) - Number(item.income || 0), 0))
  const net = months.map((item) => Number(item.net || 0))
  financeChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const index = params[0]?.dataIndex ?? 0
        const item = months[index] || {}
        return `${item.period}<br/>收入：${money(item.income)}<br/>支出：${money(item.expense)}<br/>净额：${money(item.net)}`
      },
    },
    legend: { data: ['收支重叠', '盈利', '亏损'], top: 0 },
    grid: { left: 55, right: 20, top: 45, bottom: 35 },
    xAxis: { type: 'category', data: months.map((item) => item.period) },
    yAxis: { type: 'value' },
    series: [
      {
        name: '收支重叠',
        type: 'bar',
        stack: 'total',
        barWidth: 26,
        itemStyle: { color: '#409eff' },
        data: base,
      },
      {
        name: '盈利',
        type: 'bar',
        stack: 'total',
        itemStyle: { color: '#67c23a' },
        label: {
          show: true,
          position: 'top',
          formatter: (params) => (net[params.dataIndex] > 0 ? `+${money(net[params.dataIndex])}` : ''),
          color: '#67c23a',
        },
        data: profit,
      },
      {
        name: '亏损',
        type: 'bar',
        stack: 'total',
        itemStyle: { color: '#f56c6c' },
        label: {
          show: true,
          position: 'top',
          formatter: (params) => (net[params.dataIndex] < 0 ? `-${money(Math.abs(net[params.dataIndex]))}` : ''),
          color: '#f56c6c',
        },
        data: loss,
      },
    ],
  })
  financeChart.resize()
}
function onResize() {
  financeChart?.resize()
}

const quickLinks = [
  { label: '用户管理', path: '/system/users', permission: 'system:user:list' },
  { label: '角色管理', path: '/system/roles', permission: 'system:role:list' },
  { label: '权限管理', path: '/system/permissions', permission: 'system:permission:list' },
  { label: '部门管理', path: '/system/depts', permission: 'system:dept:list' },
  { label: '操作日志', path: '/system/logs', permission: 'system:log:list' },
]

onMounted(async () => {
  await loadDashboard()
  window.addEventListener('resize', onResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  financeChart?.dispose()
  financeChart = null
})
</script>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.welcome-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 28px;
  border-radius: var(--radius-lg);
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  box-shadow: 0 16px 40px rgba(108, 92, 231, 0.25);
}
.welcome-card h1 {
  margin: 0;
  font-size: 24px;
}
.welcome-card p {
  margin: 8px 0 0;
  opacity: 0.9;
}
.welcome-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.stat-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 16px;
}
.stat-label {
  color: var(--txt-secondary);
  font-size: 13px;
}
.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: var(--txt-primary);
}
.stat-value.good {
  color: #67c23a;
}
.stat-value.warn {
  color: #e6a23c;
}
.stat-value.danger {
  color: #f56c6c;
}
.stat-hint {
  font-size: 12px;
  color: var(--txt-secondary);
}
.card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}
.card-sub {
  font-size: 12px;
  color: var(--txt-secondary);
}
.todo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 12px;
}
.todo-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 8px;
  background: #f5f7fa;
  border: 1px solid transparent;
  cursor: pointer;
  transition: all 0.2s;
}
.todo-item:hover {
  border-color: #6c5ce7;
  background: #f0edff;
}
.todo-item.empty {
  opacity: 0.5;
  cursor: default;
}
.todo-count {
  font-size: 26px;
  font-weight: 600;
  color: #6c5ce7;
}
.todo-label {
  font-size: 13px;
  color: var(--txt-secondary);
}
.chart {
  height: 300px;
}
.danger {
  color: #f56c6c;
}
.quick-links {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
