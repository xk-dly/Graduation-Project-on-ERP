<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增应收</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="orderId" label="销售单ID" width="80" align="center" />
      <el-table-column prop="customerId" label="客户ID" width="80" align="center" />
      <el-table-column label="应收金额" width="130" align="right"><template #default="{ row }">￥{{ row.amount }}</template></el-table-column>
      <el-table-column label="已收金额" width="130" align="right"><template #default="{ row }">￥{{ row.paidAmount }}</template></el-table-column>
      <el-table-column label="余额" width="130" align="right"><template #default="{ row }">￥{{ row.balanceAmount }}</template></el-table-column>
      <el-table-column prop="dueDate" label="到期日期" width="110" align="center" />
      <el-table-column prop="paymentStatus" label="收款状态" width="90" align="center">
        <template #default="{ row }"><el-tag :type="paymentStatusMap[row.paymentStatus]?.type">{{ paymentStatusMap[row.paymentStatus]?.label }}</el-tag></template>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑应收' : '新增应收'" width="550px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="销售单ID"><el-input-number v-model="form.orderId" :min="1" /></el-form-item>
        <el-form-item label="客户ID"><el-input-number v-model="form.customerId" :min="1" /></el-form-item>
        <el-form-item label="应收金额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="已收金额"><el-input-number v-model="form.paidAmount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="余额"><el-input-number v-model="form.balanceAmount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="到期日期"><el-date-picker v-model="form.dueDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="收款状态">
          <el-select v-model="form.paymentStatus"><el-option :value="0" label="未付" /><el-option :value="1" label="部分收款" /><el-option :value="2" label="已收清" /></el-select>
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
import { getReceivableList, addReceivable, updateReceivable, deleteReceivable } from '@/api/receivables'
const paymentStatusMap = { 0: { label: '未付', type: 'danger' }, 1: { label: '部分收款', type: 'warning' }, 2: { label: '已收清', type: 'success' } }
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { orderId: 1, customerId: 1, amount: 0, paidAmount: 0, balanceAmount: 0, dueDate: '', paymentStatus: 0 }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getReceivableList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateReceivable(form.value) : await addReceivable(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteReceivable(row.receivableId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
