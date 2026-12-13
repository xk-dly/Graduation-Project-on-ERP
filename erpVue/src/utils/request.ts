import axios from 'axios'
import type { AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { clearTokens, getAccessToken, getRefreshToken, setTokens } from './auth'

const instance = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

const raw = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

instance.interceptors.request.use((config) => {
  const token = getAccessToken()
  const url = config.url || ''
  if (token && !url.includes('/auth/login') && !url.includes('/auth/refresh') && !url.includes('/auth/register')) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let refreshing = false
let pending: Array<{ retry: () => void; reject: (error: any) => void }> = []

function redirectLogin() {
  clearTokens()
  if (!window.location.pathname.startsWith('/login')) {
    window.location.href = '/login'
  }
}

async function refreshAccessToken() {
  const refreshToken = getRefreshToken()
  if (!refreshToken) {
    throw new Error('没有 refresh token')
  }
  const response = await raw.post('/auth/refresh', { refreshToken })
  const body = response.data
  if (!body || body.code !== 200 || !body.data) {
    throw new Error(body?.msg || '刷新登录状态失败')
  }
  setTokens(body.data.accessToken, body.data.refreshToken)
  return body.data.accessToken as string
}

async function handleUnauthorized(config: AxiosRequestConfig): Promise<any> {
  if (!config) {
    redirectLogin()
    return Promise.reject(new Error('未登录'))
  }
  const url = config.url || ''
  if (url.includes('/auth/login') || url.includes('/auth/refresh') || url.includes('/auth/register')) {
    redirectLogin()
    return Promise.reject(new Error('未登录'))
  }
  if ((config as any)._retry) {
    redirectLogin()
    return Promise.reject(new Error('登录已过期'))
  }
  ;(config as any)._retry = true

  if (refreshing) {
    return new Promise((resolve, reject) => {
      pending.push({
        retry: () => {
          instance(config).then(resolve).catch(reject)
        },
        reject,
      })
    })
  }

  refreshing = true
  try {
    const token = await refreshAccessToken()
    pending.forEach((item) => item.retry())
    pending = []
    config.headers = { ...(config.headers || {}), Authorization: `Bearer ${token}` }
    return await instance(config)
  } catch (error) {
    pending.forEach((item) => item.reject(error))
    pending = []
    redirectLogin()
    throw error
  } finally {
    refreshing = false
  }
}

instance.interceptors.response.use(
  async (response) => {
    const res = response.data
    if (res && typeof res === 'object' && res.code !== undefined) {
      if (res.code === 200) {
        return res.data
      }
      if (res.code === 401) {
        return handleUnauthorized(response.config)
      }
      if (res.code === 403) {
        ElMessage.error(res.msg || '没有访问权限')
        return Promise.reject(new Error(res.msg || '没有访问权限'))
      }
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  async (error) => {
    const status = error.response?.status
    if (status === 401) {
      return handleUnauthorized(error.config)
    }
    if (status === 403) {
      ElMessage.error('没有访问权限')
    } else if (status === 404) {
      ElMessage.error('请求地址不存在')
    } else if (status === 500) {
      ElMessage.error('服务器内部错误')
    } else if (error.message?.includes('timeout')) {
      ElMessage.error('请求超时')
    } else {
      ElMessage.error(error.response?.data?.msg || '网络错误')
    }
    return Promise.reject(error)
  },
)

type Request = {
  get<T = any>(url: string, params?: Record<string, any>): Promise<T>
  post<T = any>(url: string, data?: any): Promise<T>
  put<T = any>(url: string, data?: any): Promise<T>
  delete<T = any>(url: string): Promise<T>
}

export default instance as unknown as Request
