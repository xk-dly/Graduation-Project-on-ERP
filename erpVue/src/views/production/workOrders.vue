<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增工单</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="orderNo" label="工单号" width="130" />
      <el-table-column prop="productId" label="产品ID" width="80" align="center" />
      <el-table-column prop="quantity" label="计划产量" width="90" align="center" />
      <el-table-column prop="plannedStartDate" label="计划开始" width="110" align="center" />
      <el-table-column prop="plannedEndDate" label="计划结束" width="110" align="center" />
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }"><el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.label }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="priority" label="优先级" width="80" align="center">
        <template #default="{ row }"><el-tag :type="row.priority === 2 ? 'danger' : 'info'">{{ row.priority === 2 ? '紧急' : '普通' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="150" />
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑工单' : '新增工单'" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="工单号"><el-input v-model="form.orderNo" /></el-form-item>
        <el-form-item label="产品ID"><el-input-number v-model="form.productId" :min="1" /></el-form-item>
        <el-form-item label="计划产量"><el-input-number v-model="form.quantity" :min="1" /></el-form-item>
        <el-form-item label="计划开始"><el-date-picker v-model="form.plannedStartDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="计划结束"><el-date-picker v-model="form.plannedEndDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status"><el-option :value="0" label="待生产" /><el-option :value="1" label="生产中" /><el-option :value="2" label="已完成" /><el-option :value="3" label="已取消" /></el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="form.priority"><el-option :value="1" label="普通" /><el-option :value="2" label="紧急" /></el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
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
import { getWorkOrderList, addWorkOrder, updateWorkOrder, deleteWorkOrder } from '@/api/workOrders'
const statusMap = { 0: { label: '待生产', type: 'info' }, 1: { label: '生产中', type: 'warning' }, 2: { label: '已完成', type: 'success' }, 3: { label: '已取消', type: 'danger' } }
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { orderNo: '', productId: 1, quantity: 1, plannedStartDate: '', plannedEndDate: '', actualStartDate: '', actualEndDate: '', status: 0, priority: 1, remark: '' }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getWorkOrderList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateWorkOrder(form.value) : await addWorkOrder(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteWorkOrder(row.orderId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
