<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>{{ title }}</h2>
        <p>{{ subtitle }}</p>
      </div>
      <div class="page-actions">
        <slot name="toolbar" />
        <el-button
          v-permission="`${permissionPrefix}:add`"
          type="primary"
          :icon="Plus"
          @click="openCreate"
        >
          新增
        </el-button>
      </div>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form inline :model="query">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            :placeholder="searchPlaceholder || '编码 / 名称'"
            clearable
            style="width: 220px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-for="filter in extraFilters" :key="filter.prop" :label="filter.label">
          <el-select
            v-model="query[filter.prop]"
            clearable
            :placeholder="filter.placeholder || '全部'"
            style="width: 180px"
          >
            <el-option
              v-for="item in filter.options || []"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe :row-key="idKey" empty-text="暂无数据">
        <el-table-column
          v-for="col in columns"
          :key="col.prop || col.label"
          :prop="col.prop"
          :label="col.label"
          :width="col.width"
          :min-width="col.minWidth"
          :align="col.align"
          :show-overflow-tooltip="col.showOverflowTooltip !== false"
        >
          <template v-if="col.type === 'status'" #default="{ row }">
            <el-tag :type="row[col.prop] === 1 ? 'success' : 'info'" size="small">
              {{ row[col.prop] === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
          <template v-else-if="col.formatter" #default="{ row }">
            {{ col.formatter(row) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              v-permission="`${permissionPrefix}:edit`"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-permission="`${permissionPrefix}:delete`"
              link
              type="danger"
              @click="removeRow(row)"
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
          @current-change="load"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? `编辑${title}` : `新增${title}`"
      width="620px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item
          v-for="field in visibleFields"
          :key="field.prop"
          :label="field.label"
          :prop="field.prop"
        >
          <el-input
            v-if="!field.type || field.type === 'input'"
            v-model="form[field.prop]"
            :placeholder="field.placeholder"
            :disabled="isEdit && field.disabledOnEdit"
          />
          <el-input
            v-else-if="field.type === 'textarea'"
            v-model="form[field.prop]"
            type="textarea"
            :rows="2"
            :placeholder="field.placeholder"
          />
          <el-input-number controls-position="right"
            v-else-if="field.type === 'number'"
            v-model="form[field.prop]"
            :min="field.min"
            :max="field.max"
            :step="field.step || 1"
            :precision="field.precision"
            style="width: 100%"
          />
          <el-select
            v-else-if="field.type === 'select'"
            v-model="form[field.prop]"
            :placeholder="field.placeholder || `请选择${field.label}`"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="option in field.options || []"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <el-tree-select
            v-else-if="field.type === 'treeSelect'"
            v-model="form[field.prop]"
            :data="field.data || []"
            :props="field.props || { label: 'label', children: 'children' }"
            node-key="id"
            check-strictly
            clearable
            :placeholder="field.placeholder || `请选择${field.label}`"
            style="width: 100%"
          />
          <el-switch
            v-else-if="field.type === 'switch'"
            v-model="form[field.prop]"
            :active-value="1"
            :inactive-value="0"
          />
          <el-date-picker
            v-else-if="field.type === 'date'"
            v-model="form[field.prop]"
            type="date"
            value-format="YYYY-MM-DD"
            :placeholder="field.placeholder || `请选择${field.label}`"
            style="width: 100%"
          />
          <el-time-picker
            v-else-if="field.type === 'time'"
            v-model="form[field.prop]"
            value-format="HH:mm:ss"
            format="HH:mm:ss"
            :placeholder="field.placeholder || `请选择${field.label}`"
            style="width: 100%"
          />
          <el-date-picker
            v-else-if="field.type === 'datetime'"
            v-model="form[field.prop]"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            :placeholder="field.placeholder || `请选择${field.label}`"
            style="width: 100%"
          />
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
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  api: { type: Object, required: true },
  columns: { type: Array, default: () => [] },
  formFields: { type: Array, default: () => [] },
  permissionPrefix: { type: String, required: true },
  defaultForm: { type: Object, default: () => ({}) },
  searchPlaceholder: { type: String, default: '' },
  extraFilters: { type: Array, default: () => [] },
  statusOptions: {
    type: Array,
    default: () => [
      { value: 1, label: '启用' },
      { value: 0, label: '停用' },
    ],
  },
  idKey: { type: String, default: 'id' },
})

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const storedPageSize = Number(localStorage.getItem('erp.pageSize'))
const pageSize = ref(storedPageSize > 0 ? storedPageSize : 10)
const query = reactive({
  keyword: route.query.keyword ? String(route.query.keyword) : '',
  status: route.query.status !== undefined && route.query.status !== '' ? Number(route.query.status) : null,
})
for (const filter of props.extraFilters) {
  const value = route.query[filter.prop]
  query[filter.prop] = value !== undefined && value !== ''
    ? (Number.isNaN(Number(value)) ? String(value) : Number(value))
    : null
}
function syncQueryToUrl() {
  const next = {}
  if (query.keyword) next.keyword = query.keyword
  if (query.status !== '' && query.status !== null) next.status = query.status
  for (const filter of props.extraFilters) {
    if (query[filter.prop] !== '' && query[filter.prop] !== null) {
      next[filter.prop] = query[filter.prop]
    }
  }
  router.replace({ query: next })
}

async function load() {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      keyword: query.keyword || undefined,
      status: query.status === '' || query.status === null ? undefined : query.status,
    }
    for (const filter of props.extraFilters) {
      if (query[filter.prop] !== '' && query[filter.prop] !== null) {
        params[filter.prop] = query[filter.prop]
      }
    }
    const data = await props.api.page(params)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}
function search() {
  page.value = 1
  syncQueryToUrl()
  load()
}
function resetQuery() {
  query.keyword = ''
  query.status = null
  for (const filter of props.extraFilters) {
    query[filter.prop] = null
  }
  search()
}
function onSizeChange(size) {
  pageSize.value = size
  localStorage.setItem('erp.pageSize', String(size))
  page.value = 1
  load()
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref()
const editRow = ref(null)
const form = reactive({})

function clone(value) {
  return JSON.parse(JSON.stringify(value))
}
function resetForm() {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, clone(props.defaultForm))
}
const visibleFields = computed(() =>
  props.formFields.filter((field) => {
    if (field.showOn === 'create') return !isEdit.value
    if (field.showOn === 'edit') return isEdit.value
    return true
  }),
)
const rules = computed(() => {
  const result = {}
  for (const field of visibleFields.value) {
    if (field.required) {
      result[field.prop] = [
        {
          required: true,
          message: `${field.type === 'select' || field.type === 'treeSelect' ? '请选择' : '请输入'}${field.label}`,
          trigger: field.type === 'select' || field.type === 'treeSelect' ? 'change' : 'blur',
        },
      ]
    }
  }
  return result
})

function openCreate() {
  isEdit.value = false
  editRow.value = null
  resetForm()
  dialogVisible.value = true
}
function openEdit(row) {
  isEdit.value = true
  editRow.value = row
  resetForm()
  for (const field of props.formFields) {
    if (row[field.prop] !== undefined && row[field.prop] !== null) {
      form[field.prop] = row[field.prop]
    }
  }
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = clone(form)
    if (isEdit.value) {
      await props.api.update(editRow.value[props.idKey], payload)
      ElMessage.success('更新成功')
    } else {
      await props.api.create(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}
async function removeRow(row) {
  await ElMessageBox.confirm(`确定删除“${row[props.columns[0]?.prop] || row[props.idKey]}”吗？`, '提示', {
    type: 'warning',
  })
  await props.api.delete(row[props.idKey])
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
defineExpose({ reload: load })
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
.page-actions {
  display: flex;
  gap: 10px;
}
.filter-card :deep(.el-form-item) {
  margin-bottom: 0;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
