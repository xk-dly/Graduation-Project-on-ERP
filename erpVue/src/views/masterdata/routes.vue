<template>
  <SimpleCrudPage
    title="工艺路线"
    subtitle="产品工序顺序、标准工时与工作中心"
    permission-prefix="masterdata:route"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :extra-filters="extraFilters"
    :default-form="defaultForm"
    search-placeholder="产品编码 / 名称"
  />
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createRoute,
  deleteRoute,
  pageBoms,
  pageItems,
  pageProcesses,
  pageRoutes,
  pageWorkCenters,
  updateRoute,
} from '@/api/masterdata'

const itemOptions = ref([])
const processOptions = ref([])
const centerOptions = ref([])
const bomOptions = ref([])

const api = {
  page: pageRoutes,
  create: createRoute,
  update: updateRoute,
  delete: deleteRoute,
}

const columns = [
  { prop: 'itemCode', label: '产品编码', minWidth: 130 },
  { prop: 'itemName', label: '产品名称', minWidth: 140 },
  { prop: 'bomCode', label: 'BOM', minWidth: 130 },
  { prop: 'sequenceNo', label: '顺序', width: 80, align: 'center' },
  { prop: 'processName', label: '工序', minWidth: 120 },
  { prop: 'standardHours', label: '标准工时', width: 110 },
  { prop: 'workCenterName', label: '工作中心', minWidth: 130 },
]

const formFields = computed(() => [
  {
    prop: 'itemId',
    label: '产品',
    type: 'select',
    required: true,
    options: itemOptions.value,
  },
  {
    prop: 'bomId',
    label: 'BOM',
    type: 'select',
    options: bomOptions.value,
  },
  {
    prop: 'processId',
    label: '工序',
    type: 'select',
    required: true,
    options: processOptions.value,
  },
  { prop: 'sequenceNo', label: '工序顺序', type: 'number', required: true, min: 1 },
  { prop: 'standardHours', label: '标准工时', type: 'number', min: 0, step: 0.01, precision: 4 },
  {
    prop: 'workCenterId',
    label: '工作中心',
    type: 'select',
    options: centerOptions.value,
  },
  { prop: 'remark', label: '备注', type: 'textarea' },
])

const extraFilters = computed(() => [
  { prop: 'itemId', label: '产品', options: itemOptions.value },
  { prop: 'processId', label: '工序', options: processOptions.value },
])

const defaultForm = {
  itemId: null,
  bomId: null,
  processId: null,
  sequenceNo: 1,
  standardHours: 0,
  workCenterId: null,
  remark: '',
}

onMounted(async () => {
  const [items, processes, centers, boms] = await Promise.all([
    pageItems({ page: 1, pageSize: 1000 }),
    pageProcesses({ page: 1, pageSize: 1000 }),
    pageWorkCenters({ page: 1, pageSize: 1000 }),
    pageBoms({ page: 1, pageSize: 1000 }),
  ])
  itemOptions.value = (items.list || []).map((item) => ({
    value: item.id,
    label: `${item.itemCode} - ${item.itemName}`,
  }))
  processOptions.value = (processes.list || []).map((item) => ({
    value: item.id,
    label: item.processName,
  }))
  centerOptions.value = (centers.list || []).map((item) => ({
    value: item.id,
    label: item.centerName,
  }))
  bomOptions.value = (boms.list || []).map((item) => ({
    value: item.id,
    label: `${item.bomCode}（${item.parentItemName || ''}）`,
  }))
})
</script>
