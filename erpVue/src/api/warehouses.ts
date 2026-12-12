import request from '@/utils/request'
import type { Warehouses } from './types'

export function getWarehouseList() {
  return request.get<Warehouses[]>('/warehouses/get')
}

export function addWarehouse(data: Omit<Warehouses, 'warehouseId' | 'createdAt'>) {
  return request.post<void>('/warehouses/add', data)
}

export function updateWarehouse(data: Warehouses) {
  return request.post<void>('/warehouses/update', data)
}

export function deleteWarehouse(id: number) {
  return request.delete<void>(`/warehouses/delete/${id}`)
}
