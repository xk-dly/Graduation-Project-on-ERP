<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增库存记录</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="itemId" label="物料ID" width="80" align="center" />
      <el-table-column prop="warehouseId" label="仓库ID" width="80" align="center" />
      <el-table-column prop="quantity" label="库存数量" width="90" align="center" />
      <el-table-column prop="reservedQuantity" label="预留数量" width="90" align="center" />
      <el-table-column prop="availableQuantity" label="可用数量" width="90" align="center" />
      <el-table-column prop="lastUpdatedAt" label="最后更新" width="155" />
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑库存' : '新增库存'" width="500px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="物料ID"><el-input-number v-model="form.itemId" :min="1" /></el-form-item>
        <el-form-item label="仓库ID"><el-input-number v-model="form.warehouseId" :min="1" /></el-form-item>
        <el-form-item label="库存数量"><el-input-number v-model="form.quantity" :min="0" /></el-form-item>
        <el-form-item label="预留数量"><el-input-number v-model="form.reservedQuantity" :min="0" /></el-form-item>
        <el-form-item label="可用数量"><el-input-number v-model="form.availableQuantity" :min="0" /></el-form-item>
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
import { getInventoryList, addInventory, updateInventory, deleteInventory } from '@/api/inventory'
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { itemId: 1, warehouseId: 1, quantity: 0, reservedQuantity: 0, availableQuantity: 0 }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getInventoryList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateInventory(form.value) : await addInventory(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteInventory(row.inventoryId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
