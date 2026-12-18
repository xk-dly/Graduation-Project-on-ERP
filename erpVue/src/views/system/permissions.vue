<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>权限管理</h2>
        <p>目录、菜单、按钮、接口四类权限项，前端按权限动态生成路由与按钮</p>
      </div>
      <div class="page-actions">
        <el-button
          v-permission="'system:permission:edit'"
          :disabled="!selectedIds.length"
          @click="batchStatus(1)"
        >
          批量启用
        </el-button>
        <el-button
          v-permission="'system:permission:edit'"
          :disabled="!selectedIds.length"
          @click="batchStatus(0)"
        >
          批量停用
        </el-button>
        <el-button v-permission="'system:permission:edit'" @click="openReorder">排序维护</el-button>
        <el-button
          v-permission="'system:permission:add'"
          type="primary"
          :icon="Plus"
          @click="openCreate"
        >
          新增权限
        </el-button>
      </div>
    </div>

    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="tree"
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
        @selection-change="onSelectionChange"
      >
        <el-table-column type="selection" width="48" />
        <el-table-column prop="permissionName" label="权限名称" min-width="200" />
        <el-table-column prop="permissionCode" label="权限编码" min-width="200" />
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.permissionType)" size="small">
              {{ typeText(row.permissionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="110" />
        <el-table-column prop="path" label="前端路由" min-width="180" show-overflow-tooltip />
        <el-table-column prop="apiPath" label="接口路径" min-width="180" show-overflow-tooltip />
        <el-table-column label="显示" width="80" align="center">
          <template #default="{ row }">{{ row.visible === 1 ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button
              v-permission="'system:permission:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-permission="'system:permission:delete'"
              link
              type="danger"
              @click="removePermission(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑权限' : '新增权限'"
      width="640px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="上级权限">
              <el-tree-select
                v-model="form.parentId"
                :data="tree"
                :props="{ label: 'permissionName', children: 'children' }"
                node-key="id"
                check-strictly
                clearable
                placeholder="顶级权限"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="权限类型" prop="permissionType">
              <el-select v-model="form.permissionType" style="width: 100%">
                <el-option label="目录" :value="1" />
                <el-option label="菜单" :value="2" />
                <el-option label="按钮" :value="3" />
                <el-option label="接口" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="权限编码" prop="permissionCode">
              <el-input v-model="form.permissionCode" placeholder="如 system:user:add" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="权限名称" prop="permissionName">
              <el-input v-model="form.permissionName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属模块">
              <el-input v-model="form.module" placeholder="如 system" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number controls-position="right" v-model="form.sortOrder" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="前端路由">
              <el-input v-model="form.path" placeholder="/system/users" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="前端组件">
              <el-input v-model="form.component" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="图标">
              <el-input v-model="form.icon" placeholder="如 User" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="接口方法">
              <el-input v-model="form.apiMethod" placeholder="GET / POST" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="接口路径">
              <el-input v-model="form.apiPath" placeholder="/api/system/users" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单可见">
              <el-switch v-model="form.visible" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reorderVisible" title="排序维护（拖拽调整层级与顺序）" width="560px" destroy-on-close>
      <p class="reorder-tip">按住节点拖动：拖到节点上成为子级，拖到节点之间调整顺序；松开后自动保存。</p>
      <div class="reorder-tree">
        <el-tree
          :data="dragTree"
          node-key="id"
          :props="{ label: 'permissionName', children: 'children' }"
          draggable
          default-expand-all
          :expand-on-click-node="false"
          @node-drop="handleDrop"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  batchPermissionStatus,
  createPermission,
  deletePermission,
  getPermissionTree,
  reorderPermissions,
  updatePermission,
} from '@/api/system'

const loading = ref(false)
const tree = ref([])
const selectedIds = ref([])
const reorderVisible = ref(false)
const dragTree = ref([])

function onSelectionChange(rows) {
  selectedIds.value = rows.map((row) => row.id)
}
async function batchStatus(status) {
  if (!selectedIds.value.length) return
  await batchPermissionStatus(selectedIds.value, status)
  ElMessage.success(status === 1 ? '已批量启用' : '已批量停用')
  loadTree()
}
function openReorder() {
  dragTree.value = JSON.parse(JSON.stringify(tree.value || []))
  reorderVisible.value = true
}
function findNode(nodes, id) {
  for (const node of nodes || []) {
    if (node.id === id) return node
    const found = findNode(node.children, id)
    if (found) return found
  }
  return null
}
function removeNode(nodes, id) {
  for (let i = 0; i < (nodes || []).length; i++) {
    if (nodes[i].id === id) return nodes.splice(i, 1)[0]
    const removed = removeNode(nodes[i].children, id)
    if (removed) return removed
  }
  return null
}
function flattenTree(nodes, parentId, out) {
  ;(nodes || []).forEach((node, index) => {
    out.push({ id: node.id, parentId: parentId ?? null, sortOrder: index + 1 })
    flattenTree(node.children, node.id, out)
  })
}
async function handleDrop(dragNode, dropNode, dropType) {
  const dragged = removeNode(dragTree.value, dragNode.data.id)
  if (!dragged) return
  let newParentId = null
  if (dropType === 'inner') {
    const parent = findNode(dragTree.value, dropNode.data.id)
    newParentId = dropNode.data.id
    if (parent) {
      if (!parent.children) parent.children = []
      parent.children.push(dragged)
    }
  } else {
    newParentId = dropNode.data.parentId ?? null
    const siblings = newParentId == null
      ? dragTree.value
      : (findNode(dragTree.value, newParentId)?.children || dragTree.value)
    let index = siblings.findIndex((node) => node.id === dropNode.data.id)
    if (index < 0) index = siblings.length
    if (dropType === 'after') index += 1
    siblings.splice(index, 0, dragged)
  }
  dragged.parentId = newParentId
  const orders = []
  flattenTree(dragTree.value, null, orders)
  await reorderPermissions(orders)
  ElMessage.success('排序已保存')
  loadTree()
}

function typeText(type) {
  return { 1: '目录', 2: '菜单', 3: '按钮', 4: '接口' }[type] || '未知'
}
function typeTag(type) {
  return { 1: 'info', 2: 'primary', 3: 'warning', 4: 'success' }[type] || 'info'
}

async function loadTree() {
  loading.value = true
  try {
    tree.value = await getPermissionTree()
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
  permissionCode: '',
  permissionName: '',
  permissionType: 2,
  module: '',
  path: '',
  component: '',
  icon: '',
  apiMethod: '',
  apiPath: '',
  visible: 1,
  sortOrder: 0,
  status: 1,
})
const rules = {
  permissionCode: [{ required: true, message: '请输入权限编码', trigger: 'blur' }],
  permissionName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
  permissionType: [{ required: true, message: '请选择权限类型', trigger: 'change' }],
}

function resetForm() {
  Object.assign(form, {
    parentId: null,
    permissionCode: '',
    permissionName: '',
    permissionType: 2,
    module: '',
    path: '',
    component: '',
    icon: '',
    apiMethod: '',
    apiPath: '',
    visible: 1,
    sortOrder: 0,
    status: 1,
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
    permissionCode: row.permissionCode,
    permissionName: row.permissionName,
    permissionType: row.permissionType,
    module: row.module || '',
    path: row.path || '',
    component: row.component || '',
    icon: row.icon || '',
    apiMethod: row.apiMethod || '',
    apiPath: row.apiPath || '',
    visible: row.visible ?? 1,
    sortOrder: row.sortOrder ?? 0,
    status: row.status ?? 1,
  })
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePermission(editId.value, { ...form })
      ElMessage.success('权限已更新')
    } else {
      await createPermission({ ...form })
      ElMessage.success('权限已创建')
    }
    dialogVisible.value = false
    loadTree()
  } finally {
    submitting.value = false
  }
}
async function removePermission(row) {
  await ElMessageBox.confirm(`确定删除权限“${row.permissionName}”吗？`, '提示', { type: 'warning' })
  await deletePermission(row.id)
  ElMessage.success('权限已删除')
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
.page-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.reorder-tip {
  margin: 0 0 10px;
  color: var(--txt-secondary);
  font-size: 13px;
}
.reorder-tree {
  max-height: 420px;
  overflow: auto;
  padding: 10px;
  border: 1px solid #ebeef5;
  border-radius: 6px;
}
.page-head p {
  margin: 6px 0 0;
  color: var(--txt-secondary);
  font-size: 13px;
}
</style>
