<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>生产统计</h2>
        <p>工单进度、每日产量与工时成本统计</p>
      </div>
      <div class="actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始"
          end-placeholder="结束"
          style="width: 240px"
        />
        <el-button type="primary" :icon="Search" @click="loadDaily">查询</el-button>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :span="6">
        <el-card shadow="never" class="kpi">
          <span class="kpi-label">工单总数</span>
          <span class="kpi-value">{{ overview.totalOrders }}</span>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="kpi">
          <span class="kpi-label">计划产量</span>
          <span class="kpi-value">{{ qty(overview.totalPlanned) }}</span>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="kpi">
          <span class="kpi-label">完工数量</span>
          <span class="kpi-value">{{ qty(overview.totalCompleted) }}</span>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="kpi">
          <span class="kpi-label">生产中 / 已完工</span>
          <span class="kpi-value">{{ overview.producing }} / {{ overview.completed }}</span>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <div class="chart-head">
        <span>每日产量趋势</span>
        <span class="chart-hint">良品、废品与工时</span>
      </div>
      <div ref="chartRef" class="chart"></div>
    </el-card>

    <el-card shadow="never">
      <div class="detail-head"><span>工单进度</span></div>
      <el-table :data="progress" border size="small">
        <el-table-column prop="orderNo" label="工单号" min-width="140" />
        <el-table-column prop="productName" label="产品" min-width="150" />
        <el-table-column label="计划产量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.plannedQuantity) }}</template>
        </el-table-column>
        <el-table-column label="完工数量" width="110" align="right">
          <template #default="{ row }">{{ qty(row.completedQuantity) }}</template>
        </el-table-column>
        <el-table-column label="进度" width="160">
          <template #default="{ row }">
            <el-progress :percentage="Math.min(100, Number(row.progressPct || 0))" :stroke-width="10" />
          </template>
        </el-table-column>
        <el-table-column label="良品" width="100" align="right">
          <template #default="{ row }">{{ qty(row.goodQuantity) }}</template>
        </el-table-column>
        <el-table-column label="废品" width="100" align="right">
          <template #default="{ row }">{{ qty(row.badQuantity) }}</template>
        </el-table-column>
        <el-table-column label="工时" width="100" align="right">
          <template #default="{ row }">{{ qty(row.workHours) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never">
      <div class="detail-head"><span>每日产量明细</span></div>
      <el-table :data="daily" border size="small">
        <el-table-column prop="reportDate" label="日期" width="130" />
        <el-table-column label="良品数量" width="130" align="right">
          <template #default="{ row }">{{ qty(row.goodQuantity) }}</template>
        </el-table-column>
        <el-table-column label="废品数量" width="130" align="right">
          <template #default="{ row }">{{ qty(row.badQuantity) }}</template>
        </el-table-column>
        <el-table-column label="工时" width="130" align="right">
          <template #default="{ row }">{{ qty(row.workHours) }}</template>
        </el-table-column>
        <el-table-column label="人工成本" width="130" align="right">
          <template #default="{ row }">{{ money(row.laborCost) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { nextTick, onMounted, onUnmounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import { Search } from '@element-plus/icons-vue'
import {
  getProductionDaily,
  getProductionOverview,
  getProductionProgress,
} from '@/api/production'

const overview = reactive({
  totalOrders: 0,
  totalPlanned: 0,
  totalCompleted: 0,
  draft: 0,
  released: 0,
  producing: 0,
  completed: 0,
  cancelled: 0,
})
const progress = ref([])
const daily = ref([])
const dateRange = ref(null)
const chartRef = ref()
let chart = null

const qty = (value) => Number(value || 0).toFixed(4)
const money = (value) => Number(value || 0).toFixed(2)

function defaultRange() {
  const end = new Date()
  const start = new Date(end.getTime() - 29 * 24 * 3600 * 1000)
  const iso = (date) => date.toISOString().slice(0, 10)
  return [iso(start), iso(end)]
}

async function loadOverview() {
  Object.assign(overview, await getProductionOverview())
}
async function loadProgress() {
  progress.value = await getProductionProgress()
}
async function loadDaily() {
  const range = dateRange.value && dateRange.value.length === 2 ? dateRange.value : defaultRange()
  daily.value = await getProductionDaily({ startDate: range[0], endDate: range[1] })
  await nextTick()
  renderChart()
}

function renderChart() {
  if (!chartRef.value) return
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['良品', '废品', '工时'] },
    grid: { left: 50, right: 30, top: 40, bottom: 40 },
    xAxis: { type: 'category', data: daily.value.map((item) => item.reportDate) },
    yAxis: [
      { type: 'value', name: '数量' },
      { type: 'value', name: '工时' },
    ],
    series: [
      { name: '良品', type: 'bar', data: daily.value.map((item) => Number(item.goodQuantity || 0)) },
      { name: '废品', type: 'bar', data: daily.value.map((item) => Number(item.badQuantity || 0)) },
      {
        name: '工时',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        data: daily.value.map((item) => Number(item.workHours || 0)),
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
  await Promise.all([loadOverview(), loadProgress(), loadDaily()])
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
  gap: 8px;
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
</style>
