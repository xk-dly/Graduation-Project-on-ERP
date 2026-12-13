<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>用户管理</h2>
        <p>用户账号、部门归属、状态与角色授权</p>
      </div>
      <el-button v-permission="'system:user:add'" type="primary" :icon="Plus" @click="openCreate">
        新增用户
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="用户名 / 姓名 / 手机号"
            clearable
            style="width: 220px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 140px">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="query.deptId"
            :data="depts"
            :props="deptProps"
            node-key="id"
            clearable
            placeholder="全部"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe row-key="id">
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="realName" label="姓名" min-width="100" />
        <el-table-column prop="deptName" label="部门" min-width="110" />
        <el-table-column label="角色" min-width="160">
          <template #default="{ row }">
            <el-tag v-for="name in row.roleNames || []" :key="name" size="small" class="tag-gap">
              {{ name }}
            </el-tag>
            <span v-if="!row.roleNames?.length" class="muted">未分配</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后登录" width="170">
          <template #default="{ row }">{{ formatDate(row.lastLoginAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="330" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'system:user:edit'" link type="primary" @click="openEdit(row)">
              编辑
            </el-button>
            <el-button
              v-permission="'system:user:edit'"
              link
              type="primary"
              @click="openGrant(row)"
            >
              分配角色
            </el-button>
            <el-button
              v-if="row.status === 0"
              v-permission="'system:user:audit'"
              link
              type="warning"
              @click="openAudit(row)"
            >
              审核
            </el-button>
            <el-button
              v-permission="'system:user:resetPwd'"
              link
              type="warning"
              @click="openReset(row)"
            >
              重置密码
            </el-button>
            <el-button
              v-permission="'system:user:edit'"
              link
              :type="row.status === 1 ? 'danger' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button
              v-permission="'system:user:delete'"
              link
              type="danger"
              @click="removeUser(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="loadUsers"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="userDialogVisible"
      :title="isEdit ? '编辑用户' : '新增用户'"
      width="560px"
      destroy-on-close
    >
      <el-form ref="userFormRef" :model="userForm" :rules="userRules" label-width="100px">
        <el-form-item v-if="!isEdit" label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="3-50 个字符" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="userForm.password" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="userForm.realName" />
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="userForm.deptId"
            :data="depts"
            :props="deptProps"
            node-key="id"
            clearable
            placeholder="选择部门"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="角色">
          <el-select v-model="userForm.roleIds" multiple placeholder="选择角色" style="width: 100%">
            <el-option
              v-for="role in roles"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="数据范围">
          <el-select v-model="userForm.dataScopeOverride" clearable placeholder="跟随角色" style="width: 100%">
            <el-option
              v-for="item in dataScopeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="userForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitUser">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="grantDialogVisible" title="分配角色" width="600px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="用户">
          <span>{{ grantUser?.realName }}（{{ grantUser?.username }}）</span>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="grantRoleIds" multiple style="width: 100%">
            <el-option
              v-for="role in roles"
              :key="role.id"
              :label="`${role.roleName}（Lv.${role.roleLevel}）`"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="权限增量">
          <div class="diff-box">
            <el-button size="small" :loading="previewLoading" @click="previewGrant">预览新增权限</el-button>
            <div v-if="grantPreview" class="diff-result">
              <div class="diff-message">{{ grantPreview.message }}</div>
              <el-tag
                v-for="perm in grantPreview.newPermissions"
                :key="perm.id"
                size="small"
                class="tag-gap"
              >
                {{ perm.permissionName }}
              </el-tag>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="grantDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="grantSubmitting" @click="confirmGrant">确认授予</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="resetDialogVisible" title="重置密码" width="420px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="用户">
          <span>{{ resetUser?.realName }}（{{ resetUser?.username }}）</span>
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="resetPasswordValue" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="resetSubmitting" @click="submitReset">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="auditDialogVisible" title="注册审核" width="460px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="用户">
          <span>{{ auditUserRow?.realName }}（{{ auditUserRow?.username }}）</span>
        </el-form-item>
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.approved">
            <el-radio :value="true">通过</el-radio>
            <el-radio :value="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="auditForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="auditSubmitting" @click="submitAudit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  auditUser,
  createUser,
  deleteUser,
  getDeptTree,
  grantRoles,
  listRoles,
  pageUsers,
  previewGrantRoles,
  resetUserPassword,
  updateUser,
  updateUserStatus,
} from '@/api/system'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', status: null, deptId: null })
const depts = ref([])
const roles = ref([])

const statusOptions = [
  { value: 0, label: '待审核' },
  { value: 1, label: '启用' },
  { value: 2, label: '停用' },
  { value: 3, label: '审核拒绝' },
]
const dataScopeOptions = [
  { value: 1, label: '全部' },
  { value: 2, label: '本部门' },
  { value: 3, label: '本部门及以下' },
  { value: 4, label: '本人' },
  { value: 5, label: '自定义' },
]
const deptProps = { label: 'deptName', children: 'children' }

function statusText(status) {
  return statusOptions.find((item) => item.value === status)?.label || '未知'
}
function statusTag(status) {
  return { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }[status] || 'info'
}
function formatDate(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

async function loadDepts() {
  depts.value = await getDeptTree()
}
async function loadRoles() {
  roles.value = await listRoles()
}
async function loadUsers() {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      status: query.status === '' || query.status === null ? undefined : query.status,
      deptId: query.deptId || undefined,
    }
    const data = await pageUsers(params)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}
