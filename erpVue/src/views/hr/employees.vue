<template>
  <SimpleCrudPage
    title="员工管理"
    subtitle="员工档案、部门归属、职位、入职离职与工作范围"
    permission-prefix="hr:employee"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :extra-filters="extraFilters"
    :status-options="statusOptions"
    :default-form="defaultForm"
    search-placeholder="员工编号 / 姓名 / 手机号"
  />
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createEmployee,
  deleteEmployee,
  pageEmployees,
  pagePositions,
  updateEmployee,
} from '@/api/hr'
import { getDeptTree } from '@/api/system'

const deptTree = ref([])
const deptOptions = ref([])
const positionOptions = ref([])

const api = {
  page: pageEmployees,
  create: createEmployee,
  update: updateEmployee,
  delete: deleteEmployee,
}

const statusOptions = [
  { value: 1, label: '在职' },
  { value: 0, label: '离职' },
]

const genderText = (row) => (row.gender === 0 ? '女' : '男')
const statusText = (row) => (row.status === 1 ? '在职' : '离职')

const columns = [
  { prop: 'employeeNo', label: '员工编号', minWidth: 120 },
  { prop: 'name', label: '姓名', width: 100 },
  { prop: 'gender', label: '性别', width: 70, formatter: genderText },
  { prop: 'deptName', label: '部门', minWidth: 120 },
  { prop: 'positionName', label: '职位', minWidth: 120 },
  { prop: 'phone', label: '手机号', minWidth: 130 },
  { prop: 'hireDate', label: '入职日期', width: 120 },
  { prop: 'status', label: '状态', width: 80, formatter: statusText },
]

const formFields = computed(() => [
  { prop: 'employeeNo', label: '员工编号', required: true },
  { prop: 'name', label: '姓名', required: true },
  {
    prop: 'gender',
    label: '性别',
    type: 'select',
    options: [
      { value: 1, label: '男' },
      { value: 0, label: '女' },
    ],
  },
  { prop: 'idCard', label: '身份证号' },
  { prop: 'birthDate', label: '出生日期', type: 'date' },
  { prop: 'phone', label: '手机号' },
  { prop: 'email', label: '邮箱' },
  {
    prop: 'deptId',
    label: '所属部门',
    type: 'treeSelect',
    data: deptTree.value,
    props: { label: 'deptName', children: 'children' },
  },
  { prop: 'positionId', label: '职位', type: 'select', options: positionOptions.value },
  { prop: 'hireDate', label: '入职日期', type: 'date' },
  { prop: 'leaveDate', label: '离职日期', type: 'date' },
  {
    prop: 'status',
    label: '状态',
    type: 'select',
    options: [
      { value: 1, label: '在职' },
      { value: 0, label: '离职' },
    ],
  },
  { prop: 'workScope', label: '工作范围' },
  { prop: 'remark', label: '备注', type: 'textarea' },
])

const extraFilters = computed(() => [
  { prop: 'deptId', label: '部门', options: deptOptions.value },
  { prop: 'positionId', label: '职位', options: positionOptions.value },
])

const defaultForm = {
  employeeNo: '',
  name: '',
  gender: 1,
  idCard: '',
  birthDate: null,
  phone: '',
  email: '',
  deptId: null,
  positionId: null,
  hireDate: null,
  leaveDate: null,
  status: 1,
  workScope: '',
  remark: '',
}

function flatten(nodes, result = []) {
  for (const node of nodes || []) {
    result.push({ value: node.id, label: node.deptName })
    if (node.children?.length) flatten(node.children, result)
  }
  return result
}

onMounted(async () => {
  const [depts, positions] = await Promise.all([
    getDeptTree(),
    pagePositions({ page: 1, pageSize: 1000 }),
  ])
  deptTree.value = depts
  deptOptions.value = flatten(depts)
  positionOptions.value = (positions.list || []).map((item) => ({
    value: item.id,
    label: item.positionName,
  }))
})
</script>
