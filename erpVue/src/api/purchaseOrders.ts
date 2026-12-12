import request from '@/utils/request'
import type { PurchaseOrders } from './types'

export function getPurchaseOrderList() {
  return request.get<PurchaseOrders[]>('/purchaseOrders/get')
}

export function addPurchaseOrder(data: Omit<PurchaseOrders, 'orderId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/purchaseOrders/add', data)
}

export function updatePurchaseOrder(data: PurchaseOrders) {
  return request.post<void>('/purchaseOrders/update', data)
}

export function deletePurchaseOrder(id: number) {
  return request.delete<void>(`/purchaseOrders/delete/${id}`)
}
