import request from '@/utils/request'
import type { Payables } from './types'

export function getPayableList() {
  return request.get<Payables[]>('/payables/get')
}

export function addPayable(data: Omit<Payables, 'payableId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/payables/add', data)
}

export function updatePayable(data: Payables) {
  return request.post<void>('/payables/update', data)
}

export function deletePayable(id: number) {
  return request.delete<void>(`/payables/delete/${id}`)
}
