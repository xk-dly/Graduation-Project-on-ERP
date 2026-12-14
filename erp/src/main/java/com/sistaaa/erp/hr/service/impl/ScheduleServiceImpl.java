package com.sistaaa.erp.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.ScheduleApplyDTO;
import com.sistaaa.erp.hr.dto.ScheduleDetailDTO;
import com.sistaaa.erp.hr.dto.ScheduleGenerateDTO;
import com.sistaaa.erp.hr.dto.SchedulePlanDTO;
import com.sistaaa.erp.hr.entity.Attendance;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.entity.HrWorkOrder;
import com.sistaaa.erp.hr.entity.ScheduleDetail;
import com.sistaaa.erp.hr.entity.SchedulePlan;
import com.sistaaa.erp.hr.entity.Shift;
import com.sistaaa.erp.hr.mapper.AttendanceMapper;
import com.sistaaa.erp.hr.mapper.EmployeeMapper;
import com.sistaaa.erp.hr.mapper.HrWorkOrderMapper;
import com.sistaaa.erp.hr.mapper.ScheduleDetailMapper;
import com.sistaaa.erp.hr.mapper.SchedulePlanMapper;
import com.sistaaa.erp.hr.mapper.ShiftMapper;
import com.sistaaa.erp.hr.service.ScheduleService;
import com.sistaaa.erp.hr.vo.ScheduleDetailVO;
import com.sistaaa.erp.hr.vo.SchedulePlanVO;
import com.sistaaa.erp.hr.vo.ScheduleSuggestionVO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.ProcessRoute;
import com.sistaaa.erp.masterdata.mapper.ItemMapper;
import com.sistaaa.erp.masterdata.mapper.ProcessRouteMapper;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.mapper.SysDeptMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Service("hrScheduleServiceImpl")
public class ScheduleServiceImpl extends ServiceImpl<SchedulePlanMapper, SchedulePlan> implements ScheduleService {

    private final ScheduleDetailMapper detailMapper;
    private final EmployeeMapper employeeMapper;
    private final ShiftMapper shiftMapper;
    private final HrWorkOrderMapper workOrderMapper;
    private final ProcessRouteMapper processRouteMapper;
    private final SysDeptMapper deptMapper;
    private final AttendanceMapper attendanceMapper;
    private final ItemMapper itemMapper;

    public ScheduleServiceImpl(ScheduleDetailMapper detailMapper,
                               EmployeeMapper employeeMapper,
                               ShiftMapper shiftMapper,
                               HrWorkOrderMapper workOrderMapper,
                               ProcessRouteMapper processRouteMapper,
                               SysDeptMapper deptMapper,
                               AttendanceMapper attendanceMapper,
                               ItemMapper itemMapper) {
        this.detailMapper = detailMapper;
        this.employeeMapper = employeeMapper;
        this.shiftMapper = shiftMapper;
        this.workOrderMapper = workOrderMapper;
        this.processRouteMapper = processRouteMapper;
        this.deptMapper = deptMapper;
        this.attendanceMapper = attendanceMapper;
        this.itemMapper = itemMapper;
    }

