package com.sistaaa.erp.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.dto.EmployeeDTO;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.entity.Attendance;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.entity.Salary;
import com.sistaaa.erp.hr.entity.ScheduleDetail;
import com.sistaaa.erp.hr.entity.TeamMember;
import com.sistaaa.erp.hr.mapper.AttendanceMapper;
import com.sistaaa.erp.hr.mapper.EmployeeMapper;
import com.sistaaa.erp.hr.mapper.HrSalaryMapper;
import com.sistaaa.erp.hr.mapper.ScheduleDetailMapper;
import com.sistaaa.erp.hr.mapper.TeamMemberMapper;
import com.sistaaa.erp.hr.service.EmployeeService;
import com.sistaaa.erp.hr.vo.EmployeeVO;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.mapper.SysDeptMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    private final SysDeptMapper deptMapper;
    private final com.sistaaa.erp.hr.mapper.PositionMapper positionMapper;
    private final TeamMemberMapper teamMemberMapper;
    private final ScheduleDetailMapper scheduleDetailMapper;
    private final AttendanceMapper attendanceMapper;
    private final HrSalaryMapper salaryMapper;

    public EmployeeServiceImpl(SysDeptMapper deptMapper,
                               com.sistaaa.erp.hr.mapper.PositionMapper positionMapper,
                               TeamMemberMapper teamMemberMapper,
                               ScheduleDetailMapper scheduleDetailMapper,
                               AttendanceMapper attendanceMapper,
                               HrSalaryMapper salaryMapper) {
        this.deptMapper = deptMapper;
        this.positionMapper = positionMapper;
        this.teamMemberMapper = teamMemberMapper;
        this.scheduleDetailMapper = scheduleDetailMapper;
        this.attendanceMapper = attendanceMapper;
        this.salaryMapper = salaryMapper;
    }

    @Override
    public PageResult<EmployeeVO> pageEmployees(HrQueryDTO query) {
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("employee_no", keyword)
                    .or().like("name", keyword)
                    .or().like("phone", keyword));
        }
        if (query.getDeptId() != null) {
            wrapper.eq("dept_id", query.getDeptId());
        }
        if (query.getPositionId() != null) {
            wrapper.eq("position_id", query.getPositionId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByAsc("id");
        Page<Employee> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, String> deptNames = new HashMap<>();
        List<Long> deptIds = result.getRecords().stream()
                .map(Employee::getDeptId).filter(Objects::nonNull).distinct().toList();
        if (!deptIds.isEmpty()) {
            deptMapper.selectBatchIds(deptIds)
                    .forEach(dept -> deptNames.put(dept.getId(), dept.getDeptName()));
        }
        Map<Long, String> positionNames = new HashMap<>();
        List<Long> positionIds = result.getRecords().stream()
                .map(Employee::getPositionId).filter(Objects::nonNull).distinct().toList();
        if (!positionIds.isEmpty()) {
            positionMapper.selectBatchIds(positionIds)
                    .forEach(position -> positionNames.put(position.getId(), position.getPositionName()));
        }
        List<EmployeeVO> list = result.getRecords().stream()
                .map(employee -> toVO(employee, deptNames.get(employee.getDeptId()),
                        positionNames.get(employee.getPositionId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public EmployeeVO createEmployee(EmployeeDTO dto) {
        if (count(new QueryWrapper<Employee>().eq("employee_no", dto.getEmployeeNo())) > 0) {
            throw new ServiceException("员工编号已存在");
        }
        checkReferences(dto);
        Employee employee = new Employee();
        employee.setRecordId(RecordIdGenerator.generate("employees", dto.getEmployeeNo()));
        apply(employee, dto);
        save(employee);
        return toVO(employee, deptName(employee.getDeptId()), positionName(employee.getPositionId()));
    }

    @Override
    @Transactional
    public EmployeeVO updateEmployee(Long id, EmployeeDTO dto) {
        Employee employee = getById(id);
        if (employee == null) {
            throw new ServiceException("员工不存在");
        }
        if (!employee.getEmployeeNo().equals(dto.getEmployeeNo())
                && count(new QueryWrapper<Employee>().eq("employee_no", dto.getEmployeeNo())) > 0) {
            throw new ServiceException("员工编号已存在");
        }
        checkReferences(dto);
        apply(employee, dto);
        updateById(employee);
        return toVO(employee, deptName(employee.getDeptId()), positionName(employee.getPositionId()));
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("员工不存在");
        }
        if (teamMemberMapper.selectCount(new QueryWrapper<TeamMember>().eq("employee_id", id)) > 0
                || scheduleDetailMapper.selectCount(new QueryWrapper<ScheduleDetail>().eq("employee_id", id)) > 0
                || attendanceMapper.selectCount(new QueryWrapper<Attendance>().eq("employee_id", id)) > 0
                || salaryMapper.selectCount(new QueryWrapper<Salary>().eq("employee_id", id)) > 0) {
            throw new ServiceException("员工存在班组/排班/考勤/工资记录，不能删除");
        }
        removeById(id);
    }

    private void checkReferences(EmployeeDTO dto) {
        if (dto.getDeptId() != null && deptMapper.selectById(dto.getDeptId()) == null) {
            throw new ServiceException("部门不存在");
        }
        if (dto.getPositionId() != null && positionMapper.selectById(dto.getPositionId()) == null) {
            throw new ServiceException("职位不存在");
        }
    }

    private String deptName(Long deptId) {
        if (deptId == null) {
            return null;
        }
        SysDept dept = deptMapper.selectById(deptId);
        return dept == null ? null : dept.getDeptName();
    }

    private String positionName(Long positionId) {
        if (positionId == null) {
            return null;
        }
        var position = positionMapper.selectById(positionId);
        return position == null ? null : position.getPositionName();
    }

    private void apply(Employee employee, EmployeeDTO dto) {
        employee.setEmployeeNo(dto.getEmployeeNo());
        employee.setName(dto.getName());
        employee.setGender(dto.getGender() == null ? 1 : dto.getGender());
        employee.setIdCard(dto.getIdCard());
        employee.setBirthDate(dto.getBirthDate());
        employee.setPhone(dto.getPhone());
        employee.setEmail(dto.getEmail());
        employee.setDeptId(dto.getDeptId());
        employee.setPositionId(dto.getPositionId());
        employee.setHireDate(dto.getHireDate());
        employee.setLeaveDate(dto.getLeaveDate());
        employee.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        employee.setWorkScope(dto.getWorkScope());
        employee.setRemark(dto.getRemark());
    }

    private EmployeeVO toVO(Employee employee, String deptName, String positionName) {
        EmployeeVO vo = new EmployeeVO();
        vo.setId(employee.getId());
        vo.setRecordId(employee.getRecordId());
        vo.setEmployeeNo(employee.getEmployeeNo());
        vo.setName(employee.getName());
        vo.setGender(employee.getGender());
        vo.setIdCard(employee.getIdCard());
        vo.setBirthDate(employee.getBirthDate());
        vo.setPhone(employee.getPhone());
        vo.setEmail(employee.getEmail());
        vo.setDeptId(employee.getDeptId());
        vo.setDeptName(deptName);
        vo.setPositionId(employee.getPositionId());
        vo.setPositionName(positionName);
        vo.setHireDate(employee.getHireDate());
        vo.setLeaveDate(employee.getLeaveDate());
        vo.setStatus(employee.getStatus());
        vo.setWorkScope(employee.getWorkScope());
        vo.setRemark(employee.getRemark());
        return vo;
    }
}
