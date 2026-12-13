<template>
  <div>
    <SimpleCrudPage
      ref="pageRef"
      title="工资管理"
      subtitle="基本工资、工时单价、计件、加班、扣款与实发"
      permission-prefix="hr:salary"
      :api="api"
      :columns="columns"
      :form-fields="formFields"
      :extra-filters="extraFilters"
      :status-options="statusOptions"
      :default-form="defaultForm"
      search-placeholder="员工编号 / 姓名"
    >
      <template #toolbar>
        <el-button v-permission="'hr:salary:add'" type="primary" plain @click="openGenerate">
          按月生成
        </el-button>
      </template>
    </SimpleCrudPage>

    <el-dialog v-model="generateVisible" title="按月生成工资" width="460px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="工资月份">
          <el-date-picker
            v-model="generateMonth"
            type="month"
            value-format="YYYY-MM"
            placeholder="选择月份"
            style="width: 100%"
          />
        </el-form-item>
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="按在职员工生成：基本工资 = 职位工时单价 × 176 小时，加班费按考勤加班工时 × 1.5 倍；已有当月工资的员工自动跳过。"
        />
      </el-form>
      <template #footer>
        <el-button @click="generateVisible = false">取消</el-button>
        <el-button type="primary" :loading="generating" @click="submitGenerate">生成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createSalary,
  deleteSalary,
  generateSalaries,
  pageEmployees,
  pageSalaries,
  updateSalary,
} from '@/api/hr'

const employeeOptions = ref([])
const api = {
  page: pageSalaries,
  create: createSalary,
  update: updateSalary,
  delete: deleteSalary,
}
const pageRef = ref()
const generateVisible = ref(false)
const generating = ref(false)
const now = new Date()
const generateMonth = ref(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)
function openGenerate() {
  generateVisible.value = true
}
async function submitGenerate() {
  if (!generateMonth.value) {
    ElMessage.warning('请选择工资月份')
    return
  }
  generating.value = true
  try {
    const count = await generateSalaries(generateMonth.value)
    ElMessage.success(`已生成 ${count} 条工资记录`)
    generateVisible.value = false
    pageRef.value?.reload()
  } finally {
    generating.value = false
  }
}

const statusText = (row) => (row.status === 1 ? '已发放' : '未发放')
const columns = [
  { prop: 'employeeName', label: '员工', minWidth: 120 },
  { prop: 'salaryMonth', label: '工资月份', width: 120 },
  { prop: 'baseSalary', label: '基本工资', width: 110 },
  { prop: 'workHours', label: '计薪工时', width: 110 },
  { prop: 'hourRate', label: '工时单价', width: 110 },
  { prop: 'actualAmount', label: '实发金额', width: 120 },
  { prop: 'status', label: '状态', width: 90, formatter: statusText },
]

const formFields = computed(() => [
  { prop: 'employeeId', label: '员工', type: 'select', required: true, options: employeeOptions.value },
  { prop: 'salaryMonth', label: '工资月份', type: 'date', required: true },
  { prop: 'baseSalary', label: '基本工资', type: 'number', min: 0, step: 0.01, precision: 2 },
  { prop: 'workHours', label: '计薪工时', type: 'number', min: 0, step: 0.5, precision: 2 },
  { prop: 'hourRate', label: '工时单价', type: 'number', min: 0, step: 0.01, precision: 4 },
  { prop: 'pieceAmount', label: '计件金额', type: 'number', min: 0, step: 0.01, precision: 2 },
  { prop: 'overtimeAmount', label: '加班费', type: 'number', min: 0, step: 0.01, precision: 2 },
  { prop: 'bonus', label: '奖金', type: 'number', min: 0, step: 0.01, precision: 2 },
  { prop: 'deduction', label: '扣款', type: 'number', min: 0, step: 0.01, precision: 2 },
  { prop: 'tax', label: '个税', type: 'number', min: 0, step: 0.01, precision: 2 },
  { prop: 'actualAmount', label: '实发金额', type: 'number', min: 0, step: 0.01, precision: 2 },
  {
    prop: 'status',
    label: '状态',
    type: 'select',
    options: [
      { value: 0, label: '未发放' },
      { value: 1, label: '已发放' },
    ],
  },
  { prop: 'remark', label: '备注', type: 'textarea' },
])

const statusOptions = [
  { value: 0, label: '未发放' },
  { value: 1, label: '已发放' },
]

const extraFilters = computed(() => [
  { prop: 'employeeId', label: '员工', options: employeeOptions.value },
])

const defaultForm = {
  employeeId: null,
  salaryMonth: null,
  baseSalary: 0,
  workHours: 0,
  hourRate: 0,
  pieceAmount: 0,
  overtimeAmount: 0,
  bonus: 0,
  deduction: 0,
  tax: 0,
  actualAmount: null,
  status: 0,
  remark: '',
}

onMounted(async () => {
  const data = await pageEmployees({ page: 1, pageSize: 1000 })
  employeeOptions.value = (data.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
})
</script>
