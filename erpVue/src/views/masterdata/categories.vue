<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>物料分类</h2>
        <p>树形分类结构，供物料归属与筛选使用</p>
      </div>
      <el-button
        v-permission="'masterdata:category:add'"
        type="primary"
        :icon="Plus"
        @click="openCreate"
      >
        新增分类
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
        <el-table-column prop="categoryName" label="分类名称" min-width="220" />
        <el-table-column prop="categoryCode" label="分类编码" min-width="150" />
        <el-table-column prop="level" label="层级" width="80" align="center" />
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
            <el-button
              v-permission="'masterdata:category:edit'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-permission="'masterdata:category:delete'"
              link
              type="danger"
              @click="removeCategory(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '新增分类'"
      width="520px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级分类">
          <el-tree-select
            v-model="form.parentId"
            :data="tree"
            :props="{ label: 'categoryName', children: 'children' }"
            node-key="id"
            check-strictly
            clearable
            placeholder="顶级分类"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类编码" prop="categoryCode">
          <el-input v-model="form.categoryCode" />
        </el-form-item>
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" />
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
import {
  createCategory,
  deleteCategory,
  getCategoryTree,
  updateCategory,
} from '@/api/masterdata'

const loading = ref(false)
const tree = ref([])

async function loadTree() {
  loading.value = true
  try {
    tree.value = await getCategoryTree()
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
  categoryCode: '',
  categoryName: '',
  sortOrder: 0,
  status: 1,
  remark: '',
})
const rules = {
  categoryCode: [{ required: true, message: '请输入分类编码', trigger: 'blur' }],
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
}

function resetForm() {
  Object.assign(form, {
    parentId: null,
    categoryCode: '',
    categoryName: '',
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
    categoryCode: row.categoryCode,
    categoryName: row.categoryName,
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
    const payload = { ...form, parentId: form.parentId || null }
    if (isEdit.value) {
      await updateCategory(editId.value, payload)
      ElMessage.success('分类已更新')
    } else {
      await createCategory(payload)
      ElMessage.success('分类已创建')
    }
    dialogVisible.value = false
    loadTree()
  } finally {
    submitting.value = false
  }
}
async function removeCategory(row) {
  await ElMessageBox.confirm(`确定删除分类“${row.categoryName}”吗？`, '提示', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('分类已删除')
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
