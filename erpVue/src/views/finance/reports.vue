<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>财务报表</h2>
        <p>应收应付余额、月度经营收支与类别汇总</p>
      </div>
      <div class="actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始"
          end-placeholder="结束"
          style="width: 250px"
        />
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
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
import { Search, Refresh } from '@element-plus/icons-vue'
import {
  getFinanceCategories,
  getFinanceMonthly,
  getFinanceOverview,
} from '@/api/finance'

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
const dateRange = ref(null)
const chartRef = ref()
let chart = null

const money = (value) => Number(value || 0).toFixed(2)

function defaultRange() {
  const now = new Date()
  return [`${now.getFullYear()}-01-01`, new Date().toISOString().slice(0, 10)]
}

async function load() {
  const range = dateRange.value && dateRange.value.length === 2 ? dateRange.value : defaultRange()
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
function reset() {
  dateRange.value = defaultRange()
  load()
}
function renderChart() {
  if (!chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['收入', '支出', '净额'] },
    grid: { left: 60, right: 30, top: 40, bottom: 40 },
    xAxis: { type: 'category', data: monthly.value.map((item) => item.period) },
    yAxis: { type: 'value' },
    series: [
      { name: '收入', type: 'bar', data: monthly.value.map((item) => Number(item.income || 0)) },
      { name: '支出', type: 'bar', data: monthly.value.map((item) => Number(item.expense || 0)) },
      {
        name: '净额',
        type: 'line',
        smooth: true,
        data: monthly.value.map((item) => Number(item.net || 0)),
      },
    ],
  })
  chart.resize()
}
function onResize() {
  chart?.resize()
}

onMounted(async () => {
  dateRange.value = defaultRange()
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
.kpi {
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
