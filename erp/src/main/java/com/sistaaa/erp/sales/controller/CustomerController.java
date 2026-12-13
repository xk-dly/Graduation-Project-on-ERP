package com.sistaaa.erp.sales.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.sales.dto.CustomerDTO;
import com.sistaaa.erp.sales.dto.SalesQueryDTO;
import com.sistaaa.erp.sales.service.CustomerService;
import com.sistaaa.erp.sales.vo.CustomerVO;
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
@RequestMapping("/api/sales/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    @RequiresPermission("sales:customer:list")
    public Result<PageResult<CustomerVO>> page(SalesQueryDTO query) {
        return Result.success(customerService.pageCustomers(query));
    }

    @PostMapping
    @RequiresPermission("sales:customer:add")
    @OperationLog(module = "销售管理", action = "新增客户")
    public Result<CustomerVO> create(@Valid @RequestBody CustomerDTO dto) {
        return Result.success(customerService.createCustomer(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("sales:customer:edit")
    @OperationLog(module = "销售管理", action = "编辑客户")
    public Result<CustomerVO> update(@PathVariable Long id, @Valid @RequestBody CustomerDTO dto) {
        return Result.success(customerService.updateCustomer(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("sales:customer:delete")
    @OperationLog(module = "销售管理", action = "删除客户")
    public Result<Void> delete(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return Result.success();
    }
}
