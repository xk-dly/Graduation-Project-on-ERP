<template>
  <el-container class="app-shell">
    <el-aside :width="isCollapsed ? '64px' : '240px'" class="app-sidebar">
      <div class="sidebar-header" :class="{ collapsed: isCollapsed }">
        <div class="logo-wrapper"><span class="logo-icon">ERP</span></div>
        <transition name="fade">
          <span v-if="!isCollapsed" class="logo-text">ERP 管理系统</span>
        </transition>
      </div>

      <el-menu
        :default-active="activeTab"
        :collapse="isCollapsed"
        router
        mode="vertical"
        class="sidebar-menu"
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        <SidebarItem v-for="item in userStore.menus" :key="item.id" :item="item" />
      </el-menu>

      <div class="sidebar-footer">
        <el-tooltip :content="isCollapsed ? '展开侧栏' : '折叠侧栏'" placement="right">
          <el-button
            :icon="isCollapsed ? Expand : Fold"
            text
            class="collapse-btn"
            @click="isCollapsed = !isCollapsed"
          />
        </el-tooltip>
        <div v-if="!isCollapsed" class="user-info">
          <el-avatar :size="28" icon="UserFilled" />
          <span class="username">{{ userStore.displayName }}</span>
        </div>
      </div>
    </el-aside>

    <el-container class="main-container">
      <el-header class="app-header-bar">
        <div class="header-top">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle && $route.path !== '/home'">
              {{ currentTitle }}
            </el-breadcrumb-item>
          </el-breadcrumb>
          <div class="header-actions">
            <el-tooltip content="刷新" placement="bottom">
              <el-button :icon="Refresh" circle text @click="refreshPage" />
            </el-tooltip>
            <el-dropdown trigger="click" @command="handleCommand">
              <span class="user-trigger">
                <el-avatar :size="28" icon="UserFilled" />
                <span class="user-name">{{ userStore.displayName }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                  <el-dropdown-item command="password">修改密码</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>

        <el-tabs
          v-model="activeTab"
          type="card"
          closable
          class="app-tabs"
          @tab-click="tabClick"
          @tab-remove="tabRemove"
        >
          <el-tab-pane
            v-for="item in tabList"
            :key="item.path"
            :name="item.path"
            :label="item.title"
          />
        </el-tabs>
      </el-header>

      <el-main class="app-main-content">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>

    <el-dialog v-model="pwdVisible" title="修改密码" width="440px" destroy-on-close>
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="90px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdSubmitting" @click="submitPassword">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  HomeFilled, Fold, Expand, Refresh, ArrowDown, UserFilled,
} from '@element-plus/icons-vue'
import SidebarItem from './SidebarItem.vue'
import { useUserStore } from '@/stores/user'
import { resetDynamicRoutes } from '@/router/dynamic'
import { changePassword } from '@/api/auth'
import { clearTokens } from '@/utils/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapsed = ref(false)
const currentTitle = computed(() => route.meta?.title || '')
const tabList = ref([{ path: '/home', title: '首页' }])
const activeTab = ref(route.path)

watch(
  () => route.path,
  (path) => {
    activeTab.value = path
    const title = route.meta?.title
    if (title && !tabList.value.some((item) => item.path === path)) {
      tabList.value.push({ path, title })
    }
  },
  { immediate: true },
)

function tabClick(tab) {
  router.push(tab.paneName)
}

function tabRemove(path) {
  if (path === '/home') {
    ElMessage.warning('首页不可关闭')
    return
  }
  tabList.value = tabList.value.filter((item) => item.path !== path)
  if (path === route.path) {
    const last = tabList.value[tabList.value.length - 1]
    router.push(last ? last.path : '/home')
  }
}

function refreshPage() {
  const current = route.fullPath
  router.push('/redirect' + current).then(() => router.push(current))
}

function showProfile() {
  const user = userStore.user || {}
  const roles = (userStore.roles || []).map((r) => r.roleName).join('、') || '无'
  ElMessageBox.alert(
    `用户名：${user.username || '-'}\n姓名：${user.realName || '-'}\n部门：${user.deptName || '-'}\n角色：${roles}\n权限数量：${userStore.permissions.length}`,
    '个人信息',
    { confirmButtonText: '知道了' },
  )
}

const pwdVisible = ref(false)
const pwdSubmitting = ref(false)
const pwdFormRef = ref()
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度 6-64', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
}

async function submitPassword() {
  await pwdFormRef.value.validate()
  pwdSubmitting.value = true
  try {
    await changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码已修改，请重新登录')
    pwdVisible.value = false
    userStore.reset()
    clearTokens()
    resetDynamicRoutes(router)
    router.replace('/login')
  } finally {
    pwdSubmitting.value = false
  }
}

async function handleCommand(command) {
  if (command === 'profile') {
    showProfile()
    return
  }
  if (command === 'password') {
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
    pwdVisible.value = true
    return
  }
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    } catch (e) {
      return
    }
    await userStore.logout()
    resetDynamicRoutes(router)
    router.replace('/login')
  }
}
</script>

<style scoped>
.app-shell {
  height: 100vh;
  display: flex;
}

.app-sidebar {
  background-color: var(--bg-sidebar);
  display: flex;
  flex-direction: column;
  transition: width var(--transition-slow);
  overflow: hidden;
  position: relative;
  z-index: var(--z-sidebar);
}

.sidebar-header {
  display: flex;
  align-items: center;
  height: 60px;
  padding: 0 18px;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
  overflow: hidden;
}
.sidebar-header.collapsed {
  justify-content: center;
  padding: 0;
}
.logo-wrapper {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, var(--primary), var(--primary-light));
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(108, 92, 231, 0.35);
}
.logo-icon {
  color: #fff;
  font-weight: 800;
  font-size: 14px;
  letter-spacing: 1px;
  font-family: var(--font-mono);
}
.logo-text {
  color: var(--aside-text-active);
  font-weight: 700;
  font-size: 16px;
  white-space: nowrap;
  letter-spacing: 0.5px;
}

.sidebar-menu {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  border-right: none !important;
  padding: 4px 0;
}
.sidebar-menu:not(.el-menu--collapse) {
  width: 240px;
}
.sidebar-menu .el-menu-item .el-icon,
.sidebar-menu .el-sub-menu__title .el-icon {
  font-size: 18px;
  margin-right: 8px;
}

.sidebar-footer {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  gap: 10px;
  flex-shrink: 0;
}
.collapse-btn {
  color: var(--aside-text) !important;
  font-size: 18px;
  flex-shrink: 0;
}
.collapse-btn:hover {
  color: var(--aside-text-active) !important;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  overflow: hidden;
  white-space: nowrap;
}
.username {
  color: var(--aside-text);
  font-size: 13px;
}

.app-header-bar {
  height: auto !important;
  background: var(--bg-header);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border-light);
  padding: 0 20px;
  display: flex;
  flex-direction: column;
  z-index: var(--z-header);
}
.header-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
.header-actions .el-button {
  color: var(--txt-secondary);
}
.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: var(--txt-secondary);
}
.user-name {
  font-size: 13px;
}

.app-tabs {
  margin-top: 0;
}
.app-main-content {
  background: var(--bg-page);
  padding: 16px;
  overflow-y: auto;
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.page-fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
