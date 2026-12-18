package com.sistaaa.erp.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.PayableDTO;
import com.sistaaa.erp.finance.entity.Payable;
import com.sistaaa.erp.finance.vo.PayableVO;

public interface PayableService extends IService<Payable> {

    PageResult<PayableVO> pagePayables(FinanceQueryDTO query);

    PayableVO getPayable(Long id);

    PayableVO createPayable(PayableDTO dto);

    PayableVO createFromPurchaseOrder(Long purchaseOrderId);

    PayableVO createFromPurchaseOrderIfAbsent(Long purchaseOrderId);

    PayableVO createFromPurchaseInbound(Long purchaseOrderId);

    void fillOrderInboundInfo(java.util.List<com.sistaaa.erp.purchase.vo.PurchaseOrderVO> orders);

    PayableVO updatePayable(Long id, PayableDTO dto);

    void deletePayable(Long id);
}
