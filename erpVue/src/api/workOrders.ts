import request from '@/utils/request'
import type { WorkOrders } from './types'

export function getWorkOrderList() {
  return request.get<WorkOrders[]>('/workOrders/get')
}

export function addWorkOrder(data: Omit<WorkOrders, 'orderId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/workOrders/add', data)
}

export function updateWorkOrder(data: WorkOrders) {
  return request.post<void>('/workOrders/update', data)
}

export function deleteWorkOrder(id: number) {
  return request.delete<void>(`/workOrders/delete/${id}`)
}