function search() {
  page.value = 1
  loadUsers()
}
function resetQuery() {
  query.keyword = ''
  query.status = null
  query.deptId = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  loadUsers()
}

const userDialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const userFormRef = ref()
const userForm = reactive({
  username: '',
  password: '',
  realName: '',
  deptId: null,
  email: '',
  phone: '',
  roleIds: [],
  dataScopeOverride: null,
  remark: '',
})
const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度 3-50', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度 6-64', trigger: 'blur' },
  ],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
}

function resetUserForm() {
  Object.assign(userForm, {
    username: '',
    password: '',
    realName: '',
    deptId: null,
    email: '',
    phone: '',
    roleIds: [],
    dataScopeOverride: null,
    remark: '',
  })
}
function openCreate() {
  isEdit.value = false
  editId.value = null
  resetUserForm()
  userDialogVisible.value = true
}
function openEdit(row) {
  isEdit.value = true
  editId.value = row.id
  Object.assign(userForm, {
    username: row.username,
    password: '',
    realName: row.realName || '',
    deptId: row.deptId || null,
    email: row.email || '',
    phone: row.phone || '',
    roleIds: row.roleIds || [],
    dataScopeOverride: row.dataScopeOverride ?? null,
    remark: '',
  })
  userDialogVisible.value = true
}
async function submitUser() {
  await userFormRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateUser(editId.value, {
        realName: userForm.realName,
        deptId: userForm.deptId || undefined,
        email: userForm.email || undefined,
        phone: userForm.phone || undefined,
        dataScopeOverride: userForm.dataScopeOverride || undefined,
        remark: userForm.remark || undefined,
      })
      ElMessage.success('用户已更新')
    } else {
      await createUser({
        username: userForm.username,
        password: userForm.password,
        realName: userForm.realName,
        deptId: userForm.deptId || undefined,
        email: userForm.email || undefined,
        phone: userForm.phone || undefined,
        roleIds: userForm.roleIds,
        dataScopeOverride: userForm.dataScopeOverride || undefined,
        remark: userForm.remark || undefined,
      })
      ElMessage.success('用户已创建')
    }
    userDialogVisible.value = false
    loadUsers()
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(row) {
  const next = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(
    `确定${next === 1 ? '启用' : '停用'}用户“${row.realName}”吗？`,
    '提示',
    { type: 'warning' },
  )
  await updateUserStatus(row.id, next)
  ElMessage.success('状态已更新')
  loadUsers()
}
async function removeUser(row) {
  await ElMessageBox.confirm(`确定删除用户“${row.realName}”吗？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('用户已删除')
  loadUsers()
}

const grantDialogVisible = ref(false)
const grantUser = ref(null)
const grantRoleIds = ref([])
const grantPreview = ref(null)
const previewLoading = ref(false)
const grantSubmitting = ref(false)
function openGrant(row) {
  grantUser.value = row
  grantRoleIds.value = [...(row.roleIds || [])]
  grantPreview.value = null
  grantDialogVisible.value = true
}
async function previewGrant() {
  previewLoading.value = true
  try {
    grantPreview.value = await previewGrantRoles(grantUser.value.id, grantRoleIds.value)
  } finally {
    previewLoading.value = false
  }
}
async function confirmGrant() {
  grantSubmitting.value = true
  try {
    await grantRoles(grantUser.value.id, grantRoleIds.value)
    ElMessage.success('角色已授予')
    grantDialogVisible.value = false
    loadUsers()
  } finally {
    grantSubmitting.value = false
  }
}

const resetDialogVisible = ref(false)
const resetUser = ref(null)
const resetPasswordValue = ref('')
const resetSubmitting = ref(false)
function openReset(row) {
  resetUser.value = row
  resetPasswordValue.value = ''
  resetDialogVisible.value = true
}
async function submitReset() {
  if (!resetPasswordValue.value || resetPasswordValue.value.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  resetSubmitting.value = true
  try {
    await resetUserPassword(resetUser.value.id, resetPasswordValue.value)
    ElMessage.success('密码已重置，该用户下次登录需修改密码')
    resetDialogVisible.value = false
  } finally {
    resetSubmitting.value = false
  }
}

const auditDialogVisible = ref(false)
const auditUserRow = ref(null)
const auditForm = reactive({ approved: true, remark: '' })
const auditSubmitting = ref(false)
function openAudit(row) {
  auditUserRow.value = row
  auditForm.approved = true
  auditForm.remark = ''
  auditDialogVisible.value = true
}
async function submitAudit() {
  auditSubmitting.value = true
  try {
    await auditUser(auditUserRow.value.id, {
      approved: auditForm.approved,
      remark: auditForm.remark || undefined,
    })
    ElMessage.success('审核完成')
    auditDialogVisible.value = false
    loadUsers()
  } finally {
    auditSubmitting.value = false
  }
}

onMounted(() => {
  loadDepts()
  loadRoles()
  loadUsers()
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
.filter-card :deep(.el-form-item) {
  margin-bottom: 0;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.tag-gap {
  margin: 0 6px 4px 0;
}
.muted {
  color: var(--txt-tertiary);
  font-size: 12px;
}
.diff-box {
  width: 100%;
}
.diff-result {
  margin-top: 10px;
  padding: 10px;
  border-radius: 8px;
  background: #f5f3ff;
}
.diff-message {
  color: #6b6886;
  font-size: 12px;
  margin-bottom: 8px;
}
</style>
