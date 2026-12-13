package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.WorkCenterDTO;
import com.sistaaa.erp.masterdata.entity.Process;
import com.sistaaa.erp.masterdata.entity.ProcessRoute;
import com.sistaaa.erp.masterdata.entity.WorkCenter;
import com.sistaaa.erp.masterdata.mapper.ProcessMapper;
import com.sistaaa.erp.masterdata.mapper.ProcessRouteMapper;
import com.sistaaa.erp.masterdata.mapper.WorkCenterMapper;
import com.sistaaa.erp.masterdata.service.WorkCenterService;
import com.sistaaa.erp.masterdata.vo.WorkCenterVO;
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
public class WorkCenterServiceImpl extends ServiceImpl<WorkCenterMapper, WorkCenter>
        implements WorkCenterService {

    private final SysDeptMapper deptMapper;
    private final ProcessMapper processMapper;
    private final ProcessRouteMapper processRouteMapper;

    public WorkCenterServiceImpl(SysDeptMapper deptMapper,
                                 ProcessMapper processMapper,
                                 ProcessRouteMapper processRouteMapper) {
        this.deptMapper = deptMapper;
        this.processMapper = processMapper;
        this.processRouteMapper = processRouteMapper;
    }

    @Override
    public PageResult<WorkCenterVO> pageCenters(PageQueryDTO query) {
        QueryWrapper<WorkCenter> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("center_code", keyword).or().like("center_name", keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByAsc("id");
        Page<WorkCenter> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, String> deptNames = new HashMap<>();
        List<Long> deptIds = result.getRecords().stream()
                .map(WorkCenter::getDeptId).filter(Objects::nonNull).distinct().toList();
        if (!deptIds.isEmpty()) {
            deptMapper.selectBatchIds(deptIds)
                    .forEach(dept -> deptNames.put(dept.getId(), dept.getDeptName()));
        }
        List<WorkCenterVO> list = result.getRecords().stream()
                .map(center -> toVO(center, deptNames.get(center.getDeptId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public WorkCenterVO createCenter(WorkCenterDTO dto) {
        if (count(new QueryWrapper<WorkCenter>().eq("center_code", dto.getCenterCode())) > 0) {
            throw new ServiceException("工作中心编码已存在");
        }
        checkDept(dto.getDeptId());
        WorkCenter center = new WorkCenter();
        center.setRecordId(RecordIdGenerator.generate("work_centers", dto.getCenterCode()));
        apply(center, dto);
        save(center);
        return toVO(center, deptName(center.getDeptId()));
    }

    @Override
    @Transactional
    public WorkCenterVO updateCenter(Long id, WorkCenterDTO dto) {
        WorkCenter center = getById(id);
        if (center == null) {
            throw new ServiceException("工作中心不存在");
        }
        if (!center.getCenterCode().equals(dto.getCenterCode())
                && count(new QueryWrapper<WorkCenter>().eq("center_code", dto.getCenterCode())) > 0) {
            throw new ServiceException("工作中心编码已存在");
        }
        checkDept(dto.getDeptId());
        apply(center, dto);
        updateById(center);
        return toVO(center, deptName(center.getDeptId()));
    }

    @Override
    @Transactional
    public void deleteCenter(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("工作中心不存在");
        }
        if (processMapper.selectCount(new QueryWrapper<Process>().eq("work_center_id", id)) > 0
                || processRouteMapper.selectCount(new QueryWrapper<ProcessRoute>().eq("work_center_id", id)) > 0) {
            throw new ServiceException("工作中心已被工序或工艺路线引用，不能删除");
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

    private void apply(WorkCenter center, WorkCenterDTO dto) {
        center.setCenterCode(dto.getCenterCode());
        center.setCenterName(dto.getCenterName());
        center.setDeptId(dto.getDeptId());
        center.setCenterType(dto.getCenterType() == null ? 1 : dto.getCenterType());
        center.setCapacityPerDay(dto.getCapacityPerDay() == null ? BigDecimal.ZERO : dto.getCapacityPerDay());
        center.setMachineHourRate(dto.getMachineHourRate() == null ? BigDecimal.ZERO : dto.getMachineHourRate());
        center.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        center.setRemark(dto.getRemark());
    }

    private WorkCenterVO toVO(WorkCenter center, String deptName) {
        WorkCenterVO vo = new WorkCenterVO();
        vo.setId(center.getId());
        vo.setRecordId(center.getRecordId());
        vo.setCenterCode(center.getCenterCode());
        vo.setCenterName(center.getCenterName());
        vo.setDeptId(center.getDeptId());
        vo.setDeptName(deptName);
        vo.setCenterType(center.getCenterType());
        vo.setCapacityPerDay(center.getCapacityPerDay());
        vo.setMachineHourRate(center.getMachineHourRate());
        vo.setStatus(center.getStatus());
        vo.setRemark(center.getRemark());
        return vo;
    }
}
