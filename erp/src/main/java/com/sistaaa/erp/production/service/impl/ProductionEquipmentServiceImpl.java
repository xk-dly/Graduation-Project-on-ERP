package com.sistaaa.erp.production.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.entity.WorkCenter;
import com.sistaaa.erp.production.dto.EquipmentDTO;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.entity.ProductionEquipment;
import com.sistaaa.erp.production.mapper.EquipmentMapper;
import com.sistaaa.erp.production.service.ProductionEquipmentService;
import com.sistaaa.erp.production.service.ProductionSupport;
import com.sistaaa.erp.production.vo.EquipmentVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service("productionEquipmentService")
public class ProductionEquipmentServiceImpl
        extends ServiceImpl<EquipmentMapper, ProductionEquipment>
        implements ProductionEquipmentService {

    private static final String[] STATUS_TEXT = {"", "正常", "维修中", "报废"};

    private final ProductionSupport support;

    public ProductionEquipmentServiceImpl(ProductionSupport support) {
        this.support = support;
    }

    @Override
    public PageResult<EquipmentVO> pageEquipments(ProductionQueryDTO query) {
        QueryWrapper<ProductionEquipment> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like("equipment_code", query.getKeyword().trim())
                    .or().like("equipment_name", query.getKeyword().trim()));
        }
        if (query.getWorkCenterId() != null) {
            wrapper.eq("work_center_id", query.getWorkCenterId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByDesc("id");
        Page<ProductionEquipment> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, WorkCenter> workCenters = support.workCenters(result.getRecords().stream()
                .map(ProductionEquipment::getWorkCenterId).toList());
        List<EquipmentVO> list = result.getRecords().stream()
                .map(row -> toVO(row, workCenters))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public EquipmentVO createEquipment(EquipmentDTO dto) {
        if (count(new QueryWrapper<ProductionEquipment>().eq("equipment_code", dto.getEquipmentCode())) > 0) {
            throw new ServiceException("设备编码已存在");
        }
        ProductionEquipment equipment = new ProductionEquipment();
        equipment.setRecordId(RecordIdGenerator.generate("production_equipment", dto.getEquipmentCode()));
        apply(equipment, dto);
        save(equipment);
        return toVO(equipment, support.workCenters(List.of(
                equipment.getWorkCenterId() == null ? 0L : equipment.getWorkCenterId())));
    }

    @Override
    @Transactional
    public EquipmentVO updateEquipment(Long id, EquipmentDTO dto) {
        ProductionEquipment equipment = getById(id);
        if (equipment == null) {
            throw new ServiceException("设备不存在");
        }
        if (!equipment.getEquipmentCode().equals(dto.getEquipmentCode())
                && count(new QueryWrapper<ProductionEquipment>().eq("equipment_code", dto.getEquipmentCode())) > 0) {
            throw new ServiceException("设备编码已存在");
        }
        apply(equipment, dto);
        updateById(equipment);
        return toVO(equipment, support.workCenters(List.of(
                equipment.getWorkCenterId() == null ? 0L : equipment.getWorkCenterId())));
    }

    @Override
    @Transactional
    public void deleteEquipment(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("设备不存在");
        }
        removeById(id);
    }

    private void apply(ProductionEquipment equipment, EquipmentDTO dto) {
        equipment.setEquipmentCode(dto.getEquipmentCode());
        equipment.setEquipmentName(dto.getEquipmentName());
        equipment.setModel(dto.getModel());
        equipment.setManufacturer(dto.getManufacturer());
        equipment.setPurchaseDate(dto.getPurchaseDate());
        equipment.setLocation(dto.getLocation());
        equipment.setWorkCenterId(dto.getWorkCenterId());
        equipment.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        equipment.setRemark(dto.getRemark());
    }

    private EquipmentVO toVO(ProductionEquipment row, Map<Long, WorkCenter> workCenters) {
        EquipmentVO vo = new EquipmentVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setEquipmentCode(row.getEquipmentCode());
        vo.setEquipmentName(row.getEquipmentName());
        vo.setModel(row.getModel());
        vo.setManufacturer(row.getManufacturer());
        vo.setPurchaseDate(row.getPurchaseDate());
        vo.setLocation(row.getLocation());
        vo.setWorkCenterId(row.getWorkCenterId());
        WorkCenter center = row.getWorkCenterId() == null ? null : workCenters.get(row.getWorkCenterId());
        vo.setWorkCenterName(center == null ? null : center.getCenterName());
        vo.setStatus(row.getStatus());
        vo.setStatusText(statusText(row.getStatus()));
        vo.setRemark(row.getRemark());
        return vo;
    }

    private String statusText(Integer status) {
        if (status == null || status < 0 || status >= STATUS_TEXT.length) {
            return "-";
        }
        return STATUS_TEXT[status];
    }
}
