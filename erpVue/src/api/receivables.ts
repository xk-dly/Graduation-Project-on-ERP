import request from '@/utils/request'
import type { Receivables } from './types'

export function getReceivableList() {
  return request.get<Receivables[]>('/receivables/get')
}

export function addReceivable(data: Omit<Receivables, 'receivableId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/receivables/add', data)
}

export function updateReceivable(data: Receivables) {
  return request.post<void>('/receivables/update', data)
}

export function deleteReceivable(id: number) {
  return request.delete<void>(`/receivables/delete/${id}`)
}
