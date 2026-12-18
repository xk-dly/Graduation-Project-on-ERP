import request from '@/utils/request'

export interface ProductionPage<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface WorkOrderMaterialVO {
  id: number
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  requiredQuantity: number
  issuedQuantity: number
  consumedQuantity: number
  lossQuantity: number
  unitCost?: number
  amount?: number
  availableQuantity?: number
  shortage?: boolean
  remark?: string
}

export interface WorkOrderVO {
  id: number
  recordId: string
  orderNo: string
  productId: number
  productCode?: string
  productName?: string
  unit?: string
  bomId?: number
  bomCode?: string
  salesOrderId?: number
  quantity: number
  plannedStartDate?: string
  plannedEndDate?: string
  actualStartDate?: string
  actualEndDate?: string
  status: number
  statusText?: string
  priority: number
  priorityText?: string
  deptId?: number
  deptName?: string
  operatorId?: number
  operatorName?: string
  remark?: string
  createdAt?: string
  completedQuantity?: number
  goodQuantity?: number
  badQuantity?: number
  workHours?: number
  progressPct?: number
  materials?: WorkOrderMaterialVO[]
}

export interface ReportVO {
  id: number
  recordId: string
  reportNo: string
  workOrderId: number
  orderNo?: string
  productName?: string
  processId: number
  processName?: string
  employeeId: number
  employeeNo?: string
  employeeName?: string
  equipmentId?: number
  equipmentName?: string
  reportDate: string
  goodQuantity?: number
  badQuantity?: number
  workHours?: number
  hourRate?: number
  laborCost?: number
  remark?: string
  createdAt?: string
}

export interface CompletionVO {
  id: number
  recordId: string
  completionNo: string
  workOrderId: number
  orderNo?: string
  productId: number
  productCode?: string
  productName?: string
  unit?: string
  warehouseId: number
  warehouseName?: string
  locationId: number
  locationCode?: string
  quantity: number
  qualifiedQuantity: number
  completionDate: string
  inboundOrderId?: number
  remark?: string
  createdAt?: string
}

export interface EquipmentVO {
  id: number
  recordId: string
  equipmentCode: string
  equipmentName: string
  model?: string
  manufacturer?: string
  purchaseDate?: string
  location?: string
  workCenterId?: number
  workCenterName?: string
  status: number
  statusText?: string
  remark?: string
}

export interface ProductionOverviewVO {
  totalOrders: number
  totalPlanned: number
  totalCompleted: number
  draft: number
  released: number
  producing: number
  completed: number
  cancelled: number
}

export interface WorkOrderProgressVO {
  workOrderId: number
  orderNo: string
  productId: number
  productName: string
  plannedQuantity: number
  completedQuantity: number
  progressPct: number
  goodQuantity: number
  badQuantity: number
  workHours: number
  status: number
}

export interface EquipmentOutputVO {
  name?: string
  quantity: number
  hours: number
}

export interface EmployeeOutputVO {
  name?: string
  hours: number
  quantity: number
}

export interface ProductionDailyVO {
  reportDate: string
  goodQuantity: number
  badQuantity: number
  workHours: number
  laborCost: number
}

// ---------- 生产工单 ----------
export function pageWorkOrders(params: Record<string, any>) {
  return request.get<ProductionPage<WorkOrderVO>>('/production/work-orders', { params })
}
export function getWorkOrder(id: number) {
  return request.get<WorkOrderVO>(`/production/work-orders/${id}`)
}
export function createWorkOrder(data: any) {
  return request.post<WorkOrderVO>('/production/work-orders', data)
}
export function updateWorkOrder(id: number, data: any) {
  return request.put<WorkOrderVO>(`/production/work-orders/${id}`, data)
}
export function deleteWorkOrder(id: number) {
  return request.delete<void>(`/production/work-orders/${id}`)
}
export function releaseWorkOrder(id: number) {
  return request.post<WorkOrderVO>(`/production/work-orders/${id}/release`)
}
export function startWorkOrder(id: number) {
  return request.post<WorkOrderVO>(`/production/work-orders/${id}/start`)
}
export function cancelWorkOrder(id: number) {
  return request.post<WorkOrderVO>(`/production/work-orders/${id}/cancel`)
}
export function issueMaterials(id: number, warehouseId: number) {
  return request.post<any>(`/production/work-orders/${id}/issue`, null, { params: { warehouseId } })
}

// ---------- 报工 ----------
export function pageReports(params: Record<string, any>) {
  return request.get<ProductionPage<ReportVO>>('/production/reports', { params })
}
export function createReport(data: any) {
  return request.post<ReportVO>('/production/reports', data)
}
export function updateReport(id: number, data: any) {
  return request.put<ReportVO>(`/production/reports/${id}`, data)
}
export function deleteReport(id: number) {
  return request.delete<void>(`/production/reports/${id}`)
}

// ---------- 完工入库 ----------
export function pageCompletions(params: Record<string, any>) {
  return request.get<ProductionPage<CompletionVO>>('/production/completions', { params })
}
export function getCompletion(id: number) {
  return request.get<CompletionVO>(`/production/completions/${id}`)
}
export function createCompletion(data: any) {
  return request.post<CompletionVO>('/production/completions', data)
}

// ---------- 设备 ----------
export function pageEquipments(params: Record<string, any>) {
  return request.get<ProductionPage<EquipmentVO>>('/production/equipment', { params })
}
export function createEquipment(data: any) {
  return request.post<EquipmentVO>('/production/equipment', data)
}
export function updateEquipment(id: number, data: any) {
  return request.put<EquipmentVO>(`/production/equipment/${id}`, data)
}
export function deleteEquipment(id: number) {
  return request.delete<void>(`/production/equipment/${id}`)
}

// ---------- 统计 ----------
export function getProductionOverview() {
  return request.get<ProductionOverviewVO>('/production/statistics/overview')
}
export function getProductionProgress() {
  return request.get<WorkOrderProgressVO[]>('/production/statistics/progress')
}
export function getProductionDaily(params: Record<string, any>) {
  return request.get<ProductionDailyVO[]>('/production/statistics/daily', { params })
}
export function getEquipmentOutput(params: Record<string, any>) {
  return request.get<EquipmentOutputVO[]>('/production/statistics/equipment', { params })
}
export function getEmployeeOutput(params: Record<string, any>) {
  return request.get<EmployeeOutputVO[]>('/production/statistics/employees', { params })
}

export interface SalesShortageVO {
  salesOrderId: number
  salesOrderNo: string
  customerId?: number
  customerName?: string
  expectedDate?: string
  itemId: number
  itemCode?: string
  itemName?: string
  unit?: string
  orderQuantity: number
  shippedQuantity: number
  orderedRemaining: number
  availableStock: number
  inProductionQuantity: number
  suggestedQuantity: number
}
export function getSalesShortage() {
  return request.get<SalesShortageVO[]>('/production/work-orders/sales-shortage')
}
