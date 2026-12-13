package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.WarehouseLocationDTO;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.mapper.WarehouseLocationMapper;
import com.sistaaa.erp.masterdata.mapper.WarehouseMapper;
import com.sistaaa.erp.masterdata.service.WarehouseLocationService;
import com.sistaaa.erp.masterdata.vo.WarehouseLocationVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class WarehouseLocationServiceImpl extends ServiceImpl<WarehouseLocationMapper, WarehouseLocation>
        implements WarehouseLocationService {

    private final WarehouseMapper warehouseMapper;

    public WarehouseLocationServiceImpl(WarehouseMapper warehouseMapper) {
        this.warehouseMapper = warehouseMapper;
    }

    @Override
    public PageResult<WarehouseLocationVO> pageLocations(PageQueryDTO query) {
        QueryWrapper<WarehouseLocation> wrapper = new QueryWrapper<>();
        if (query.getWarehouseId() != null) {
            wrapper.eq("warehouse_id", query.getWarehouseId());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("location_code", keyword).or().like("location_name", keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByAsc("warehouse_id", "location_code");
        Page<WarehouseLocation> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, String> warehouseNames = new HashMap<>();
        List<Long> warehouseIds = result.getRecords().stream()
                .map(WarehouseLocation::getWarehouseId).filter(Objects::nonNull).distinct().toList();
        if (!warehouseIds.isEmpty()) {
            warehouseMapper.selectBatchIds(warehouseIds)
                    .forEach(warehouse -> warehouseNames.put(warehouse.getId(), warehouse.getWarehouseName()));
        }
        List<WarehouseLocationVO> list = result.getRecords().stream()
                .map(location -> toVO(location, warehouseNames.get(location.getWarehouseId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public WarehouseLocationVO createLocation(WarehouseLocationDTO dto) {
        checkWarehouse(dto.getWarehouseId());
        checkCode(null, dto);
        WarehouseLocation location = new WarehouseLocation();
        location.setRecordId(RecordIdGenerator.generate("warehouse_locations",
                dto.getWarehouseId() + "-" + dto.getLocationCode()));
        apply(location, dto);
        save(location);
        return toVO(location, warehouseName(location.getWarehouseId()));
    }

    @Override
    @Transactional
    public WarehouseLocationVO updateLocation(Long id, WarehouseLocationDTO dto) {
        WarehouseLocation location = getById(id);
        if (location == null) {
            throw new ServiceException("库位不存在");
        }
        checkWarehouse(dto.getWarehouseId());
        checkCode(id, dto);
        apply(location, dto);
        updateById(location);
        return toVO(location, warehouseName(location.getWarehouseId()));
    }

    @Override
    @Transactional
    public void deleteLocation(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("库位不存在");
        }
        removeById(id);
    }

    private void checkWarehouse(Long warehouseId) {
        if (warehouseMapper.selectById(warehouseId) == null) {
            throw new ServiceException("仓库不存在");
        }
    }

    private void checkCode(Long id, WarehouseLocationDTO dto) {
        QueryWrapper<WarehouseLocation> wrapper = new QueryWrapper<WarehouseLocation>()
                .eq("warehouse_id", dto.getWarehouseId())
                .eq("location_code", dto.getLocationCode());
        if (id != null) {
            wrapper.ne("id", id);
        }
        if (count(wrapper) > 0) {
            throw new ServiceException("该仓库下库位编码已存在");
        }
    }

    private String warehouseName(Long warehouseId) {
        if (warehouseId == null) {
            return null;
        }
        Warehouse warehouse = warehouseMapper.selectById(warehouseId);
        return warehouse == null ? null : warehouse.getWarehouseName();
    }

    private void apply(WarehouseLocation location, WarehouseLocationDTO dto) {
        location.setWarehouseId(dto.getWarehouseId());
        location.setLocationCode(dto.getLocationCode());
        location.setLocationName(dto.getLocationName());
        location.setZone(dto.getZone());
        location.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        location.setRemark(dto.getRemark());
    }

    private WarehouseLocationVO toVO(WarehouseLocation location, String warehouseName) {
        WarehouseLocationVO vo = new WarehouseLocationVO();
        vo.setId(location.getId());
        vo.setRecordId(location.getRecordId());
        vo.setWarehouseId(location.getWarehouseId());
        vo.setWarehouseName(warehouseName);
        vo.setLocationCode(location.getLocationCode());
        vo.setLocationName(location.getLocationName());
        vo.setZone(location.getZone());
        vo.setStatus(location.getStatus());
        vo.setRemark(location.getRemark());
        return vo;
    }
}
