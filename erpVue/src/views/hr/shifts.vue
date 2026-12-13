<template>
  <SimpleCrudPage
    title="班次管理"
    subtitle="班次起止时间、休息时长与跨天设置"
    permission-prefix="hr:shift"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :default-form="defaultForm"
    search-placeholder="班次编码 / 名称"
  />
</template>

<script setup>
import { createShift, deleteShift, pageShifts, updateShift } from '@/api/hr'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'

const api = {
  page: pageShifts,
  create: createShift,
  update: updateShift,
  delete: deleteShift,
}

const crossText = (row) => (row.isCrossDay === 1 ? '是' : '否')
const columns = [
  { prop: 'shiftCode', label: '班次编码', minWidth: 130 },
  { prop: 'shiftName', label: '班次名称', minWidth: 130 },
  { prop: 'startTime', label: '开始时间', width: 110 },
  { prop: 'endTime', label: '结束时间', width: 110 },
  { prop: 'restMinutes', label: '休息(分钟)', width: 110 },
  { prop: 'isCrossDay', label: '跨天', width: 80, formatter: crossText },
  { prop: 'status', label: '状态', width: 90, type: 'status' },
]

const formFields = [
  { prop: 'shiftCode', label: '班次编码', required: true },
  { prop: 'shiftName', label: '班次名称', required: true },
  { prop: 'startTime', label: '开始时间', type: 'time', required: true },
  { prop: 'endTime', label: '结束时间', type: 'time', required: true },
  { prop: 'restMinutes', label: '休息分钟', type: 'number', min: 0 },
  { prop: 'isCrossDay', label: '是否跨天', type: 'switch' },
  { prop: 'status', label: '状态', type: 'switch' },
  { prop: 'remark', label: '备注', type: 'textarea' },
]

const defaultForm = {
  shiftCode: '',
  shiftName: '',
  startTime: '08:00:00',
  endTime: '17:00:00',
  restMinutes: 60,
  isCrossDay: 0,
  status: 1,
  remark: '',
}
</script>
