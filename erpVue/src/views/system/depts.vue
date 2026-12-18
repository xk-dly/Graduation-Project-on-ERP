<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>部门管理</h2>
        <p>公司、部门、班组树形结构与负责人维护</p>
      </div>
      <el-button
        v-permission="'system:dept:add'"
        type="primary"
        :icon="Plus"
        @click="openCreate"
      >
        新增部门
      </el-button>
    </div>

    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="tree"
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
      >
        <el-table-column prop="deptName" label="部门名称" min-width="220" />
        <el-table-column prop="deptCode" label="部门编码" min-width="140" />
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">{{ deptTypeText(row.deptType) }}</template>
        </el-table-column>
        <el-table-column prop="leaderId" label="负责人ID" width="110" align="center" />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'system:dept:edit'" link type="primary" @click="openEdit(row)">
              编辑
            </el-button>
            <el-button
              v-permission="'system:dept:delete'"
              link
              type="danger"
              @click="removeDept(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑部门' : '新增部门'"
      width="560px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="form.parentId"
            :data="tree"
            :props="{ label: 'deptName', children: 'children' }"
            node-key="id"
            check-strictly
            clearable
            placeholder="顶级部门"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门编码" prop="deptCode">
          <el-input v-model="form.deptCode" />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" />
        </el-form-item>
        <el-form-item label="部门类型">
          <el-select v-model="form.deptType" style="width: 100%">
            <el-option label="公司" :value="1" />
            <el-option label="部门" :value="2" />
            <el-option label="班组" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人ID">
          <el-input-number controls-position="right" v-model="form.leaderId" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number controls-position="right" v-model="form.sortOrder" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { createDept, deleteDept, getDeptTree, updateDept } from '@/api/system'

const loading = ref(false)
const tree = ref([])

function deptTypeText(type) {
  return { 1: '公司', 2: '部门', 3: '班组' }[type] || '-'
}

async function loadTree() {
  loading.value = true
  try {
    tree.value = await getDeptTree()
  } finally {
    loading.value = false
  }
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()
const form = reactive({
  parentId: null,
  deptCode: '',
  deptName: '',
  deptType: 2,
  leaderId: null,
  sortOrder: 0,
  status: 1,
  remark: '',
})
const rules = {
  deptCode: [{ required: true, message: '请输入部门编码', trigger: 'blur' }],
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
}

function resetForm() {
  Object.assign(form, {
    parentId: null,
    deptCode: '',
    deptName: '',
    deptType: 2,
    leaderId: null,
    sortOrder: 0,
    status: 1,
    remark: '',
  })
}
function openCreate() {
  isEdit.value = false
  editId.value = null
  resetForm()
  dialogVisible.value = true
}
function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  Object.assign(form, {
    parentId: row.parentId || null,
    deptCode: row.deptCode,
    deptName: row.deptName,
    deptType: row.deptType,
    leaderId: row.leaderId || null,
    sortOrder: row.sortOrder || 0,
    status: row.status,
    remark: row.remark || '',
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      ...form,
      parentId: form.parentId || null,
      leaderId: form.leaderId || undefined,
    }
    if (isEdit.value) {
      await updateDept(editId.value, payload)
      ElMessage.success('部门已更新')
    } else {
      await createDept(payload)
      ElMessage.success('部门已创建')
    }
    dialogVisible.value = false
    loadTree()
  } finally {
    submitting.value = false
  }
}
async function removeDept(row) {
  await ElMessageBox.confirm(`确定删除部门“${row.deptName}”吗？`, '提示', { type: 'warning' })
  await deleteDept(row.id)
  ElMessage.success('部门已删除')
  loadTree()
}

onMounted(loadTree)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
}
.page-head h2 {
  margin: 0;
  color: var(--txt-primary);
}
.page-head p {
  margin: 6px 0 0;
  color: var(--txt-secondary);
  font-size: 13px;
}
</style>
