<template>
  <el-dialog
    v-model="visible"
    title="删除确认"
    :width="width"
    destroy-on-close
    :close-on-click-modal="false"
    class="confirm-delete-dialog"
  >
    <div class="confirm-body">
      <div class="confirm-icon">
        <el-icon :size="48" color="#d63031"><WarningFilled /></el-icon>
      </div>
      <div class="confirm-text">
        <p class="confirm-message">{{ message }}</p>
        <p v-if="detail" class="confirm-detail">{{ detail }}</p>
      </div>
    </div>

    <template #footer>
      <div class="confirm-footer">
        <el-button @click="visible = false" :disabled="loading">
          取消
        </el-button>
        <el-button
          type="danger"
          :loading="loading"
          @click="handleConfirm"
        >
          确认删除
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { WarningFilled } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  message: { type: String, default: '确定要删除该记录吗？此操作不可恢复。' },
  detail: { type: String, default: '' },
  width: { type: String, default: '420px' },
  loading: { type: Boolean, default: false },
})

const emit = defineEmits(['update:modelValue', 'confirm'])

const visible = ref(props.modelValue)

watch(() => props.modelValue, (val) => {
  visible.value = val
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

function handleConfirm() {
  emit('confirm')
}
</script>

<style scoped>
.confirm-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 16px 0;
  gap: 16px;
}

.confirm-icon {
  display: flex;
  align-items: center;
  justify-content: center;
}

.confirm-message {
  font-size: 15px;
  font-weight: 500;
  color: var(--txt-body);
  line-height: 1.5;
}

.confirm-detail {
  font-size: 13px;
  color: var(--txt-muted);
  margin-top: 8px;
}

.confirm-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
}
</style>
