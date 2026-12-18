<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>角色管理</h2>
        <p>角色模板、层级、数据范围与权限模板维护</p>
      </div>
      <el-button v-permission="'system:role:add'" type="primary" :icon="Plus" @click="openCreate">
        新增角色
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline>
        <el-form-item label="关键词">
          <el-input v-model="keyword" placeholder="角色名称 / 编码 / 描述" clearable style="width: 240px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="statusFilter" clearable placeholder="全部" style="width: 130px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="filteredRoles" stripe>
        <el-table-column prop="roleName" label="角色名称" min-width="140" />
        <el-table-column prop="roleCode" label="角色编码" min-width="150" />
        <el-table-column prop="roleLevel" label="层级" width="90" align="center" />
        <el-table-column label="数据范围" width="140">
          <template #default="{ row }">{{ dataScopeText(row.dataScope) }}</template>
        </el-table-column>
        <el-table-column label="权限数" width="90" align="center">
          <template #default="{ row }">{{ row.permissionIds?.length || 0 }}</template>
        </el-table-column>
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isBuiltin === 1 ? 'warning' : 'info'" size="small">
              {{ row.isBuiltin === 1 ? '内置' : '自定义' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="290" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'system:role:edit'" link type="primary" @click="openEdit(row)">
              编辑
            </el-button>
            <el-button
              v-permission="'system:role:grant'"
              link
              type="primary"
              @click="openPermission(row)"
            >
              分配权限
            </el-button>
            <el-button link type="primary" @click="openGrantHistory(row)">授权历史</el-button>
            <el-button
              v-permission="'system:role:delete'"
              link
              type="danger"
              :disabled="row.isBuiltin === 1"
              @click="removeRole(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="720px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="角色编码" prop="roleCode">
              <el-input v-model="form.roleCode" placeholder="如 DEPT_MANAGER" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色名称" prop="roleName">
              <el-input v-model="form.roleName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色层级" prop="roleLevel">
              <el-input-number controls-position="right" v-model="form.roleLevel" :min="1" :max="99" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据范围" prop="dataScope">
              <el-select v-model="form.dataScope" style="width: 100%">
                <el-option
                  v-for="item in dataScopeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number controls-position="right" v-model="form.sortOrder" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="权限模板">
          <div class="tree-box">
            <el-tree
              ref="treeRef"
              :data="permissions"
              show-checkbox
              check-strictly
              default-expand-all
              node-key="id"
              :props="{ label: 'permissionName', children: 'children' }"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="permissionVisible" title="分配权限" width="620px" destroy-on-close>
      <div class="tree-box">
        <el-tree
          ref="permissionTreeRef"
          :data="permissions"
          show-checkbox
          check-strictly
          default-expand-all
          node-key="id"
          :props="{ label: 'permissionName', children: 'children' }"
        />
      </div>
      <template #footer>
        <el-button @click="permissionVisible = false">取消</el-button>
        <el-button type="primary" :loading="permissionSubmitting" @click="submitPermission">
          保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="grantHistoryVisible" title="授权变更历史" width="820px" destroy-on-close>
      <el-table :data="grantHistory" border size="small" empty-text="暂无授权记录">
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="username" label="操作人" width="100" />
        <el-table-column prop="action" label="操作" width="120" />
        <el-table-column prop="requestUri" label="请求路径" min-width="220" show-overflow-tooltip />
        <el-table-column label="结果" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="errorMsg" label="错误信息" min-width="140" show-overflow-tooltip />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  assignRolePermissions,
  createRole,
  deleteRole,
  getPermissionTree,
  getRoleGrantHistory,
  listRoles,
  updateRole,
} from '@/api/system'

const loading = ref(false)
const grantHistoryVisible = ref(false)
const grantHistory = ref([])
function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 19) : '-'
}
async function openGrantHistory(row) {
  grantHistory.value = await getRoleGrantHistory(row.id)
  grantHistoryVisible.value = true
}
const roles = ref([])
const permissions = ref([])
const keyword = ref('')
const statusFilter = ref(null)
const filteredRoles = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  return roles.value.filter((role) => {
    const matchKeyword = !text || [role.roleName, role.roleCode, role.description]
      .filter(Boolean)
      .some((value) => String(value).toLowerCase().includes(text))
    const matchStatus = statusFilter.value === null || role.status === statusFilter.value
    return matchKeyword && matchStatus
  })
})
function resetFilter() {
  keyword.value = ''
  statusFilter.value = null
}
const dataScopeOptions = [
  { value: 1, label: '全部' },
  { value: 2, label: '本部门' },
  { value: 3, label: '本部门及以下' },
  { value: 4, label: '本人' },
  { value: 5, label: '自定义' },
]
function dataScopeText(value) {
  return dataScopeOptions.find((item) => item.value === value)?.label || '-'
}

