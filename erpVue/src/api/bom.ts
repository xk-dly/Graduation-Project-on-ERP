import request from '@/utils/request'
import type { Bom } from './types'

export function getBomList() {
  return request.get<Bom[]>('/bom/get')
}

export function addBom(data: Omit<Bom, 'bomId' | 'createdAt'>) {
  return request.post<void>('/bom/add', data)
}

export function updateBom(data: Bom) {
  return request.post<void>('/bom/update', data)
}

export function deleteBom(id: number) {
  return request.delete<void>(`/bom/delete/${id}`)
}
