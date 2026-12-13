<template>
  <template v-if="item.visible !== 0">
    <el-sub-menu v-if="hasChildren" :index="subMenuIndex">
      <template #title>
        <el-icon><component :is="iconComponent" /></el-icon>
        <span>{{ item.permissionName }}</span>
      </template>
      <SidebarItem v-for="child in visibleChildren" :key="child.id" :item="child" />
    </el-sub-menu>
    <el-menu-item v-else :index="item.path || String(item.id)">
      <el-icon><component :is="iconComponent" /></el-icon>
      <template #title>{{ item.permissionName }}</template>
    </el-menu-item>
  </template>
</template>

<script setup>
import { computed } from 'vue'
import {
  Folder, Document, HomeFilled, Setting, User, UserFilled, Lock, Tickets, Box, Van,
  Memo, Monitor, Avatar, Clock, Money, Sell, CreditCard, TrendCharts, Tools, Notebook,
  Goods, Connection, Coin, DataAnalysis, ShoppingCart, List, Menu as MenuIcon,
} from '@element-plus/icons-vue'

defineOptions({ name: 'SidebarItem' })

const props = defineProps({
  item: { type: Object, required: true },
})

const iconMap = {
  HomeFilled, Setting, User, UserFilled, Lock, Tickets, Box, Van, Memo, Monitor,
  Avatar, Clock, Money, Sell, CreditCard, TrendCharts, Tools, Notebook, Goods,
  Connection, Coin, DataAnalysis, ShoppingCart, List, Menu: MenuIcon, Folder, Document,
}

const visibleChildren = computed(() =>
  (props.item.children || []).filter((child) => child.visible !== 0 && child.permissionType !== 3),
)
const hasChildren = computed(() => visibleChildren.value.length > 0)
const subMenuIndex = computed(() => props.item.path || `dir_${props.item.id}`)
const iconComponent = computed(() => {
  if (props.item.icon && iconMap[props.item.icon]) {
    return iconMap[props.item.icon]
  }
  return hasChildren.value ? Folder : Document
})
</script>
