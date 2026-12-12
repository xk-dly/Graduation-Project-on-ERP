import request from '@/utils/request'
import type { Items } from './types'

export function getItemList() {
  return request.get<Items[]>('/items/get')
}

export function addItem(data: Omit<Items, 'itemId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/items/add', data)
}

export function updateItem(data: Items) {
  return request.post<void>('/items/update', data)
}

export function deleteItem(id: number) {
  return request.delete<void>(`/items/delete/${id}`)
}
