<template>
  <SimpleCrudPage
    title="仓库管理"
    subtitle="仓库编码、位置、管理员与容量"
    permission-prefix="masterdata:warehouse"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :default-form="defaultForm"
    search-placeholder="仓库编码 / 名称"
  />
</template>

<script setup>
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createWarehouse,
  deleteWarehouse,
  pageWarehouses,
  updateWarehouse,
} from '@/api/masterdata'

const api = {
  page: pageWarehouses,
  create: createWarehouse,
  update: updateWarehouse,
  delete: deleteWarehouse,
}

const columns = [
  { prop: 'warehouseCode', label: '仓库编码', minWidth: 130 },
  { prop: 'warehouseName', label: '仓库名称', minWidth: 160 },
  { prop: 'location', label: '位置', minWidth: 150 },
  { prop: 'managerId', label: '管理员ID', width: 110 },
  { prop: 'capacity', label: '容量', width: 110 },
  { prop: 'status', label: '状态', width: 90, type: 'status' },
]

const formFields = [
  { prop: 'warehouseCode', label: '仓库编码', required: true },
  { prop: 'warehouseName', label: '仓库名称', required: true },
  { prop: 'location', label: '仓库位置' },
  { prop: 'managerId', label: '管理员ID', type: 'number', min: 0 },
  { prop: 'capacity', label: '容量', type: 'number', min: 0, step: 0.01, precision: 2 },
  { prop: 'status', label: '状态', type: 'switch' },
  { prop: 'remark', label: '备注', type: 'textarea' },
]

const defaultForm = {
  warehouseCode: '',
  warehouseName: '',
  location: '',
  managerId: null,
  capacity: 0,
  status: 1,
  remark: '',
}
</script>
