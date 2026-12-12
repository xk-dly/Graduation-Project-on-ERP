import request from '@/utils/request'
import type { Inventory } from './types'

export function getInventoryList() {
  return request.get<Inventory[]>('/inventory/get')
}

export function addInventory(data: Omit<Inventory, 'inventoryId' | 'lastUpdatedAt'>) {
  return request.post<void>('/inventory/add', data)
}

export function updateInventory(data: Inventory) {
  return request.post<void>('/inventory/update', data)
}

export function deleteInventory(id: number) {
  return request.delete<void>(`/inventory/delete/${id}`)
}
