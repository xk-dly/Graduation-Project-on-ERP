package com.sistaaa.erp.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.dto.SupplierPriceDTO;
import com.sistaaa.erp.purchase.entity.SupplierPrice;
import com.sistaaa.erp.purchase.vo.SupplierCompareVO;
import com.sistaaa.erp.purchase.vo.SupplierPriceVO;

import java.util.List;

public interface SupplierPriceService extends IService<SupplierPrice> {

    PageResult<SupplierPriceVO> pagePrices(PurchaseQueryDTO query);

    List<SupplierPriceVO> history(Long supplierId, Long itemId);

    List<SupplierCompareVO> compare(Long itemId);

    SupplierPriceVO createPrice(SupplierPriceDTO dto);

    SupplierPriceVO updatePrice(Long id, SupplierPriceDTO dto);

    void deletePrice(Long id);
}
