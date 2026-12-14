import request from '@/utils/request'

export interface SalesPage<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface CustomerVO {
  id: number
  recordId: string
  customerCode: string
  customerName: string
  contactPerson?: string
  phone?: string
  email?: string
  address?: string
  creditLimit?: number
  status: number
  remark?: string
}

export interface SoItemVO {
  id: number
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  quantity: number
  unitPrice: number
  amount: number
  shippedQuantity?: number
  remark?: string
}

export interface SalesOrderVO {
  id: number
  recordId: string
  orderNo: string
  customerId: number
  customerName?: string
  orderDate: string
  expectedDate?: string
  totalAmount: number
  status: number
  statusText?: string
  deptId?: number
  deptName?: string
  operatorId?: number
  operatorName?: string
  remark?: string
  createdAt?: string
  itemCount?: number
  items?: SoItemVO[]
}

// ---------- 客户 ----------
export function pageCustomers(params: Record<string, any>) {
  return request.get<SalesPage<CustomerVO>>('/sales/customers', { params })
}
export function createCustomer(data: any) {
  return request.post<CustomerVO>('/sales/customers', data)
}
export function updateCustomer(id: number, data: any) {
  return request.put<CustomerVO>(`/sales/customers/${id}`, data)
}
export function deleteCustomer(id: number) {
  return request.delete<void>(`/sales/customers/${id}`)
}

export interface SalesEstimateLineVO {
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  quantity: number
  unitPrice: number
  revenue: number
  materialCost: number
  laborCost: number
  estimatedCost: number
  grossProfit: number
  grossMarginRate: number
  bomCode?: string
  hasBom: boolean
  note?: string
}

export interface SalesEstimateVO {
  revenue: number
  materialCost: number
  laborCost: number
  estimatedCost: number
  grossProfit: number
  grossMarginRate: number
  lines: SalesEstimateLineVO[]
}

// ---------- 销售订单 ----------
export function pageSalesOrders(params: Record<string, any>) {
  return request.get<SalesPage<SalesOrderVO>>('/sales/orders', { params })
}
export function getSalesOrder(id: number) {
  return request.get<SalesOrderVO>(`/sales/orders/${id}`)
}
export function estimateSalesOrder(data: any) {
  return request.post<SalesEstimateVO>('/sales/orders/estimate', data)
}
export function createSalesOrder(data: any) {
  return request.post<SalesOrderVO>('/sales/orders', data)
}
export function updateSalesOrder(id: number, data: any) {
  return request.put<SalesOrderVO>(`/sales/orders/${id}`, data)
}
export function deleteSalesOrder(id: number) {
  return request.delete<void>(`/sales/orders/${id}`)
}
export function confirmSalesOrder(id: number, generateReceivable = false) {
  return request.post<SalesOrderVO>(`/sales/orders/${id}/confirm`, null, {
    params: { generateReceivable },
  })
}
export function cancelSalesOrder(id: number) {
  return request.post<SalesOrderVO>(`/sales/orders/${id}/cancel`)
}


export interface SalesProfitTrendVO {
  period: string
  revenue: number
  estimatedCost: number
  grossProfit: number
  grossMarginRate: number
  orderCount: number
}
export function shipSalesOrder(id: number, data?: any) {
  return request.post<SalesOrderVO>(`/sales/orders/${id}/ship`, data || {})
}
export function getSalesProfitTrend(months = 6) {
  return request.get<SalesProfitTrendVO[]>('/sales/orders/profit-trend', { params: { months } })
}
