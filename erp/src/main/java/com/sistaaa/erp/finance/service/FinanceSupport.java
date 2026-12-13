package com.sistaaa.erp.finance.service;

import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.service.EmployeeService;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Supplier;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.masterdata.service.SupplierService;
import com.sistaaa.erp.masterdata.service.WarehouseService;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.service.SysDeptService;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 财务模块公共支撑：主数据名称映射。
 */
@Component
public class FinanceSupport {

    private final ItemService itemService;
    private final WarehouseService warehouseService;
    private final SupplierService supplierService;
    private final EmployeeService employeeService;
    private final SysDeptService deptService;

    public FinanceSupport(ItemService itemService,
                          WarehouseService warehouseService,
                          SupplierService supplierService,
                          EmployeeService employeeService,
                          SysDeptService deptService) {
        this.itemService = itemService;
        this.warehouseService = warehouseService;
        this.supplierService = supplierService;
        this.employeeService = employeeService;
        this.deptService = deptService;
    }

    public Map<Long, Item> items(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemService.listByIds(set).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
    }

    public Map<Long, Warehouse> warehouses(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return warehouseService.listByIds(set).stream()
                .collect(Collectors.toMap(Warehouse::getId, Function.identity()));
    }

    public Map<Long, Supplier> suppliers(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return supplierService.listByIds(set).stream()
                .collect(Collectors.toMap(Supplier::getId, Function.identity()));
    }

    public Map<Long, Employee> employees(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return employeeService.listByIds(set).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
    }

    public Map<Long, SysDept> depts(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return deptService.listByIds(set).stream()
                .collect(Collectors.toMap(SysDept::getId, Function.identity()));
    }

    private Set<Long> clean(Collection<Long> ids) {
        return ids == null ? Collections.emptySet()
                : ids.stream().filter(id -> id != null).collect(Collectors.toSet());
    }
}
