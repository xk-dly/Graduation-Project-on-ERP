<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>排班管理</h2>
        <p>排班计划、智能排班建议、人工调整与冲突校验</p>
      </div>
      <el-button
        v-permission="'hr:schedule:generate'"
        type="primary"
        :icon="MagicStick"
        @click="openGenerate"
      >
        智能排班
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="计划编码 / 名称"
            clearable
            style="width: 220px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="query.deptId" clearable placeholder="全部" style="width: 180px">
            <el-option
              v-for="item in deptOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始"
            end-placeholder="结束"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="plans" stripe>
        <el-table-column prop="planCode" label="计划编码" min-width="160" />
        <el-table-column prop="planName" label="计划名称" min-width="180" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="deptName" label="部门" min-width="130" />
        <el-table-column prop="detailCount" label="明细数" width="90" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'hr:schedule:list'" link type="primary" @click="openDetail(row)">
              详情
            </el-button>
            <el-button
              v-permission="'hr:schedule:delete'"
              link
              type="danger"
              @click="removePlan(row)"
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
          @current-change="loadPlans"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <!-- 智能排班 -->
    <el-dialog v-model="generateVisible" title="智能排班" width="min(1100px, 94vw)" destroy-on-close>
      <el-form inline :model="genForm">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="genForm.range"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="genForm.deptId" clearable placeholder="全部部门" style="width: 180px">
            <el-option
              v-for="item in deptOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="计划名称">
          <el-input v-model="genForm.planName" placeholder="可选" style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="generating" @click="handleGenerate">
            生成建议
          </el-button>
        </el-form-item>
      </el-form>
      <div class="hint">
        按工单计划日期、工艺路线标准工时与人员可用工时生成建议；同一员工同一天只安排一次；自动排除考勤请假/缺勤日期，并优先匹配工作范围包含产品名称的员工。
      </div>
      <el-table
        :data="suggestions"
        border
        size="small"
        max-height="360"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" :selectable="rowSelectable" />
        <el-table-column prop="workOrderNo" label="工单" width="140" />
        <el-table-column prop="employeeName" label="员工" width="100" />
        <el-table-column prop="shiftName" label="班次" width="100" />
        <el-table-column prop="scheduleDate" label="日期" width="120" />
        <el-table-column prop="plannedHours" label="计划工时" width="100" />
        <el-table-column label="校验" min-width="160">
          <template #default="{ row }">
            <el-tag v-if="row.conflict" type="danger" size="small">冲突</el-tag>
            <span v-else class="ok">可排</span>
            <span v-if="row.conflictReason" class="conflict-reason">{{ row.conflictReason }}</span>
          </template>
        </el-table-column>
        <el-table-column label="匹配" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.matchNote" type="success" size="small">{{ row.matchNote }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="generateVisible = false">取消</el-button>
        <el-button
          type="primary"
          :disabled="!selectedSuggestions.length"
          :loading="applying"
          @click="handleApply"
        >
          应用选中建议（{{ selectedSuggestions.length }}）
        </el-button>
      </template>
    </el-dialog>

    <!-- 计划详情与人工调整 -->
    <el-dialog v-model="detailVisible" title="排班计划详情" width="min(1100px, 94vw)" destroy-on-close>
      <el-descriptions v-if="currentPlan" :column="3" border>
        <el-descriptions-item label="计划编码">{{ currentPlan.planCode }}</el-descriptions-item>
        <el-descriptions-item label="计划名称">{{ currentPlan.planName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ currentPlan.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="日期范围">
          {{ currentPlan.startDate }} ~ {{ currentPlan.endDate }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-select v-model="currentPlan.status" size="small" style="width: 120px">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-descriptions-item>
        <el-descriptions-item label="明细数">{{ details.length }}</el-descriptions-item>
      </el-descriptions>

      <div class="detail-add">
        <el-select v-model="newDetail.employeeId" filterable placeholder="员工" style="width: 200px">
          <el-option
            v-for="item in employeeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-select v-model="newDetail.shiftId" placeholder="班次" style="width: 140px">
          <el-option
            v-for="item in shiftOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-date-picker
          v-model="newDetail.scheduleDate"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="日期"
          style="width: 150px"
        />
        <el-input-number controls-position="right" v-model="newDetail.plannedHours" :min="0" :precision="2" style="width: 120px" />
        <el-button type="primary" plain @click="addDetail">添加明细</el-button>
      </div>

      <el-table :data="details" border size="small" max-height="360">
        <el-table-column prop="employeeName" label="员工" width="120" />
        <el-table-column prop="employeeNo" label="员工编号" width="120" />
        <el-table-column prop="shiftName" label="班次" width="120" />
        <el-table-column prop="workOrderNo" label="工单" width="140" />
        <el-table-column prop="scheduleDate" label="日期" width="120" />
        <el-table-column prop="plannedHours" label="计划工时" width="100" />
        <el-table-column label="操作" width="90" align="center">
          <template #default="{ $index }">
            <el-button link type="danger" size="small" @click="removeDetail($index)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" :loading="savingDetails" @click="saveDetails">保存调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, MagicStick } from '@element-plus/icons-vue'
import {
  applySchedule,
  deleteSchedulePlan,
  generateSchedule,
  getSchedulePlan,
  pageEmployees,
  pageSchedulePlans,
  pageShifts,
  updateSchedulePlan,
} from '@/api/hr'
import { getDeptTree } from '@/api/system'

const loading = ref(false)
const plans = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', deptId: null, status: null })
const dateRange = ref(null)
const deptTree = ref([])
const deptOptions = ref([])
const employeeOptions = ref([])
const shiftOptions = ref([])

const statusOptions = [
  { value: 0, label: '草稿' },
  { value: 1, label: '已确认' },
  { value: 2, label: '已执行' },
  { value: 3, label: '已取消' },
]
const statusText = (value) => statusOptions.find((item) => item.value === value)?.label || '-'
const statusTag = (value) => ({ 0: 'info', 1: 'success', 2: 'primary', 3: 'danger' }[value] || 'info')

async function loadPlans() {
  loading.value = true
  try {
    const data = await pageSchedulePlans({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      deptId: query.deptId || undefined,
      status: query.status ?? undefined,
      startDate: dateRange.value?.[0] || undefined,
      endDate: dateRange.value?.[1] || undefined,
    })
    plans.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}
function search() {
  page.value = 1
  loadPlans()
}
function resetQuery() {
  query.keyword = ''
  query.deptId = null
  query.status = null
  dateRange.value = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  loadPlans()
}
async function removePlan(row) {
  await ElMessageBox.confirm(`确定删除排班计划“${row.planName}”吗？`, '提示', { type: 'warning' })
  await deleteSchedulePlan(row.id)
  ElMessage.success('计划已删除')
  loadPlans()
}

const generateVisible = ref(false)
const generating = ref(false)
const applying = ref(false)
const suggestions = ref([])
const selectedSuggestions = ref([])
const genForm = reactive({ range: [], deptId: null, planName: '' })

function openGenerate() {
  genForm.range = []
  genForm.deptId = query.deptId
  genForm.planName = ''
  suggestions.value = []
  selectedSuggestions.value = []
  generateVisible.value = true
}
async function handleGenerate() {
  if (!genForm.range || genForm.range.length !== 2) {
    ElMessage.warning('请选择日期范围')
    return
  }
  generating.value = true
  try {
    suggestions.value = await generateSchedule({
      startDate: genForm.range[0],
      endDate: genForm.range[1],
      deptId: genForm.deptId || undefined,
    })
    ElMessage.success(`已生成 ${suggestions.value.length} 条建议`)
  } finally {
    generating.value = false
  }
}
function rowSelectable(row) {
  return !row.conflict
}
function handleSelectionChange(rows) {
  selectedSuggestions.value = rows
}
async function handleApply() {
  if (!selectedSuggestions.value.length) {
    return
  }
  applying.value = true
  try {
    const plan = await applySchedule({
      planName: genForm.planName || undefined,
      startDate: genForm.range[0],
      endDate: genForm.range[1],
      deptId: genForm.deptId || undefined,
      details: selectedSuggestions.value.map((row) => ({
        employeeId: row.employeeId,
        shiftId: row.shiftId,
        workOrderId: row.workOrderId,
        scheduleDate: row.scheduleDate,
        plannedHours: row.plannedHours,
      })),
    })
    ElMessage.success('排班计划已创建')
    generateVisible.value = false
    loadPlans()
  } finally {
    applying.value = false
  }
}

const detailVisible = ref(false)
const currentPlan = ref(null)
const details = ref([])
const savingDetails = ref(false)
const newDetail = reactive({
  employeeId: null,
  shiftId: null,
  scheduleDate: null,
  plannedHours: 8,
})

async function openDetail(row) {
  const data = await getSchedulePlan(row.id)
  currentPlan.value = data
  details.value = (data.details || []).map((item) => ({ ...item }))
  newDetail.employeeId = null
  newDetail.shiftId = null
  newDetail.scheduleDate = null
  newDetail.plannedHours = 8
  detailVisible.value = true
}
function addDetail() {
  if (!newDetail.employeeId || !newDetail.shiftId || !newDetail.scheduleDate) {
    ElMessage.warning('请选择员工、班次和日期')
    return
  }
  const employee = employeeOptions.value.find((item) => item.value === newDetail.employeeId)
  const shift = shiftOptions.value.find((item) => item.value === newDetail.shiftId)
  details.value.push({
    employeeId: newDetail.employeeId,
    employeeName: employee?.label?.split(' - ')[1] || '',
    employeeNo: employee?.label?.split(' - ')[0] || '',
    shiftId: newDetail.shiftId,
    shiftName: shift?.label || '',
    scheduleDate: newDetail.scheduleDate,
    plannedHours: newDetail.plannedHours,
  })
  newDetail.employeeId = null
  newDetail.shiftId = null
  newDetail.scheduleDate = null
}
function removeDetail(index) {
  details.value.splice(index, 1)
}
async function saveDetails() {
  savingDetails.value = true
  try {
    await updateSchedulePlan(currentPlan.value.id, {
      planCode: currentPlan.value.planCode,
      planName: currentPlan.value.planName,
      startDate: currentPlan.value.startDate,
      endDate: currentPlan.value.endDate,
      deptId: currentPlan.value.deptId || undefined,
      status: currentPlan.value.status,
      remark: currentPlan.value.remark,
      details: details.value.map((item) => ({
        employeeId: item.employeeId,
        shiftId: item.shiftId,
        workOrderId: item.workOrderId || undefined,
        scheduleDate: item.scheduleDate,
        plannedHours: item.plannedHours,
        remark: item.remark,
      })),
    })
    ElMessage.success('排班计划已保存')
    detailVisible.value = false
    loadPlans()
  } finally {
    savingDetails.value = false
  }
}

function flatten(nodes, result = []) {
  for (const node of nodes || []) {
    result.push({ value: node.id, label: node.deptName })
    if (node.children?.length) flatten(node.children, result)
  }
  return result
}

onMounted(async () => {
  const [depts, employees, shifts] = await Promise.all([
    getDeptTree(),
    pageEmployees({ page: 1, pageSize: 1000 }),
    pageShifts({ page: 1, pageSize: 1000 }),
  ])
  deptTree.value = depts
  deptOptions.value = flatten(depts)
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  shiftOptions.value = (shifts.list || []).map((item) => ({
    value: item.id,
    label: item.shiftName,
  }))
  loadPlans()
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
.filter-card :deep(.el-form-item) {
  margin-bottom: 0;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.hint {
  margin: 4px 0 12px;
  color: var(--txt-secondary);
  font-size: 12px;
}
.ok {
  color: #1a9c6b;
  font-size: 12px;
}
.conflict-reason {
  margin-left: 8px;
  color: #c0392b;
  font-size: 12px;
}
.detail-add {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin: 16px 0 12px;
}
</style>
