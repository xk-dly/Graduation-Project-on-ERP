<template>
  <div class="app-table-wrapper">
    <!-- 工具栏 -->
    <div class="app-table-toolbar">
      <!-- 第一行：按钮 -->
      <div class="toolbar-row toolbar-row-top">
        <div class="toolbar-left">
          <slot name="toolbar-buttons" />
        </div>
        <div class="toolbar-right">
          <slot name="toolbar-right" />
        </div>
      </div>
      <!-- 第二行：搜索 + 筛选 -->
      <div class="toolbar-row toolbar-row-bottom">
        <el-input
          v-if="showSearch"
          v-model="searchText"
          :placeholder="searchPlaceholder"
          clearable
          :prefix-icon="Search"
          class="table-search-input"
          @input="handleSearchInput"
          @clear="handleSearchInput"
        />
        <slot name="toolbar-filters" />
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="app-table-container">
      <el-table
        ref="tableRef"
        :data="data"
        :row-key="rowKey"
        :border="border"
        :stripe="stripe"
        :highlight-current-row="highlightCurrentRow"
        :loading="loading"
        @row-click="(row, column, event) => $emit('row-click', row, column, event)"
        @selection-change="(selection) => $emit('selection-change', selection)"
        @sort-change="(sortInfo) => $emit('sort-change', sortInfo)"
        class="app-table"
      >
        <!-- 选择列 -->
        <el-table-column v-if="selection" type="selection" width="45" />

        <!-- 序号列 -->
        <el-table-column v-if="showIndex" type="index" width="75" label="#" align="center" :index="indexFormatter" />

        <!-- 动态列 -->
        <el-table-column
          v-for="col in columns"
          :key="col.prop || col.label"
          :prop="col.prop"
          :label="col.label"
          :width="col.width"
          :min-width="col.minWidth"
          :align="col.align || 'left'"
          :fixed="col.fixed"
          :sortable="col.sortable"
          :show-overflow-tooltip="col.showOverflowTooltip ?? true"
        >
          <!-- 自定义渲染插槽: column-{prop} -->
          <template #default="scope">
            <slot :name="`column-${col.prop}`" :row="scope.row" :column="col" :index="scope.$index">
              <!-- 默认渲染 -->
              <template v-if="col.tag">
                <el-tag
                  :type="getTagType(scope.row, col)"
                  :effect="col.tagEffect || 'light'"
                  size="small"
                  round
                >
                  {{ getCellValue(scope.row, col) }}
                </el-tag>
              </template>
              <template v-else-if="col.switch">
                <el-switch
                  :model-value="scope.row[col.prop]"
                  :active-value="col.switchActiveValue ?? 1"
                  :inactive-value="col.switchInactiveValue ?? 0"
                  disabled
                />
              </template>
              <template v-else>
                {{ getCellValue(scope.row, col) }}
              </template>
            </slot>
          </template>
        </el-table-column>

        <!-- 操作列插槽 -->
        <el-table-column
          v-if="$slots['column-actions']"
          label="操作"
          :width="actionsWidth || 120"
          align="center"
          fixed="right"
        >
          <template #default="scope">
            <slot name="column-actions" :row="scope.row" :index="scope.$index" />
          </template>
        </el-table-column>

        <!-- 空状态插槽 -->
        <template #empty>
          <slot name="empty">
            <div class="table-empty">
              <el-icon :size="48" color="#d0d5dd"><InfoFilled /></el-icon>
              <p>暂无数据</p>
            </div>
          </slot>
        </template>
      </el-table>
    </div>

    <!-- 分页 -->
    <div v-if="showPagination && total > 0" class="app-table-pagination">
      <div class="pagination-info" v-if="showPaginationInfo">
        <el-icon><Document /></el-icon>
        共 {{ total }} 条记录，第 {{ currentPage }} / {{ totalPages }} 页
      </div>
      <el-pagination
        :current-page="currentPage"
        :page-size="pageSize"
        :page-sizes="pageSizes"
        :total="total"
        :layout="paginationLayout"
        background
        small
        @current-change="(page) => $emit('update:currentPage', page)"
        @size-change="(size) => $emit('update:pageSize', size)"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Search, Document, InfoFilled } from '@element-plus/icons-vue'

