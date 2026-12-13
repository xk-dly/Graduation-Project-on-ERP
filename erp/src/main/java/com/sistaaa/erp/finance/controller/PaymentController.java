package com.sistaaa.erp.finance.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.PaymentDTO;
import com.sistaaa.erp.finance.service.PaymentService;
import com.sistaaa.erp.finance.vo.PaymentVO;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    @RequiresPermission("finance:payment:list")
    public Result<PageResult<PaymentVO>> page(FinanceQueryDTO query) {
        return Result.success(paymentService.pagePayments(query));
    }

    @PostMapping
    @RequiresPermission("finance:payment:add")
    @OperationLog(module = "成本财务", action = "登记收付款")
    public Result<PaymentVO> create(@Valid @RequestBody PaymentDTO dto) {
        return Result.success(paymentService.createPayment(dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("finance:payment:delete")
    @OperationLog(module = "成本财务", action = "删除收付款")
    public Result<Void> delete(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return Result.success();
    }
}
