import request from '@/utils/request'
import type { ProductionLog } from './types'

export function getProductionLogList() {
  return request.get<ProductionLog[]>('/productionLog/get')
}

export function addProductionLog(data: Omit<ProductionLog, 'logId' | 'createdAt'>) {
  return request.post<void>('/productionLog/add', data)
}

export function updateProductionLog(data: ProductionLog) {
  return request.post<void>('/productionLog/update', data)
}

export function deleteProductionLog(id: number) {
  return request.delete<void>(`/productionLog/delete/${id}`)
}
