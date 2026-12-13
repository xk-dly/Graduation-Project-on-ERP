<template>
  <SimpleCrudPage
    title="工作中心"
    subtitle="车间/产线/工位、日产能与机器工时费率"
    permission-prefix="masterdata:workCenter"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :default-form="defaultForm"
    search-placeholder="工作中心编码 / 名称"
  />
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createWorkCenter,
  deleteWorkCenter,
  pageWorkCenters,
  updateWorkCenter,
} from '@/api/masterdata'
import { getDeptTree } from '@/api/system'

const deptTree = ref([])
const api = {
  page: pageWorkCenters,
  create: createWorkCenter,
  update: updateWorkCenter,
  delete: deleteWorkCenter,
}

const typeText = (row) => ({ 1: '车间', 2: '产线', 3: '工位' }[row.centerType] || '-')
const columns = [
  { prop: 'centerCode', label: '编码', minWidth: 130 },
  { prop: 'centerName', label: '名称', minWidth: 160 },
  { prop: 'deptName', label: '所属部门', minWidth: 130 },
  { prop: 'centerType', label: '类型', width: 90, formatter: typeText },
  { prop: 'capacityPerDay', label: '日产能(小时)', width: 130 },
  { prop: 'machineHourRate', label: '机器费率', width: 120 },
  { prop: 'status', label: '状态', width: 90, type: 'status' },
]

const formFields = computed(() => [
  { prop: 'centerCode', label: '工作中心编码', required: true },
  { prop: 'centerName', label: '工作中心名称', required: true },
  {
    prop: 'deptId',
    label: '所属部门',
    type: 'treeSelect',
    data: deptTree.value,
    props: { label: 'deptName', children: 'children' },
  },
  {
    prop: 'centerType',
    label: '类型',
    type: 'select',
    options: [
      { value: 1, label: '车间' },
      { value: 2, label: '产线' },
      { value: 3, label: '工位' },
    ],
  },
  { prop: 'capacityPerDay', label: '日产能(小时)', type: 'number', min: 0, step: 0.5, precision: 2 },
  { prop: 'machineHourRate', label: '机器工时费率', type: 'number', min: 0, step: 0.01, precision: 4 },
  { prop: 'status', label: '状态', type: 'switch' },
  { prop: 'remark', label: '备注', type: 'textarea' },
])

const defaultForm = {
  centerCode: '',
  centerName: '',
  deptId: null,
  centerType: 1,
  capacityPerDay: 8,
  machineHourRate: 0,
  status: 1,
  remark: '',
}

onMounted(async () => {
  deptTree.value = await getDeptTree()
})
</script>
