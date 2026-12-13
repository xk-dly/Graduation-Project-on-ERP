<template>
  <div class="home-page">
    <div class="welcome-card">
      <div>
        <h1>你好，{{ userStore.displayName }}</h1>
        <p>欢迎使用 ERP 管理系统。当前角色：{{ roleNames }}</p>
      </div>
      <el-tag type="success" effect="dark">系统运行中</el-tag>
    </div>

    <el-row :gutter="16" class="cards">
      <el-col :xs="12" :sm="12" :md="6" v-for="card in cards" :key="card.label">
        <el-card shadow="never" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-hint">{{ card.hint }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <span>快捷入口</span>
      </template>
      <div class="quick-links">
        <el-button
          v-for="link in quickLinks"
          :key="link.path"
          v-permission="link.permission"
          type="primary"
          plain
          @click="$router.push(link.path)"
        >
          {{ link.label }}
        </el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span>当前账号</span>
      </template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="用户名">{{ user.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ user.realName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ user.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleNames }}</el-descriptions-item>
        <el-descriptions-item label="权限数量">{{ userStore.permissions.length }}</el-descriptions-item>
        <el-descriptions-item label="账号状态">
          {{ user.status === 1 ? '启用' : user.status === 0 ? '待审核' : '停用' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const user = computed(() => userStore.user || {})
const roleNames = computed(
  () => (userStore.roles || []).map((role) => role.roleName).join('、') || '未分配',
)

const cards = computed(() => [
  {
    label: '我的权限',
    value: userStore.permissions.length,
    hint: '当前账号拥有的权限项',
  },
  {
    label: '我的角色',
    value: userStore.roles.length,
    hint: roleNames.value,
  },
  {
    label: '所属部门',
    value: user.value.deptName || '-',
    hint: '数据权限归属部门',
  },
  {
    label: '账号状态',
    value: user.value.status === 1 ? '正常' : '待处理',
    hint: user.value.mustChangePassword === 1 ? '下次登录需修改密码' : '账号安全状态正常',
  },
])

const quickLinks = [
  { label: '用户管理', path: '/system/users', permission: 'system:user:list' },
  { label: '角色管理', path: '/system/roles', permission: 'system:role:list' },
  { label: '权限管理', path: '/system/permissions', permission: 'system:permission:list' },
  { label: '部门管理', path: '/system/depts', permission: 'system:dept:list' },
  { label: '操作日志', path: '/system/logs', permission: 'system:log:list' },
]
</script>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.welcome-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 28px;
  border-radius: var(--radius-lg);
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  box-shadow: 0 16px 40px rgba(108, 92, 231, 0.25);
}
.welcome-card h1 {
  margin: 0;
  font-size: 24px;
}
.welcome-card p {
  margin: 8px 0 0;
  opacity: 0.9;
  font-size: 13px;
}
.cards {
  row-gap: 16px;
}
.stat-card {
  border: 1px solid var(--border-light);
}
.stat-label {
  color: var(--txt-secondary);
  font-size: 13px;
}
.stat-value {
  margin-top: 8px;
  font-size: 24px;
  font-weight: 700;
  color: var(--txt-primary);
}
.stat-hint {
  margin-top: 6px;
  color: var(--txt-tertiary);
  font-size: 12px;
}
.quick-links {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
