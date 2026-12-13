<template>
  <SimpleCrudPage
    title="编码规则"
    subtitle="物料、采购、销售、工单等单据编码规则"
    permission-prefix="masterdata:codingRule"
    :api="api"
    :columns="columns"
    :form-fields="formFields"
    :default-form="defaultForm"
    search-placeholder="规则编码 / 名称 / 对象"
  >
    <template #toolbar>
      <el-button @click="handleGenerate">生成编码</el-button>
    </template>
  </SimpleCrudPage>
</template>

<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import SimpleCrudPage from '@/components/masterdata/SimpleCrudPage.vue'
import {
  createCodingRule,
  deleteCodingRule,
  generateCode,
  listCodingRules,
  updateCodingRule,
} from '@/api/masterdata'

const api = {
  page: async (params) => {
    let all = await listCodingRules()
    const keyword = (params.keyword || '').toLowerCase()
    if (keyword) {
      all = all.filter((item) =>
        [item.ruleCode, item.ruleName, item.targetType, item.module]
          .filter(Boolean)
          .some((value) => String(value).toLowerCase().includes(keyword)),
      )
    }
    if (params.status !== undefined) {
      all = all.filter((item) => item.status === params.status)
    }
    const total = all.length
    const start = (params.page - 1) * params.pageSize
    return {
      list: all.slice(start, start + params.pageSize),
      total,
      page: params.page,
      pageSize: params.pageSize,
    }
  },
  create: createCodingRule,
  update: updateCodingRule,
  delete: deleteCodingRule,
}

const resetText = (row) =>
  ({ 1: '不重置', 2: '按日', 3: '按月', 4: '按年' }[row.resetCycle] || '-')

const columns = [
  { prop: 'ruleCode', label: '规则编码', minWidth: 130 },
  { prop: 'ruleName', label: '规则名称', minWidth: 150 },
  { prop: 'module', label: '模块', width: 110 },
  { prop: 'targetType', label: '适用对象', minWidth: 150 },
  { prop: 'prefix', label: '前缀', width: 90 },
  { prop: 'datePattern', label: '日期格式', width: 110 },
  { prop: 'seqLength', label: '流水长度', width: 100 },
  { prop: 'seqCurrent', label: '当前流水', width: 100 },
  { prop: 'resetCycle', label: '重置周期', width: 100, formatter: resetText },
  { prop: 'status', label: '状态', width: 90, type: 'status' },
]

const formFields = [
  { prop: 'ruleCode', label: '规则编码', required: true },
  { prop: 'ruleName', label: '规则名称', required: true },
  { prop: 'module', label: '模块' },
  { prop: 'targetType', label: '适用对象', placeholder: '如 items / purchase_orders' },
  { prop: 'prefix', label: '前缀' },
  { prop: 'datePattern', label: '日期格式', placeholder: '如 yyyyMMdd' },
  { prop: 'seqLength', label: '流水号长度', type: 'number', min: 1, max: 12 },
  { prop: 'seqCurrent', label: '当前流水号', type: 'number', min: 0 },
  {
    prop: 'resetCycle',
    label: '重置周期',
    type: 'select',
    options: [
      { value: 1, label: '不重置' },
      { value: 2, label: '按日' },
      { value: 3, label: '按月' },
      { value: 4, label: '按年' },
    ],
  },
  { prop: 'status', label: '状态', type: 'switch' },
  { prop: 'remark', label: '备注', type: 'textarea' },
]

const defaultForm = {
  ruleCode: '',
  ruleName: '',
  module: 'masterdata',
  targetType: 'items',
  prefix: '',
  datePattern: 'yyyyMMdd',
  seqLength: 4,
  seqCurrent: 0,
  resetCycle: 2,
  status: 1,
  remark: '',
}

async function handleGenerate() {
  try {
    const { value } = await ElMessageBox.prompt('请输入目标对象（如 items / purchase_orders）', '生成编码', {
      inputValue: 'items',
      inputPattern: /.+/,
      inputErrorMessage: '目标对象不能为空',
    })
    const code = await generateCode(value)
    ElMessageBox.alert(code, '生成结果', { confirmButtonText: '知道了' })
  } catch (e) {
    // 取消
  }
}
</script>