async function loadRoles() {
  loading.value = true
  try {
    roles.value = await listRoles()
  } finally {
    loading.value = false
  }
}
async function loadPermissions() {
  permissions.value = await getPermissionTree()
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()
const treeRef = ref()
const form = reactive({
  roleCode: '',
  roleName: '',
  description: '',
  roleLevel: 10,
  dataScope: 4,
  status: 1,
  sortOrder: 0,
})
const rules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleLevel: [{ required: true, message: '请输入角色层级', trigger: 'blur' }],
  dataScope: [{ required: true, message: '请选择数据范围', trigger: 'change' }],
}

function resetForm() {
  Object.assign(form, {
    roleCode: '',
    roleName: '',
    description: '',
    roleLevel: 10,
    dataScope: 4,
    status: 1,
    sortOrder: 0,
  })
}
function openCreate() {
  isEdit.value = false
  editId.value = null
  resetForm()
  dialogVisible.value = true
  nextTick(() => treeRef.value?.setCheckedKeys([]))
}
function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  Object.assign(form, {
    roleCode: row.roleCode,
    roleName: row.roleName,
    description: row.description || '',
    roleLevel: row.roleLevel,
    dataScope: row.dataScope,
    status: row.status,
    sortOrder: row.sortOrder || 0,
  })
  dialogVisible.value = true
  nextTick(() => treeRef.value?.setCheckedKeys(row.permissionIds || []))
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const permissionIds = treeRef.value?.getCheckedKeys() || []
    const payload = { ...form, permissionIds }
    if (isEdit.value) {
      await updateRole(editId.value, payload)
      ElMessage.success('角色已更新')
    } else {
      await createRole(payload)
      ElMessage.success('角色已创建')
    }
    dialogVisible.value = false
    loadRoles()
  } finally {
    submitting.value = false
  }
}
async function removeRole(row) {
  await ElMessageBox.confirm(`确定删除角色“${row.roleName}”吗？`, '提示', { type: 'warning' })
  await deleteRole(row.id)
  ElMessage.success('角色已删除')
  loadRoles()
}

const permissionVisible = ref(false)
const permissionRole = ref(null)
const permissionTreeRef = ref()
const permissionSubmitting = ref(false)
function openPermission(row) {
  permissionRole.value = row
  permissionVisible.value = true
  nextTick(() => permissionTreeRef.value?.setCheckedKeys(row.permissionIds || []))
}
async function submitPermission() {
  const permissionIds = permissionTreeRef.value?.getCheckedKeys() || []
  permissionSubmitting.value = true
  try {
    await assignRolePermissions(permissionRole.value.id, permissionIds)
    ElMessage.success('角色权限已更新')
    permissionVisible.value = false
    loadRoles()
  } finally {
    permissionSubmitting.value = false
  }
}

onMounted(() => {
  loadRoles()
  loadPermissions()
})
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
.tree-box {
  width: 100%;
  max-height: 360px;
  overflow: auto;
  border: 1px solid var(--border-light);
  border-radius: 8px;
  padding: 8px;
}
</style>
