import request from '@/utils/request'

export interface FinancePage<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface ReceivableVO {
  id: number
  recordId: string
  receivableNo: string
  salesOrderId: number
  salesOrderNo?: string
  customerId: number
  customerName?: string
  amount: number
  receivedAmount: number
  balanceAmount: number
  dueDate?: string
  status: number
  statusText?: string
  deptId?: number
  deptName?: string
  remark?: string
  createdAt?: string
}

export interface PayableVO {
  id: number
  recordId: string
  payableNo: string
  purchaseOrderId: number
  purchaseOrderNo?: string
  supplierId: number
  supplierName?: string
  amount: number
  paidAmount: number
  balanceAmount: number
  dueDate?: string
  status: number
  statusText?: string
  deptId?: number
  deptName?: string
  remark?: string
  createdAt?: string
}

export interface PaymentVO {
  id: number
  recordId: string
  paymentNo: string
  paymentType: number
  paymentTypeText?: string
  receivableId?: number
  receivableNo?: string
  payableId?: number
  payableNo?: string
  amount: number
  paymentMethod?: string
  paymentDate: string
  operatorId?: number
  operatorName?: string
  referenceNo?: string
  remark?: string
  createdAt?: string
}

export interface WorkOrderCostVO {
  id: number
  workOrderId: number
  orderNo?: string
  productName?: string
  materialCost: number
  laborCost: number
  overheadCost: number
  totalCost: number
  unitCost: number
  completedQuantity: number
  calcDate?: string
  remark?: string
}

export interface SalesOrderCostVO {
  id: number
  salesOrderId: number
  salesOrderNo?: string
  customerName?: string
  revenueAmount: number
  materialCost: number
  laborCost: number
  overheadCost: number
  totalCost: number
  grossProfit: number
  grossMarginRate: number
  calcDate?: string
  remark?: string
}

export interface InventoryCostVO {
  id: number
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  warehouseId: number
  warehouseName?: string
  quantity: number
  avgCost: number
  totalCost: number
  lastCalcDate?: string
}

export interface TransactionVO {
  id: number
  recordId: string
  transactionNo: string
  transactionType: number
  transactionTypeText?: string
  category: string
  amount: number
  transactionDate: string
  relatedType?: string
  relatedId?: number
  paymentRecordId?: number
  deptId?: number
  deptName?: string
  operatorId?: number
  operatorName?: string
  remark?: string
  createdAt?: string
}

export interface FinanceOverviewVO {
  receivableTotal: number
  receivableBalance: number
  payableTotal: number
  payableBalance: number
  income: number
  expense: number
  net: number
}

export interface FinanceMonthlyVO {
  period: string
  income: number
  expense: number
  net: number
}

export interface FinanceCategoryVO {
  category: string
  income: number
  expense: number
  net: number
}

export interface SalesOrderRef {
  id: number
  orderNo: string
  customerId: number
  totalAmount: number
  status: number
}

export interface CustomerRef {
  id: number
  customerCode: string
  customerName: string
}

// ---------- 应收 ----------
export function pageReceivables(params: Record<string, any>) {
  return request.get<FinancePage<ReceivableVO>>('/finance/receivables', { params })
}
export function createReceivable(data: any) {
  return request.post<ReceivableVO>('/finance/receivables', data)
}
export function updateReceivable(id: number, data: any) {
  return request.put<ReceivableVO>(`/finance/receivables/${id}`, data)
}
export function deleteReceivable(id: number) {
  return request.delete<void>(`/finance/receivables/${id}`)
}

