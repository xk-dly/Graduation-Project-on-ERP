<template>
  <SimpleCrudPage
    title="设备管理"
    subtitle="生产设备档案、所属工作中心与运行状态"
    permission-prefix="production:equipment"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :extra-filters="extraFilters"
    :status-options="statusOptions"
    :default-form="defaultForm"
    search-placeholder="设备编码 / 名称"
  />
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createEquipment,
  deleteEquipment,
  pageEquipments,
  updateEquipment,
} from '@/api/production'
import { pageWorkCenters } from '@/api/masterdata'

const api = {
  page: pageEquipments,
  create: createEquipment,
  update: updateEquipment,
  delete: deleteEquipment,
}

const workCenterOptions = ref([])

const statusOptions = [
  { value: 1, label: '正常' },
  { value: 2, label: '维修中' },
  { value: 3, label: '报废' },
]
const statusText = (row) =>
  statusOptions.find((item) => item.value === row.status)?.label || '-'

const columns = [
  { prop: 'equipmentCode', label: '设备编码', minWidth: 130 },
  { prop: 'equipmentName', label: '设备名称', minWidth: 160 },
  { prop: 'model', label: '型号', width: 120 },
  { prop: 'manufacturer', label: '制造商', minWidth: 140 },
  { prop: 'workCenterName', label: '工作中心', minWidth: 130 },
  { prop: 'location', label: '存放位置', minWidth: 120 },
  { prop: 'status', label: '状态', width: 90, formatter: statusText },
]

const formFields = computed(() => [
  { prop: 'equipmentCode', label: '设备编码', required: true },
  { prop: 'equipmentName', label: '设备名称', required: true },
  { prop: 'model', label: '型号' },
  { prop: 'manufacturer', label: '制造商' },
  { prop: 'purchaseDate', label: '购买日期', type: 'date' },
  { prop: 'location', label: '存放位置' },
  { prop: 'workCenterId', label: '工作中心', type: 'select', options: workCenterOptions.value },
  {
    prop: 'status',
    label: '状态',
    type: 'select',
    options: [
      { value: 1, label: '正常' },
      { value: 2, label: '维修中' },
      { value: 3, label: '报废' },
    ],
  },
  { prop: 'remark', label: '备注', type: 'textarea' },
])

const extraFilters = computed(() => [
  { prop: 'workCenterId', label: '工作中心', options: workCenterOptions.value },
])

const defaultForm = {
  equipmentCode: '',
  equipmentName: '',
  model: '',
  manufacturer: '',
  purchaseDate: null,
  location: '',
  workCenterId: null,
  status: 1,
  remark: '',
}

onMounted(async () => {
  const data = await pageWorkCenters({ page: 1, pageSize: 200 })
  workCenterOptions.value = (data.list || []).map((item) => ({
    value: item.id,
    label: `${item.centerCode} - ${item.centerName}`,
  }))
})
</script>
