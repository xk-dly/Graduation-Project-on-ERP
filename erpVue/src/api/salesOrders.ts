import request from '@/utils/request'
import type { SalesOrders } from './types'

export function getSalesOrderList() {
  return request.get<SalesOrders[]>('/salesOrders/get')
}

export function addSalesOrder(data: Omit<SalesOrders, 'orderId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/salesOrders/add', data)
}

export function updateSalesOrder(data: SalesOrders) {
  return request.post<void>('/salesOrders/update', data)
}

export function deleteSalesOrder(id: number) {
  return request.delete<void>(`/salesOrders/delete/${id}`)
}
