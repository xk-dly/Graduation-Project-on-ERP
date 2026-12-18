<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增成本记录</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="orderId" label="订单ID" width="80" align="center" />
      <el-table-column prop="orderType" label="订单类型" width="100" align="center">
        <template #default="{ row }"><el-tag>{{ row.orderType === 'sales' ? '销售' : '采购' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="预计成本" width="130" align="right"><template #default="{ row }">￥{{ row.estimatedCost }}</template></el-table-column>
      <el-table-column label="实际成本" width="130" align="right"><template #default="{ row }">￥{{ row.actualCost }}</template></el-table-column>
      <el-table-column label="材料成本" width="130" align="right"><template #default="{ row }">￥{{ row.materialCost }}</template></el-table-column>
      <el-table-column label="人工成本" width="130" align="right"><template #default="{ row }">￥{{ row.laborCost }}</template></el-table-column>
      <el-table-column label="利润率" width="90"><template #default="{ row }">{{ row.profitMargin }}%</template></el-table-column>
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑成本' : '新增成本'" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="订单ID"><el-input-number controls-position="right" v-model="form.orderId" :min="1" /></el-form-item>
        <el-form-item label="订单类型">
          <el-select v-model="form.orderType"><el-option value="sales" label="销售" /><el-option value="purchase" label="采购" /></el-select>
        </el-form-item>
        <el-form-item label="预计成本"><el-input-number controls-position="right" v-model="form.estimatedCost" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="实际成本"><el-input-number controls-position="right" v-model="form.actualCost" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="材料成本"><el-input-number controls-position="right" v-model="form.materialCost" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="人工成本"><el-input-number controls-position="right" v-model="form.laborCost" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="设备损耗"><el-input-number controls-position="right" v-model="form.equipmentCost" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="间接费用"><el-input-number controls-position="right" v-model="form.overheadCost" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="利润率(%)"><el-input-number controls-position="right" v-model="form.profitMargin" :min="0" :precision="2" /></el-form-item>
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
import { getOrderCostList, addOrderCost, updateOrderCost, deleteOrderCost } from '@/api/orderCosts'
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { orderId: 1, orderType: 'sales', estimatedCost: 0, actualCost: 0, materialCost: 0, laborCost: 0, equipmentCost: 0, overheadCost: 0, profitMargin: 0 }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getOrderCostList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateOrderCost(form.value) : await addOrderCost(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteOrderCost(row.costId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
