import request from '@/utils/request'
import type { EmployeeAttendance } from './types'

export function getAttendanceList() {
  return request.get<EmployeeAttendance[]>('/employeeAttendance/get')
}

export function addAttendance(data: Omit<EmployeeAttendance, 'attendanceId' | 'createdAt'>) {
  return request.post<void>('/employeeAttendance/add', data)
}

export function updateAttendance(data: EmployeeAttendance) {
  return request.post<void>('/employeeAttendance/update', data)
}

export function deleteAttendance(id: number) {
  return request.delete<void>(`/employeeAttendance/delete/${id}`)
}
