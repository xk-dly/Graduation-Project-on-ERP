package com.sistaaa.erp.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.purchase.dto.AuditDTO;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.dto.RequisitionConvertDTO;
import com.sistaaa.erp.purchase.dto.RequisitionDTO;
import com.sistaaa.erp.purchase.entity.PurchaseRequisition;
import com.sistaaa.erp.purchase.vo.PurchaseOrderVO;
import com.sistaaa.erp.purchase.vo.RequisitionVO;

public interface PurchaseRequisitionService extends IService<PurchaseRequisition> {

    PageResult<RequisitionVO> pageRequisitions(PurchaseQueryDTO query);

    RequisitionVO getRequisition(Long id);

    RequisitionVO createRequisition(RequisitionDTO dto);

    RequisitionVO updateRequisition(Long id, RequisitionDTO dto);

    void deleteRequisition(Long id);

    RequisitionVO submitRequisition(Long id);

    RequisitionVO auditRequisition(Long id, AuditDTO dto);

    PurchaseOrderVO convertToOrder(Long id, RequisitionConvertDTO dto);
}
