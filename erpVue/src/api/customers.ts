import request from '@/utils/request'
import type { Customers } from './types'

export function getCustomerList() {
  return request.get<Customers[]>('/customers/get')
}

export function addCustomer(data: Omit<Customers, 'customerId' | 'createdAt'>) {
  return request.post<void>('/customers/add', data)
}

export function updateCustomer(data: Customers) {
  return request.post<void>('/customers/update', data)
}

export function deleteCustomer(id: number) {
  return request.delete<void>(`/customers/delete/${id}`)
}