    @Override
    public PageResult<SchedulePlanVO> pagePlans(HrQueryDTO query) {
        QueryWrapper<SchedulePlan> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("plan_code", keyword).or().like("plan_name", keyword));
        }
        if (query.getDeptId() != null) {
            wrapper.eq("dept_id", query.getDeptId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("end_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("start_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<SchedulePlan> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, String> deptNames = deptNameMap(result.getRecords());
        List<SchedulePlanVO> list = result.getRecords().stream()
                .map(plan -> toVO(plan, deptNames.get(plan.getDeptId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public SchedulePlanVO getPlan(Long id) {
        SchedulePlan plan = getById(id);
        if (plan == null) {
            throw new ServiceException("排班计划不存在");
        }
        SchedulePlanVO vo = toVO(plan, deptName(plan.getDeptId()));
        vo.setDetails(loadDetailVOs(id));
        return vo;
    }

    @Override
    @Transactional
    public SchedulePlanVO createPlan(SchedulePlanDTO dto) {
        validatePlan(dto.getStartDate(), dto.getEndDate());
        String planCode = StringUtils.hasText(dto.getPlanCode())
                ? dto.getPlanCode() : "PLAN" + System.currentTimeMillis();
        if (count(new QueryWrapper<SchedulePlan>().eq("plan_code", planCode)) > 0) {
            throw new ServiceException("排班计划编码已存在");
        }
        SchedulePlan plan = new SchedulePlan();
        plan.setRecordId(RecordIdGenerator.generate("schedule_plans", planCode));
        plan.setPlanCode(planCode);
        plan.setPlanName(StringUtils.hasText(dto.getPlanName())
                ? dto.getPlanName() : planCode);
        plan.setStartDate(dto.getStartDate());
        plan.setEndDate(dto.getEndDate());
        plan.setDeptId(dto.getDeptId());
        plan.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        plan.setRemark(dto.getRemark());
        save(plan);
        replaceDetails(plan.getId(), dto.getDetails(), dto.getStartDate(), dto.getEndDate());
        return getPlan(plan.getId());
    }

    @Override
    @Transactional
    public SchedulePlanVO updatePlan(Long id, SchedulePlanDTO dto) {
        SchedulePlan plan = getById(id);
        if (plan == null) {
            throw new ServiceException("排班计划不存在");
        }
        validatePlan(dto.getStartDate(), dto.getEndDate());
        String planCode = StringUtils.hasText(dto.getPlanCode()) ? dto.getPlanCode() : plan.getPlanCode();
        if (!planCode.equals(plan.getPlanCode())
                && count(new QueryWrapper<SchedulePlan>().eq("plan_code", planCode)) > 0) {
            throw new ServiceException("排班计划编码已存在");
        }
        plan.setPlanCode(planCode);
        plan.setPlanName(StringUtils.hasText(dto.getPlanName()) ? dto.getPlanName() : plan.getPlanName());
        plan.setStartDate(dto.getStartDate());
        plan.setEndDate(dto.getEndDate());
        plan.setDeptId(dto.getDeptId());
        plan.setStatus(dto.getStatus() == null ? plan.getStatus() : dto.getStatus());
        plan.setRemark(dto.getRemark());
        updateById(plan);
        replaceDetails(id, dto.getDetails(), dto.getStartDate(), dto.getEndDate());
        return getPlan(id);
    }

    @Override
    @Transactional
    public void deletePlan(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("排班计划不存在");
        }
        detailMapper.delete(new QueryWrapper<ScheduleDetail>().eq("plan_id", id));
        removeById(id);
    }

    @Override
    public List<ScheduleSuggestionVO> generateSuggestions(ScheduleGenerateDTO dto) {
        LocalDate start = dto.getStartDate();
        LocalDate end = dto.getEndDate();
        List<HrWorkOrder> workOrders = loadWorkOrders(dto);
        if (workOrders.isEmpty()) {
            throw new ServiceException("没有可排班的工单");
        }
        if (start == null || end == null) {
            start = workOrders.stream().map(HrWorkOrder::getPlannedStartDate)
                    .filter(Objects::nonNull).min(LocalDate::compareTo).orElse(null);
            end = workOrders.stream().map(HrWorkOrder::getPlannedEndDate)
                    .filter(Objects::nonNull).max(LocalDate::compareTo).orElse(null);
        }
        if (start == null || end == null || start.isAfter(end)) {
            throw new ServiceException("请选择有效的排班日期范围");
        }

        List<Employee> employees = employeeMapper.selectList(new QueryWrapper<Employee>()
                .eq("status", 1)
                .eq(dto.getDeptId() != null, "dept_id", dto.getDeptId())
                .orderByAsc("id"));
        if (employees.isEmpty()) {
            throw new ServiceException("没有可用员工");
        }
        List<Shift> shifts = shiftMapper.selectList(new QueryWrapper<Shift>()
                .eq("status", 1).orderByAsc("id"));
        if (shifts.isEmpty()) {
            throw new ServiceException("没有可用班次");
        }

        Map<Long, BigDecimal> hoursPerProduct = standardHoursByProduct(workOrders);
        Set<String> busyDates = new HashSet<>();
        detailMapper.selectList(new QueryWrapper<ScheduleDetail>()
                        .ge("schedule_date", start)
                        .le("schedule_date", end))
                .forEach(detail -> busyDates.add(key(detail.getEmployeeId(), detail.getScheduleDate())));
        attendanceMapper.selectList(new QueryWrapper<Attendance>()
                        .ge("work_date", start)
                        .le("work_date", end)
                        .in("status", 4, 5))
                .forEach(row -> busyDates.add(key(row.getEmployeeId(), row.getWorkDate())));
        Set<Long> productIds = workOrders.stream().map(HrWorkOrder::getProductId)
                .filter(Objects::nonNull).collect(java.util.stream.Collectors.toSet());
        Map<Long, Item> productMap = productIds.isEmpty() ? new HashMap<>()
                : itemMapper.selectBatchIds(productIds).stream()
                .collect(java.util.stream.Collectors.toMap(Item::getId, item -> item));

        List<ScheduleSuggestionVO> suggestions = new ArrayList<>();
        int employeeIndex = 0;
        for (HrWorkOrder workOrder : workOrders) {
            if (workOrder.getStatus() != null && workOrder.getStatus() == 3) {
                continue;
            }
            LocalDate workStart = start;
            LocalDate workEnd = end;
            if (workOrder.getPlannedStartDate() != null && workOrder.getPlannedStartDate().isAfter(workStart)) {
                workStart = workOrder.getPlannedStartDate();
            }
            if (workOrder.getPlannedEndDate() != null && workOrder.getPlannedEndDate().isBefore(workEnd)) {
                workEnd = workOrder.getPlannedEndDate();
            }
            if (workStart.isAfter(workEnd)) {
                suggestions.add(conflictSuggestion(workOrder, "工单计划日期不在排班范围内"));
                continue;
            }
            BigDecimal quantity = workOrder.getQuantity() == null ? BigDecimal.ONE : workOrder.getQuantity();
            BigDecimal perUnit = hoursPerProduct.getOrDefault(workOrder.getProductId(), BigDecimal.ZERO);
            BigDecimal required = perUnit.multiply(quantity);
            if (required.compareTo(BigDecimal.ZERO) <= 0) {
                required = BigDecimal.valueOf(8);
            }
            BigDecimal remaining = required;
            Item product = productMap.get(workOrder.getProductId());
            String skillKeyword = product == null ? null : product.getItemName();
            List<Integer> candidateOrder = buildCandidateOrder(employees, skillKeyword,
                    workOrder.getOrderNo());
            LocalDate date = workStart;
            outer:
            while (!date.isAfter(workEnd) && suggestions.size() < 2000) {
                for (Shift shift : shifts) {
                    BigDecimal shiftHours = shiftHours(shift);
                    if (shiftHours.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                    int chosen = findAvailableOrdered(employees, candidateOrder, busyDates, date, employeeIndex);
                    if (chosen < 0) {
                        continue;
                    }
                    Employee employee = employees.get(chosen);
                    BigDecimal planned = shiftHours.min(remaining);
                    ScheduleSuggestionVO suggestion = new ScheduleSuggestionVO();
                    suggestion.setWorkOrderId(workOrder.getId());
                    suggestion.setWorkOrderNo(workOrder.getOrderNo());
                    suggestion.setEmployeeId(employee.getId());
                    suggestion.setEmployeeName(employee.getName());
                    suggestion.setShiftId(shift.getId());
                    suggestion.setShiftName(shift.getShiftName());
                    suggestion.setScheduleDate(date);
                    suggestion.setPlannedHours(planned.setScale(2, RoundingMode.HALF_UP));
                    suggestion.setConflict(false);
                    suggestion.setMatchNote(isSkillMatched(employee, skillKeyword,
                            workOrder.getOrderNo()) ? "技能匹配" : null);
                    suggestions.add(suggestion);
                    busyDates.add(key(employee.getId(), date));
                    remaining = remaining.subtract(planned);
                    employeeIndex = (chosen + 1) % employees.size();
                    if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                        break outer;
                    }
                }
                date = date.plusDays(1);
            }
            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                suggestions.add(conflictSuggestion(workOrder,
                        "剩余 " + remaining.setScale(2, RoundingMode.HALF_UP) + " 小时未能安排（人员或日期不足）"));
            }
        }
        return suggestions;
    }

    @Override
    @Transactional
    public SchedulePlanVO applySuggestions(ScheduleApplyDTO dto) {
        validatePlan(dto.getStartDate(), dto.getEndDate());
        if (dto.getDetails() == null || dto.getDetails().isEmpty()) {
            throw new ServiceException("没有选中的排班建议");
        }
        String planCode = StringUtils.hasText(dto.getPlanCode())
                ? dto.getPlanCode() : "PLAN" + System.currentTimeMillis();
        if (count(new QueryWrapper<SchedulePlan>().eq("plan_code", planCode)) > 0) {
            throw new ServiceException("排班计划编码已存在");
        }
        SchedulePlan plan = new SchedulePlan();
        plan.setRecordId(RecordIdGenerator.generate("schedule_plans", planCode));
        plan.setPlanCode(planCode);
        plan.setPlanName(StringUtils.hasText(dto.getPlanName())
                ? dto.getPlanName() : "智能排班-" + planCode);
        plan.setStartDate(dto.getStartDate());
        plan.setEndDate(dto.getEndDate());
        plan.setDeptId(dto.getDeptId());
        plan.setStatus(0);
        save(plan);
        replaceDetails(plan.getId(), dto.getDetails(), dto.getStartDate(), dto.getEndDate());
        return getPlan(plan.getId());
    }

    private List<HrWorkOrder> loadWorkOrders(ScheduleGenerateDTO dto) {
        QueryWrapper<HrWorkOrder> wrapper = new QueryWrapper<>();
        wrapper.in("status", 1, 2);
        if (dto.getDeptId() != null) {
            wrapper.eq("dept_id", dto.getDeptId());
        }
        if (dto.getWorkOrderIds() != null && !dto.getWorkOrderIds().isEmpty()) {
            wrapper.in("id", dto.getWorkOrderIds());
        }
        return workOrderMapper.selectList(wrapper.orderByAsc("planned_start_date", "id"));
    }

    private Map<Long, BigDecimal> standardHoursByProduct(List<HrWorkOrder> workOrders) {
        List<Long> productIds = workOrders.stream().map(HrWorkOrder::getProductId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, BigDecimal> map = new HashMap<>();
        if (productIds.isEmpty()) {
            return map;
        }
        List<ProcessRoute> routes = processRouteMapper.selectList(new QueryWrapper<ProcessRoute>()
                .in("item_id", productIds));
        for (ProcessRoute route : routes) {
            BigDecimal hours = route.getStandardHours() == null ? BigDecimal.ZERO : route.getStandardHours();
            map.merge(route.getItemId(), hours, BigDecimal::add);
        }
        return map;
    }

    private void replaceDetails(Long planId, List<ScheduleDetailDTO> details,
                                LocalDate start, LocalDate end) {
        detailMapper.delete(new QueryWrapper<ScheduleDetail>().eq("plan_id", planId));
        if (details == null || details.isEmpty()) {
            return;
        }
        Set<String> requestKeys = new HashSet<>();
        for (ScheduleDetailDTO dto : details) {
            Employee employee = employeeMapper.selectById(dto.getEmployeeId());
            if (employee == null || employee.getStatus() == null || employee.getStatus() != 1) {
                throw new ServiceException("员工不存在或已离职：" + dto.getEmployeeId());
            }
            Shift shift = shiftMapper.selectById(dto.getShiftId());
            if (shift == null || shift.getStatus() == null || shift.getStatus() != 1) {
                throw new ServiceException("班次不存在或已停用：" + dto.getShiftId());
            }
            if (dto.getScheduleDate().isBefore(start) || dto.getScheduleDate().isAfter(end)) {
                throw new ServiceException("排班日期超出计划范围：" + dto.getScheduleDate());
            }
            String requestKey = key(dto.getEmployeeId(), dto.getScheduleDate());
            if (!requestKeys.add(requestKey)) {
                throw new ServiceException("同一员工同一天不能重复排班：" + employee.getName() + " " + dto.getScheduleDate());
            }
            long conflict = detailMapper.selectCount(new QueryWrapper<ScheduleDetail>()
                    .eq("employee_id", dto.getEmployeeId())
                    .eq("schedule_date", dto.getScheduleDate()));
            if (conflict > 0) {
                throw new ServiceException("员工 " + employee.getName() + " 在 " + dto.getScheduleDate() + " 已有其他排班");
            }
            ScheduleDetail detail = new ScheduleDetail();
            detail.setPlanId(planId);
            detail.setEmployeeId(dto.getEmployeeId());
            detail.setShiftId(dto.getShiftId());
            detail.setWorkOrderId(dto.getWorkOrderId());
            detail.setScheduleDate(dto.getScheduleDate());
            detail.setPlannedHours(dto.getPlannedHours() == null
                    ? shiftHours(shift) : dto.getPlannedHours());
            detail.setStatus(1);
            detail.setRemark(dto.getRemark());
            detailMapper.insert(detail);
        }
    }

    private List<Integer> buildCandidateOrder(List<Employee> employees, String productName,
                                              String orderNo) {
        List<Integer> ordered = new ArrayList<>();
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < employees.size(); i++) {
            if (isSkillMatched(employees.get(i), productName, orderNo)) {
                ordered.add(i);
            } else {
                others.add(i);
            }
        }
        ordered.addAll(others);
        return ordered;
    }

    private boolean isSkillMatched(Employee employee, String productName, String orderNo) {
        String scope = employee.getWorkScope();
        if (!StringUtils.hasText(scope)) {
            return false;
        }
        String text = scope.toLowerCase();
        if (StringUtils.hasText(productName) && text.contains(productName.toLowerCase())) {
            return true;
        }
        if (StringUtils.hasText(orderNo) && text.contains(orderNo.toLowerCase())) {
            return true;
        }
        String[] productionKeywords = {"生产", "操作", "装配", "包装", "质检", "检验", "车间"};
        for (String keyword : productionKeywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private int findAvailableOrdered(List<Employee> employees, List<Integer> order,
                                     Set<String> busyDates, LocalDate date, int startIndex) {
        for (int offset = 0; offset < order.size(); offset++) {
            int index = order.get((startIndex + offset) % order.size());
            Employee employee = employees.get(index);
            if (!busyDates.contains(key(employee.getId(), date))) {
                return index;
            }
        }
        return -1;
    }

    private BigDecimal shiftHours(Shift shift) {
        long minutes = Duration.between(shift.getStartTime(), shift.getEndTime()).toMinutes();
        if (minutes <= 0) {
            minutes += 24 * 60;
        }
        int rest = shift.getRestMinutes() == null ? 0 : shift.getRestMinutes();
        minutes = Math.max(0, minutes - rest);
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private ScheduleSuggestionVO conflictSuggestion(HrWorkOrder workOrder, String reason) {
        ScheduleSuggestionVO vo = new ScheduleSuggestionVO();
        vo.setWorkOrderId(workOrder.getId());
        vo.setWorkOrderNo(workOrder.getOrderNo());
        vo.setConflict(true);
        vo.setConflictReason(reason);
        return vo;
    }

    private String key(Long employeeId, LocalDate date) {
        return employeeId + "|" + date;
    }

    private void validatePlan(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new ServiceException("排班开始/结束日期不能为空");
        }
        if (start.isAfter(end)) {
            throw new ServiceException("开始日期不能晚于结束日期");
        }
    }

    private Map<Long, String> deptNameMap(List<SchedulePlan> plans) {
        List<Long> ids = plans.stream().map(SchedulePlan::getDeptId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, String> map = new HashMap<>();
        if (!ids.isEmpty()) {
            deptMapper.selectBatchIds(ids).forEach(dept -> map.put(dept.getId(), dept.getDeptName()));
        }
        return map;
    }

    private String deptName(Long deptId) {
        if (deptId == null) {
            return null;
        }
        SysDept dept = deptMapper.selectById(deptId);
        return dept == null ? null : dept.getDeptName();
    }

    private List<ScheduleDetailVO> loadDetailVOs(Long planId) {
        List<ScheduleDetail> details = detailMapper.selectList(new QueryWrapper<ScheduleDetail>()
                .eq("plan_id", planId).orderByAsc("schedule_date", "id"));
        List<Long> employeeIds = details.stream().map(ScheduleDetail::getEmployeeId)
                .filter(Objects::nonNull).distinct().toList();
        List<Long> shiftIds = details.stream().map(ScheduleDetail::getShiftId)
                .filter(Objects::nonNull).distinct().toList();
        List<Long> workOrderIds = details.stream().map(ScheduleDetail::getWorkOrderId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, Employee> employees = new HashMap<>();
        Map<Long, Shift> shifts = new HashMap<>();
        Map<Long, HrWorkOrder> workOrders = new HashMap<>();
        if (!employeeIds.isEmpty()) {
            employeeMapper.selectBatchIds(employeeIds).forEach(e -> employees.put(e.getId(), e));
        }
        if (!shiftIds.isEmpty()) {
            shiftMapper.selectBatchIds(shiftIds).forEach(s -> shifts.put(s.getId(), s));
        }
        if (!workOrderIds.isEmpty()) {
            workOrderMapper.selectBatchIds(workOrderIds).forEach(w -> workOrders.put(w.getId(), w));
        }
        return details.stream().map(detail -> {
            ScheduleDetailVO vo = new ScheduleDetailVO();
            vo.setId(detail.getId());
            vo.setPlanId(detail.getPlanId());
            vo.setEmployeeId(detail.getEmployeeId());
            Employee employee = employees.get(detail.getEmployeeId());
            if (employee != null) {
                vo.setEmployeeNo(employee.getEmployeeNo());
                vo.setEmployeeName(employee.getName());
            }
            vo.setShiftId(detail.getShiftId());
            Shift shift = shifts.get(detail.getShiftId());
            if (shift != null) {
                vo.setShiftName(shift.getShiftName());
            }
            vo.setWorkOrderId(detail.getWorkOrderId());
            HrWorkOrder workOrder = workOrders.get(detail.getWorkOrderId());
            if (workOrder != null) {
                vo.setWorkOrderNo(workOrder.getOrderNo());
            }
            vo.setScheduleDate(detail.getScheduleDate());
            vo.setPlannedHours(detail.getPlannedHours());
            vo.setStatus(detail.getStatus());
            vo.setRemark(detail.getRemark());
            return vo;
        }).toList();
    }

    private SchedulePlanVO toVO(SchedulePlan plan, String deptName) {
        SchedulePlanVO vo = new SchedulePlanVO();
        vo.setId(plan.getId());
        vo.setRecordId(plan.getRecordId());
        vo.setPlanCode(plan.getPlanCode());
        vo.setPlanName(plan.getPlanName());
        vo.setStartDate(plan.getStartDate());
        vo.setEndDate(plan.getEndDate());
        vo.setDeptId(plan.getDeptId());
        vo.setDeptName(deptName);
        vo.setStatus(plan.getStatus());
        vo.setRemark(plan.getRemark());
        vo.setDetailCount(detailMapper.selectCount(new QueryWrapper<ScheduleDetail>()
                .eq("plan_id", plan.getId())));
        return vo;
    }
}
