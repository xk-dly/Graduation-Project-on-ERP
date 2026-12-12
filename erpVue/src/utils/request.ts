import axios from 'axios'
import { ElMessage } from 'element-plus'

const instance = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// 请求拦截器 — 未来接入 token 时取消注释即可
// instance.interceptors.request.use((config) => {
//   const token = localStorage.getItem('token')
//   if (token) {
//     config.headers.Authorization = `Bearer ${token}`
//   }
//   return config
// })

// 响应拦截器 — 统一解包 { code, data, msg } 结构
instance.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== undefined) {
      if (res.code === 200) return res.data
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  (error) => {
    let message = '网络错误'
    if (error.response) {
      switch (error.response.status) {
        case 400: message = '请求参数错误'; break
        case 401: message = '未授权，请重新登录'; break
        case 403: message = '拒绝访问'; break
        case 404: message = '请求地址不存在'; break
        case 500: message = '服务器内部错误'; break
        default: message = `请求失败(${error.response.status})`
      }
    } else if (error.message.includes('timeout')) {
      message = '请求超时'
    }
    ElMessage.error(message)
    return Promise.reject(error)
  },
)

// 覆写类型：拦截器已解包 AxiosResponse 和 { code, data, msg }，
// 所以 .get<T>() 直接返回 Promise<T>
type Request = {
  get<T = any>(url: string, params?: Record<string, any>): Promise<T>
  post<T = any>(url: string, data?: any): Promise<T>
  put<T = any>(url: string, data?: any): Promise<T>
  delete<T = any>(url: string): Promise<T>
}

export default instance as Request
