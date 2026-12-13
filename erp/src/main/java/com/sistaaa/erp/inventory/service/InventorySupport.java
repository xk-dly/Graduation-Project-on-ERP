package com.sistaaa.erp.inventory.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.service.EmployeeService;
import com.sistaaa.erp.inventory.entity.Inventory;
import com.sistaaa.erp.inventory.entity.StockMovement;
import com.sistaaa.erp.inventory.mapper.StockInventoryMapper;
import com.sistaaa.erp.inventory.mapper.StockMovementMapper;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.masterdata.service.WarehouseLocationService;
import com.sistaaa.erp.masterdata.service.WarehouseService;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.entity.SysUser;
import com.sistaaa.erp.system.service.SysDeptService;
import com.sistaaa.erp.system.service.SysUserService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 库存模块公共支撑：主数据名称映射、库存行查询/加锁、流水写入。
 */
@Component
public class InventorySupport {

    private final ItemService itemService;
    private final WarehouseService warehouseService;
    private final WarehouseLocationService locationService;
    private final EmployeeService employeeService;
    private final SysDeptService deptService;
    private final SysUserService userService;
    private final StockInventoryMapper inventoryMapper;
    private final StockMovementMapper movementMapper;

    public InventorySupport(ItemService itemService,
                            WarehouseService warehouseService,
                            WarehouseLocationService locationService,
                            EmployeeService employeeService,
                            SysDeptService deptService,
                            SysUserService userService,
                            StockInventoryMapper inventoryMapper,
                            StockMovementMapper movementMapper) {
        this.itemService = itemService;
        this.warehouseService = warehouseService;
        this.locationService = locationService;
        this.employeeService = employeeService;
        this.deptService = deptService;
        this.userService = userService;
        this.inventoryMapper = inventoryMapper;
        this.movementMapper = movementMapper;
    }

    public Item requireItem(Long itemId) {
        Item item = itemService.getById(itemId);
        if (item == null) {
            throw new ServiceException("物料不存在: " + itemId);
        }
        return item;
    }

    public Warehouse requireWarehouse(Long warehouseId) {
        Warehouse warehouse = warehouseService.getById(warehouseId);
        if (warehouse == null) {
            throw new ServiceException("仓库不存在: " + warehouseId);
        }
        return warehouse;
    }

    public WarehouseLocation requireLocation(Long locationId, Long warehouseId) {
        WarehouseLocation location = locationService.getById(locationId);
        if (location == null) {
            throw new ServiceException("库位不存在: " + locationId);
        }
        if (warehouseId != null && !warehouseId.equals(location.getWarehouseId())) {
            throw new ServiceException("库位不属于所选仓库: " + location.getLocationCode());
        }
        return location;
    }

    public WarehouseLocation firstLocation(Long warehouseId) {
        return locationService.getOne(new QueryWrapper<WarehouseLocation>()
                .eq("warehouse_id", warehouseId)
                .eq("status", 1)
                .orderByAsc("id")
                .last("LIMIT 1"));
    }

    public Inventory findStock(Long itemId, Long warehouseId, Long locationId, String batchNo) {
        return inventoryMapper.selectOne(new QueryWrapper<Inventory>()
                .eq("item_id", itemId)
                .eq("warehouse_id", warehouseId)
                .eq("location_id", locationId)
                .eq("batch_no", batchNo == null ? "" : batchNo)
                .last("LIMIT 1"));
    }

    public Inventory lockStock(Long itemId, Long warehouseId, Long locationId, String batchNo) {
        return inventoryMapper.selectOne(new QueryWrapper<Inventory>()
                .eq("item_id", itemId)
                .eq("warehouse_id", warehouseId)
                .eq("location_id", locationId)
                .eq("batch_no", batchNo == null ? "" : batchNo)
                .last("LIMIT 1 FOR UPDATE"));
    }

    public void recordMovement(Long itemId, Long warehouseId, Long locationId, String batchNo,
                               Integer movementType, BigDecimal quantity,
                               BigDecimal beforeQuantity, BigDecimal afterQuantity,
                               BigDecimal unitCost, BigDecimal totalCost,
                               String referenceType, Long referenceId, String referenceNo,
                               String remark) {
        StockMovement movement = new StockMovement();
        movement.setItemId(itemId);
        movement.setWarehouseId(warehouseId);
        movement.setLocationId(locationId);
        movement.setBatchNo(batchNo == null ? "" : batchNo);
        movement.setMovementType(movementType);
        movement.setQuantity(quantity);
        movement.setBeforeQuantity(beforeQuantity);
        movement.setAfterQuantity(afterQuantity);
        movement.setUnitCost(unitCost == null ? BigDecimal.ZERO : unitCost);
        movement.setTotalCost(totalCost == null ? BigDecimal.ZERO : totalCost);
        movement.setReferenceType(referenceType);
        movement.setReferenceId(referenceId);
        movement.setReferenceNo(referenceNo);
        movement.setOperatorId(LoginUserContext.getUserIdOrNull());
        movement.setRemark(remark);
        movement.setCreatedAt(LocalDateTime.now());
        movementMapper.insert(movement);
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

    public Map<Long, WarehouseLocation> locations(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return locationService.listByIds(set).stream()
                .collect(Collectors.toMap(WarehouseLocation::getId, Function.identity()));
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

    public Map<Long, SysUser> users(Collection<Long> ids) {
        Set<Long> set = clean(ids);
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return userService.listByIds(set).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
    }

    private Set<Long> clean(Collection<Long> ids) {
        return ids == null ? Collections.emptySet()
                : ids.stream().filter(id -> id != null).collect(Collectors.toSet());
    }
}
