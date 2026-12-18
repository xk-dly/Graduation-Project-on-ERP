package com.sistaaa.erp.production.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.vo.OutboundOrderVO;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.dto.WorkOrderDTO;
import com.sistaaa.erp.production.entity.WorkOrder;
import com.sistaaa.erp.production.vo.WorkOrderVO;

public interface WorkOrderService extends IService<WorkOrder> {

    PageResult<WorkOrderVO> pageWorkOrders(ProductionQueryDTO query);

    WorkOrderVO getWorkOrder(Long id);

    WorkOrderVO createWorkOrder(WorkOrderDTO dto);

    WorkOrderVO updateWorkOrder(Long id, WorkOrderDTO dto);

    void deleteWorkOrder(Long id);

    WorkOrderVO releaseWorkOrder(Long id);

    WorkOrderVO startWorkOrder(Long id);

    WorkOrderVO cancelWorkOrder(Long id);

    OutboundOrderVO issueMaterials(Long id, Long warehouseId);

    java.util.List<com.sistaaa.erp.production.vo.SalesShortageVO> salesShortage();
}
