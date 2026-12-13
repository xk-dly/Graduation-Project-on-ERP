<template>
  <SimpleCrudPage
    title="考勤管理"
    subtitle="出勤记录、实际工时与加班工时"
    permission-prefix="hr:attendance"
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
  createAttendance,
  deleteAttendance,
  pageAttendance,
  pageEmployees,
  updateAttendance,
} from '@/api/hr'

const employeeOptions = ref([])
const api = {
  page: pageAttendance,
  create: createAttendance,
  update: updateAttendance,
  delete: deleteAttendance,
}

const statusOptions = [
  { value: 1, label: '正常' },
  { value: 2, label: '迟到' },
  { value: 3, label: '早退' },
  { value: 4, label: '缺勤' },
  { value: 5, label: '请假' },
  { value: 6, label: '加班' },
]
const statusText = (row) =>
  statusOptions.find((item) => item.value === row.status)?.label || '-'
const formatDateTime = (row, prop) => {
  const value = row[prop]
  return value ? String(value).replace('T', ' ').slice(0, 19) : '-'
}

const columns = [
  { prop: 'employeeName', label: '员工', minWidth: 120 },
  { prop: 'workDate', label: '工作日期', width: 120 },
  { prop: 'checkInTime', label: '签到', width: 170, formatter: (row) => formatDateTime(row, 'checkInTime') },
  { prop: 'checkOutTime', label: '签退', width: 170, formatter: (row) => formatDateTime(row, 'checkOutTime') },
  { prop: 'actualHours', label: '实际工时', width: 110 },
  { prop: 'overtimeHours', label: '加班工时', width: 110 },
  { prop: 'status', label: '状态', width: 90, formatter: statusText },
]

const formFields = computed(() => [
  { prop: 'employeeId', label: '员工', type: 'select', required: true, options: employeeOptions.value },
  { prop: 'workDate', label: '工作日期', type: 'date', required: true },
  { prop: 'checkInTime', label: '签到时间', type: 'datetime' },
  { prop: 'checkOutTime', label: '签退时间', type: 'datetime' },
  { prop: 'actualHours', label: '实际工时', type: 'number', min: 0, step: 0.5, precision: 2 },
  { prop: 'overtimeHours', label: '加班工时', type: 'number', min: 0, step: 0.5, precision: 2 },
  { prop: 'status', label: '状态', type: 'select', options: statusOptions },
  { prop: 'remark', label: '备注', type: 'textarea' },
])

const extraFilters = computed(() => [
  { prop: 'employeeId', label: '员工', options: employeeOptions.value },
])

const defaultForm = {
  employeeId: null,
  workDate: null,
  checkInTime: null,
  checkOutTime: null,
  actualHours: 0,
  overtimeHours: 0,
  status: 1,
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
