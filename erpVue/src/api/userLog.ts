import request from '@/utils/request'
import type { UserLog } from './types'

export function getUserLogList() {
  return request.get<UserLog[]>('/userLog/get')
}

export function addUserLog(data: Omit<UserLog, 'logId' | 'createdAt'>) {
  return request.post<void>('/userLog/add', data)
}

export function updateUserLog(data: UserLog) {
  return request.post<void>('/userLog/update', data)
}

export function deleteUserLog(id: number) {
  return request.delete<void>(`/userLog/delete/${id}`)
}
