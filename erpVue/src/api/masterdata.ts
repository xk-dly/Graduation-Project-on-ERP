import request from '@/utils/request'
import { getAccessToken } from '@/utils/auth'

export interface MasterPage<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface CategoryVO {
  id: number
  recordId: string
  parentId?: number
  categoryCode: string
  categoryName: string
  level?: number
  sortOrder?: number
  status: number
  remark?: string
  children?: CategoryVO[]
}

export interface CodingRuleVO {
  id: number
  recordId: string
  ruleCode: string
  ruleName: string
  module?: string
  targetType?: string
  prefix?: string
  datePattern?: string
  seqLength?: number
  seqCurrent?: number
  resetCycle?: number
  status: number
  remark?: string
}

export interface ItemVO {
  id: number
  recordId: string
  itemCode: string
  itemName: string
  categoryId?: number
  categoryName?: string
  itemType: number
  specification?: string
  unit: string
  purchasePrice?: number
  salePrice?: number
  costPrice?: number
  safetyStock?: number
  status: number
  remark?: string
  createdAt?: string
}

export interface BomItemVO {
  id: number
  childItemId: number
  childItemCode?: string
  childItemName?: string
  unit?: string
  quantity: number
  lossRate?: number
  processId?: number
  processName?: string
  sortOrder?: number
  remark?: string
}

export interface BomVO {
  id: number
  recordId: string
  bomCode: string
  parentItemId: number
  parentItemCode?: string
  parentItemName?: string
  version: string
  outputQty?: number
  outputUnit?: string
  status: number
  effectiveDate?: string
  expireDate?: string
  remark?: string
  createdAt?: string
  items?: BomItemVO[]
}

export interface ProcessVO {
  id: number
  recordId: string
  processCode: string
  processName: string
  processType: number
  standardHours?: number
  machineType?: string
  workCenterId?: number
  workCenterName?: string
  description?: string
  status: number
}

export interface ProcessRouteVO {
  id: number
  recordId: string
  itemId: number
  itemCode?: string
  itemName?: string
  bomId?: number
  bomCode?: string
  processId: number
  processName?: string
  sequenceNo: number
  standardHours?: number
  workCenterId?: number
  workCenterName?: string
  remark?: string
}

export interface WorkCenterVO {
  id: number
  recordId: string
  centerCode: string
  centerName: string
  deptId?: number
  deptName?: string
  centerType: number
  capacityPerDay?: number
  machineHourRate?: number
  status: number
  remark?: string
}

export interface SupplierVO {
  id: number
  recordId: string
  supplierCode: string
  supplierName: string
  contactPerson?: string
  phone?: string
  email?: string
  address?: string
  paymentTerms?: string
  status: number
  remark?: string
}

export interface WarehouseVO {
  id: number
  recordId: string
  warehouseCode: string
  warehouseName: string
  location?: string
  managerId?: number
  capacity?: number
  status: number
  remark?: string
}

export interface WarehouseLocationVO {
  id: number
  recordId: string
  warehouseId: number
  warehouseName?: string
  locationCode: string
  locationName: string
  zone?: string
  status: number
  remark?: string
}

export interface ImportResultVO {
  batchNo: string
  total: number
  success: number
  fail: number
  errors: string[]
}

// ---------- 物料分类 ----------
export function getCategoryTree() {
  return request.get<CategoryVO[]>('/masterdata/categories')
}
export function createCategory(data: any) {
  return request.post<CategoryVO>('/masterdata/categories', data)
}
export function updateCategory(id: number, data: any) {
  return request.put<CategoryVO>(`/masterdata/categories/${id}`, data)
}
export function deleteCategory(id: number) {
  return request.delete<void>(`/masterdata/categories/${id}`)
}

// ---------- 编码规则 ----------
export function listCodingRules() {
  return request.get<CodingRuleVO[]>('/masterdata/coding-rules')
}
export function createCodingRule(data: any) {
  return request.post<CodingRuleVO>('/masterdata/coding-rules', data)
}
export function updateCodingRule(id: number, data: any) {
  return request.put<CodingRuleVO>(`/masterdata/coding-rules/${id}`, data)
}
export function deleteCodingRule(id: number) {
  return request.delete<void>(`/masterdata/coding-rules/${id}`)
}
export function generateCode(targetType: string) {
  return request.get<string>('/masterdata/coding-rules/generate', { params: { targetType } })
}

