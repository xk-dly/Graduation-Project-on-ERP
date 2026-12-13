import request from '@/utils/request'

export interface LoginForm {
  username: string
  password: string
}

export interface LoginResult {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  user: any
}

export function login(data: LoginForm) {
  return request.post<LoginResult>('/auth/login', data)
}

export function refreshToken(refreshToken: string) {
  return request.post<LoginResult>('/auth/refresh', { refreshToken })
}

export function logout() {
  return request.post<void>('/auth/logout')
}

export function getMe() {
  return request.get<any>('/auth/me')
}

export function getMenus() {
  return request.get<any[]>('/auth/menus')
}

export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return request.post<void>('/auth/change-password', data)
}

export function register(data: any) {
  return request.post<any>('/auth/register', data)
}
