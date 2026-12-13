package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.ProcessRouteDTO;
import com.sistaaa.erp.masterdata.entity.Bom;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Process;
import com.sistaaa.erp.masterdata.entity.ProcessRoute;
import com.sistaaa.erp.masterdata.entity.WorkCenter;
import com.sistaaa.erp.masterdata.mapper.ItemMapper;
import com.sistaaa.erp.masterdata.mapper.MasterBomMapper;
import com.sistaaa.erp.masterdata.mapper.ProcessMapper;
import com.sistaaa.erp.masterdata.mapper.ProcessRouteMapper;
import com.sistaaa.erp.masterdata.mapper.WorkCenterMapper;
import com.sistaaa.erp.masterdata.service.ProcessRouteService;
import com.sistaaa.erp.masterdata.vo.ProcessRouteVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProcessRouteServiceImpl extends ServiceImpl<ProcessRouteMapper, ProcessRoute>
        implements ProcessRouteService {

    private final ItemMapper itemMapper;
    private final ProcessMapper processMapper;
    private final WorkCenterMapper workCenterMapper;
    private final MasterBomMapper bomMapper;

    public ProcessRouteServiceImpl(ItemMapper itemMapper,
                                   ProcessMapper processMapper,
                                   WorkCenterMapper workCenterMapper,
                                   MasterBomMapper bomMapper) {
        this.itemMapper = itemMapper;
        this.processMapper = processMapper;
        this.workCenterMapper = workCenterMapper;
        this.bomMapper = bomMapper;
    }

    @Override
    public PageResult<ProcessRouteVO> pageRoutes(PageQueryDTO query) {
        QueryWrapper<ProcessRoute> wrapper = new QueryWrapper<>();
        if (query.getItemId() != null) {
            wrapper.eq("item_id", query.getItemId());
        }
        if (query.getProcessId() != null) {
            wrapper.eq("process_id", query.getProcessId());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            List<Long> itemIds = itemMapper.selectList(new QueryWrapper<Item>()
                            .like("item_code", keyword).or().like("item_name", keyword))
                    .stream().map(Item::getId).toList();
            if (itemIds.isEmpty()) {
                wrapper.apply("1 = 0");
            } else {
                wrapper.in("item_id", itemIds);
            }
        }
        wrapper.orderByAsc("item_id", "sequence_no");
        Page<ProcessRoute> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<ProcessRoute> records = result.getRecords();
        Map<Long, Item> itemMap = loadItems(records);
        Map<Long, Process> processMap = loadProcesses(records);
        Map<Long, WorkCenter> centerMap = loadCenters(records);
        Map<Long, Bom> bomMap = loadBoms(records);
        List<ProcessRouteVO> list = records.stream()
                .map(route -> toVO(route,
                        itemMap.get(route.getItemId()),
                        processMap.get(route.getProcessId()),
                        centerMap.get(route.getWorkCenterId()),
                        bomMap.get(route.getBomId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public ProcessRouteVO createRoute(ProcessRouteDTO dto) {
        checkReferences(dto);
        checkSequence(null, dto);
        ProcessRoute route = new ProcessRoute();
        route.setRecordId(RecordIdGenerator.generate("process_route", String.valueOf(dto.getItemId())));
        apply(route, dto);
        save(route);
        return getVO(route.getId());
    }

    @Override
    @Transactional
    public ProcessRouteVO updateRoute(Long id, ProcessRouteDTO dto) {
        ProcessRoute route = getById(id);
        if (route == null) {
            throw new ServiceException("工艺路线不存在");
        }
        checkReferences(dto);
        checkSequence(id, dto);
        apply(route, dto);
        updateById(route);
        return getVO(id);
    }

    @Override
    @Transactional
    public void deleteRoute(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("工艺路线不存在");
        }
        removeById(id);
    }

    private ProcessRouteVO getVO(Long id) {
        ProcessRoute route = getById(id);
        return toVO(route,
                itemMapper.selectById(route.getItemId()),
                processMapper.selectById(route.getProcessId()),
                route.getWorkCenterId() == null ? null : workCenterMapper.selectById(route.getWorkCenterId()),
                route.getBomId() == null ? null : bomMapper.selectById(route.getBomId()));
    }

    private void checkReferences(ProcessRouteDTO dto) {
        if (itemMapper.selectById(dto.getItemId()) == null) {
            throw new ServiceException("产品不存在");
        }
        if (processMapper.selectById(dto.getProcessId()) == null) {
            throw new ServiceException("工序不存在");
        }
        if (dto.getWorkCenterId() != null && workCenterMapper.selectById(dto.getWorkCenterId()) == null) {
            throw new ServiceException("工作中心不存在");
        }
        if (dto.getBomId() != null && bomMapper.selectById(dto.getBomId()) == null) {
            throw new ServiceException("BOM 不存在");
        }
    }

    private void checkSequence(Long id, ProcessRouteDTO dto) {
        QueryWrapper<ProcessRoute> wrapper = new QueryWrapper<ProcessRoute>()
                .eq("item_id", dto.getItemId())
                .eq("sequence_no", dto.getSequenceNo());
        if (id != null) {
            wrapper.ne("id", id);
        }
        if (count(wrapper) > 0) {
            throw new ServiceException("该产品下工序顺序已存在");
        }
    }

    private void apply(ProcessRoute route, ProcessRouteDTO dto) {
        route.setItemId(dto.getItemId());
        route.setBomId(dto.getBomId());
        route.setProcessId(dto.getProcessId());
        route.setSequenceNo(dto.getSequenceNo());
        route.setStandardHours(dto.getStandardHours() == null ? BigDecimal.ZERO : dto.getStandardHours());
        route.setWorkCenterId(dto.getWorkCenterId());
        route.setRemark(dto.getRemark());
    }

    private Map<Long, Item> loadItems(List<ProcessRoute> routes) {
        List<Long> ids = routes.stream().map(ProcessRoute::getItemId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, Item> map = new HashMap<>();
        if (!ids.isEmpty()) {
            itemMapper.selectBatchIds(ids).forEach(item -> map.put(item.getId(), item));
        }
        return map;
    }

    private Map<Long, Process> loadProcesses(List<ProcessRoute> routes) {
        List<Long> ids = routes.stream().map(ProcessRoute::getProcessId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, Process> map = new HashMap<>();
        if (!ids.isEmpty()) {
            processMapper.selectBatchIds(ids).forEach(process -> map.put(process.getId(), process));
        }
        return map;
    }

    private Map<Long, WorkCenter> loadCenters(List<ProcessRoute> routes) {
        List<Long> ids = routes.stream().map(ProcessRoute::getWorkCenterId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, WorkCenter> map = new HashMap<>();
        if (!ids.isEmpty()) {
            workCenterMapper.selectBatchIds(ids).forEach(center -> map.put(center.getId(), center));
        }
        return map;
    }

    private Map<Long, Bom> loadBoms(List<ProcessRoute> routes) {
        List<Long> ids = routes.stream().map(ProcessRoute::getBomId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, Bom> map = new HashMap<>();
        if (!ids.isEmpty()) {
            bomMapper.selectBatchIds(ids).forEach(bom -> map.put(bom.getId(), bom));
        }
        return map;
    }

    private ProcessRouteVO toVO(ProcessRoute route, Item item, Process process,
                                WorkCenter center, Bom bom) {
        ProcessRouteVO vo = new ProcessRouteVO();
        vo.setId(route.getId());
        vo.setRecordId(route.getRecordId());
        vo.setItemId(route.getItemId());
        if (item != null) {
            vo.setItemCode(item.getItemCode());
            vo.setItemName(item.getItemName());
        }
        vo.setBomId(route.getBomId());
        if (bom != null) {
            vo.setBomCode(bom.getBomCode());
        }
        vo.setProcessId(route.getProcessId());
        if (process != null) {
            vo.setProcessName(process.getProcessName());
        }
        vo.setSequenceNo(route.getSequenceNo());
        vo.setStandardHours(route.getStandardHours());
        vo.setWorkCenterId(route.getWorkCenterId());
        if (center != null) {
            vo.setWorkCenterName(center.getCenterName());
        }
        vo.setRemark(route.getRemark());
        return vo;
    }
}
