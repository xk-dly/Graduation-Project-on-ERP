<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增流水</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="itemId" label="物料ID" width="80" align="center" />
      <el-table-column prop="warehouseId" label="仓库ID" width="80" align="center" />
      <el-table-column prop="movementType" label="类型" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="typeMap[row.movementType]?.type">{{ typeMap[row.movementType]?.label }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="quantity" label="变动数量" width="90" align="center" />
      <el-table-column prop="beforeQuantity" label="变动前" width="80" />
      <el-table-column prop="afterQuantity" label="变动后" width="80" />
      <el-table-column prop="referenceType" label="关联类型" width="100" />
      <el-table-column prop="referenceId" label="关联单ID" width="80" align="center" />
      <el-table-column prop="remark" label="备注" min-width="150" />
      <el-table-column prop="createdAt" label="时间" width="155" />
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑流水' : '新增流水'" width="550px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="物料ID"><el-input-number v-model="form.itemId" :min="1" /></el-form-item>
        <el-form-item label="仓库ID"><el-input-number v-model="form.warehouseId" :min="1" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.movementType"><el-option :value="1" label="入库" /><el-option :value="2" label="出库" /><el-option :value="3" label="调整" /></el-select>
        </el-form-item>
        <el-form-item label="变动数量"><el-input-number v-model="form.quantity" /></el-form-item>
        <el-form-item label="变动前数量"><el-input-number v-model="form.beforeQuantity" :min="0" /></el-form-item>
        <el-form-item label="变动后数量"><el-input-number v-model="form.afterQuantity" :min="0" /></el-form-item>
        <el-form-item label="关联类型"><el-input v-model="form.referenceType" /></el-form-item>
        <el-form-item label="关联单ID"><el-input-number v-model="form.referenceId" :min="0" /></el-form-item>
        <el-form-item label="操作人ID"><el-input-number v-model="form.operatorId" :min="1" /></el-form-item>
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
import { getStockMovementList, addStockMovement, updateStockMovement, deleteStockMovement } from '@/api/stockMovements'
const typeMap = { 1: { label: '入库', type: 'success' }, 2: { label: '出库', type: 'warning' }, 3: { label: '调整', type: 'info' } }
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { itemId: 1, warehouseId: 1, movementType: 1, quantity: 0, beforeQuantity: 0, afterQuantity: 0, referenceType: '', referenceId: 0, operatorId: 1, remark: '' }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getStockMovementList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateStockMovement(form.value) : await addStockMovement(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteStockMovement(row.movementId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
