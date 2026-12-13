package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.ProcessDTO;
import com.sistaaa.erp.masterdata.entity.BomItem;
import com.sistaaa.erp.masterdata.entity.Process;
import com.sistaaa.erp.masterdata.entity.ProcessRoute;
import com.sistaaa.erp.masterdata.entity.WorkCenter;
import com.sistaaa.erp.masterdata.mapper.BomItemMapper;
import com.sistaaa.erp.masterdata.mapper.ProcessMapper;
import com.sistaaa.erp.masterdata.mapper.ProcessRouteMapper;
import com.sistaaa.erp.masterdata.mapper.WorkCenterMapper;
import com.sistaaa.erp.masterdata.service.ProcessService;
import com.sistaaa.erp.masterdata.vo.ProcessVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProcessServiceImpl extends ServiceImpl<ProcessMapper, Process> implements ProcessService {

    private final WorkCenterMapper workCenterMapper;
    private final ProcessRouteMapper processRouteMapper;
    private final BomItemMapper bomItemMapper;

    public ProcessServiceImpl(WorkCenterMapper workCenterMapper,
                              ProcessRouteMapper processRouteMapper,
                              BomItemMapper bomItemMapper) {
        this.workCenterMapper = workCenterMapper;
        this.processRouteMapper = processRouteMapper;
        this.bomItemMapper = bomItemMapper;
    }

    @Override
    public PageResult<ProcessVO> pageProcesses(PageQueryDTO query) {
        QueryWrapper<Process> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("process_code", keyword).or().like("process_name", keyword));
        }
        if (query.getWorkCenterId() != null) {
            wrapper.eq("work_center_id", query.getWorkCenterId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByAsc("id");
        Page<Process> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, String> centerNames = new HashMap<>();
        List<Long> centerIds = result.getRecords().stream()
                .map(Process::getWorkCenterId).filter(java.util.Objects::nonNull).distinct().toList();
        if (!centerIds.isEmpty()) {
            workCenterMapper.selectBatchIds(centerIds)
                    .forEach(center -> centerNames.put(center.getId(), center.getCenterName()));
        }
        List<ProcessVO> list = result.getRecords().stream()
                .map(process -> toVO(process, centerNames.get(process.getWorkCenterId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public ProcessVO getProcess(Long id) {
        Process process = getById(id);
        if (process == null) {
            throw new ServiceException("工序不存在");
        }
        return toVO(process, workCenterName(process.getWorkCenterId()));
    }

    @Override
    @Transactional
    public ProcessVO createProcess(ProcessDTO dto) {
        if (count(new QueryWrapper<Process>().eq("process_code", dto.getProcessCode())) > 0) {
            throw new ServiceException("工序编码已存在");
        }
        checkWorkCenter(dto.getWorkCenterId());
        Process process = new Process();
        process.setRecordId(RecordIdGenerator.generate("process", dto.getProcessCode()));
        apply(process, dto);
        save(process);
        return toVO(process, workCenterName(process.getWorkCenterId()));
    }

    @Override
    @Transactional
    public ProcessVO updateProcess(Long id, ProcessDTO dto) {
        Process process = getById(id);
        if (process == null) {
            throw new ServiceException("工序不存在");
        }
        if (!process.getProcessCode().equals(dto.getProcessCode())
                && count(new QueryWrapper<Process>().eq("process_code", dto.getProcessCode())) > 0) {
            throw new ServiceException("工序编码已存在");
        }
        checkWorkCenter(dto.getWorkCenterId());
        apply(process, dto);
        updateById(process);
        return toVO(process, workCenterName(process.getWorkCenterId()));
    }

    @Override
    @Transactional
    public void deleteProcess(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("工序不存在");
        }
        if (processRouteMapper.selectCount(new QueryWrapper<ProcessRoute>().eq("process_id", id)) > 0
                || bomItemMapper.selectCount(new QueryWrapper<BomItem>().eq("process_id", id)) > 0) {
            throw new ServiceException("工序已被工艺路线或 BOM 引用，不能删除");
        }
        removeById(id);
    }

    private void checkWorkCenter(Long workCenterId) {
        if (workCenterId != null && workCenterMapper.selectById(workCenterId) == null) {
            throw new ServiceException("工作中心不存在");
        }
    }

    private String workCenterName(Long workCenterId) {
        if (workCenterId == null) {
            return null;
        }
        WorkCenter center = workCenterMapper.selectById(workCenterId);
        return center == null ? null : center.getCenterName();
    }

    private void apply(Process process, ProcessDTO dto) {
        process.setProcessCode(dto.getProcessCode());
        process.setProcessName(dto.getProcessName());
        process.setProcessType(dto.getProcessType());
        process.setStandardHours(dto.getStandardHours() == null ? BigDecimal.ZERO : dto.getStandardHours());
        process.setMachineType(dto.getMachineType());
        process.setWorkCenterId(dto.getWorkCenterId());
        process.setDescription(dto.getDescription());
        process.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
    }

    private ProcessVO toVO(Process process, String workCenterName) {
        ProcessVO vo = new ProcessVO();
        vo.setId(process.getId());
        vo.setRecordId(process.getRecordId());
        vo.setProcessCode(process.getProcessCode());
        vo.setProcessName(process.getProcessName());
        vo.setProcessType(process.getProcessType());
        vo.setStandardHours(process.getStandardHours());
        vo.setMachineType(process.getMachineType());
        vo.setWorkCenterId(process.getWorkCenterId());
        vo.setWorkCenterName(workCenterName);
        vo.setDescription(process.getDescription());
        vo.setStatus(process.getStatus());
        vo.setCreatedAt(process.getCreatedAt());
        return vo;
    }
}
