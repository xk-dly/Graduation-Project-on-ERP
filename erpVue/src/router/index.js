import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { clearTokens } from '@/utils/auth'
import { addDynamicRoutes } from './dynamic'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { public: true, title: '登录' },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/Register.vue'),
    meta: { public: true, title: '注册申请' },
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/error/403.vue'),
    meta: { public: true, title: '无权限' },
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { public: true, title: '页面不存在' },
  },
  {
    path: '/redirect/:pathMatch(.*)',
    component: () => import('@/views/redirect.vue'),
  },
  {
    path: '/',
    name: 'Root',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页', icon: 'HomeFilled' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'CatchAll',
    component: () => import('@/views/error/404.vue'),
    meta: { public: true, title: '页面不存在' },
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

const WHITE_LIST = ['/login', '/register', '/403', '/404']

router.beforeEach(async (to) => {
  const userStore = useUserStore()

  if (WHITE_LIST.includes(to.path)) {
    if (to.path === '/login' && userStore.isLoggedIn && userStore.loaded) {
      return '/home'
    }
    return true
  }

  if (!userStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (!userStore.loaded) {
    try {
      await userStore.loadUser()
      addDynamicRoutes(router, userStore.menus)
      return { path: to.path, query: to.query, hash: to.hash, replace: true }
    } catch (e) {
      userStore.reset()
      clearTokens()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }

  return true
})

export default router
