package com.sistaaa.erp.purchase.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.purchase.dto.AuditDTO;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.dto.RequisitionConvertDTO;
import com.sistaaa.erp.purchase.dto.RequisitionDTO;
import com.sistaaa.erp.purchase.service.PurchaseRequisitionService;
import com.sistaaa.erp.purchase.vo.PurchaseOrderVO;
import com.sistaaa.erp.purchase.vo.RequisitionVO;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/purchase/requisitions")
public class PurchaseRequisitionController {

    private final PurchaseRequisitionService requisitionService;

    public PurchaseRequisitionController(PurchaseRequisitionService requisitionService) {
        this.requisitionService = requisitionService;
    }

    @GetMapping
    @RequiresPermission("purchase:requisition:list")
    public Result<PageResult<RequisitionVO>> page(PurchaseQueryDTO query) {
        return Result.success(requisitionService.pageRequisitions(query));
    }

    @GetMapping("/{id}")
    @RequiresPermission("purchase:requisition:list")
    public Result<RequisitionVO> detail(@PathVariable Long id) {
        return Result.success(requisitionService.getRequisition(id));
    }

    @PostMapping
    @RequiresPermission("purchase:requisition:add")
    @OperationLog(module = "采购管理", action = "新增采购申请")
    public Result<RequisitionVO> create(@Valid @RequestBody RequisitionDTO dto) {
        return Result.success(requisitionService.createRequisition(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("purchase:requisition:edit")
    @OperationLog(module = "采购管理", action = "编辑采购申请")
    public Result<RequisitionVO> update(@PathVariable Long id, @Valid @RequestBody RequisitionDTO dto) {
        return Result.success(requisitionService.updateRequisition(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("purchase:requisition:delete")
    @OperationLog(module = "采购管理", action = "删除采购申请")
    public Result<Void> delete(@PathVariable Long id) {
        requisitionService.deleteRequisition(id);
        return Result.success();
    }

    @PostMapping("/{id}/submit")
    @RequiresPermission("purchase:requisition:submit")
    @OperationLog(module = "采购管理", action = "提交采购申请")
    public Result<RequisitionVO> submit(@PathVariable Long id) {
        return Result.success(requisitionService.submitRequisition(id));
    }

    @PostMapping("/{id}/convert")
    @RequiresPermission("purchase:order:add")
    @OperationLog(module = "采购管理", action = "采购申请转采购订单")
    public Result<PurchaseOrderVO> convert(@PathVariable Long id,
                                           @Valid @RequestBody RequisitionConvertDTO dto) {
        return Result.success(requisitionService.convertToOrder(id, dto));
    }

    @PostMapping("/{id}/audit")
    @RequiresPermission("purchase:requisition:audit")
    @OperationLog(module = "采购管理", action = "审批采购申请")
    public Result<RequisitionVO> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        return Result.success(requisitionService.auditRequisition(id, dto));
    }
}
