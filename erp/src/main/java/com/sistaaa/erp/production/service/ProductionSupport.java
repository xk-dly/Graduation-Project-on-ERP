package com.sistaaa.erp.production.service;

import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.service.EmployeeService;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Process;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.entity.WorkCenter;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.masterdata.service.ProcessService;
import com.sistaaa.erp.masterdata.service.WarehouseLocationService;
import com.sistaaa.erp.masterdata.service.WarehouseService;
import com.sistaaa.erp.masterdata.service.WorkCenterService;
import com.sistaaa.erp.production.entity.ProductionEquipment;
import com.sistaaa.erp.production.mapper.EquipmentMapper;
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
 * 生产模块公共支撑：主数据名称映射与存在性校验。
 */
@Component
public class ProductionSupport {

    private final ItemService itemService;
    private final EmployeeService employeeService;
    private final ProcessService processService;
    private final SysDeptService deptService;
    private final WorkCenterService workCenterService;
    private final WarehouseService warehouseService;
    private final WarehouseLocationService locationService;
    private final EquipmentMapper equipmentMapper;

    public ProductionSupport(ItemService itemService,
                             EmployeeService employeeService,
                             ProcessService processService,
                             SysDeptService deptService,
                             WorkCenterService workCenterService,
                             WarehouseService warehouseService,
                             WarehouseLocationService locationService,
                             EquipmentMapper equipmentMapper) {
        this.itemService = itemService;
        this.employeeService = employeeService;
        this.processService = processService;
        this.deptService = deptService;
        this.workCenterService = workCenterService;
        this.warehouseService = warehouseService;
        this.locationService = locationService;
        this.equipmentMapper = equipmentMapper;
    }

    public Item requireItem(Long itemId) {
        Item item = itemService.getById(itemId);
        if (item == null) {
            throw new ServiceException("物料不存在: " + itemId);
        }
        return item;
    }

    public Employee requireEmployee(Long employeeId) {
        Employee employee = employeeService.getById(employeeId);
        if (employee == null) {
            throw new ServiceException("员工不存在: " + employeeId);
        }
        return employee;
    }

    public Process requireProcess(Long processId) {
        Process process = processService.getById(processId);
        if (process == null) {
            throw new ServiceException("工序不存在: " + processId);
        }
        return process;
    }

    public ProductionEquipment requireEquipment(Long equipmentId) {
        ProductionEquipment equipment = equipmentMapper.selectById(equipmentId);
        if (equipment == null) {
            throw new ServiceException("设备不存在: " + equipmentId);
        }
        return equipment;
    }

    public Map<Long, Item> items(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemService.listByIds(set).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
    }

    public Map<Long, Employee> employees(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return employeeService.listByIds(set).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
    }

    public Map<Long, Process> processes(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return processService.listByIds(set).stream()
                .collect(Collectors.toMap(Process::getId, Function.identity()));
    }

    public Map<Long, SysDept> depts(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return deptService.listByIds(set).stream()
                .collect(Collectors.toMap(SysDept::getId, Function.identity()));
    }

    public Map<Long, ProductionEquipment> equipments(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return equipmentMapper.selectBatchIds(set).stream()
                .collect(Collectors.toMap(ProductionEquipment::getId, Function.identity()));
    }

    public Map<Long, Warehouse> warehouses(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return warehouseService.listByIds(set).stream()
                .collect(Collectors.toMap(Warehouse::getId, Function.identity()));
    }

    public Map<Long, WarehouseLocation> locations(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return locationService.listByIds(set).stream()
                .collect(Collectors.toMap(WarehouseLocation::getId, Function.identity()));
    }

    public Map<Long, WorkCenter> workCenters(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return workCenterService.listByIds(set).stream()
                .collect(Collectors.toMap(WorkCenter::getId, Function.identity()));
    }

    private Set<Long> clean(Collection<Long> ids) {
        return ids == null ? Collections.emptySet()
                : ids.stream().filter(id -> id != null).collect(Collectors.toSet());
    }
}
