<template>
  <SimpleCrudPage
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
  />
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createSalary,
  deleteSalary,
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
