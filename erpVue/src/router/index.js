import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/redirect/:pathMatch(.*)',
    component: () => import('@/views/redirect.vue'),
  },

  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/home',
    children: [
      // ===== 首页 & 看板 =====
      {
        path: 'home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页', icon: 'HomeFilled' },
      },
      {
        path: 'view',
        component: () => import('@/views/view.vue'),
        meta: { title: '数据看板', icon: 'DataBoard' },
      },
      {
        path: 'test',
        component: () => import('@/views/test.vue'),
        meta: { title: '测试页面', icon: 'Document' },
      },

      // ===== 物料管理 =====
      {
        path: 'product/items',
        component: () => import('@/views/product/items.vue'),
        meta: { title: '物料表', icon: 'Goods' },
      },
      {
        path: 'product/bom',
        component: () => import('@/views/product/bom.vue'),
        meta: { title: '产品BOM', icon: 'Connection' },
      },
      {
        path: 'product/info',
        component: () => import('@/views/product/info.vue'),
        meta: { title: '产品信息', icon: 'InfoFilled' },
      },
      {
        path: 'product/price',
        component: () => import('@/views/product/price.vue'),
        meta: { title: '产品销售价格表', icon: 'Coin' },
      },

      // ===== 销售模块 =====
      {
        path: 'sales/orders',
        component: () => import('@/views/sales/sales.vue'),
        meta: { title: '销售订单', icon: 'ShoppingCart' },
      },
      {
        path: 'sales/customers',
        component: () => import('@/views/sales/customer.vue'),
        meta: { title: '客户管理', icon: 'UserFilled' },
      },
      // 旧路径重定向
      {
        path: 'sales/sales',
        redirect: '/sales/orders',
      },
      {
        path: 'sales/customer',
        redirect: '/sales/customers',
      },

      // ===== 采购模块 =====
      {
        path: 'purchase/orders',
        component: () => import('@/views/purchase/orders.vue'),
        meta: { title: '采购订单', icon: 'Tickets' },
      },
      {
        path: 'purchase/suppliers',
        component: () => import('@/views/purchase/suppliers.vue'),
        meta: { title: '供应商管理', icon: 'Truck' },
      },

      // ===== 库存模块 =====
      {
        path: 'inventory/stock',
        component: () => import('@/views/inventory/stock.vue'),
        meta: { title: '库存管理', icon: 'Box' },
      },
      {
        path: 'inventory/warehouses',
        component: () => import('@/views/inventory/warehouses.vue'),
        meta: { title: '仓库管理', icon: 'HomeFilled' },
      },
      {
        path: 'inventory/movements',
        component: () => import('@/views/inventory/movements.vue'),
        meta: { title: '库存流水', icon: 'List' },
      },

      // ===== 工单 / 生产模块 =====
      {
        path: 'production/work-orders',
        component: () => import('@/views/production/workOrders.vue'),
        meta: { title: '生产工单', icon: 'Memo' },
      },
      {
        path: 'production/equipment',
        component: () => import('@/views/production/equipment.vue'),
        meta: { title: '设备管理', icon: 'Monitor' },
      },
      {
        path: 'production/log',
        component: () => import('@/views/production/log.vue'),
        meta: { title: '生产日志', icon: 'Document' },
      },
      {
        path: 'production/reports',
        component: () => import('@/views/production/reports.vue'),
        meta: { title: '生产报表', icon: 'DataAnalysis' },
      },

      // ===== 人事模块 =====
      {
        path: 'hr/employees',
        component: () => import('@/views/hr/employees.vue'),
        meta: { title: '员工管理', icon: 'Avatar' },
      },
      {
        path: 'hr/attendance',
        component: () => import('@/views/hr/attendance.vue'),
        meta: { title: '考勤管理', icon: 'Clock' },
      },
      {
        path: 'hr/salary',
        component: () => import('@/views/hr/salary.vue'),
        meta: { title: '工资管理', icon: 'Money' },
      },

      // ===== 财务模块 =====
      {
        path: 'finance/payables',
        component: () => import('@/views/finance/payables.vue'),
        meta: { title: '应付账款', icon: 'Sell' },
      },
      {
        path: 'finance/receivables',
        component: () => import('@/views/finance/receivables.vue'),
        meta: { title: '应收账款', icon: 'CreditCard' },
      },
      {
        path: 'finance/order-costs',
        component: () => import('@/views/finance/orderCosts.vue'),
        meta: { title: '订单成本', icon: 'TrendCharts' },
      },

      // ===== 系统管理 =====
      {
        path: 'system/users',
        component: () => import('@/views/User.vue'),
        meta: { title: '用户管理', icon: 'User' },
      },
      {
        path: 'system/permissions',
        component: () => import('@/views/system/permissions.vue'),
        meta: { title: '权限管理', icon: 'Lock' },
      },
      {
        path: 'system/user-log',
        component: () => import('@/views/system/userLog.vue'),
        meta: { title: '操作日志', icon: 'Notebook' },
      },
      // 旧路径重定向
      {
        path: 'user',
        redirect: '/system/users',
      },

      // ===== 遗留页面 =====
      {
        path: 'order',
        component: () => import('@/views/Order.vue'),
        meta: { title: '订单管理' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

export default router
