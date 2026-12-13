<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>财务报表</h2>
        <p>应收应付余额、月度经营收支与类别汇总</p>
      </div>
      <div class="actions">
        <el-radio-group v-model="rangeMode" @change="load">
          <el-radio-button value="6m">近 6 月</el-radio-button>
          <el-radio-button value="year">本年</el-radio-button>
        </el-radio-group>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
        <el-button :icon="Download" @click="exportMonthly">导出月度</el-button>
        <el-button :icon="Download" @click="exportCategories">导出类别</el-button>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="never" class="kpi">
          <span class="kpi-label">应收余额</span>
          <span class="kpi-value">{{ money(overview.receivableBalance) }}</span>
          <span class="kpi-sub">应收总额 {{ money(overview.receivableTotal) }}</span>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="kpi">
          <span class="kpi-label">应付余额</span>
          <span class="kpi-value warn">{{ money(overview.payableBalance) }}</span>
          <span class="kpi-sub">应付总额 {{ money(overview.payableTotal) }}</span>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="kpi">
          <span class="kpi-label">期间净收支</span>
          <span class="kpi-value" :class="Number(overview.net) < 0 ? 'neg' : 'pos'">{{ money(overview.net) }}</span>
          <span class="kpi-sub">收入 {{ money(overview.income) }} / 支出 {{ money(overview.expense) }}</span>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <div class="chart-head">
        <span>月度收入 / 支出</span>
        <span class="chart-hint">按收支月份汇总</span>
      </div>
      <div ref="chartRef" class="chart"></div>
    </el-card>

    <el-card shadow="never">
      <div class="detail-head"><span>月度收支</span></div>
      <el-table :data="monthly" border size="small">
        <el-table-column prop="period" label="期间" width="120" />
        <el-table-column label="收入" width="140" align="right">
          <template #default="{ row }">{{ money(row.income) }}</template>
        </el-table-column>
        <el-table-column label="支出" width="140" align="right">
          <template #default="{ row }">{{ money(row.expense) }}</template>
        </el-table-column>
        <el-table-column label="净额" width="140" align="right">
          <template #default="{ row }">
            <span :class="Number(row.net) < 0 ? 'neg' : 'pos'">{{ money(row.net) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never">
      <div class="detail-head"><span>类别收支</span></div>
      <el-table :data="categories" border size="small">
        <el-table-column prop="category" label="类别" min-width="180" />
        <el-table-column label="收入" width="140" align="right">
          <template #default="{ row }">{{ money(row.income) }}</template>
        </el-table-column>
        <el-table-column label="支出" width="140" align="right">
          <template #default="{ row }">{{ money(row.expense) }}</template>
        </el-table-column>
        <el-table-column label="净额" width="140" align="right">
          <template #default="{ row }">
            <span :class="Number(row.net) < 0 ? 'neg' : 'pos'">{{ money(row.net) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { nextTick, onMounted, onUnmounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import { Refresh, Download } from '@element-plus/icons-vue'
import {
  getFinanceCategories,
  getFinanceMonthly,
  getFinanceOverview,
} from '@/api/finance'
import { exportCsv } from '@/utils/export'

const overview = reactive({
  receivableTotal: 0,
  receivableBalance: 0,
  payableTotal: 0,
  payableBalance: 0,
  income: 0,
  expense: 0,
  net: 0,
})
const monthly = ref([])
const categories = ref([])
const rangeMode = ref('6m')
const chartRef = ref()
let chart = null

const money = (value) => Number(value || 0).toFixed(2)

function fmt(date) {
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${date.getFullYear()}-${month}-${day}`
}
function rangeDates() {
  const now = new Date()
  const monthEnd = new Date(now.getFullYear(), now.getMonth() + 1, 0)
  if (rangeMode.value === 'year') {
    return [`${now.getFullYear()}-01-01`, fmt(monthEnd)]
  }
  const start = new Date(now.getFullYear(), now.getMonth() - 5, 1)
  return [fmt(start), fmt(monthEnd)]
}

async function load() {
  const range = rangeDates()
  const params = { startDate: range[0], endDate: range[1] }
  const [ov, months, cats] = await Promise.all([
    getFinanceOverview(params),
    getFinanceMonthly(params),
    getFinanceCategories(params),
  ])
  Object.assign(overview, ov || {})
  monthly.value = months || []
  categories.value = cats || []
  await nextTick()
  renderChart()
}
function exportMonthly() {
  exportCsv('月度收支.csv', [
    { label: '期间', prop: 'period' },
    { label: '收入', value: (row) => money(row.income) },
    { label: '支出', value: (row) => money(row.expense) },
    { label: '净额', value: (row) => money(row.net) },
  ], monthly.value)
}
function exportCategories() {
  exportCsv('类别收支.csv', [
    { label: '类别', prop: 'category' },
    { label: '收入', value: (row) => money(row.income) },
    { label: '支出', value: (row) => money(row.expense) },
    { label: '净额', value: (row) => money(row.net) },
  ], categories.value)
}
function renderChart() {
  if (!chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  const months = monthly.value
  const base = months.map((item) => Math.min(Number(item.income || 0), Number(item.expense || 0)))
  const profit = months.map((item) => Math.max(Number(item.income || 0) - Number(item.expense || 0), 0))
  const loss = months.map((item) => Math.max(Number(item.expense || 0) - Number(item.income || 0), 0))
  const net = months.map((item) => Number(item.net || 0))
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const index = params[0]?.dataIndex ?? 0
        const item = months[index] || {}
        return `${item.period}<br/>收入：${money(item.income)}<br/>支出：${money(item.expense)}<br/>净额：${money(item.net)}`
      },
    },
    legend: { data: ['收支重叠', '盈利', '亏损'], top: 0 },
    grid: { left: 60, right: 30, top: 45, bottom: 40 },
    xAxis: { type: 'category', data: months.map((item) => item.period) },
    yAxis: { type: 'value' },
    series: [
      {
        name: '收支重叠',
        type: 'bar',
        stack: 'total',
        barWidth: 28,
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
  chart.resize()
}
function onResize() {
  chart?.resize()
}

onMounted(async () => {
  await load()
  window.addEventListener('resize', onResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
  chart = null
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
.actions {
  display: flex;
  gap: 10px;
}
.kpi :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.kpi-label {
  color: var(--txt-secondary);
  font-size: 13px;
}
.kpi-value {
  font-size: 24px;
  font-weight: 600;
  color: var(--txt-primary);
}
.kpi-value.warn {
  color: #e6a23c;
}
.kpi-sub {
  color: var(--txt-secondary);
  font-size: 12px;
}
.chart-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 10px;
  font-weight: 600;
  color: var(--txt-primary);
}
.chart-hint {
  font-weight: 400;
  font-size: 12px;
  color: var(--txt-secondary);
}
.chart {
  height: 300px;
}
.detail-head {
  margin-bottom: 10px;
  font-weight: 600;
  color: var(--txt-primary);
}
.pos {
  color: #67c23a;
}
.neg {
  color: #f56c6c;
}
</style>
