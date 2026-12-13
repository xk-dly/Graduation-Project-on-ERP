<template>
  <SimpleCrudPage
    title="工序管理"
    subtitle="工序划分、标准工时、设备类型与默认工作中心"
    permission-prefix="masterdata:process"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :extra-filters="extraFilters"
    :default-form="defaultForm"
    search-placeholder="工序编码 / 名称"
  />
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createProcess,
  deleteProcess,
  pageProcesses,
  pageWorkCenters,
  updateProcess,
} from '@/api/masterdata'

const workCenterOptions = ref([])

const api = {
  page: pageProcesses,
  create: createProcess,
  update: updateProcess,
  delete: deleteProcess,
}

const typeText = (row) =>
  ({ 1: '机加工', 2: '组装', 3: '检验', 4: '包装', 5: '其他' }[row.processType] || '-')

const columns = [
  { prop: 'processCode', label: '工序编码', minWidth: 130 },
  { prop: 'processName', label: '工序名称', minWidth: 140 },
  { prop: 'processType', label: '类型', width: 100, formatter: typeText },
  { prop: 'standardHours', label: '标准工时', width: 110 },
  { prop: 'machineType', label: '设备类型', minWidth: 120 },
  { prop: 'workCenterName', label: '工作中心', minWidth: 130 },
  { prop: 'status', label: '状态', width: 90, type: 'status' },
]

const formFields = computed(() => [
  { prop: 'processCode', label: '工序编码', required: true },
  { prop: 'processName', label: '工序名称', required: true },
  {
    prop: 'processType',
    label: '工序类型',
    type: 'select',
    required: true,
    options: [
      { value: 1, label: '机加工' },
      { value: 2, label: '组装' },
      { value: 3, label: '检验' },
      { value: 4, label: '包装' },
      { value: 5, label: '其他' },
    ],
  },
  { prop: 'standardHours', label: '标准工时', type: 'number', min: 0, step: 0.01, precision: 4 },
  { prop: 'machineType', label: '设备类型' },
  { prop: 'workCenterId', label: '工作中心', type: 'select', options: workCenterOptions.value },
  { prop: 'description', label: '说明', type: 'textarea' },
  { prop: 'status', label: '状态', type: 'switch' },
])

const extraFilters = computed(() => [
  { prop: 'workCenterId', label: '工作中心', options: workCenterOptions.value },
])

const defaultForm = {
  processCode: '',
  processName: '',
  processType: 1,
  standardHours: 0,
  machineType: '',
  workCenterId: null,
  description: '',
  status: 1,
}

onMounted(async () => {
  const data = await pageWorkCenters({ page: 1, pageSize: 1000 })
  workCenterOptions.value = (data.list || []).map((item) => ({
    value: item.id,
    label: item.centerName,
  }))
})
</script>
