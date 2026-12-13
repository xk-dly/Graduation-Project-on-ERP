<template>
  <SimpleCrudPage
    title="供应商管理"
    subtitle="供应商档案、联系人与付款条款"
    permission-prefix="masterdata:supplier"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :default-form="defaultForm"
    search-placeholder="供应商编码 / 名称 / 联系人"
  />
</template>

<script setup>
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createSupplier,
  deleteSupplier,
  pageSuppliers,
  updateSupplier,
} from '@/api/masterdata'

const api = {
  page: pageSuppliers,
  create: createSupplier,
  update: updateSupplier,
  delete: deleteSupplier,
}

const columns = [
  { prop: 'supplierCode', label: '供应商编码', minWidth: 140 },
  { prop: 'supplierName', label: '供应商名称', minWidth: 180 },
  { prop: 'contactPerson', label: '联系人', width: 110 },
  { prop: 'phone', label: '联系电话', minWidth: 130 },
  { prop: 'paymentTerms', label: '付款条款', minWidth: 130 },
  { prop: 'status', label: '状态', width: 90, type: 'status' },
]

const formFields = [
  { prop: 'supplierCode', label: '供应商编码', required: true },
  { prop: 'supplierName', label: '供应商名称', required: true },
  { prop: 'contactPerson', label: '联系人' },
  { prop: 'phone', label: '联系电话' },
  { prop: 'email', label: '邮箱' },
  { prop: 'address', label: '地址' },
  { prop: 'paymentTerms', label: '付款条款' },
  { prop: 'status', label: '状态', type: 'switch' },
  { prop: 'remark', label: '备注', type: 'textarea' },
]

const defaultForm = {
  supplierCode: '',
  supplierName: '',
  contactPerson: '',
  phone: '',
  email: '',
  address: '',
  paymentTerms: '',
  status: 1,
  remark: '',
}
</script>
