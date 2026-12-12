import request from '@/utils/request'
import type { OrderCosts } from './types'

export function getOrderCostList() {
  return request.get<OrderCosts[]>('/orderCosts/get')
}

export function addOrderCost(data: Omit<OrderCosts, 'costId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/orderCosts/add', data)
}

export function updateOrderCost(data: OrderCosts) {
  return request.post<void>('/orderCosts/update', data)
}

export function deleteOrderCost(id: number) {
  return request.delete<void>(`/orderCosts/delete/${id}`)
}
