import request from '@/utils/request'
import type { SoItems } from './types'

export function getSoItemList() {
  return request.get<SoItems[]>('/soItems/get')
}

export function addSoItem(data: Omit<SoItems, 'soItemId' | 'createdAt'>) {
  return request.post<void>('/soItems/add', data)
}

export function updateSoItem(data: SoItems) {
  return request.post<void>('/soItems/update', data)
}

export function deleteSoItem(id: number) {
  return request.delete<void>(`/soItems/delete/${id}`)
}
