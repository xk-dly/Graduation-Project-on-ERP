<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增记录</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="employeeId" label="员工ID" width="80" align="center" />
      <el-table-column prop="orderId" label="工单ID" width="80" align="center" />
      <el-table-column prop="equipmentId" label="设备ID" width="80" align="center" />
      <el-table-column prop="productId" label="产品ID" width="80" align="center" />
      <el-table-column prop="quantity" label="产量" width="90" align="center" />
      <el-table-column prop="qualityRate" label="合格率" width="80" align="center">
        <template #default="{ row }">{{ row.qualityRate }}%</template>
      </el-table-column>
      <el-table-column prop="workHours" label="工时(h)" width="80" align="center" />
      <el-table-column prop="remark" label="备注" min-width="150" />
      <el-table-column prop="createdAt" label="时间" min-width="155" />
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑记录' : '新增记录'" width="550px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="员工ID"><el-input-number controls-position="right" v-model="form.employeeId" :min="1" /></el-form-item>
        <el-form-item label="工单ID"><el-input-number controls-position="right" v-model="form.orderId" :min="1" /></el-form-item>
        <el-form-item label="设备ID"><el-input-number controls-position="right" v-model="form.equipmentId" :min="1" /></el-form-item>
        <el-form-item label="产品ID"><el-input-number controls-position="right" v-model="form.productId" :min="1" /></el-form-item>
        <el-form-item label="产量"><el-input-number controls-position="right" v-model="form.quantity" :min="0" /></el-form-item>
        <el-form-item label="合格率(%)"><el-input-number controls-position="right" v-model="form.qualityRate" :min="0" :max="100" :precision="2" /></el-form-item>
        <el-form-item label="工时(h)"><el-input-number controls-position="right" v-model="form.workHours" :min="0" :precision="2" /></el-form-item>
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
import { getProductionLogList, addProductionLog, updateProductionLog, deleteProductionLog } from '@/api/productionLog'
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { employeeId: 1, orderId: 1, equipmentId: 1, productId: 1, quantity: 0, qualityRate: 100, workHours: 0, remark: '' }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getProductionLogList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateProductionLog(form.value) : await addProductionLog(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteProductionLog(row.logId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
