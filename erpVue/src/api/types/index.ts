/* ========== 物料管理 ========== */
export interface Items {
  itemId: number
  itemCode: string
  itemName: string
  category: string
  clazz: string
  specification: string
  unit: string
  status: number // 1-启用 0-禁用
  createdAt: string
  updatedAt: string
}

/* ========== BOM ========== */
// export interface Bom {
//   bomId: number
//   parentItemId: number
//   childItemId: number
//   quantity: number
//   output: number
//   peId: number
//   efficiency: number
//   version: string
//   isActive: number
//   createdAt: string
// }
export interface Bom {
  bomId: number
  parentItemId: number
  childItemId: number
  peId: number
  productName: string
  productCode: string
  productClass: string
  productSpecification: string
  materialName: string
  materialCode: string
  materialClass: string
  materialSpecification: string
  quantity: number
  quantityUnit: string
  output: number
  outputUnit: string
  equipmentName: string
  version: string
  isActive: number
}

/* ========== 销售模块 ========== */
export interface SalesOrders {
  orderId: number
  orderNo: string
  customerId: number
  orderDate: string
  expectedDate: string
  totalAmount: number
  status: number   // 0-待确认 1-已确认 2-已发货 3-已完成 4-已取消
  operatorId: number
  remark: string
  createdAt: string
  updatedAt: string
}

export interface SoItems {
  soItemId: number
  orderId: number
  itemId: number
  quantity: number
  unitPrice: number
  amount: number
  shippedQuantity: number
  remark: string
  createdAt: string
}

export interface Customers {
  customerId: number
  customerCode: string
  customerName: string
  contactPerson: string
  phone: string
  email: string
  address: string
  creditLimit: number
  status: number   // 1-正常 0-禁用
  createdAt: string
}

/* ========== 采购模块 ========== */
export interface PurchaseOrders {
  orderId: number
  orderNo: string
  supplierId: number
  orderDate: string
  expectedDate: string
  totalAmount: number
  status: number   // 0-待确认 1-已确认 2-已发货 3-已完成 4-已取消
  operatorId: number
  remark: string
  createdAt: string
  updatedAt: string
}

export interface PoItems {
  poItemId: number
  orderId: number
  itemId: number
  quantity: number
  unitPrice: number
  amount: number
  receivedQuantity: number
  remark: string
  createdAt: string
}

export interface Suppliers {
  supplierId: number
  supplierCode: string
  supplierName: string
  contactPerson: string
  phone: string
  email: string
  address: string
  paymentTerms: string
  status: number   // 1-启用 0-禁用
  createdAt: string
}

/* ========== 库存模块 ========== */
export interface Inventory {
  inventoryId: number
  itemId: number
  warehouseId: number
  quantity: number
  reservedQuantity: number
  availableQuantity: number
  lastUpdatedAt: string
}

export interface StockMovements {
  movementId: number
  itemId: number
  warehouseId: number
  movementType: number  // 1-入库 2-出库 3-调整
  quantity: number
  beforeQuantity: number
  afterQuantity: number
  referenceType: string
  referenceId: number
  operatorId: number
  remark: string
  createdAt: string
}

export interface Warehouses {
  warehouseId: number
  warehouseCode: string
  warehouseName: string
  location: string
  managerId: number
  capacity: number
  status: number   // 1-启用 0-禁用
  createdAt: string
}

/* ========== 工单 / 生产模块 ========== */
export interface WorkOrders {
  orderId: number
  orderNo: string
  productId: number
  quantity: number
  plannedStartDate: string
  plannedEndDate: string
  actualStartDate: string
  actualEndDate: string
  status: number    // 0-待生产 1-生产中 2-已完成 3-已取消
  priority: number  // 1-普通 2-紧急
  remark: string
  createdAt: string
  updatedAt: string
}

export interface WoItems {
  woItemId: number
  orderId: number
  itemId: number
  quantity: number
  consumedQuantity: number
  remark: string
  createdAt: string
}

export interface ProductionEquipment {
  equipmentId: number
  equipmentCode: string
  equipmentName: string
  model: string
  manufacturer: string
  purchaseDate: string
  location: string
  status: number    // 1-正常 2-维修中 3-报废
  createdAt: string
}

export interface ProductionLog {
  logId: number
  employeeId: number
  orderId: number
  equipmentId: number
  productId: number
  quantity: number
  qualityRate: number
  workHours: number
  remark: string
  createdAt: string
}

export interface ProductionReports {
  reportId: number
  reportDate: string
  totalOrders: number
  completedOrders: number
  totalProduction: number
  totalMaterialCost: number
  totalLaborCost: number
  totalEquipmentCost: number
  totalCost: number
  createdAt: string
}

/* ========== 人事模块 ========== */
export interface Employees {
  employeeId: number
  userId: number
  employeeNo: string
  name: string
  gender: number    // 1-男 0-女
  idCard: string
  phone: string
  email: string
  department: string
  position: string
  hireDate: string
  status: number    // 1-在职 0-离职
  createdAt: string
  updatedAt: string
}

export interface EmployeeAttendance {
  attendanceId: number
  employeeId: number
  checkInTime: string
  checkOutTime: string
  workDate: string
  status: number    // 1-正常 2-迟到 3-早退 4-缺勤
  location: string
  createdAt: string
}

export interface Salary {
  salaryId: number
  employeeId: number
  salaryDate: string
  baseSalary: number
  bonus: number
  deduction: number
  tax: number
  actualAmount: number
  status: number    // 0-未发放 1-已发放
  createdAt: string
  updatedAt: string
}

/* ========== 财务模块 ========== */
export interface Payables {
  payableId: number
  orderId: number
  supplierId: number
  amount: number
  paidAmount: number
  balanceAmount: number
  dueDate: string
  paymentStatus: number  // 0-未付 1-部分支付 2-已付清
  createdAt: string
  updatedAt: string
}

export interface Receivables {
  receivableId: number
  orderId: number
  customerId: number
  amount: number
  paidAmount: number
  balanceAmount: number
  dueDate: string
  paymentStatus: number  // 0-未付 1-部分支付 2-已付清
  createdAt: string
  updatedAt: string
}

export interface OrderCosts {
  costId: number
  orderId: number
  orderType: string    // sales / purchase
  estimatedCost: number
  actualCost: number
  materialCost: number
  laborCost: number
  equipmentCost: number
  overheadCost: number
  profitMargin: number
  createdAt: string
  updatedAt: string
}

/* ========== 系统模块 ========== */
export interface Permission {
  permissionId: number
  permissionName: string
  permissionCode: string
  description: string
  module: string
  createdAt: string
}

export interface UserLog {
  logId: number
  userId: number
  action: string
  module: string
  ipAddress: string
  userAgent: string
  createdAt: string
}

export interface Users {
  userId: number
  username: string
  password: string
  email: string
  phone: string
  status: number   // 1-启用 0-禁用
  createdAt: string
  updatedAt: string
  lastLoginAt: string
}
