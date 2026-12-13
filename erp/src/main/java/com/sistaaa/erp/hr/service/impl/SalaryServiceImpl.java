package com.sistaaa.erp.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.SalaryDTO;
import com.sistaaa.erp.hr.entity.Attendance;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.entity.Position;
import com.sistaaa.erp.hr.entity.Salary;
import com.sistaaa.erp.hr.mapper.AttendanceMapper;
import com.sistaaa.erp.hr.mapper.EmployeeMapper;
import com.sistaaa.erp.hr.mapper.HrSalaryMapper;
import com.sistaaa.erp.hr.service.PositionService;
import com.sistaaa.erp.hr.service.SalaryService;
import com.sistaaa.erp.hr.vo.SalaryVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service("hrSalaryServiceImpl")
public class SalaryServiceImpl extends ServiceImpl<HrSalaryMapper, Salary> implements SalaryService {

    private final EmployeeMapper employeeMapper;
    private final AttendanceMapper attendanceMapper;
    private final PositionService positionService;

    public SalaryServiceImpl(EmployeeMapper employeeMapper,
                             AttendanceMapper attendanceMapper,
                             PositionService positionService) {
        this.employeeMapper = employeeMapper;
        this.attendanceMapper = attendanceMapper;
        this.positionService = positionService;
    }

