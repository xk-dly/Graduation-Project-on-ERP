import request from '@/utils/request'

export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface UserVO {
  id: number
  recordId: string
  username: string
  realName: string
  employeeId?: number
  deptId?: number
  deptName?: string
  email?: string
  phone?: string
  status: number
  dataScopeOverride?: number
  mustChangePassword?: number
  lastLoginAt?: string
  createdAt?: string
  roleIds?: number[]
  roleNames?: string[]
}

export interface RoleVO {
  id: number
  recordId: string
  roleCode: string
  roleName: string
  description?: string
  roleLevel: number
  dataScope: number
  status: number
  isBuiltin: number
  sortOrder?: number
  permissionIds?: number[]
}

export interface PermissionVO {
  id: number
  recordId: string
  parentId?: number
  permissionCode: string
  permissionName: string
  permissionType: number
  module?: string
  path?: string
  component?: string
  icon?: string
  apiMethod?: string
  apiPath?: string
  visible?: number
  sortOrder?: number
  status?: number
  children?: PermissionVO[]
}

export interface DeptVO {
  id: number
  recordId: string
  parentId?: number
  deptCode: string
  deptName: string
  deptType: number
  leaderId?: number
  sortOrder?: number
  status: number
  remark?: string
  children?: DeptVO[]
}

export interface LogVO {
  id: number
  logType: number
  userId?: number
  username?: string
  module?: string
  action?: string
  targetType?: number
  targetId?: number
  requestMethod?: string
  requestUri?: string
  status: number
  errorMsg?: string
  ip?: string
  durationMs?: number
  createdAt: string
}

export interface PermissionDiffVO {
  roleIds: number[]
  roleNames: string[]
  newPermissions: PermissionVO[]
  message: string
}

// ---------- 用户 ----------
export function pageUsers(params: Record<string, any>) {
  return request.get<PageResult<UserVO>>('/system/users', { params })
}
export function getUser(id: number) {
  return request.get<UserVO>(`/system/users/${id}`)
}
export function createUser(data: any) {
  return request.post<UserVO>('/system/users', data)
}
export function updateUser(id: number, data: any) {
  return request.put<UserVO>(`/system/users/${id}`, data)
}
export function deleteUser(id: number) {
  return request.delete<void>(`/system/users/${id}`)
}
export function updateUserStatus(id: number, status: number) {
  return request.post<void>(`/system/users/${id}/status`, { status })
}
export function auditUser(id: number, data: { approved: boolean; remark?: string }) {
  return request.post<void>(`/system/users/${id}/audit`, data)
}
export function resetUserPassword(id: number, newPassword: string) {
  return request.post<void>(`/system/users/${id}/reset-password`, { newPassword })
}
export function previewGrantRoles(id: number, roleIds: number[]) {
  return request.post<PermissionDiffVO>(`/system/users/${id}/grant-roles/preview`, { roleIds })
}
export function grantRoles(id: number, roleIds: number[]) {
  return request.post<PermissionDiffVO>(`/system/users/${id}/grant-roles`, { roleIds })
}
export function saveUserPermissions(id: number, permissions: any[]) {
  return request.put<void>(`/system/users/${id}/permissions`, permissions)
}
export function getUserRoles(id: number) {
  return request.get<RoleVO[]>(`/system/users/${id}/roles`)
}

// ---------- 角色 ----------
export function listRoles() {
  return request.get<RoleVO[]>('/system/roles')
}
export function createRole(data: any) {
  return request.post<RoleVO>('/system/roles', data)
}
export function updateRole(id: number, data: any) {
  return request.put<RoleVO>(`/system/roles/${id}`, data)
}
export function deleteRole(id: number) {
  return request.delete<void>(`/system/roles/${id}`)
}
export function assignRolePermissions(id: number, permissionIds: number[]) {
  return request.put<void>(`/system/roles/${id}/permissions`, permissionIds)
}

// ---------- 权限 ----------
export function getPermissionTree() {
  return request.get<PermissionVO[]>('/system/permissions')
}
export function createPermission(data: any) {
  return request.post<PermissionVO>('/system/permissions', data)
}
export function updatePermission(id: number, data: any) {
  return request.put<PermissionVO>(`/system/permissions/${id}`, data)
}
export function deletePermission(id: number) {
  return request.delete<void>(`/system/permissions/${id}`)
}

// ---------- 部门 ----------
export function getDeptTree() {
  return request.get<DeptVO[]>('/system/depts')
}
export function createDept(data: any) {
  return request.post<DeptVO>('/system/depts', data)
}
export function updateDept(id: number, data: any) {
  return request.put<DeptVO>(`/system/depts/${id}`, data)
}
export function deleteDept(id: number) {
  return request.delete<void>(`/system/depts/${id}`)
}

// ---------- 日志 ----------
export function pageLogs(params: Record<string, any>) {
  return request.get<PageResult<LogVO>>('/system/logs', { params })
}


export function reorderPermissions(orders: Array<{ id: number; parentId: number | null; sortOrder: number }>) {
  return request.post<void>('/system/permissions/reorder', orders)
}
export function batchPermissionStatus(ids: number[], status: number) {
  return request.post<void>('/system/permissions/batch-status', { ids, status })
}
export function getRoleGrantHistory(id: number) {
  return request.get<any[]>(`/system/roles/${id}/grant-history`)
}
