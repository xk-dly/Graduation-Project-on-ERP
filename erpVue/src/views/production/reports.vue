<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增报表</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="reportDate" label="报表日期" width="110" align="center" />
      <el-table-column prop="totalOrders" label="总工单数" width="100" align="center" />
      <el-table-column prop="completedOrders" label="已完成" width="90" align="center" />
      <el-table-column prop="totalProduction" label="总产量" width="90" align="center" />
      <el-table-column label="材料成本" width="130" align="right"><template #default="{ row }">￥{{ row.totalMaterialCost }}</template></el-table-column>
      <el-table-column label="人工成本" width="130" align="right"><template #default="{ row }">￥{{ row.totalLaborCost }}</template></el-table-column>
      <el-table-column label="总成本" width="130" align="right"><template #default="{ row }">￥{{ row.totalCost }}</template></el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="155" />
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑报表' : '新增报表'" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="报表日期"><el-date-picker v-model="form.reportDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="总工单数"><el-input-number v-model="form.totalOrders" :min="0" /></el-form-item>
        <el-form-item label="已完成工单数"><el-input-number v-model="form.completedOrders" :min="0" /></el-form-item>
        <el-form-item label="总产量"><el-input-number v-model="form.totalProduction" :min="0" /></el-form-item>
        <el-form-item label="材料成本"><el-input-number v-model="form.totalMaterialCost" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="人工成本"><el-input-number v-model="form.totalLaborCost" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="设备损耗成本"><el-input-number v-model="form.totalEquipmentCost" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="总成本"><el-input-number v-model="form.totalCost" :min="0" :precision="2" /></el-form-item>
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
import { getReportList, addReport, updateReport, deleteReport } from '@/api/productionReports'
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { reportDate: '', totalOrders: 0, completedOrders: 0, totalProduction: 0, totalMaterialCost: 0, totalLaborCost: 0, totalEquipmentCost: 0, totalCost: 0 }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getReportList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateReport(form.value) : await addReport(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteReport(row.reportId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
