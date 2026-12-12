<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增供应商</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="supplierCode" label="供应商编码" width="130" />
      <el-table-column prop="supplierName" label="供应商名称" min-width="150" />
      <el-table-column prop="contactPerson" label="联系人" width="100" />
      <el-table-column prop="phone" label="联系电话" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="160" />
      <el-table-column prop="paymentTerms" label="付款条款" width="120" />
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }"><el-tag :type="row.status ? 'success' : 'info'">{{
          row.status ? '启用' : '禁用'
            }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑供应商' : '新增供应商'" width="600px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="供应商编码"><el-input v-model="form.supplierCode" /></el-form-item>
        <el-form-item label="供应商名称"><el-input v-model="form.supplierName" /></el-form-item>
        <el-form-item label="联系人"><el-input v-model="form.contactPerson" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="付款条款"><el-input v-model="form.paymentTerms" /></el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSupplierList, addSupplier, updateSupplier, deleteSupplier } from '@/api/suppliers'
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = {
  supplierCode: '',
  supplierName: '',
  contactPerson: '',
  phone: '',
  email: '',
  address: '',
  paymentTerms: '',
  status: 1,
}
const form = ref({ ...defaultForm })
const fetchList = async () => {
  loading.value = true
  try {
    list.value = await getSupplierList()
  } finally {
    loading.value = false
  }
}
const handleAdd = () => {
  isEdit.value = false
  form.value = { ...defaultForm }
  dialogVisible.value = true
}
const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}
const handleSave = async () => {
  isEdit.value ? await updateSupplier(form.value) : await addSupplier(form.value)
  ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
  dialogVisible.value = false
  await fetchList()
}
const handleDelete = async (row) => {
  await deleteSupplier(row.supplierId)
  ElMessage.success('删除成功')
  await fetchList()
}
onMounted(fetchList)
</script>
