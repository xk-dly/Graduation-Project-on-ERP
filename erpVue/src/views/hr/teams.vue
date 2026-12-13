<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>班组管理</h2>
        <p>班组划分、组长与成员维护</p>
      </div>
      <el-button v-permission="'hr:team:add'" type="primary" :icon="Plus" @click="openCreate">
        新增班组
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="班组编码 / 名称"
            clearable
            style="width: 220px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="query.deptId" clearable placeholder="全部" style="width: 180px">
            <el-option
              v-for="item in deptOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="teamCode" label="班组编码" min-width="130" />
        <el-table-column prop="teamName" label="班组名称" min-width="150" />
        <el-table-column prop="deptName" label="部门" min-width="130" />
        <el-table-column prop="leaderName" label="组长" width="110" />
        <el-table-column prop="memberCount" label="成员数" width="90" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'hr:team:edit'" link type="primary" @click="openEdit(row)">
              编辑
            </el-button>
            <el-button v-permission="'hr:team:list'" link type="primary" @click="openMembers(row)">
              成员
            </el-button>
            <el-button v-permission="'hr:team:delete'" link type="danger" @click="removeTeam(row)">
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
          @current-change="loadTeams"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑班组' : '新增班组'"
      width="560px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="班组编码" prop="teamCode">
          <el-input v-model="form.teamCode" />
        </el-form-item>
        <el-form-item label="班组名称" prop="teamName">
          <el-input v-model="form.teamName" />
        </el-form-item>
        <el-form-item label="所属部门">
          <el-tree-select
            v-model="form.deptId"
            :data="deptTree"
            :props="{ label: 'deptName', children: 'children' }"
            node-key="id"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="组长">
          <el-select v-model="form.leaderId" clearable filterable style="width: 100%">
            <el-option
              v-for="item in employeeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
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

    <el-dialog v-model="memberVisible" :title="`班组成员 - ${selectedTeam?.teamName || ''}`" width="760px" destroy-on-close>
      <div class="member-add">
        <el-select v-model="memberForm.employeeId" filterable placeholder="选择员工" style="width: 240px">
          <el-option
            v-for="item in employeeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-input v-model="memberForm.roleInTeam" placeholder="组内角色" style="width: 160px" />
        <el-date-picker
          v-model="memberForm.joinDate"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="加入日期"
          style="width: 150px"
        />
        <el-button type="primary" :loading="memberSubmitting" @click="addMember">添加成员</el-button>
      </div>
      <el-table :data="members" border size="small">
        <el-table-column prop="employeeNo" label="员工编号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="roleInTeam" label="组内角色" width="120" />
        <el-table-column prop="joinDate" label="加入日期" width="120" />
        <el-table-column label="操作" width="90" align="center">
          <template #default="{ row }">
            <el-button link type="danger" size="small" @click="removeMember(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  addTeamMember,
  createTeam,
  deleteTeam,
  getTeamMembers,
  pageEmployees,
  pageTeams,
  removeTeamMember,
  updateTeam,
} from '@/api/hr'
import { getDeptTree } from '@/api/system'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', deptId: null, status: null })
const deptTree = ref([])
const deptOptions = ref([])
const employeeOptions = ref([])

async function loadTeams() {
  loading.value = true
  try {
    const data = await pageTeams({
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      deptId: query.deptId || undefined,
      status: query.status ?? undefined,
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}
function search() {
  page.value = 1
  loadTeams()
}
function resetQuery() {
  query.keyword = ''
  query.deptId = null
  query.status = null
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  page.value = 1
  loadTeams()
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()
const form = reactive({
  teamCode: '',
  teamName: '',
  deptId: null,
  leaderId: null,
  status: 1,
  remark: '',
})
const rules = {
  teamCode: [{ required: true, message: '请输入班组编码', trigger: 'blur' }],
  teamName: [{ required: true, message: '请输入班组名称', trigger: 'blur' }],
}
function resetForm() {
  Object.assign(form, {
    teamCode: '',
    teamName: '',
    deptId: null,
    leaderId: null,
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
    teamCode: row.teamCode,
    teamName: row.teamName,
    deptId: row.deptId || null,
    leaderId: row.leaderId || null,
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
      deptId: form.deptId || undefined,
      leaderId: form.leaderId || undefined,
    }
    if (isEdit.value) {
      await updateTeam(editId.value, payload)
      ElMessage.success('班组已更新')
    } else {
      await createTeam(payload)
      ElMessage.success('班组已创建')
    }
    dialogVisible.value = false
    loadTeams()
  } finally {
    submitting.value = false
  }
}
async function removeTeam(row) {
  await ElMessageBox.confirm(`确定删除班组“${row.teamName}”吗？`, '提示', { type: 'warning' })
  await deleteTeam(row.id)
  ElMessage.success('班组已删除')
  loadTeams()
}

const memberVisible = ref(false)
const selectedTeam = ref(null)
const members = ref([])
const memberSubmitting = ref(false)
const memberForm = reactive({ employeeId: null, roleInTeam: '', joinDate: null })

async function openMembers(row) {
  selectedTeam.value = row
  memberForm.employeeId = null
  memberForm.roleInTeam = ''
  memberForm.joinDate = null
  memberVisible.value = true
  await loadMembers(row.id)
}
async function loadMembers(teamId) {
  members.value = await getTeamMembers(teamId)
}
async function addMember() {
  if (!memberForm.employeeId) {
    ElMessage.warning('请选择员工')
    return
  }
  memberSubmitting.value = true
  try {
    await addTeamMember(selectedTeam.value.id, {
      employeeId: memberForm.employeeId,
      roleInTeam: memberForm.roleInTeam || undefined,
      joinDate: memberForm.joinDate || undefined,
    })
    ElMessage.success('成员已添加')
    memberForm.employeeId = null
    memberForm.roleInTeam = ''
    memberForm.joinDate = null
    await loadMembers(selectedTeam.value.id)
    loadTeams()
  } finally {
    memberSubmitting.value = false
  }
}
async function removeMember(row) {
  await ElMessageBox.confirm(`确定移除“${row.name}”吗？`, '提示', { type: 'warning' })
  await removeTeamMember(selectedTeam.value.id, row.employeeId)
  ElMessage.success('成员已移除')
  await loadMembers(selectedTeam.value.id)
  loadTeams()
}

function flatten(nodes, result = []) {
  for (const node of nodes || []) {
    result.push({ value: node.id, label: node.deptName })
    if (node.children?.length) flatten(node.children, result)
  }
  return result
}

onMounted(async () => {
  const [depts, employees] = await Promise.all([
    getDeptTree(),
    pageEmployees({ page: 1, pageSize: 1000 }),
  ])
  deptTree.value = depts
  deptOptions.value = flatten(depts)
  employeeOptions.value = (employees.list || []).map((item) => ({
    value: item.id,
    label: `${item.employeeNo} - ${item.name}`,
  }))
  loadTeams()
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
.member-add {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}
</style>
