import request from '@/utils/request'
import type { WoItems } from './types'

export function getWoItemList() {
  return request.get<WoItems[]>('/woItems/get')
}

export function addWoItem(data: Omit<WoItems, 'woItemId' | 'createdAt'>) {
  return request.post<void>('/woItems/add', data)
}

export function updateWoItem(data: WoItems) {
  return request.post<void>('/woItems/update', data)
}

export function deleteWoItem(id: number) {
  return request.delete<void>(`/woItems/delete/${id}`)
}