    @Override
    public PageResult<SalaryVO> pageSalaries(HrQueryDTO query) {
        QueryWrapper<Salary> wrapper = new QueryWrapper<>();
        if (query.getEmployeeId() != null) {
            wrapper.eq("employee_id", query.getEmployeeId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("salary_month", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("salary_month", query.getEndDate());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            List<Long> employeeIds = employeeMapper.selectList(new QueryWrapper<Employee>()
                            .like("employee_no", query.getKeyword()).or().like("name", query.getKeyword()))
                    .stream().map(Employee::getId).toList();
            if (employeeIds.isEmpty()) {
                wrapper.apply("1 = 0");
            } else {
                wrapper.in("employee_id", employeeIds);
            }
        }
        wrapper.orderByDesc("salary_month", "id");
        Page<Salary> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, Employee> employeeMap = loadEmployees(result.getRecords());
        List<SalaryVO> list = result.getRecords().stream()
                .map(salary -> toVO(salary, employeeMap.get(salary.getEmployeeId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public SalaryVO createSalary(SalaryDTO dto) {
        Employee employee = checkEmployee(dto.getEmployeeId());
        checkUnique(null, dto);
        Salary salary = new Salary();
        salary.setRecordId(RecordIdGenerator.generate("salary",
                dto.getEmployeeId() + "-" + dto.getSalaryMonth()));
        apply(salary, dto);
        save(salary);
        return toVO(salary, employee);
    }

    @Override
    @Transactional
    public SalaryVO updateSalary(Long id, SalaryDTO dto) {
        Salary salary = getById(id);
        if (salary == null) {
            throw new ServiceException("工资记录不存在");
        }
        Employee employee = checkEmployee(dto.getEmployeeId());
        checkUnique(id, dto);
        apply(salary, dto);
        updateById(salary);
        return toVO(salary, employee);
    }

    @Override
    @Transactional
    public void deleteSalary(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("工资记录不存在");
        }
        removeById(id);
    }

    @Override
    @Transactional
    public int generateMonth(String month) {
        YearMonth yearMonth;
        try {
            yearMonth = YearMonth.parse(month);
        } catch (Exception e) {
            throw new ServiceException("月份格式应为 yyyy-MM");
        }
        LocalDate first = yearMonth.atDay(1);
        LocalDate last = yearMonth.atEndOfMonth();
        List<Employee> employees = employeeMapper.selectList(new QueryWrapper<Employee>()
                .eq("status", 1));
        if (employees.isEmpty()) {
            return 0;
        }
        List<Attendance> attendances = attendanceMapper.selectList(new QueryWrapper<Attendance>()
                .ge("work_date", first)
                .le("work_date", last));
        Map<Long, BigDecimal[]> hours = new HashMap<>();
        for (Attendance attendance : attendances) {
            BigDecimal[] values = hours.computeIfAbsent(attendance.getEmployeeId(),
                    key -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            values[0] = values[0].add(nz(attendance.getActualHours()));
            values[1] = values[1].add(nz(attendance.getOvertimeHours()));
        }
        int created = 0;
        for (Employee employee : employees) {
            if (count(new QueryWrapper<Salary>()
                    .eq("employee_id", employee.getId())
                    .eq("salary_month", first)) > 0) {
                continue;
            }
            Position position = employee.getPositionId() == null ? null
                    : positionService.getById(employee.getPositionId());
            BigDecimal hourRate = position == null || position.getBaseHourRate() == null
                    ? BigDecimal.ZERO : position.getBaseHourRate();
            BigDecimal[] employeeHours = hours.getOrDefault(employee.getId(),
                    new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            BigDecimal baseSalary = hourRate.multiply(BigDecimal.valueOf(176))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal overtimeAmount = employeeHours[1].multiply(hourRate)
                    .multiply(new BigDecimal("1.5")).setScale(2, RoundingMode.HALF_UP);
            Salary salary = new Salary();
            salary.setRecordId(RecordIdGenerator.generate("salary",
                    employee.getId() + "-" + first));
            salary.setEmployeeId(employee.getId());
            salary.setSalaryMonth(first);
            salary.setBaseSalary(baseSalary);
            salary.setWorkHours(employeeHours[0]);
            salary.setHourRate(hourRate);
            salary.setPieceAmount(BigDecimal.ZERO);
            salary.setOvertimeAmount(overtimeAmount);
            salary.setBonus(BigDecimal.ZERO);
            salary.setDeduction(BigDecimal.ZERO);
            salary.setTax(BigDecimal.ZERO);
            salary.setActualAmount(baseSalary.add(overtimeAmount));
            salary.setStatus(0);
            salary.setRemark("按月批量生成（含考勤工时汇总）");
            save(salary);
            created++;
        }
        return created;
    }

    private Employee checkEmployee(Long employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            throw new ServiceException("员工不存在");
        }
        return employee;
    }

    private void checkUnique(Long id, SalaryDTO dto) {
        QueryWrapper<Salary> wrapper = new QueryWrapper<Salary>()
                .eq("employee_id", dto.getEmployeeId())
                .eq("salary_month", dto.getSalaryMonth());
        if (id != null) {
            wrapper.ne("id", id);
        }
        if (count(wrapper) > 0) {
            throw new ServiceException("该员工当月已有工资记录");
        }
    }

    private void apply(Salary salary, SalaryDTO dto) {
        salary.setEmployeeId(dto.getEmployeeId());
        salary.setSalaryMonth(dto.getSalaryMonth());
        BigDecimal base = nz(dto.getBaseSalary());
        BigDecimal piece = nz(dto.getPieceAmount());
        BigDecimal overtime = nz(dto.getOvertimeAmount());
        BigDecimal bonus = nz(dto.getBonus());
        BigDecimal deduction = nz(dto.getDeduction());
        BigDecimal tax = nz(dto.getTax());
        salary.setBaseSalary(base);
        salary.setWorkHours(nz(dto.getWorkHours()));
        salary.setHourRate(nz(dto.getHourRate()));
        salary.setPieceAmount(piece);
        salary.setOvertimeAmount(overtime);
        salary.setBonus(bonus);
        salary.setDeduction(deduction);
        salary.setTax(tax);
        BigDecimal actual = dto.getActualAmount();
        if (actual == null) {
            actual = base.add(piece).add(overtime).add(bonus).subtract(deduction).subtract(tax);
        }
        salary.setActualAmount(actual);
        salary.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        salary.setRemark(dto.getRemark());
    }

    private BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Map<Long, Employee> loadEmployees(List<Salary> records) {
        List<Long> ids = records.stream().map(Salary::getEmployeeId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, Employee> map = new HashMap<>();
        if (!ids.isEmpty()) {
            employeeMapper.selectBatchIds(ids).forEach(employee -> map.put(employee.getId(), employee));
        }
        return map;
    }

    private SalaryVO toVO(Salary salary, Employee employee) {
        SalaryVO vo = new SalaryVO();
        vo.setId(salary.getId());
        vo.setRecordId(salary.getRecordId());
        vo.setEmployeeId(salary.getEmployeeId());
        if (employee != null) {
            vo.setEmployeeNo(employee.getEmployeeNo());
            vo.setEmployeeName(employee.getName());
        }
        vo.setSalaryMonth(salary.getSalaryMonth());
        vo.setBaseSalary(salary.getBaseSalary());
        vo.setWorkHours(salary.getWorkHours());
        vo.setHourRate(salary.getHourRate());
        vo.setPieceAmount(salary.getPieceAmount());
        vo.setOvertimeAmount(salary.getOvertimeAmount());
        vo.setBonus(salary.getBonus());
        vo.setDeduction(salary.getDeduction());
        vo.setTax(salary.getTax());
        vo.setActualAmount(salary.getActualAmount());
        vo.setStatus(salary.getStatus());
        vo.setRemark(salary.getRemark());
        return vo;
    }
}
