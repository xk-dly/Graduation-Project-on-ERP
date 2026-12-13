<template>
  <SimpleCrudPage
    title="职位管理"
    subtitle="岗位、薪级、工作范围与基础工时单价"
    permission-prefix="hr:position"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :default-form="defaultForm"
    search-placeholder="职位编码 / 名称"
  />
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createPosition,
  deletePosition,
  pagePositions,
  updatePosition,
} from '@/api/hr'
import { getDeptTree } from '@/api/system'

const deptTree = ref([])
const api = {
  page: pagePositions,
  create: createPosition,
  update: updatePosition,
  delete: deletePosition,
}

const columns = [
  { prop: 'positionCode', label: '职位编码', minWidth: 130 },
  { prop: 'positionName', label: '职位名称', minWidth: 150 },
  { prop: 'positionLevel', label: '薪级', width: 90 },
  { prop: 'baseHourRate', label: '基础工时单价', width: 130 },
  { prop: 'deptName', label: '所属部门', minWidth: 130 },
  { prop: 'workScope', label: '工作范围', minWidth: 160, showOverflowTooltip: true },
  { prop: 'status', label: '状态', width: 90, type: 'status' },
]

const formFields = computed(() => [
  { prop: 'positionCode', label: '职位编码', required: true },
  { prop: 'positionName', label: '职位名称', required: true },
  { prop: 'positionLevel', label: '薪级', placeholder: '如 M1 / P3' },
  { prop: 'baseHourRate', label: '基础工时单价', type: 'number', min: 0, step: 0.01, precision: 4 },
  { prop: 'workScope', label: '工作范围' },
  {
    prop: 'deptId',
    label: '所属部门',
    type: 'treeSelect',
    data: deptTree.value,
    props: { label: 'deptName', children: 'children' },
  },
  { prop: 'status', label: '状态', type: 'switch' },
  { prop: 'remark', label: '备注', type: 'textarea' },
])

const defaultForm = {
  positionCode: '',
  positionName: '',
  positionLevel: '',
  baseHourRate: 0,
  workScope: '',
  deptId: null,
  status: 1,
  remark: '',
}

onMounted(async () => {
  deptTree.value = await getDeptTree()
})
</script>
