import request from '@/utils/request'

export interface InventoryPage<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface StockVO {
  id: number
  recordId: string
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  warehouseId: number
  warehouseName?: string
  locationId: number
  locationCode?: string
  batchNo?: string
  quantity: number
  reservedQuantity: number
  availableQuantity: number
  safetyStock?: number
  alert?: boolean
}

export interface MovementVO {
  id: number
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  warehouseId: number
  warehouseName?: string
  locationId: number
  locationCode?: string
  batchNo?: string
  movementType: number
  movementTypeText?: string
  quantity: number
  beforeQuantity?: number
  afterQuantity?: number
  unitCost?: number
  totalCost?: number
  referenceType?: string
  referenceId?: number
  referenceNo?: string
  operatorName?: string
  remark?: string
  createdAt?: string
}

export interface InboundItemVO {
  id: number
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  locationId: number
  locationCode?: string
  batchNo?: string
  quantity: number
  unitCost?: number
  amount?: number
  remark?: string
}

export interface InboundOrderVO {
  id: number
  recordId: string
  inboundNo: string
  inboundType: number
  inboundTypeText?: string
  warehouseId: number
  warehouseName?: string
  sourceOrderId?: number
  sourceOrderNo?: string
  inboundDate: string
  status: number
  statusText?: string
  deptId?: number
  deptName?: string
  operatorId?: number
  operatorName?: string
  remark?: string
  createdAt?: string
  itemCount?: number
  totalAmount?: number
  items?: InboundItemVO[]
}

export interface OutboundItemVO {
  id: number
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  locationId: number
  locationCode?: string
  batchNo?: string
  quantity: number
  shippedQuantity?: number
  remainingQuantity?: number
  unitCost?: number
  amount?: number
  remark?: string
}

export interface OutboundOrderVO {
  id: number
  recordId: string
  outboundNo: string
  outboundType: number
  outboundTypeText?: string
  warehouseId: number
  warehouseName?: string
  sourceOrderId?: number
  sourceOrderNo?: string
  outboundDate: string
  status: number
  statusText?: string
  deptId?: number
  deptName?: string
  operatorId?: number
  operatorName?: string
  remark?: string
  createdAt?: string
  itemCount?: number
  totalAmount?: number
  items?: OutboundItemVO[]
}

export interface CountItemVO {
  id: number
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  locationId: number
  locationCode?: string
  batchNo?: string
  bookQuantity: number
  actualQuantity: number
  diffQuantity: number
  unitCost?: number
  diffAmount?: number
  remark?: string
}

export interface InventoryCountVO {
  id: number
  recordId: string
  countNo: string
  warehouseId: number
  warehouseName?: string
  countDate: string
  status: number
  statusText?: string
  deptId?: number
  deptName?: string
  operatorId?: number
  operatorName?: string
  remark?: string
  createdAt?: string
  itemCount?: number
  diffCount?: number
  items?: CountItemVO[]
}

// ---------- 库存查询 ----------
export function pageStock(params: Record<string, any>) {
  return request.get<InventoryPage<StockVO>>('/inventory/stock', { params })
}
export function listStock(params: Record<string, any>) {
  return request.get<StockVO[]>('/inventory/stock/list', { params })
}

// ---------- 库存流水 ----------
export function pageMovements(params: Record<string, any>) {
  return request.get<InventoryPage<MovementVO>>('/inventory/movements', { params })
}

// ---------- 入库 ----------
export function pageInbounds(params: Record<string, any>) {
  return request.get<InventoryPage<InboundOrderVO>>('/inventory/inbounds', { params })
}
export function getInbound(id: number) {
  return request.get<InboundOrderVO>(`/inventory/inbounds/${id}`)
}
export function createInbound(data: any) {
  return request.post<InboundOrderVO>('/inventory/inbounds', data)
}
export function updateInbound(id: number, data: any) {
  return request.put<InboundOrderVO>(`/inventory/inbounds/${id}`, data)
}
export function deleteInbound(id: number) {
  return request.delete<void>(`/inventory/inbounds/${id}`)
}
export function completeInbound(id: number) {
  return request.post<InboundOrderVO>(`/inventory/inbounds/${id}/complete`)
}
export function cancelInbound(id: number) {
  return request.post<InboundOrderVO>(`/inventory/inbounds/${id}/cancel`)
}
export function createInboundFromReceipt(receiptId: number) {
  return request.post<InboundOrderVO>(`/inventory/inbounds/from-receipt/${receiptId}`)
}

// ---------- 出库 ----------
export function pageOutbounds(params: Record<string, any>) {
  return request.get<InventoryPage<OutboundOrderVO>>('/inventory/outbounds', { params })
}
export function getOutbound(id: number) {
  return request.get<OutboundOrderVO>(`/inventory/outbounds/${id}`)
}
export interface OutboundShortageVO {
  warehouseId: number
  warehouseName?: string
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  remainingDemand: number
  availableQuantity: number
  inTransitQuantity: number
  shortageQuantity: number
  referencePrice?: number
}
export function getOutboundShortage(params: Record<string, any> = {}) {
  return request.get<OutboundShortageVO[]>('/inventory/outbounds/shortage', { params })
}
export function createOutbound(data: any) {
  return request.post<OutboundOrderVO>('/inventory/outbounds', data)
}
export function updateOutbound(id: number, data: any) {
  return request.put<OutboundOrderVO>(`/inventory/outbounds/${id}`, data)
}
export function deleteOutbound(id: number) {
  return request.delete<void>(`/inventory/outbounds/${id}`)
}
export function completeOutbound(id: number, data: any) {
  return request.post<OutboundOrderVO>(`/inventory/outbounds/${id}/complete`, data)
}
export function cancelOutbound(id: number) {
  return request.post<OutboundOrderVO>(`/inventory/outbounds/${id}/cancel`)
}

// ---------- 盘点 ----------
export function pageCounts(params: Record<string, any>) {
  return request.get<InventoryPage<InventoryCountVO>>('/inventory/counts', { params })
}
export function getCount(id: number) {
  return request.get<InventoryCountVO>(`/inventory/counts/${id}`)
}
export function createCount(data: any) {
  return request.post<InventoryCountVO>('/inventory/counts', data)
}
export function updateCount(id: number, data: any) {
  return request.put<InventoryCountVO>(`/inventory/counts/${id}`, data)
}
export function deleteCount(id: number) {
  return request.delete<void>(`/inventory/counts/${id}`)
}
export function startCount(id: number) {
  return request.post<InventoryCountVO>(`/inventory/counts/${id}/start`)
}
export function completeCount(id: number) {
  return request.post<InventoryCountVO>(`/inventory/counts/${id}/complete`)
}
export function cancelCount(id: number) {
  return request.post<InventoryCountVO>(`/inventory/counts/${id}/cancel`)
}
