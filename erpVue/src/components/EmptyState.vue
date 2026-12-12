<template>
  <div class="empty-state" :class="{ inline: inline }">
    <div class="empty-icon">
      <el-icon :size="iconSize" :color="iconColor">
        <component :is="iconComponent" />
      </el-icon>
    </div>
    <h3 v-if="title" class="empty-title">{{ title }}</h3>
    <p v-if="description" class="empty-desc">{{ description }}</p>
    <div v-if="$slots.default || actionText" class="empty-action">
      <slot>
        <el-button v-if="actionText" type="primary" @click="$emit('action')">
          {{ actionText }}
        </el-button>
      </slot>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { InfoFilled } from '@element-plus/icons-vue'

const props = defineProps({
  title: { type: String, default: '暂无数据' },
  description: { type: String, default: '当前没有可显示的内容' },
  actionText: { type: String, default: '' },
  icon: { type: [String, Object], default: null },
  iconSize: { type: Number, default: 56 },
  iconColor: { type: String, default: '#d0d5dd' },
  inline: { type: Boolean, default: false },
})

defineEmits(['action'])

const iconComponent = computed(() => props.icon || InfoFilled)
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-state.inline {
  padding: 40px 20px;
}

.empty-icon {
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--txt-body);
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: var(--txt-muted);
  max-width: 360px;
  line-height: 1.5;
  margin-bottom: 20px;
}

.empty-action {
  margin-top: 4px;
}
</style>
