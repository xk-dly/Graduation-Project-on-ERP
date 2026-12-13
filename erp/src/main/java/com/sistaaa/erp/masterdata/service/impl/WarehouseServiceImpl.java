package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.WarehouseDTO;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.mapper.WarehouseMapper;
import com.sistaaa.erp.masterdata.service.WarehouseService;
import com.sistaaa.erp.masterdata.vo.WarehouseVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> implements WarehouseService {

    @Override
    public PageResult<WarehouseVO> pageWarehouses(PageQueryDTO query) {
        QueryWrapper<Warehouse> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("warehouse_code", keyword).or().like("warehouse_name", keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByAsc("id");
        Page<Warehouse> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<WarehouseVO> list = result.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public WarehouseVO createWarehouse(WarehouseDTO dto) {
        if (count(new QueryWrapper<Warehouse>().eq("warehouse_code", dto.getWarehouseCode())) > 0) {
            throw new ServiceException("仓库编码已存在");
        }
        Warehouse warehouse = new Warehouse();
        warehouse.setRecordId(RecordIdGenerator.generate("warehouses", dto.getWarehouseCode()));
        apply(warehouse, dto);
        save(warehouse);
        return toVO(warehouse);
    }

    @Override
    @Transactional
    public WarehouseVO updateWarehouse(Long id, WarehouseDTO dto) {
        Warehouse warehouse = getById(id);
        if (warehouse == null) {
            throw new ServiceException("仓库不存在");
        }
        if (!warehouse.getWarehouseCode().equals(dto.getWarehouseCode())
                && count(new QueryWrapper<Warehouse>().eq("warehouse_code", dto.getWarehouseCode())) > 0) {
            throw new ServiceException("仓库编码已存在");
        }
        apply(warehouse, dto);
        updateById(warehouse);
        return toVO(warehouse);
    }

    @Override
    @Transactional
    public void deleteWarehouse(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("仓库不存在");
        }
        removeById(id);
    }

    private void apply(Warehouse warehouse, WarehouseDTO dto) {
        warehouse.setWarehouseCode(dto.getWarehouseCode());
        warehouse.setWarehouseName(dto.getWarehouseName());
        warehouse.setLocation(dto.getLocation());
        warehouse.setManagerId(dto.getManagerId());
        warehouse.setCapacity(dto.getCapacity() == null ? BigDecimal.ZERO : dto.getCapacity());
        warehouse.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        warehouse.setRemark(dto.getRemark());
    }

    private WarehouseVO toVO(Warehouse warehouse) {
        WarehouseVO vo = new WarehouseVO();
        vo.setId(warehouse.getId());
        vo.setRecordId(warehouse.getRecordId());
        vo.setWarehouseCode(warehouse.getWarehouseCode());
        vo.setWarehouseName(warehouse.getWarehouseName());
        vo.setLocation(warehouse.getLocation());
        vo.setManagerId(warehouse.getManagerId());
        vo.setCapacity(warehouse.getCapacity());
        vo.setStatus(warehouse.getStatus());
        vo.setRemark(warehouse.getRemark());
        return vo;
    }
}
