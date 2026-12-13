<template>
  <SimpleCrudPage
    title="库位管理"
    subtitle="仓库下的库位编码、名称与库区"
    permission-prefix="masterdata:location"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :extra-filters="extraFilters"
    :default-form="defaultForm"
    search-placeholder="库位编码 / 名称"
  />
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createLocation,
  deleteLocation,
  pageLocations,
  pageWarehouses,
  updateLocation,
} from '@/api/masterdata'

const warehouseOptions = ref([])
const api = {
  page: pageLocations,
  create: createLocation,
  update: updateLocation,
  delete: deleteLocation,
}

const columns = [
  { prop: 'warehouseName', label: '仓库', minWidth: 140 },
  { prop: 'locationCode', label: '库位编码', minWidth: 130 },
  { prop: 'locationName', label: '库位名称', minWidth: 160 },
  { prop: 'zone', label: '库区', width: 100 },
  { prop: 'status', label: '状态', width: 90, type: 'status' },
]

const formFields = computed(() => [
  {
    prop: 'warehouseId',
    label: '所属仓库',
    type: 'select',
    required: true,
    options: warehouseOptions.value,
  },
  { prop: 'locationCode', label: '库位编码', required: true },
  { prop: 'locationName', label: '库位名称', required: true },
  { prop: 'zone', label: '库区' },
  { prop: 'status', label: '状态', type: 'switch' },
  { prop: 'remark', label: '备注', type: 'textarea' },
])

const extraFilters = computed(() => [
  { prop: 'warehouseId', label: '仓库', options: warehouseOptions.value },
])

const defaultForm = {
  warehouseId: null,
  locationCode: '',
  locationName: '',
  zone: '',
  status: 1,
  remark: '',
}

onMounted(async () => {
  const data = await pageWarehouses({ page: 1, pageSize: 1000 })
  warehouseOptions.value = (data.list || []).map((item) => ({
    value: item.id,
    label: item.warehouseName,
  }))
})
</script>
