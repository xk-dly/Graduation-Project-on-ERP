import request from '@/utils/request'
import type { Users } from './types'

export function getUserList() {
  return request.get<Users[]>('/user/get')
}

export function addUser(data: Omit<Users, 'userId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/user/add', data)
}

export function updateUser(data: Users) {
  return request.post<void>('/user/update', data)
}

export function deleteUser(id: number) {
  return request.delete<void>(`/user/delete/${id}`)
}
