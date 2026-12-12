<template>
  <div class="page-container">
    <el-row class="toolbar">
      <el-button type="primary" @click="handleAdd">新增打卡</el-button>
    </el-row>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="employeeId" label="员工ID" width="80" align="center" />
      <el-table-column prop="workDate" label="工作日期" width="110" align="center" />
      <el-table-column prop="checkInTime" label="上班时间" width="100" />
      <el-table-column prop="checkOutTime" label="下班时间" width="100" />
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }"><el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.label }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="location" label="打卡位置" min-width="160" />
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑打卡' : '新增打卡'" width="500px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="员工ID"><el-input-number v-model="form.employeeId" :min="1" /></el-form-item>
        <el-form-item label="工作日期"><el-date-picker v-model="form.workDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="上班时间"><el-time-picker v-model="form.checkInTime" value-format="HH:mm:ss" /></el-form-item>
        <el-form-item label="下班时间"><el-time-picker v-model="form.checkOutTime" value-format="HH:mm:ss" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status"><el-option :value="1" label="正常" /><el-option :value="2" label="迟到" /><el-option :value="3" label="早退" /><el-option :value="4" label="缺勤" /></el-select>
        </el-form-item>
        <el-form-item label="位置"><el-input v-model="form.location" /></el-form-item>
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
import { getAttendanceList, addAttendance, updateAttendance, deleteAttendance } from '@/api/employeeAttendance'
const statusMap = { 1: { label: '正常', type: 'success' }, 2: { label: '迟到', type: 'warning' }, 3: { label: '早退', type: 'warning' }, 4: { label: '缺勤', type: 'danger' } }
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const defaultForm = { employeeId: 1, workDate: '', checkInTime: '', checkOutTime: '', status: 1, location: '' }
const form = ref({ ...defaultForm })
const fetchList = async () => { loading.value = true; try { list.value = await getAttendanceList() } finally { loading.value = false } }
const handleAdd = () => { isEdit.value = false; form.value = { ...defaultForm }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => { isEdit.value ? await updateAttendance(form.value) : await addAttendance(form.value); ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; await fetchList() }
const handleDelete = async (row) => { await deleteAttendance(row.attendanceId); ElMessage.success('删除成功'); await fetchList() }
onMounted(fetchList)
</script>
