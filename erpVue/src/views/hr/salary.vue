<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增工资</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="employeeId" label="员工ID" width="80" align="center" />
      <el-table-column prop="salaryDate" label="工资月份" width="100" align="center" />
      <el-table-column label="基本工资" width="130" align="right"><template #default="{ row }">￥{{ row.baseSalary }}</template></el-table-column>
      <el-table-column label="奖金" width="130" align="right"><template #default="{ row }">￥{{ row.bonus }}</template></el-table-column>
      <el-table-column label="扣款" width="130" align="right"><template #default="{ row }">￥{{ row.deduction }}</template></el-table-column>
      <el-table-column label="个税" width="130" align="right"><template #default="{ row }">￥{{ row.tax }}</template></el-table-column>
      <el-table-column label="实发金额" width="130" align="right"><template #default="{ row }">￥{{ row.actualAmount }}</template></el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }"><el-tag :type="row.status ? 'success' : 'info'">{{ row.status ? '已发放' : '未发放' }}</el-tag></template>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑工资' : '新增工资'" width="550px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="员工ID"><el-input-number v-model="form.employeeId" :min="1" /></el-form-item>
        <el-form-item label="工资月份"><el-date-picker v-model="form.salaryDate" type="month" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="基本工资"><el-input-number v-model="form.baseSalary" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="奖金"><el-input-number v-model="form.bonus" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="扣款"><el-input-number v-model="form.deduction" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="个税"><el-input-number v-model="form.tax" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="实发金额"><el-input-number v-model="form.actualAmount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="已发放" inactive-text="未发放" /></el-form-item>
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
import { getSalaryList, addSalary, updateSalary, deleteSalary } from '@/api/salary'
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { employeeId: 1, salaryDate: '', baseSalary: 0, bonus: 0, deduction: 0, tax: 0, actualAmount: 0, status: 0 }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getSalaryList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateSalary(form.value) : await addSalary(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteSalary(row.salaryId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
