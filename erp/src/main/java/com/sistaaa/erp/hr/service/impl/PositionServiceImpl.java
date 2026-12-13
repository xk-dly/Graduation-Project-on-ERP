package com.sistaaa.erp.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.PositionDTO;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.entity.Position;
import com.sistaaa.erp.hr.mapper.EmployeeMapper;
import com.sistaaa.erp.hr.mapper.PositionMapper;
import com.sistaaa.erp.hr.service.PositionService;
import com.sistaaa.erp.hr.vo.PositionVO;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.mapper.SysDeptMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class PositionServiceImpl extends ServiceImpl<PositionMapper, Position> implements PositionService {

    private final SysDeptMapper deptMapper;
    private final EmployeeMapper employeeMapper;

    public PositionServiceImpl(SysDeptMapper deptMapper, EmployeeMapper employeeMapper) {
        this.deptMapper = deptMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public PageResult<PositionVO> pagePositions(HrQueryDTO query) {
        QueryWrapper<Position> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("position_code", keyword).or().like("position_name", keyword));
        }
        if (query.getDeptId() != null) {
            wrapper.eq("dept_id", query.getDeptId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByAsc("id");
        Page<Position> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, String> deptNames = new HashMap<>();
        List<Long> deptIds = result.getRecords().stream()
                .map(Position::getDeptId).filter(Objects::nonNull).distinct().toList();
        if (!deptIds.isEmpty()) {
            deptMapper.selectBatchIds(deptIds)
                    .forEach(dept -> deptNames.put(dept.getId(), dept.getDeptName()));
        }
        List<PositionVO> list = result.getRecords().stream()
                .map(position -> toVO(position, deptNames.get(position.getDeptId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public PositionVO createPosition(PositionDTO dto) {
        if (count(new QueryWrapper<Position>().eq("position_code", dto.getPositionCode())) > 0) {
            throw new ServiceException("职位编码已存在");
        }
        checkDept(dto.getDeptId());
        Position position = new Position();
        position.setRecordId(RecordIdGenerator.generate("positions", dto.getPositionCode()));
        apply(position, dto);
        save(position);
        return toVO(position, deptName(position.getDeptId()));
    }

    @Override
    @Transactional
    public PositionVO updatePosition(Long id, PositionDTO dto) {
        Position position = getById(id);
        if (position == null) {
            throw new ServiceException("职位不存在");
        }
        if (!position.getPositionCode().equals(dto.getPositionCode())
                && count(new QueryWrapper<Position>().eq("position_code", dto.getPositionCode())) > 0) {
            throw new ServiceException("职位编码已存在");
        }
        checkDept(dto.getDeptId());
        apply(position, dto);
        updateById(position);
        return toVO(position, deptName(position.getDeptId()));
    }

    @Override
    @Transactional
    public void deletePosition(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("职位不存在");
        }
        if (employeeMapper.selectCount(new QueryWrapper<Employee>().eq("position_id", id)) > 0) {
            throw new ServiceException("职位下还有员工，不能删除");
        }
        removeById(id);
    }

    private void checkDept(Long deptId) {
        if (deptId != null && deptMapper.selectById(deptId) == null) {
            throw new ServiceException("部门不存在");
        }
    }

    private String deptName(Long deptId) {
        if (deptId == null) {
            return null;
        }
        SysDept dept = deptMapper.selectById(deptId);
        return dept == null ? null : dept.getDeptName();
    }

    private void apply(Position position, PositionDTO dto) {
        position.setPositionCode(dto.getPositionCode());
        position.setPositionName(dto.getPositionName());
        position.setPositionLevel(dto.getPositionLevel());
        position.setBaseHourRate(dto.getBaseHourRate() == null ? BigDecimal.ZERO : dto.getBaseHourRate());
        position.setWorkScope(dto.getWorkScope());
        position.setDeptId(dto.getDeptId());
        position.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        position.setRemark(dto.getRemark());
    }

    private PositionVO toVO(Position position, String deptName) {
        PositionVO vo = new PositionVO();
        vo.setId(position.getId());
        vo.setRecordId(position.getRecordId());
        vo.setPositionCode(position.getPositionCode());
        vo.setPositionName(position.getPositionName());
        vo.setPositionLevel(position.getPositionLevel());
        vo.setBaseHourRate(position.getBaseHourRate());
        vo.setWorkScope(position.getWorkScope());
        vo.setDeptId(position.getDeptId());
        vo.setDeptName(deptName);
        vo.setStatus(position.getStatus());
        vo.setRemark(position.getRemark());
        return vo;
    }
}
