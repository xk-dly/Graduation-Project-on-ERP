import request from '@/utils/request'

export interface HrPage<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface PositionVO {
  id: number
  recordId: string
  positionCode: string
  positionName: string
  positionLevel?: string
  baseHourRate?: number
  workScope?: string
  deptId?: number
  deptName?: string
  status: number
  remark?: string
}

export interface EmployeeVO {
  id: number
  recordId: string
  employeeNo: string
  name: string
  gender: number
  idCard?: string
  birthDate?: string
  phone?: string
  email?: string
  deptId?: number
  deptName?: string
  positionId?: number
  positionName?: string
  hireDate?: string
  leaveDate?: string
  status: number
  workScope?: string
  remark?: string
}

export interface ShiftVO {
  id: number
  recordId: string
  shiftCode: string
  shiftName: string
  startTime: string
  endTime: string
  restMinutes?: number
  isCrossDay?: number
  status: number
  remark?: string
}

export interface TeamVO {
  id: number
  recordId: string
  teamCode: string
  teamName: string
  deptId?: number
  deptName?: string
  leaderId?: number
  leaderName?: string
  status: number
  remark?: string
  memberCount?: number
}

export interface TeamMemberVO {
  employeeId: number
  employeeNo?: string
  name?: string
  roleInTeam?: string
  joinDate?: string
  leaveDate?: string
}

export interface ScheduleDetailVO {
  id: number
  planId: number
  employeeId: number
  employeeNo?: string
  employeeName?: string
  shiftId: number
  shiftName?: string
  workOrderId?: number
  workOrderNo?: string
  scheduleDate: string
  plannedHours?: number
  status?: number
  remark?: string
}

export interface SchedulePlanVO {
  id: number
  recordId: string
  planCode: string
  planName: string
  startDate: string
  endDate: string
  deptId?: number
  deptName?: string
  status: number
  remark?: string
  detailCount?: number
  details?: ScheduleDetailVO[]
}

export interface ScheduleSuggestionVO {
  workOrderId?: number
  workOrderNo?: string
  employeeId?: number
  employeeName?: string
  shiftId?: number
  shiftName?: string
  scheduleDate?: string
  plannedHours?: number
  conflict?: boolean
  conflictReason?: string
}

export interface AttendanceVO {
  id: number
  recordId: string
  employeeId: number
  employeeNo?: string
  employeeName?: string
  scheduleId?: number
  workDate: string
  checkInTime?: string
  checkOutTime?: string
  actualHours?: number
  overtimeHours?: number
  status: number
  remark?: string
}

export interface SalaryVO {
  id: number
  recordId: string
  employeeId: number
  employeeNo?: string
  employeeName?: string
  salaryMonth: string
  baseSalary?: number
  workHours?: number
  hourRate?: number
  pieceAmount?: number
  overtimeAmount?: number
  bonus?: number
  deduction?: number
  tax?: number
  actualAmount?: number
  status: number
  remark?: string
}

// ---------- 职位 ----------
export function pagePositions(params: Record<string, any>) {
  return request.get<HrPage<PositionVO>>('/hr/positions', { params })
}
export function createPosition(data: any) {
  return request.post<PositionVO>('/hr/positions', data)
}
export function updatePosition(id: number, data: any) {
  return request.put<PositionVO>(`/hr/positions/${id}`, data)
}
export function deletePosition(id: number) {
  return request.delete<void>(`/hr/positions/${id}`)
}

// ---------- 员工 ----------
export function pageEmployees(params: Record<string, any>) {
  return request.get<HrPage<EmployeeVO>>('/hr/employees', { params })
}
export function createEmployee(data: any) {
  return request.post<EmployeeVO>('/hr/employees', data)
}
export function updateEmployee(id: number, data: any) {
  return request.put<EmployeeVO>(`/hr/employees/${id}`, data)
}
export function deleteEmployee(id: number) {
  return request.delete<void>(`/hr/employees/${id}`)
}

// ---------- 班次 ----------
export function pageShifts(params: Record<string, any>) {
  return request.get<HrPage<ShiftVO>>('/hr/shifts', { params })
}
export function createShift(data: any) {
  return request.post<ShiftVO>('/hr/shifts', data)
}
export function updateShift(id: number, data: any) {
  return request.put<ShiftVO>(`/hr/shifts/${id}`, data)
}
export function deleteShift(id: number) {
  return request.delete<void>(`/hr/shifts/${id}`)
}

// ---------- 班组 ----------
export function pageTeams(params: Record<string, any>) {
  return request.get<HrPage<TeamVO>>('/hr/teams', { params })
}
export function createTeam(data: any) {
  return request.post<TeamVO>('/hr/teams', data)
}
export function updateTeam(id: number, data: any) {
  return request.put<TeamVO>(`/hr/teams/${id}`, data)
}
export function deleteTeam(id: number) {
  return request.delete<void>(`/hr/teams/${id}`)
}
export function getTeamMembers(id: number) {
  return request.get<TeamMemberVO[]>(`/hr/teams/${id}/members`)
}
export function addTeamMember(id: number, data: any) {
  return request.post<void>(`/hr/teams/${id}/members`, data)
}
export function removeTeamMember(id: number, employeeId: number) {
  return request.delete<void>(`/hr/teams/${id}/members/${employeeId}`)
}

// ---------- 排班 ----------
export function pageSchedulePlans(params: Record<string, any>) {
  return request.get<HrPage<SchedulePlanVO>>('/hr/schedules/plans', { params })
}
export function getSchedulePlan(id: number) {
  return request.get<SchedulePlanVO>(`/hr/schedules/plans/${id}`)
}
export function createSchedulePlan(data: any) {
  return request.post<SchedulePlanVO>('/hr/schedules/plans', data)
}
export function updateSchedulePlan(id: number, data: any) {
  return request.put<SchedulePlanVO>(`/hr/schedules/plans/${id}`, data)
}
export function deleteSchedulePlan(id: number) {
  return request.delete<void>(`/hr/schedules/plans/${id}`)
}
export function generateSchedule(data: any) {
  return request.post<ScheduleSuggestionVO[]>('/hr/schedules/generate', data)
}
export function applySchedule(data: any) {
  return request.post<SchedulePlanVO>('/hr/schedules/apply', data)
}

// ---------- 考勤 ----------
export function pageAttendance(params: Record<string, any>) {
  return request.get<HrPage<AttendanceVO>>('/hr/attendance', { params })
}
export function createAttendance(data: any) {
  return request.post<AttendanceVO>('/hr/attendance', data)
}
export function updateAttendance(id: number, data: any) {
  return request.put<AttendanceVO>(`/hr/attendance/${id}`, data)
}
export function deleteAttendance(id: number) {
  return request.delete<void>(`/hr/attendance/${id}`)
}

// ---------- 工资 ----------
export function pageSalaries(params: Record<string, any>) {
  return request.get<HrPage<SalaryVO>>('/hr/salaries', { params })
}
export function createSalary(data: any) {
  return request.post<SalaryVO>('/hr/salaries', data)
}
export function updateSalary(id: number, data: any) {
  return request.put<SalaryVO>(`/hr/salaries/${id}`, data)
}
export function deleteSalary(id: number) {
  return request.delete<void>(`/hr/salaries/${id}`)
}
export function generateSalaries(month: string) {
  return request.post<number>('/hr/salaries/generate', null, { params: { month } })
}
