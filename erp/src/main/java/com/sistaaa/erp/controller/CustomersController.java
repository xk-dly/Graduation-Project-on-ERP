package com.sistaaa.erp.controller;

import com.sistaaa.erp.entity.Customers;
import com.sistaaa.erp.service.ICustomersService;
import com.sistaaa.erp.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 客户表 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@RestController
@RequestMapping("/api/customers")
public class CustomersController {

    @Autowired
    ICustomersService customersService;

    @GetMapping("/get")
    public Result<List<Customers>> findAllCustomers() {
        return Result.success(customersService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> addCustomer(@RequestBody Customers customers) {
        customersService.addCustomer(customers);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateCustomer(@RequestBody Customers customers) {
        customersService.updateCustomer(customers);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteCustomer(@PathVariable Integer id) {
        customersService.deleteCustomer(id);
        return Result.success();
    }
}
