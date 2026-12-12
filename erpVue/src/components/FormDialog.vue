<template>
  <el-dialog
    v-model="visible"
    :title="title"
    :width="width"
    :destroy-on-close="destroyOnClose"
    :close-on-click-modal="closeOnClickModal"
    :class="dialogClass"
    @closed="handleClosed"
  >
    <el-form
      ref="formRef"
      :model="model"
      :label-width="labelWidth"
      :label-position="labelPosition"
      :rules="rules"
      v-bind="$attrs"
      class="form-dialog-form"
    >
      <slot :model="model" />
    </el-form>

    <template #footer>
      <div class="form-dialog-footer">
        <el-button @click="handleCancel" :disabled="submitting">
          {{ cancelText }}
        </el-button>
        <el-button
          type="primary"
          :loading="submitting"
          @click="handleSubmit"
        >
          {{ submitText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '表单' },
  model: { type: Object, default: () => ({}) },
  rules: { type: Object, default: () => ({}) },
  width: { type: String, default: '520px' },
  labelWidth: { type: String, default: '100px' },
  labelPosition: { type: String, default: 'right' },
  destroyOnClose: { type: Boolean, default: true },
  closeOnClickModal: { type: Boolean, default: false },
  submitText: { type: String, default: '确定' },
  cancelText: { type: String, default: '取消' },
  submitHandler: { type: Function, default: null },
  dialogClass: { type: String, default: '' },
})

const emit = defineEmits(['update:modelValue', 'success', 'cancel'])

const visible = ref(props.modelValue)
const submitting = ref(false)
const formRef = ref(null)

watch(() => props.modelValue, (val) => {
  visible.value = val
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

function handleClosed() {
  formRef.value?.resetFields()
}

async function handleSubmit() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请检查表单填写')
    return
  }

  if (props.submitHandler) {
    submitting.value = true
    try {
      await props.submitHandler()
      emit('success')
      visible.value = false
    } catch (e) {
      // 错误由调用方自行处理
    } finally {
      submitting.value = false
    }
  } else {
    emit('success')
    visible.value = false
  }
}

function handleCancel() {
  emit('cancel')
  visible.value = false
}
</script>

<style>
.form-dialog-form {
  padding: 4px 0;
}

.form-dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
