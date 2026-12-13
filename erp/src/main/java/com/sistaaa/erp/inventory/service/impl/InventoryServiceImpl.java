package com.sistaaa.erp.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.entity.Inventory;
import com.sistaaa.erp.inventory.mapper.StockInventoryMapper;
import com.sistaaa.erp.inventory.service.InventoryService;
import com.sistaaa.erp.inventory.service.InventorySupport;
import com.sistaaa.erp.inventory.vo.InventoryVO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.service.ItemService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("inventoryStockServiceImpl")
public class InventoryServiceImpl extends ServiceImpl<StockInventoryMapper, Inventory>
        implements InventoryService {

    private final InventorySupport support;
    private final ItemService itemService;

    public InventoryServiceImpl(InventorySupport support, ItemService itemService) {
        this.support = support;
        this.itemService = itemService;
    }

    @Override
    public PageResult<InventoryVO> pageInventory(InventoryQueryDTO query) {
        QueryWrapper<Inventory> wrapper = new QueryWrapper<>();
        if (query.getItemId() != null) {
            wrapper.eq("item_id", query.getItemId());
        }
        if (query.getWarehouseId() != null) {
            wrapper.eq("warehouse_id", query.getWarehouseId());
        }
        if (query.getLocationId() != null) {
            wrapper.eq("location_id", query.getLocationId());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            List<Long> itemIds = itemService.list(new QueryWrapper<Item>()
                            .and(w -> w.like("item_code", query.getKeyword().trim())
                                    .or().like("item_name", query.getKeyword().trim())))
                    .stream().map(Item::getId).toList();
            if (itemIds.isEmpty()) {
                return new PageResult<>(List.of(), 0, query.getPage(), query.getPageSize());
            }
            wrapper.in("item_id", itemIds);
        }
        wrapper.orderByDesc("id");

        if (Boolean.TRUE.equals(query.getAlertOnly())) {
            List<Inventory> all = list(wrapper);
            List<InventoryVO> filtered = toVOList(all).stream()
                    .filter(vo -> Boolean.TRUE.equals(vo.getAlert()))
                    .toList();
            long from = Math.max(0, (query.getPage() - 1) * query.getPageSize());
            long to = Math.min(filtered.size(), from + query.getPageSize());
            List<InventoryVO> pageList = from >= filtered.size()
                    ? List.of() : filtered.subList((int) from, (int) to);
            return new PageResult<>(pageList, filtered.size(), query.getPage(), query.getPageSize());
        }

        Page<Inventory> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        return new PageResult<>(toVOList(result.getRecords()),
                result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<InventoryVO> listStock(Long warehouseId, Long itemId) {
        QueryWrapper<Inventory> wrapper = new QueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq("warehouse_id", warehouseId);
        }
        if (itemId != null) {
            wrapper.eq("item_id", itemId);
        }
        wrapper.orderByAsc("item_id").orderByAsc("location_id").orderByAsc("batch_no");
        return toVOList(list(wrapper));
    }

    private List<InventoryVO> toVOList(List<Inventory> rows) {
        Map<Long, Item> items = support.items(rows.stream().map(Inventory::getItemId).toList());
        Map<Long, Warehouse> warehouses = support.warehouses(rows.stream()
                .map(Inventory::getWarehouseId).toList());
        Map<Long, WarehouseLocation> locations = support.locations(rows.stream()
                .map(Inventory::getLocationId).toList());
        return rows.stream()
                .map(row -> toVO(row, items, warehouses, locations))
                .toList();
    }

    private InventoryVO toVO(Inventory row, Map<Long, Item> items,
                             Map<Long, Warehouse> warehouses,
                             Map<Long, WarehouseLocation> locations) {
        InventoryVO vo = new InventoryVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setItemId(row.getItemId());
        Item item = items.get(row.getItemId());
        if (item != null) {
            vo.setItemCode(item.getItemCode());
            vo.setItemName(item.getItemName());
            vo.setUnit(item.getUnit());
            vo.setSafetyStock(item.getSafetyStock());
        }
        vo.setWarehouseId(row.getWarehouseId());
        Warehouse warehouse = warehouses.get(row.getWarehouseId());
        vo.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());
        vo.setLocationId(row.getLocationId());
        WarehouseLocation location = locations.get(row.getLocationId());
        vo.setLocationCode(location == null ? null : location.getLocationCode());
        vo.setBatchNo(row.getBatchNo());
        vo.setQuantity(row.getQuantity());
        vo.setReservedQuantity(row.getReservedQuantity());
        BigDecimal available = nvl(row.getQuantity()).subtract(nvl(row.getReservedQuantity()));
        vo.setAvailableQuantity(available);
        BigDecimal safety = item == null ? null : item.getSafetyStock();
        vo.setAlert(safety != null && safety.compareTo(BigDecimal.ZERO) > 0
                && available.compareTo(safety) < 0);
        return vo;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
