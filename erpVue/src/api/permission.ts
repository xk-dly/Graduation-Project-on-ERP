import request from '@/utils/request'
import type { Permission } from './types'

export function getPermissionList() {
  return request.get<Permission[]>('/permission/get')
}

export function addPermission(data: Omit<Permission, 'permissionId' | 'createdAt'>) {
  return request.post<void>('/permission/add', data)
}

export function updatePermission(data: Permission) {
  return request.post<void>('/permission/update', data)
}

export function deletePermission(id: number) {
  return request.delete<void>(`/permission/delete/${id}`)
}
