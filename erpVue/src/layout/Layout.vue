<template>
  <el-container style="height: 100vh; display: flex">
    <!-- 左侧侧边栏 -->
    <el-aside
      :width="isCollapsed ? '64px' : '240px'"
      class="app-sidebar"
    >
      <!-- Logo 区域 -->
      <div class="sidebar-header" :class="{ collapsed: isCollapsed }">
        <div class="logo-wrapper">
          <span class="logo-icon">ERP</span>
        </div>
        <transition name="fade">
          <span v-if="!isCollapsed" class="logo-text">ERP 管理系统</span>
        </transition>
      </div>

      <!-- 导航菜单 -->
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapsed"
        router
        mode="vertical"
        class="sidebar-menu"
      >
        <!-- 首页 & 看板 -->
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        <el-menu-item index="/view">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>数据看板</template>
        </el-menu-item>
        <el-menu-item index="/test">
          <template #title>测试页面</template>
        </el-menu-item>

        <!-- 销售管理 -->
        <el-sub-menu index="/sales">
          <template #title>
            <el-icon><ShoppingCart /></el-icon>
            <span>销售管理</span>
          </template>
          <el-menu-item index="/sales/orders">
            <el-icon><List /></el-icon>
            <template #title>销售订单</template>
          </el-menu-item>
          <el-menu-item index="/sales/customers">
            <el-icon><UserFilled /></el-icon>
            <template #title>客户管理</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 产品管理 -->
        <el-sub-menu index="/product">
          <template #title>
            <el-icon><Box /></el-icon>
            <span>产品管理</span>
          </template>
          <el-menu-item index="/product/items">
            <el-icon><Goods /></el-icon>
            <template #title>物料管理</template>
          </el-menu-item>
          <el-menu-item index="/product/bom">
            <el-icon><Connection /></el-icon>
            <template #title>产品 BOM</template>
          </el-menu-item>
          <el-menu-item index="/product/info">
            <el-icon><Document /></el-icon>
            <template #title>产品信息</template>
          </el-menu-item>
          <el-menu-item index="/product/price">
            <el-icon><Coin /></el-icon>
            <template #title>销售价格</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 采购管理 -->
        <el-sub-menu index="/purchase">
          <template #title>
            <el-icon><Tickets /></el-icon>
            <span>采购管理</span>
          </template>
          <el-menu-item index="/purchase/orders">
            <el-icon><Document /></el-icon>
            <template #title>采购订单</template>
          </el-menu-item>
          <el-menu-item index="/purchase/suppliers">
            <el-icon><Van /></el-icon>
            <template #title>供应商管理</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 库存管理 -->
        <el-sub-menu index="/inventory">
          <template #title>
            <el-icon><Box /></el-icon>
            <span>库存管理</span>
          </template>
          <el-menu-item index="/inventory/stock">
            <el-icon><Memo /></el-icon>
            <template #title>库存管理</template>
          </el-menu-item>
          <el-menu-item index="/inventory/warehouses">
            <el-icon><HomeFilled /></el-icon>
            <template #title>仓库管理</template>
          </el-menu-item>
          <el-menu-item index="/inventory/movements">
            <el-icon><List /></el-icon>
            <template #title>库存流水</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 生产管理 -->
        <el-sub-menu index="/production">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>生产管理</span>
          </template>
          <el-menu-item index="/production/work-orders">
            <el-icon><Memo /></el-icon>
            <template #title>生产工单</template>
          </el-menu-item>
          <el-menu-item index="/production/equipment">
            <el-icon><Monitor /></el-icon>
            <template #title>设备管理</template>
          </el-menu-item>
          <el-menu-item index="/production/log">
            <el-icon><Document /></el-icon>
            <template #title>生产日志</template>
          </el-menu-item>
          <el-menu-item index="/production/reports">
            <el-icon><DataAnalysis /></el-icon>
            <template #title>生产报表</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 人事管理 -->
        <el-sub-menu index="/hr">
          <template #title>
            <el-icon><Avatar /></el-icon>
            <span>人事管理</span>
          </template>
          <el-menu-item index="/hr/employees">
            <el-icon><UserFilled /></el-icon>
            <template #title>员工管理</template>
          </el-menu-item>
          <el-menu-item index="/hr/attendance">
            <el-icon><Clock /></el-icon>
            <template #title>考勤管理</template>
          </el-menu-item>
          <el-menu-item index="/hr/salary">
            <el-icon><Money /></el-icon>
            <template #title>工资管理</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 财务管理 -->
        <el-sub-menu index="/finance">
          <template #title>
            <el-icon><Coin /></el-icon>
            <span>财务管理</span>
          </template>
          <el-menu-item index="/finance/payables">
            <el-icon><Sell /></el-icon>
            <template #title>应付账款</template>
          </el-menu-item>
          <el-menu-item index="/finance/receivables">
            <el-icon><CreditCard /></el-icon>
            <template #title>应收账款</template>
          </el-menu-item>
          <el-menu-item index="/finance/order-costs">
            <el-icon><TrendCharts /></el-icon>
            <template #title>订单成本</template>
          </el-menu-item>
        </el-sub-menu>

        <!-- 系统管理 -->
        <el-sub-menu index="/system">
          <template #title>
            <el-icon><Tools /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/users">
            <el-icon><User /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>
          <el-menu-item index="/system/permissions">
            <el-icon><Lock /></el-icon>
            <template #title>权限管理</template>
          </el-menu-item>
          <el-menu-item index="/system/user-log">
            <el-icon><Notebook /></el-icon>
            <template #title>操作日志</template>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>

      <!-- 侧边栏底部 -->
      <div class="sidebar-footer">
        <el-tooltip :content="isCollapsed ? '展开侧栏' : '折叠侧栏'" placement="right">
          <el-button
            :icon="isCollapsed ? Expand : Fold"
            text
            class="collapse-btn"
            @click="toggleCollapse"
          />
        </el-tooltip>
        <div v-if="!isCollapsed" class="user-info">
          <el-avatar :size="28" icon="UserFilled" />
          <span class="username">管理员</span>
        </div>
      </div>
    </el-aside>

    <!-- 右侧内容区 -->
    <el-container class="main-container">
      <!-- 顶部: 面包屑 + 标签页 -->
      <el-header class="app-header-bar">
        <div class="header-top">
          <div class="breadcrumb-area">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item v-if="currentTitle && $route.path !== '/home'">
                {{ currentTitle }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-actions">
            <el-tooltip content="全局搜索" placement="bottom">
              <el-button :icon="Search" circle text @click="handleGlobalSearch" />
            </el-tooltip>
            <el-tooltip content="刷新" placement="bottom">
              <el-button :icon="Refresh" circle text @click="refreshCurrentPage" />
            </el-tooltip>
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

      <!-- 页面内容 -->
      <el-main class="app-main-content">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  HomeFilled, DataAnalysis,
  ShoppingCart, List, UserFilled,
  Box, Document, Connection, Goods, Coin,
  Tickets, Van,
  Memo, Setting, Monitor,
  Avatar, Clock, Money,
  Sell, CreditCard, TrendCharts,
  Tools, User, Lock, Notebook,
  Expand, Fold, Search, Refresh,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const isCollapsed = ref(false)
function toggleCollapse() {
  isCollapsed.value = !isCollapsed.value
}

const currentTitle = computed(() => route.meta?.title || '')

const tabList = ref([{ path: '/home', title: '首页' }])
const activeTab = ref('')

watch(
  () => route.path,
  (newPath) => {
    activeTab.value = newPath
    const currentRoute = route.matched[1]
    if (!currentRoute) return
    const title = currentRoute.meta.title
    const path = currentRoute.path
    const hasTab = tabList.value.some((item) => item.path === path)
    if (!hasTab) {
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
    router.push(last.path)
  }
}

function handleGlobalSearch() {
  ElMessage.info('全局搜索功能即将推出')
}

function refreshCurrentPage() {
  const currentRoute = route.fullPath
  router.push('/redirect' + currentRoute).then(() => {
    router.push(currentRoute)
  })
}
</script>

<style scoped>
/* ─── 侧边栏 ─── */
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

/* 菜单 */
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

/* 侧边栏底部 */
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
  white-space: nowrap;
}

/* ─── 顶栏 ─── */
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
  height: 40px;
  padding-top: 4px;
}

.breadcrumb-area {
  display: flex;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}
.header-actions .el-button {
  color: var(--txt-secondary);
}

/* 标签页 */
.app-tabs {
  margin-top: 0;
}

/* ─── 主体内容区 ─── */
.app-main-content {
  background: var(--bg-page);
  padding: 0;
  overflow-y: auto;
}

/* ─── 过渡动画 ─── */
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
