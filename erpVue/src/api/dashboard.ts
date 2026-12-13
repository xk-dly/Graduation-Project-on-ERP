import request from '@/utils/request'

export interface DashboardTodo {
  code: string
  label: string
  count: number
  path: string
  query?: string
  permission?: string
}

export interface DashboardKpi {
  income: number
  expense: number
  net: number
  receivableBalance: number
  payableBalance: number
  inventoryAlertCount: number
  workOrderInProgress: number
  pendingTotal: number
}

export interface DashboardMonthly {
  period: string
  income: number
  expense: number
  net: number
}

export interface DashboardAlert {
  itemId: number
  itemCode?: string
  itemName?: string
  warehouseName?: string
  availableQuantity: number
  safetyStock: number
}

export interface DashboardProgress {
  workOrderId: number
  orderNo: string
  productName?: string
  plannedQuantity: number
  completedQuantity: number
  progressPct: number
  status: number
}

export interface DashboardData {
  todos: DashboardTodo[]
  kpi: DashboardKpi
  monthly: DashboardMonthly[]
  inventoryAlerts: DashboardAlert[]
  workOrderProgress: DashboardProgress[]
}

export function getDashboardSummary() {
  return request.get<DashboardData>('/dashboard/summary')
}