const props = defineProps({
  /** 列定义 */
  columns: { type: Array, default: () => [] },
  /** 表格数据 */
  data: { type: Array, default: () => [] },
  /** 行 key */
  rowKey: { type: String, default: 'id' },
  /** 加载状态 */
  loading: { type: Boolean, default: false },
  /** 是否显示边框 */
  border: { type: Boolean, default: true },
  /** 是否显示斑马纹 */
  stripe: { type: Boolean, default: true },
  /** 高亮当前行 */
  highlightCurrentRow: { type: Boolean, default: true },
  /** 是否显示序数列 */
  showIndex: { type: Boolean, default: true },
  /** 是否显示选择列 */
  selection: { type: Boolean, default: false },
  /** 是否显示搜索框 */
  showSearch: { type: Boolean, default: true },
  /** 搜索占位符 */
  searchPlaceholder: { type: String, default: '搜索…' },
  /** 是否显示分页 */
  showPagination: { type: Boolean, default: true },
  /** 是否显示分页信息 */
  showPaginationInfo: { type: Boolean, default: true },
  /** 每页条数 */
  pageSize: { type: Number, default: 15 },
  /** 每页条数选项 */
  pageSizes: { type: Array, default: () => [10, 15, 20, 30, 50] },
  /** 总条数 */
  total: { type: Number, default: 0 },
  /** 当前页 */
  currentPage: { type: Number, default: 1 },
  /** 分页布局 */
  paginationLayout: { type: String, default: 'total, sizes, prev, pager, next, jumper' },
  /** 操作列宽度 */
  actionsWidth: { type: Number, default: 120 },
  /** 标签颜色映射函数 */
  tagTypeMap: { type: Function, default: null },
})

const emit = defineEmits([
  'row-click',
  'selection-change',
  'sort-change',
  'page-change',
  'size-change',
  'search',
  'update:currentPage',
  'update:pageSize',
])

const tableRef = ref(null)
const searchText = ref('')

const totalPages = computed(() => {
  return Math.ceil(props.total / props.pageSize) || 1
})

function indexFormatter(index) {
  return (props.currentPage - 1) * props.pageSize + index + 1
}

function getCellValue(row, col) {
  if (col.formatter) return col.formatter(row, col)
  if (col.prop) return row[col.prop]
  return ''
}

function getTagType(row, col) {
  if (props.tagTypeMap && col.tagProp) {
    return props.tagTypeMap(row[col.tagProp])
  }
  return col.tagType || ''
}

function handleSearchInput() {
  emit('search', searchText.value)
}

function clearSearch() {
  searchText.value = ''
  emit('search', '')
}

defineExpose({ clearSearch, tableRef })
</script>

<style scoped>
.app-table-wrapper {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.03);
  overflow: hidden;
}

/* ── 工具栏 ── */
.app-table-toolbar {
  display: flex;
  flex-direction: column;
  padding: 12px 20px;
  border-bottom: 1px solid #f0f2f5;
  gap: 10px;
}

.toolbar-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.toolbar-row-top {
  justify-content: space-between;
}

.toolbar-row-bottom {
  flex-wrap: wrap;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.table-search-input {
  width: 220px;
}

.table-refresh-btn {
  transition: all 0.3s;
}
.table-refresh-btn:hover {
  transform: rotate(15deg);
}

/* ── 表格容器 ── */
.app-table-container {
  padding: 0;
}

/* ── 表格样式 ── */
.app-table {
  width: 100%;
}

/* Element Plus 表格全局美化覆盖 */
:deep(.el-table__header-wrapper) {
  border-radius: 12px 12px 0 0;
}

:deep(.el-table th.el-table__cell) {
  background-color: #f8f9fc;
  color: #303133;
  font-weight: 600;
  font-size: 13px;
  padding: 10px 8px;
}

:deep(.el-table .el-table__cell) {
  padding: 8px;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell) {
  background-color: #fafbfd;
}

:deep(.el-table--enable-row-hover .el-table__body tr:hover > td) {
  background-color: #eef1f8;
}

:deep(.el-table__body tr.current-row > td) {
  background-color: #e6f0ff;
}

/* ── 分页 ── */
.app-table-pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  border-top: 1px solid #f0f2f5;
  flex-wrap: wrap;
  gap: 10px;
}

.pagination-info {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: #909399;
}

/* ── 空状态 ── */
.table-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 40px 0;
  color: #909399;
  font-size: 14px;
}

/* ── 响应式 ── */
@media (max-width: 768px) {
  .app-table-toolbar {
    flex-direction: column;
    align-items: stretch;
  }
  .toolbar-left,
  .toolbar-right {
    width: 100%;
  }
  .table-search-input {
    width: 100%;
  }
  .app-table-pagination {
    flex-direction: column;
    align-items: center;
  }
}
</style>
