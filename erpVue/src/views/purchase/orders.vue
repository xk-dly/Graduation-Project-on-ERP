<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增采购订单</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="orderNo" label="采购单号" width="130" />
      <el-table-column prop="supplierId" label="供应商ID" width="80" align="center" />
      <el-table-column prop="orderDate" label="下单日期" width="110" align="center" />
      <el-table-column prop="expectedDate" label="预计到货" width="110" align="center" />
      <el-table-column prop="totalAmount" label="总金额" width="130" align="right">
        <template #default="{ row }">￥{{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.label }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="150" />
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该采购订单？" @confirm="handleDelete(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑采购订单' : '新增采购订单'" width="650px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="采购单号"><el-input v-model="form.orderNo" /></el-form-item>
        <el-form-item label="供应商ID"><el-input-number v-model="form.supplierId" :min="1" /></el-form-item>
        <el-form-item label="下单日期"><el-date-picker v-model="form.orderDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="预计到货"><el-date-picker v-model="form.expectedDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="总金额"><el-input-number v-model="form.totalAmount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option :value="0" label="待确认" />
            <el-option :value="1" label="已确认" />
            <el-option :value="2" label="已发货" />
            <el-option :value="3" label="已完成" />
            <el-option :value="4" label="已取消" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作员ID"><el-input-number v-model="form.operatorId" :min="1" /></el-form-item>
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
import { getPurchaseOrderList, addPurchaseOrder, updatePurchaseOrder, deletePurchaseOrder } from '@/api/purchaseOrders'

const statusMap = { 0: { label: '待确认', type: 'info' }, 1: { label: '已确认', type: 'primary' }, 2: { label: '已发货', type: 'warning' }, 3: { label: '已完成', type: 'success' }, 4: { label: '已取消', type: 'danger' } }
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { orderNo: '', supplierId: 1, orderDate: '', expectedDate: '', totalAmount: 0, status: 0, operatorId: 1, remark: '' }
const form = ref({ ...defaultForm })

const fetchList = async () => { loading.value = true; try { list.value = await getPurchaseOrderList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updatePurchaseOrder(form.value) : await addPurchaseOrder(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deletePurchaseOrder(row.orderId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
