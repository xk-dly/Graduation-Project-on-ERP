import request from '@/utils/request'
import type { StockMovements } from './types'

export function getStockMovementList() {
  return request.get<StockMovements[]>('/stockMovements/get')
}

export function addStockMovement(data: Omit<StockMovements, 'movementId' | 'createdAt'>) {
  return request.post<void>('/stockMovements/add', data)
}

export function updateStockMovement(data: StockMovements) {
  return request.post<void>('/stockMovements/update', data)
}

export function deleteStockMovement(id: number) {
  return request.delete<void>(`/stockMovements/delete/${id}`)
}