// ---------- 应付 ----------
export function pagePayables(params: Record<string, any>) {
  return request.get<FinancePage<PayableVO>>('/finance/payables', { params })
}
export function createPayable(data: any) {
  return request.post<PayableVO>('/finance/payables', data)
}
export function createPayableFromPurchaseOrder(purchaseOrderId: number) {
  return request.post<PayableVO>(`/finance/payables/from-purchase-order/${purchaseOrderId}`)
}
export function createPayableFromPurchaseInbound(purchaseOrderId: number) {
  return request.post<PayableVO>(`/finance/payables/from-purchase-inbound/${purchaseOrderId}`)
}
export function updatePayable(id: number, data: any) {
  return request.put<PayableVO>(`/finance/payables/${id}`, data)
}
export function deletePayable(id: number) {
  return request.delete<void>(`/finance/payables/${id}`)
}

// ---------- 收付款 ----------
export function pagePayments(params: Record<string, any>) {
  return request.get<FinancePage<PaymentVO>>('/finance/payments', { params })
}
export function createPayment(data: any) {
  return request.post<PaymentVO>('/finance/payments', data)
}
export function deletePayment(id: number) {
  return request.delete<void>(`/finance/payments/${id}`)
}

// ---------- 工单成本 ----------
export function pageWorkOrderCosts(params: Record<string, any>) {
  return request.get<FinancePage<WorkOrderCostVO>>('/finance/work-order-costs', { params })
}
export function generateWorkOrderCost(workOrderId: number) {
  return request.post<WorkOrderCostVO>(`/finance/work-order-costs/generate/${workOrderId}`)
}
export function generateAllWorkOrderCosts() {
  return request.post<number>('/finance/work-order-costs/generate-all')
}

// ---------- 销售订单成本 ----------
export function pageSalesOrderCosts(params: Record<string, any>) {
  return request.get<FinancePage<SalesOrderCostVO>>('/finance/sales-order-costs', { params })
}
export function createSalesOrderCost(data: any) {
  return request.post<SalesOrderCostVO>('/finance/sales-order-costs', data)
}
export function updateSalesOrderCost(id: number, data: any) {
  return request.put<SalesOrderCostVO>(`/finance/sales-order-costs/${id}`, data)
}
export function deleteSalesOrderCost(id: number) {
  return request.delete<void>(`/finance/sales-order-costs/${id}`)
}

// ---------- 库存价值 ----------
export function pageInventoryCosts(params: Record<string, any>) {
  return request.get<FinancePage<InventoryCostVO>>('/finance/inventory-costs', { params })
}
export function generateInventoryCosts() {
  return request.post<number>('/finance/inventory-costs/generate')
}

// ---------- 经营收支 ----------
export function pageTransactions(params: Record<string, any>) {
  return request.get<FinancePage<TransactionVO>>('/finance/transactions', { params })
}
export function createTransaction(data: any) {
  return request.post<TransactionVO>('/finance/transactions', data)
}
export function updateTransaction(id: number, data: any) {
  return request.put<TransactionVO>(`/finance/transactions/${id}`, data)
}
export function deleteTransaction(id: number) {
  return request.delete<void>(`/finance/transactions/${id}`)
}

// ---------- 报表 ----------
export function getFinanceOverview(params: Record<string, any>) {
  return request.get<FinanceOverviewVO>('/finance/reports/overview', { params })
}
export function getFinanceMonthly(params: Record<string, any>) {
  return request.get<FinanceMonthlyVO[]>('/finance/reports/monthly', { params })
}
export function getFinanceCategories(params: Record<string, any>) {
  return request.get<FinanceCategoryVO[]>('/finance/reports/categories', { params })
}

// ---------- 参照数据 ----------
export function getSalesOrderRefs() {
  return request.get<SalesOrderRef[]>('/finance/refs/sales-orders')
}
export function getCustomerRefs() {
  return request.get<CustomerRef[]>('/finance/refs/customers')
}


export interface AgingBucketVO {
  label: string
  amount: number
  count: number
}
export interface ReceivableAgingVO {
  total: number
  buckets: AgingBucketVO[]
}
export function getReceivableAging() {
  return request.get<ReceivableAgingVO>('/finance/receivables/aging')
}
