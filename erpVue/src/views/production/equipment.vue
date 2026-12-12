<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增设备</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="equipmentCode" label="设备编码" width="130" />
      <el-table-column prop="equipmentName" label="设备名称" min-width="150" />
      <el-table-column prop="model" label="型号" min-width="140" />
      <el-table-column prop="manufacturer" label="制造商" min-width="150" />
      <el-table-column prop="purchaseDate" label="购买日期" width="110" align="center" />
      <el-table-column prop="location" label="位置" min-width="160" />
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }"><el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.label }}</el-tag></template>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑设备' : '新增设备'" width="550px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="设备编码"><el-input v-model="form.equipmentCode" /></el-form-item>
        <el-form-item label="设备名称"><el-input v-model="form.equipmentName" /></el-form-item>
        <el-form-item label="型号"><el-input v-model="form.model" /></el-form-item>
        <el-form-item label="制造商"><el-input v-model="form.manufacturer" /></el-form-item>
        <el-form-item label="购买日期"><el-date-picker v-model="form.purchaseDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="位置"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status"><el-option :value="1" label="正常" /><el-option :value="2" label="维修中" /><el-option :value="3" label="报废" /></el-select>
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
import { getEquipmentList, addEquipment, updateEquipment, deleteEquipment } from '@/api/productionEquipment'
const statusMap = { 1: { label: '正常', type: 'success' }, 2: { label: '维修中', type: 'warning' }, 3: { label: '报废', type: 'danger' } }
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { equipmentCode: '', equipmentName: '', model: '', manufacturer: '', purchaseDate: '', location: '', status: 1 }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getEquipmentList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateEquipment(form.value) : await addEquipment(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteEquipment(row.equipmentId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