// ---------- 物料 ----------
export function pageItems(params: Record<string, any>) {
  return request.get<MasterPage<ItemVO>>('/masterdata/items', { params })
}
export function createItem(data: any) {
  return request.post<ItemVO>('/masterdata/items', data)
}
export function updateItem(id: number, data: any) {
  return request.put<ItemVO>(`/masterdata/items/${id}`, data)
}
export function deleteItem(id: number) {
  return request.delete<void>(`/masterdata/items/${id}`)
}
export async function downloadItemTemplate() {
  const response = await fetch('/api/masterdata/items/import/template', {
    headers: { Authorization: `Bearer ${getAccessToken()}` },
  })
  if (!response.ok) {
    throw new Error('下载模板失败')
  }
  const blob = await response.blob()
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = 'items-import-template.xlsx'
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}
export async function importItems(file: File): Promise<ImportResultVO> {
  const form = new FormData()
  form.append('file', file)
  const response = await fetch('/api/masterdata/items/import', {
    method: 'POST',
    headers: { Authorization: `Bearer ${getAccessToken()}` },
    body: form,
  })
  const body = await response.json()
  if (body.code !== 200) {
    throw new Error(body.msg || '导入失败')
  }
  return body.data
}

// ---------- BOM ----------
export function pageBoms(params: Record<string, any>) {
  return request.get<MasterPage<BomVO>>('/masterdata/boms', { params })
}
export function getBom(id: number) {
  return request.get<BomVO>(`/masterdata/boms/${id}`)
}
export function createBom(data: any) {
  return request.post<BomVO>('/masterdata/boms', data)
}
export function updateBom(id: number, data: any) {
  return request.put<BomVO>(`/masterdata/boms/${id}`, data)
}
export function deleteBom(id: number) {
  return request.delete<void>(`/masterdata/boms/${id}`)
}

// ---------- 工序 ----------
export function pageProcesses(params: Record<string, any>) {
  return request.get<MasterPage<ProcessVO>>('/masterdata/processes', { params })
}
export function createProcess(data: any) {
  return request.post<ProcessVO>('/masterdata/processes', data)
}
export function updateProcess(id: number, data: any) {
  return request.put<ProcessVO>(`/masterdata/processes/${id}`, data)
}
export function deleteProcess(id: number) {
  return request.delete<void>(`/masterdata/processes/${id}`)
}

// ---------- 工艺路线 ----------
export function pageRoutes(params: Record<string, any>) {
  return request.get<MasterPage<ProcessRouteVO>>('/masterdata/process-routes', { params })
}
export function createRoute(data: any) {
  return request.post<ProcessRouteVO>('/masterdata/process-routes', data)
}
export function updateRoute(id: number, data: any) {
  return request.put<ProcessRouteVO>(`/masterdata/process-routes/${id}`, data)
}
export function deleteRoute(id: number) {
  return request.delete<void>(`/masterdata/process-routes/${id}`)
}

// ---------- 工作中心 ----------
export function pageWorkCenters(params: Record<string, any>) {
  return request.get<MasterPage<WorkCenterVO>>('/masterdata/work-centers', { params })
}
export function createWorkCenter(data: any) {
  return request.post<WorkCenterVO>('/masterdata/work-centers', data)
}
export function updateWorkCenter(id: number, data: any) {
  return request.put<WorkCenterVO>(`/masterdata/work-centers/${id}`, data)
}
export function deleteWorkCenter(id: number) {
  return request.delete<void>(`/masterdata/work-centers/${id}`)
}

// ---------- 供应商 ----------
export function pageSuppliers(params: Record<string, any>) {
  return request.get<MasterPage<SupplierVO>>('/masterdata/suppliers', { params })
}
export function createSupplier(data: any) {
  return request.post<SupplierVO>('/masterdata/suppliers', data)
}
export function updateSupplier(id: number, data: any) {
  return request.put<SupplierVO>(`/masterdata/suppliers/${id}`, data)
}
export function deleteSupplier(id: number) {
  return request.delete<void>(`/masterdata/suppliers/${id}`)
}

// ---------- 仓库 ----------
export function pageWarehouses(params: Record<string, any>) {
  return request.get<MasterPage<WarehouseVO>>('/masterdata/warehouses', { params })
}
export function createWarehouse(data: any) {
  return request.post<WarehouseVO>('/masterdata/warehouses', data)
}
export function updateWarehouse(id: number, data: any) {
  return request.put<WarehouseVO>(`/masterdata/warehouses/${id}`, data)
}
export function deleteWarehouse(id: number) {
  return request.delete<void>(`/masterdata/warehouses/${id}`)
}

// ---------- 库位 ----------
export function pageLocations(params: Record<string, any>) {
  return request.get<MasterPage<WarehouseLocationVO>>('/masterdata/warehouse-locations', { params })
}
export function createLocation(data: any) {
  return request.post<WarehouseLocationVO>('/masterdata/warehouse-locations', data)
}
export function updateLocation(id: number, data: any) {
  return request.put<WarehouseLocationVO>(`/masterdata/warehouse-locations/${id}`, data)
}
export function deleteLocation(id: number) {
  return request.delete<void>(`/masterdata/warehouse-locations/${id}`)
}


export function batchDeleteItems(ids: number[]) {
  return request.post<void>('/masterdata/items/batch-delete', { ids })
}
export function batchStatusItems(ids: number[], status: number) {
  return request.post<void>('/masterdata/items/batch-status', { ids, status })
}
export function batchDeleteBoms(ids: number[]) {
  return request.post<void>('/masterdata/boms/batch-delete', { ids })
}
