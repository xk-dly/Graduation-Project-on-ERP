import request from '@/utils/request'
import type { Salary } from './types'

export function getSalaryList() {
  return request.get<Salary[]>('/salary/get')
}

export function addSalary(data: Omit<Salary, 'salaryId' | 'createdAt' | 'updatedAt'>) {
  return request.post<void>('/salary/add', data)
}

export function updateSalary(data: Salary) {
  return request.post<void>('/salary/update', data)
}

export function deleteSalary(id: number) {
  return request.delete<void>(`/salary/delete/${id}`)
}
