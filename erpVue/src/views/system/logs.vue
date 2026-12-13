<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>操作日志</h2>
        <p>登录、退出、授权、数据变更与非法访问记录</p>
      </div>
      <el-button v-permission="'system:log:list'" :icon="Download" @click="exportLogs">导出</el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline>
        <el-form-item label="类型">
          <el-select v-model="query.logType" clearable placeholder="全部" style="width: 140px">
            <el-option
              v-for="item in logTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="用户名 / 模块 / 操作 / 路径"
            clearable
            style="width: 240px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="query.dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="logTypeTag(row.logType)" size="small">
              {{ logTypeText(row.logType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="action" label="操作" min-width="140" />
        <el-table-column label="接口" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="method">{{ row.requestMethod }}</span>
            <span>{{ row.requestUri }}</span>
          </template>
        </el-table-column>
        <el-table-column label="结果" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="130" />
        <el-table-column label="耗时" width="90" align="center">
          <template #default="{ row }">{{ row.durationMs ? `${row.durationMs}ms` : '-' }}</template>
        </el-table-column>
        <el-table-column prop="errorMsg" label="错误信息" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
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
          @current-change="loadLogs"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="操作日志详情" width="680px" destroy-on-close>
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="时间">{{ formatDate(detail.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ logTypeText(detail.logType) }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ detail.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ detail.userId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="模块">{{ detail.module || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作">{{ detail.action || '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ detail.requestMethod || '-' }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detail.durationMs ? `${detail.durationMs}ms` : '-' }}</el-descriptions-item>
        <el-descriptions-item label="请求路径" :span="2">{{ detail.requestUri || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结果">
          <el-tag :type="detail.status === 1 ? 'success' : 'danger'" size="small">
            {{ detail.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="IP">{{ detail.ip || '-' }}</el-descriptions-item>
        <el-descriptions-item label="目标">
          {{ detail.targetType || '-' }} / {{ detail.targetId || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="错误信息" :span="2">{{ detail.errorMsg || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div class="detail-json">
        <div class="detail-json-title">原始记录</div>
        <pre>{{ JSON.stringify(detail, null, 2) }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import { pageLogs } from '@/api/system'
import { exportCsv } from '@/utils/export'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ logType: null, keyword: '', dateRange: [] })

const logTypeOptions = [
  { value: 1, label: '登录' },
  { value: 2, label: '退出' },
  { value: 3, label: '授权' },
  { value: 4, label: '数据变更' },
  { value: 5, label: '非法访问' },
]

function logTypeText(type) {
  return logTypeOptions.find((item) => item.value === type)?.label || '未知'
}
function logTypeTag(type) {
  return { 1: 'success', 2: 'info', 3: 'warning', 4: 'primary', 5: 'danger' }[type] || 'info'
}
function formatDate(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

async function loadLogs() {
  loading.value = true
  try {
    const [startDate, endDate] = query.dateRange || []
    const data = await pageLogs({
      page: page.value,
      pageSize: pageSize.value,
      logType: query.logType === '' || query.logType === null ? undefined : query.logType,
      keyword: query.keyword || undefined,
      startDate: startDate || undefined,
      endDate: endDate || undefined,
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}
function search() {
  page.value = 1
  loadLogs()
}
function resetQuery() {
  query.logType = null
  query.keyword = ''
  query.dateRange = []
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  loadLogs()
}

const detailVisible = ref(false)
const detail = ref({})
function openDetail(row) {
  detail.value = row
  detailVisible.value = true
}

async function exportLogs() {
  const [startDate, endDate] = query.dateRange || []
  const data = await pageLogs({
    page: 1,
    pageSize: 5000,
    logType: query.logType === '' || query.logType === null ? undefined : query.logType,
    keyword: query.keyword || undefined,
    startDate: startDate || undefined,
    endDate: endDate || undefined,
  })
  exportCsv('操作日志.csv', [
    { label: '时间', value: (row) => formatDate(row.createdAt) },
    { label: '类型', value: (row) => logTypeText(row.logType) },
    { label: '用户', prop: 'username' },
    { label: '模块', prop: 'module' },
    { label: '操作', prop: 'action' },
    { label: '方法', prop: 'requestMethod' },
    { label: '路径', prop: 'requestUri' },
    { label: '结果', value: (row) => (row.status === 1 ? '成功' : '失败') },
    { label: 'IP', prop: 'ip' },
    { label: '耗时(ms)', prop: 'durationMs' },
    { label: '错误信息', prop: 'errorMsg' },
  ], data.list || [])
}

onMounted(loadLogs)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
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
.detail-json {
  margin-top: 14px;
}
.detail-json-title {
  margin-bottom: 6px;
  font-weight: 600;
  color: var(--txt-primary);
}
.detail-json pre {
  max-height: 220px;
  overflow: auto;
  padding: 10px 12px;
  border-radius: 6px;
  background: #f5f7fa;
  font-size: 12px;
  line-height: 1.6;
}
.method {
  display: inline-block;
  min-width: 44px;
  color: var(--primary);
  font-weight: 600;
  margin-right: 6px;
}
</style>
