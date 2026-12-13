package com.sistaaa.erp.production.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.production.dto.EquipmentDTO;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.entity.ProductionEquipment;
import com.sistaaa.erp.production.vo.EquipmentVO;

public interface ProductionEquipmentService extends IService<ProductionEquipment> {

    PageResult<EquipmentVO> pageEquipments(ProductionQueryDTO query);

    EquipmentVO createEquipment(EquipmentDTO dto);

    EquipmentVO updateEquipment(Long id, EquipmentDTO dto);

    void deleteEquipment(Long id);
}
