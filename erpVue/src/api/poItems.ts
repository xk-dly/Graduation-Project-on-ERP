import request from '@/utils/request'
import type { PoItems } from './types'

export function getPoItemList() {
  return request.get<PoItems[]>('/poItems/get')
}

export function addPoItem(data: Omit<PoItems, 'poItemId' | 'createdAt'>) {
  return request.post<void>('/poItems/add', data)
}

export function updatePoItem(data: PoItems) {
  return request.post<void>('/poItems/update', data)
}

export function deletePoItem(id: number) {
  return request.delete<void>(`/poItems/delete/${id}`)
}
