import request from '@/utils/request'
import type { Employees } from './types'

export function getEmployeeList() {
  return request.get<Employees[]>('/employees/get')
}

export function addEmployee(data: Omit<Employees, 'employeeId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/employees/add', data)
}

export function updateEmployee(data: Employees) {
  return request.post<void>('/employees/update', data)
}

export function deleteEmployee(id: number) {
  return request.delete<void>(`/employees/delete/${id}`)
}
