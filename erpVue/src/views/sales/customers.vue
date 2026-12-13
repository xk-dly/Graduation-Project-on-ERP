<template>
  <SimpleCrudPage
    title="客户管理"
    subtitle="客户档案、联系人与信用额度"
    permission-prefix="sales:customer"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :default-form="defaultForm"
    search-placeholder="客户编码 / 名称 / 联系人"
  />
</template>

<script setup>
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createCustomer,
  deleteCustomer,
  pageCustomers,
  updateCustomer,
} from '@/api/sales'

const api = {
  page: pageCustomers,
  create: createCustomer,
  update: updateCustomer,
  delete: deleteCustomer,
}

const columns = [
  { prop: 'customerCode', label: '客户编码', minWidth: 130 },
  { prop: 'customerName', label: '客户名称', minWidth: 200 },
  { prop: 'contactPerson', label: '联系人', width: 110 },
  { prop: 'phone', label: '联系电话', minWidth: 130 },
  { prop: 'creditLimit', label: '信用额度', width: 120, formatter: (row) => Number(row.creditLimit || 0).toFixed(2) },
  { prop: 'status', label: '状态', width: 90, type: 'status' },
]

const formFields = [
  { prop: 'customerCode', label: '客户编码', required: true },
  { prop: 'customerName', label: '客户名称', required: true },
  { prop: 'contactPerson', label: '联系人' },
  { prop: 'phone', label: '联系电话' },
  { prop: 'email', label: '邮箱' },
  { prop: 'address', label: '地址' },
  { prop: 'creditLimit', label: '信用额度', type: 'number', min: 0, precision: 2 },
  { prop: 'status', label: '状态', type: 'switch' },
  { prop: 'remark', label: '备注', type: 'textarea' },
]

const defaultForm = {
  customerCode: '',
  customerName: '',
  contactPerson: '',
  phone: '',
  email: '',
  address: '',
  creditLimit: 0,
  status: 1,
  remark: '',
}
</script>
