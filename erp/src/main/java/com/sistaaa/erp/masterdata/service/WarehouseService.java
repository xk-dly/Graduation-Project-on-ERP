package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.WarehouseDTO;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.vo.WarehouseVO;

public interface WarehouseService extends IService<Warehouse> {

    PageResult<WarehouseVO> pageWarehouses(PageQueryDTO query);

    WarehouseVO createWarehouse(WarehouseDTO dto);

    WarehouseVO updateWarehouse(Long id, WarehouseDTO dto);

    void deleteWarehouse(Long id);
}
