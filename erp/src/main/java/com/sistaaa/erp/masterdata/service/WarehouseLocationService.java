package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.WarehouseLocationDTO;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.vo.WarehouseLocationVO;

public interface WarehouseLocationService extends IService<WarehouseLocation> {

    PageResult<WarehouseLocationVO> pageLocations(PageQueryDTO query);

    WarehouseLocationVO createLocation(WarehouseLocationDTO dto);

    WarehouseLocationVO updateLocation(Long id, WarehouseLocationDTO dto);

    void deleteLocation(Long id);
}
