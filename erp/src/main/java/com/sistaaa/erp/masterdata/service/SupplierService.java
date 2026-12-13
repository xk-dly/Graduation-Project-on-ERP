package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.SupplierDTO;
import com.sistaaa.erp.masterdata.entity.Supplier;
import com.sistaaa.erp.masterdata.vo.SupplierVO;

public interface SupplierService extends IService<Supplier> {

    PageResult<SupplierVO> pageSuppliers(PageQueryDTO query);

    SupplierVO createSupplier(SupplierDTO dto);

    SupplierVO updateSupplier(Long id, SupplierDTO dto);

    void deleteSupplier(Long id);
}
