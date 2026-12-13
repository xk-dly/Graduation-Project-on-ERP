import { defineStore } from 'pinia'
import { getMe, getMenus, login as loginApi, logout as logoutApi } from '@/api/auth'
import { clearTokens, getAccessToken, getRefreshToken, setTokens } from '@/utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    accessToken: getAccessToken(),
    refreshToken: getRefreshToken(),
    user: null,
    roles: [],
    permissions: [],
    menus: [],
    loaded: false,
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.accessToken),
    displayName: (state) => state.user?.realName || state.user?.username || '用户',
    hasPermission: (state) => (code) => {
      if (!code) return true
      return state.permissions.includes(code)
    },
  },
  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.accessToken = data.accessToken
      this.refreshToken = data.refreshToken
      setTokens(data.accessToken, data.refreshToken)
      this.user = data.user
      return data
    },
    async loadUser() {
      const info = await getMe()
      this.user = info.user
      this.roles = info.roles || []
      this.permissions = info.permissions || []
      this.menus = await getMenus()
      this.loaded = true
      return info
    },
    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // 即使接口失败也要清理本地状态
      }
      this.reset()
      clearTokens()
    },
    reset() {
      this.accessToken = ''
      this.refreshToken = ''
      this.user = null
      this.roles = []
      this.permissions = []
      this.menus = []
      this.loaded = false
    },
  },
})
