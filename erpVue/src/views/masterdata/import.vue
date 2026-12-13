<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>数据导入</h2>
        <p>Excel 模板批量导入基础数据，逐行校验并返回错误明细</p>
      </div>
    </div>

    <el-card shadow="never">
      <div class="section-title">物料导入</div>
      <div class="tip">
        1. 下载模板；2. 按模板填写（物料编码、名称、单位必填）；3. 上传 .xlsx 文件。导入按物料编码新增或更新。
      </div>
      <div class="actions">
        <el-button :icon="Download" @click="handleDownloadTemplate">下载物料模板</el-button>
        <el-upload
          :auto-upload="false"
          :limit="1"
          accept=".xlsx"
          :file-list="fileList"
          :on-change="handleFileChange"
          :on-remove="handleFileRemove"
        >
          <el-button type="primary" :icon="Upload">选择 Excel</el-button>
        </el-upload>
        <el-button type="success" :loading="loading" @click="handleImport">开始导入</el-button>
      </div>

      <el-alert
        v-if="result"
        :title="`导入完成：总计 ${result.total}，成功 ${result.success}，失败 ${result.fail}，批次 ${result.batchNo}`"
        :type="result.fail === 0 ? 'success' : 'warning'"
        :closable="false"
        show-icon
      />
      <div v-if="result?.errors?.length" class="errors">
        <div class="errors-head">
          <span>错误明细（{{ result.errors.length }} 条）</span>
          <el-button link type="primary" :icon="Download" @click="downloadErrors">下载错误明细</el-button>
        </div>
        <div v-for="error in result.errors" :key="error" class="error">{{ error }}</div>
      </div>
    </el-card>

    <el-card shadow="never">
      <div class="section-title">模板字段说明（物料）</div>
      <el-table :data="templateFields" border size="small">
        <el-table-column prop="field" label="列名" width="140" />
        <el-table-column prop="required" label="必填" width="80" align="center" />
        <el-table-column prop="description" label="说明" min-width="300" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, Download } from '@element-plus/icons-vue'
import { downloadItemTemplate, importItems } from '@/api/masterdata'
import { exportCsv } from '@/utils/export'

const loading = ref(false)
const file = ref(null)
const fileList = ref([])
const result = ref(null)
const templateFields = [
  { field: '物料编码', required: '是', description: '唯一，重复时更新该物料' },
  { field: '物料名称', required: '是', description: '物料名称' },
  { field: '分类编码', required: '否', description: '必须已存在，如 CAT-STEEL' },
  { field: '物料类型', required: '否', description: '原材料/半成品/成品/包装材料/其他，或 1-5' },
  { field: '规格型号', required: '否', description: '规格型号' },
  { field: '单位', required: '是', description: '计量单位' },
  { field: '参考采购价', required: '否', description: '数字' },
  { field: '参考销售价', required: '否', description: '数字' },
  { field: '安全库存', required: '否', description: '数字' },
  { field: '状态', required: '否', description: '启用/停用，或 1/0' },
]

function handleFileChange(uploadFile) {
  file.value = uploadFile.raw
  fileList.value = [uploadFile]
}
function handleFileRemove() {
  file.value = null
  fileList.value = []
}
async function handleDownloadTemplate() {
  try {
    await downloadItemTemplate()
  } catch (e) {
    ElMessage.error(e.message || '下载模板失败')
  }
}
function downloadErrors() {
  if (!result.value?.errors?.length) return
  exportCsv('物料导入错误明细.csv', [
    { label: '错误信息', value: (row) => row },
  ], result.value.errors)
}
async function handleImport() {
  if (!file.value) {
    ElMessage.warning('请先选择 Excel 文件')
    return
  }
  loading.value = true
  try {
    result.value = await importItems(file.value)
    ElMessage.success('导入完成')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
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
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--txt-primary);
  margin-bottom: 10px;
}
.tip {
  color: var(--txt-secondary);
  font-size: 13px;
  line-height: 1.8;
  margin-bottom: 16px;
}
.actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.errors-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  font-weight: 600;
  color: #c0392b;
}
.errors {
  margin-top: 12px;
  max-height: 260px;
  overflow: auto;
  padding: 10px;
  border-radius: 8px;
  background: #fff6f6;
}
.error {
  color: #c0392b;
  font-size: 12px;
  line-height: 1.8;
}
</style>
