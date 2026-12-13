package com.sistaaa.erp.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.dto.ReceiptDTO;
import com.sistaaa.erp.purchase.entity.GoodsReceipt;
import com.sistaaa.erp.purchase.vo.GoodsReceiptVO;

public interface GoodsReceiptService extends IService<GoodsReceipt> {

    PageResult<GoodsReceiptVO> pageReceipts(PurchaseQueryDTO query);

    GoodsReceiptVO getReceipt(Long id);

    GoodsReceiptVO createReceipt(ReceiptDTO dto);

    GoodsReceiptVO updateReceipt(Long id, ReceiptDTO dto);

    void deleteReceipt(Long id);

    GoodsReceiptVO completeReceipt(Long id);

    GoodsReceiptVO cancelReceipt(Long id);
}
