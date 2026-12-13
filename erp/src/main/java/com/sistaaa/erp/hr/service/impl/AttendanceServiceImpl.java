package com.sistaaa.erp.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.dto.AttendanceDTO;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.entity.Attendance;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.mapper.AttendanceMapper;
import com.sistaaa.erp.hr.mapper.EmployeeMapper;
import com.sistaaa.erp.hr.service.AttendanceService;
import com.sistaaa.erp.hr.vo.AttendanceVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class AttendanceServiceImpl extends ServiceImpl<AttendanceMapper, Attendance> implements AttendanceService {

    private final EmployeeMapper employeeMapper;

    public AttendanceServiceImpl(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    @Override
    public PageResult<AttendanceVO> pageAttendance(HrQueryDTO query) {
        QueryWrapper<Attendance> wrapper = new QueryWrapper<>();
        if (query.getEmployeeId() != null) {
            wrapper.eq("employee_id", query.getEmployeeId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("work_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("work_date", query.getEndDate());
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
        wrapper.orderByDesc("work_date", "id");
        Page<Attendance> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, Employee> employeeMap = loadEmployees(result.getRecords());
        List<AttendanceVO> list = result.getRecords().stream()
                .map(attendance -> toVO(attendance, employeeMap.get(attendance.getEmployeeId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public AttendanceVO createAttendance(AttendanceDTO dto) {
        Employee employee = checkEmployee(dto.getEmployeeId());
        checkUnique(null, dto);
        Attendance attendance = new Attendance();
        attendance.setRecordId(RecordIdGenerator.generate("employee_attendance",
                dto.getEmployeeId() + "-" + dto.getWorkDate()));
        apply(attendance, dto);
        save(attendance);
        return toVO(attendance, employee);
    }

    @Override
    @Transactional
    public AttendanceVO updateAttendance(Long id, AttendanceDTO dto) {
        Attendance attendance = getById(id);
        if (attendance == null) {
            throw new ServiceException("考勤记录不存在");
        }
        Employee employee = checkEmployee(dto.getEmployeeId());
        checkUnique(id, dto);
        apply(attendance, dto);
        updateById(attendance);
        return toVO(attendance, employee);
    }

    @Override
    @Transactional
    public void deleteAttendance(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("考勤记录不存在");
        }
        removeById(id);
    }

    private Employee checkEmployee(Long employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            throw new ServiceException("员工不存在");
        }
        return employee;
    }

    private void checkUnique(Long id, AttendanceDTO dto) {
        QueryWrapper<Attendance> wrapper = new QueryWrapper<Attendance>()
                .eq("employee_id", dto.getEmployeeId())
                .eq("work_date", dto.getWorkDate());
        if (id != null) {
            wrapper.ne("id", id);
        }
        if (count(wrapper) > 0) {
            throw new ServiceException("该员工当天已有考勤记录");
        }
    }

    private void apply(Attendance attendance, AttendanceDTO dto) {
        attendance.setEmployeeId(dto.getEmployeeId());
        attendance.setScheduleId(dto.getScheduleId());
        attendance.setWorkDate(dto.getWorkDate());
        attendance.setCheckInTime(dto.getCheckInTime());
        attendance.setCheckOutTime(dto.getCheckOutTime());
        BigDecimal actual = dto.getActualHours();
        if (actual == null && dto.getCheckInTime() != null && dto.getCheckOutTime() != null) {
            long minutes = Duration.between(dto.getCheckInTime(), dto.getCheckOutTime()).toMinutes();
            actual = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        }
        attendance.setActualHours(actual == null ? BigDecimal.ZERO : actual);
        attendance.setOvertimeHours(dto.getOvertimeHours() == null ? BigDecimal.ZERO : dto.getOvertimeHours());
        attendance.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        attendance.setRemark(dto.getRemark());
    }

    private Map<Long, Employee> loadEmployees(List<Attendance> records) {
        List<Long> ids = records.stream().map(Attendance::getEmployeeId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, Employee> map = new HashMap<>();
        if (!ids.isEmpty()) {
            employeeMapper.selectBatchIds(ids).forEach(employee -> map.put(employee.getId(), employee));
        }
        return map;
    }

    private AttendanceVO toVO(Attendance attendance, Employee employee) {
        AttendanceVO vo = new AttendanceVO();
        vo.setId(attendance.getId());
        vo.setRecordId(attendance.getRecordId());
        vo.setEmployeeId(attendance.getEmployeeId());
        if (employee != null) {
            vo.setEmployeeNo(employee.getEmployeeNo());
            vo.setEmployeeName(employee.getName());
        }
        vo.setScheduleId(attendance.getScheduleId());
        vo.setWorkDate(attendance.getWorkDate());
        vo.setCheckInTime(attendance.getCheckInTime());
        vo.setCheckOutTime(attendance.getCheckOutTime());
        vo.setActualHours(attendance.getActualHours());
        vo.setOvertimeHours(attendance.getOvertimeHours());
        vo.setStatus(attendance.getStatus());
        vo.setRemark(attendance.getRemark());
        return vo;
    }
}
