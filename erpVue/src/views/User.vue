<template>
  <div class="page-container">
    <!-- 头部 -->
    <AppHeader
      title="用户管理"
      subtitle="系统用户 · 角色权限 · 账号维护"
      :icon="User"
      gradient="linear-gradient(135deg, #f39c12, #fdcb6e)"
    />

    <!-- 加载态 -->
    <LoadingSkeleton v-if="loading" type="table" :cols="5" :count="5" />

    <!-- 错误态 -->
    <EmptyState
      v-else-if="error"
      title="加载失败"
      description="无法获取用户数据，请检查网络"
      action-text="重试"
      @action="loadData"
    />

    <!-- 空数据态 -->
    <EmptyState
      v-else-if="userList.length === 0"
      title="暂无用户"
      description="系统中还没有用户账号"
      action-text="新增用户"
      @action="handleAdd"
    />

    <!-- 表格 -->
    <AppTable
      v-else
      ref="appTableRef"
      :columns="tableColumns"
      :data="pageData"
      :total="total"
      :current-page="currentPage"
      :page-size="pageSize"
      :loading="loading"
      row-key="userId"
      search-placeholder="搜索用户名..."
      @search="handleSearch"
      @update:current-page="currentPage = $event"
      @update:page-size="(s) => { pageSize = s; currentPage = 1 }"
    >
      <template #toolbar-buttons>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增用户</el-button>
      </template>

      <!-- 状态列 -->
      <template #column-status="{ row }">
        <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small" effect="light">
          {{ row.status === 1 ? '启用' : '禁用' }}
        </el-tag>
      </template>

      <!-- 操作列 -->
      <template #column-actions="{ row }">
        <el-button link type="primary" size="small" @click.stop="handleEdit(row)">编辑</el-button>
        <el-button
          link
          :type="row.status === 1 ? 'warning' : 'success'"
          size="small"
          @click.stop="handleToggleStatus(row)"
        >
          {{ row.status === 1 ? '禁用' : '启用' }}
        </el-button>
      </template>
    </AppTable>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑用户' : '新增用户'"
      width="480px"
      destroy-on-close
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" placeholder="选择角色" style="width: 100%">
            <el-option label="管理员" value="admin" />
            <el-option label="普通用户" value="user" />
            <el-option label="只读用户" value="viewer" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

import AppHeader from '@/components/AppHeader.vue'
import AppTable from '@/components/AppTable.vue'
import LoadingSkeleton from '@/components/LoadingSkeleton.vue'
import EmptyState from '@/components/EmptyState.vue'
import { getUserList } from '@/api/user'

const loading = ref(false)
const error = ref(false)
const submitting = ref(false)
const rawData = ref([])
const searchQuery = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(15)

// 弹窗
const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref(null)

const tableColumns = [
  { prop: 'userId', label: 'ID', width: 80, align: 'center' },
  { prop: 'username', label: '用户名', minWidth: 150, sortable: true },
  { prop: 'email', label: '邮箱', minWidth: 160 },
  { prop: 'role', label: '角色', width: 100, align: 'center' },
  { prop: 'status', label: '状态', width: 90, align: 'center' },
]

// 搜索筛选
const filteredData = computed(() => {
  let result = rawData.value
  const q = searchQuery.value.toLowerCase()
  if (q) {
    result = result.filter(
      (d) => d.username?.toLowerCase().includes(q) || d.email?.toLowerCase().includes(q),
    )
  }
  return result
})

const total = computed(() => filteredData.value.length)

const pageData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const userList = computed(() => rawData.value)

function handleSearch(query) {
  searchQuery.value = query
  currentPage.value = 1
}

// 表单
const form = ref({
  username: '',
  email: '',
  role: 'user',
  status: 1,
})

function handleAdd() {
  isEditing.value = false
  editingId.value = null
  form.value = { username: '', email: '', role: 'user', status: 1 }
  dialogVisible.value = true
}

function handleEdit(row) {
  isEditing.value = true
  editingId.value = row.userId
  form.value = {
    username: row.username || '',
    email: row.email || '',
    role: row.role || 'user',
    status: row.status ?? 1,
  }
  dialogVisible.value = true
}

async function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    // await updateUser({ userId: row.userId, status: newStatus })
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    await loadData()
  } catch {
    ElMessage.error('操作失败')
  }
}

async function submitForm() {
  submitting.value = true
  try {
    // 模拟保存
    ElMessage.success(isEditing.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    await loadData()
  } catch {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

async function loadData() {
  loading.value = true
  error.value = false
  try {
    const data = await getUserList({ status: 1 })
    rawData.value = data || []
    currentPage.value = 1
  } catch (e) {
    error.value = true
    ElMessage.error('加载用户数据失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>
