import request from '@/utils/request'
import type { ProductionEquipment } from './types'

export function getEquipmentList() {
  return request.get<ProductionEquipment[]>('/productionEquipment/get')
}

export function addEquipment(data: Omit<ProductionEquipment, 'equipmentId' | 'createdAt'>) {
  return request.post<void>('/productionEquipment/add', data)
}

export function updateEquipment(data: ProductionEquipment) {
  return request.post<void>('/productionEquipment/update', data)
}

export function deleteEquipment(id: number) {
  return request.delete<void>(`/productionEquipment/delete/${id}`)
}
