import request from '@/utils/request'

export interface PurchasePage<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface RequisitionItemVO {
  id: number
  recordId: string
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  quantity: number
  estimatedPrice?: number
  amount?: number
  purpose?: string
  remark?: string
}

export interface RequisitionVO {
  id: number
  recordId: string
  requisitionNo: string
  deptId?: number
  deptName?: string
  applicantId?: number
  applicantName?: string
  applyDate: string
  requiredDate?: string
  status: number
  statusText?: string
  auditedBy?: number
  auditedByName?: string
  auditedAt?: string
  auditRemark?: string
  remark?: string
  createdAt?: string
  itemCount?: number
  totalAmount?: number
  items?: RequisitionItemVO[]
}

export interface PoItemVO {
  id: number
  recordId: string
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  quantity: number
  unitPrice: number
  amount: number
  receivedQuantity?: number
  remark?: string
}

export interface OrderChangeVO {
  id: number
  recordId: string
  orderId: number
  orderNo?: string
  changeNo: string
  changeType: number
  changeTypeText?: string
  beforeData?: string
  afterData?: string
  changeReason?: string
  status: number
  statusText?: string
  auditedBy?: number
  auditedByName?: string
  auditedAt?: string
  auditRemark?: string
  createdAt?: string
}

export interface PurchaseOrderVO {
  id: number
  recordId: string
  orderNo: string
  supplierId: number
  supplierName?: string
  requisitionId?: number
  requisitionNo?: string
  orderDate: string
  expectedDate?: string
  totalAmount?: number
  status: number
  statusText?: string
  deptId?: number
  deptName?: string
  operatorId?: number
  operatorName?: string
  auditedBy?: number
  auditedByName?: string
  auditedAt?: string
  auditRemark?: string
  remark?: string
  createdAt?: string
  itemCount?: number
  inboundAmount?: number
  canGeneratePayable?: boolean
  payableId?: number
  payableAmount?: number
  payablePaidAmount?: number
  items?: PoItemVO[]
  changes?: OrderChangeVO[]
}

export interface ReceiptItemVO {
  id: number
  recordId: string
  poItemId: number
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  receivedQty: number
  qualifiedQty: number
  rejectedQty: number
  remark?: string
}

export interface GoodsReceiptVO {
  id: number
  recordId: string
  receiptNo: string
  orderId: number
  orderNo?: string
  supplierName?: string
  warehouseId: number
  warehouseName?: string
  receiptDate: string
  receiverId?: number
  receiverName?: string
  deptId?: number
  deptName?: string
  status: number
  statusText?: string
  remark?: string
  createdAt?: string
  itemCount?: number
  inboundGenerated?: boolean
  items?: ReceiptItemVO[]
}

export interface SupplierPriceVO {
  id: number
  recordId: string
  supplierId: number
  supplierName?: string
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  price: number
  currency?: string
  effectiveDate: string
  expireDate?: string
  sourceType: number
  sourceTypeText?: string
  orderId?: number
  orderNo?: string
  status: number
  remark?: string
  createdAt?: string
}

// ---------- 采购申请 ----------
export function pageRequisitions(params: Record<string, any>) {
  return request.get<PurchasePage<RequisitionVO>>('/purchase/requisitions', { params })
}
export function getRequisition(id: number) {
  return request.get<RequisitionVO>(`/purchase/requisitions/${id}`)
}
export function createRequisition(data: any) {
  return request.post<RequisitionVO>('/purchase/requisitions', data)
}
export function updateRequisition(id: number, data: any) {
  return request.put<RequisitionVO>(`/purchase/requisitions/${id}`, data)
}
export function deleteRequisition(id: number) {
  return request.delete<void>(`/purchase/requisitions/${id}`)
}
export function convertRequisition(id: number, data: any) {
  return request.post<PurchaseOrderVO>(`/purchase/requisitions/${id}/convert`, data)
}
export function submitRequisition(id: number) {
  return request.post<RequisitionVO>(`/purchase/requisitions/${id}/submit`)
}
export function auditRequisition(id: number, data: any) {
  return request.post<RequisitionVO>(`/purchase/requisitions/${id}/audit`, data)
}

// ---------- 采购订单 ----------
export function pageOrders(params: Record<string, any>) {
  return request.get<PurchasePage<PurchaseOrderVO>>('/purchase/orders', { params })
}
export function getOrder(id: number) {
  return request.get<PurchaseOrderVO>(`/purchase/orders/${id}`)
}
export function createOrder(data: any) {
  return request.post<PurchaseOrderVO>('/purchase/orders', data)
}
export function updateOrder(id: number, data: any) {
  return request.put<PurchaseOrderVO>(`/purchase/orders/${id}`, data)
}
export function deleteOrder(id: number) {
  return request.delete<void>(`/purchase/orders/${id}`)
}
export function confirmOrder(id: number, generatePayable = false) {
  return request.post<PurchaseOrderVO>(`/purchase/orders/${id}/confirm`, null, {
    params: { generatePayable },
  })
}
export function cancelOrder(id: number) {
  return request.post<PurchaseOrderVO>(`/purchase/orders/${id}/cancel`)
}
export function inboundOrder(id: number, data: any) {
  return request.post<any>(`/purchase/orders/${id}/inbound`, data)
}
export function pageOrderChanges(params: Record<string, any>) {
  return request.get<PurchasePage<OrderChangeVO>>('/purchase/order-changes', { params })
}
export function createOrderChange(data: any) {
  return request.post<OrderChangeVO>('/purchase/order-changes', data)
}
export function auditOrderChange(id: number, data: any) {
  return request.post<OrderChangeVO>(`/purchase/order-changes/${id}/audit`, data)
}

// ---------- 到货验收 ----------
export function pageReceipts(params: Record<string, any>) {
  return request.get<PurchasePage<GoodsReceiptVO>>('/purchase/receipts', { params })
}
export function getReceipt(id: number) {
  return request.get<GoodsReceiptVO>(`/purchase/receipts/${id}`)
}
export function createReceipt(data: any) {
  return request.post<GoodsReceiptVO>('/purchase/receipts', data)
}
export function updateReceipt(id: number, data: any) {
  return request.put<GoodsReceiptVO>(`/purchase/receipts/${id}`, data)
}
export function deleteReceipt(id: number) {
  return request.delete<void>(`/purchase/receipts/${id}`)
}
export function completeReceipt(id: number) {
  return request.post<GoodsReceiptVO>(`/purchase/receipts/${id}/complete`)
}
export function cancelReceipt(id: number) {
  return request.post<GoodsReceiptVO>(`/purchase/receipts/${id}/cancel`)
}

// ---------- 历史价格 ----------
export function pageSupplierPrices(params: Record<string, any>) {
  return request.get<PurchasePage<SupplierPriceVO>>('/purchase/supplier-prices', { params })
}
export function getPriceHistory(supplierId: number, itemId: number) {
  return request.get<SupplierPriceVO[]>('/purchase/supplier-prices/history', {
    params: { supplierId, itemId },
  })
}
export function createSupplierPrice(data: any) {
  return request.post<SupplierPriceVO>('/purchase/supplier-prices', data)
}
export function updateSupplierPrice(id: number, data: any) {
  return request.put<SupplierPriceVO>(`/purchase/supplier-prices/${id}`, data)
}
export function deleteSupplierPrice(id: number) {
  return request.delete<void>(`/purchase/supplier-prices/${id}`)
}


export function compareSupplierPrices(itemId: number) {
  return request.get<any[]>('/purchase/supplier-prices/compare', { params: { itemId } })
}
