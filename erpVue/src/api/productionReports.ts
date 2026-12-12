import request from '@/utils/request'
import type { ProductionReports } from './types'

export function getReportList() {
  return request.get<ProductionReports[]>('/productionReports/get')
}

export function addReport(data: Omit<ProductionReports, 'reportId' | 'createdAt'>) {
  return request.post<void>('/productionReports/add', data)
}

export function updateReport(data: ProductionReports) {
  return request.post<void>('/productionReports/update', data)
}

export function deleteReport(id: number) {
  return request.delete<void>(`/productionReports/delete/${id}`)
}
