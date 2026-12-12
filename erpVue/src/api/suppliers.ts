import request from '@/utils/request'
import type { Suppliers } from './types'

export function getSupplierList() {
  return request.get<Suppliers[]>('/suppliers/get')
}

export function addSupplier(data: Omit<Suppliers, 'supplierId' | 'createdAt'>) {
  return request.post<void>('/suppliers/add', data)
}

export function updateSupplier(data: Suppliers) {
  return request.post<void>('/suppliers/update', data)
}

export function deleteSupplier(id: number) {
  return request.delete<void>(`/suppliers/delete/${id}`)
}
