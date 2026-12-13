const componentMap = {
  '/system/users': () => import('@/views/system/users.vue'),
  '/system/roles': () => import('@/views/system/roles.vue'),
  '/system/permissions': () => import('@/views/system/permissions.vue'),
  '/system/depts': () => import('@/views/system/depts.vue'),
  '/system/logs': () => import('@/views/system/logs.vue'),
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
