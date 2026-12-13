const componentMap = {
  '/system/users': () => import('@/views/system/users.vue'),
  '/system/roles': () => import('@/views/system/roles.vue'),
  '/system/permissions': () => import('@/views/system/permissions.vue'),
  '/system/depts': () => import('@/views/system/depts.vue'),
  '/system/logs': () => import('@/views/system/logs.vue'),
  '/masterdata/itemCategories': () => import('@/views/masterdata/categories.vue'),
  '/masterdata/items': () => import('@/views/masterdata/items.vue'),
  '/masterdata/bom': () => import('@/views/masterdata/bom.vue'),
  '/masterdata/processes': () => import('@/views/masterdata/processes.vue'),
  '/masterdata/processRoutes': () => import('@/views/masterdata/routes.vue'),
  '/masterdata/workCenters': () => import('@/views/masterdata/workCenters.vue'),
  '/masterdata/suppliers': () => import('@/views/masterdata/suppliers.vue'),
  '/masterdata/warehouses': () => import('@/views/masterdata/warehouses.vue'),
  '/masterdata/locations': () => import('@/views/masterdata/locations.vue'),
  '/masterdata/codingRules': () => import('@/views/masterdata/codingRules.vue'),
  '/masterdata/import': () => import('@/views/masterdata/import.vue'),
  '/hr/employees': () => import('@/views/hr/employees.vue'),
  '/hr/positions': () => import('@/views/hr/positions.vue'),
  '/hr/shifts': () => import('@/views/hr/shifts.vue'),
  '/hr/teams': () => import('@/views/hr/teams.vue'),
  '/hr/schedules': () => import('@/views/hr/schedules.vue'),
  '/hr/attendance': () => import('@/views/hr/attendance.vue'),
  '/hr/salary': () => import('@/views/hr/salary.vue'),
  '/purchase/requisitions': () => import('@/views/purchase/requisitions.vue'),
  '/purchase/orders': () => import('@/views/purchase/orders.vue'),
  '/purchase/receipts': () => import('@/views/purchase/receipts.vue'),
  '/purchase/supplierPrices': () => import('@/views/purchase/supplierPrices.vue'),
  '/inventory/stock': () => import('@/views/inventory/stock.vue'),
  '/inventory/inbound': () => import('@/views/inventory/inbound.vue'),
  '/inventory/outbound': () => import('@/views/inventory/outbound.vue'),
  '/inventory/counts': () => import('@/views/inventory/counts.vue'),
  '/inventory/movements': () => import('@/views/inventory/movements.vue'),
  '/production/workOrders': () => import('@/views/production/workOrders.vue'),
  '/production/reports': () => import('@/views/production/reports.vue'),
  '/production/completions': () => import('@/views/production/completions.vue'),
  '/production/equipment': () => import('@/views/production/equipment.vue'),
  '/production/statistics': () => import('@/views/production/statistics.vue'),
  '/finance/receivables': () => import('@/views/finance/receivables.vue'),
  '/finance/payables': () => import('@/views/finance/payables.vue'),
  '/finance/payments': () => import('@/views/finance/payments.vue'),
  '/finance/workOrderCosts': () => import('@/views/finance/workOrderCosts.vue'),
  '/finance/salesOrderCosts': () => import('@/views/finance/salesOrderCosts.vue'),
  '/finance/inventoryCost': () => import('@/views/finance/inventoryCost.vue'),
  '/finance/transactions': () => import('@/views/finance/transactions.vue'),
  '/finance/reports': () => import('@/views/finance/reports.vue'),
  '/sales/customers': () => import('@/views/sales/customers.vue'),
  '/sales/orders': () => import('@/views/sales/orders.vue'),
}

const ComingSoon = () => import('@/views/ComingSoon.vue')
const addedNames = new Set()

export function addDynamicRoutes(router, menus) {
  const walk = (items) => {
    for (const item of items || []) {
      if (item.permissionType === 2 && item.path) {
        const name = `menu_${item.id}`
        if (!router.hasRoute(name)) {
          router.addRoute('Root', {
            path: item.path,
            name,
            component: componentMap[item.path] || ComingSoon,
            meta: {
              title: item.permissionName,
              icon: item.icon,
              permissionCode: item.permissionCode,
            },
          })
          addedNames.add(name)
        }
      }
      if (item.children?.length) {
        walk(item.children)
      }
    }
  }
  walk(menus)
}

export function resetDynamicRoutes(router) {
  for (const name of addedNames) {
    if (router.hasRoute(name)) {
      router.removeRoute(name)
    }
  }
  addedNames.clear()
}
