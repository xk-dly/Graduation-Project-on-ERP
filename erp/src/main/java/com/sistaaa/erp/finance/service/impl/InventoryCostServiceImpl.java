package com.sistaaa.erp.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.entity.InventoryCost;
import com.sistaaa.erp.finance.mapper.InventoryCostMapper;
import com.sistaaa.erp.finance.service.FinanceSupport;
import com.sistaaa.erp.finance.service.InventoryCostService;
import com.sistaaa.erp.finance.vo.InventoryCostVO;
import com.sistaaa.erp.inventory.entity.Inventory;
import com.sistaaa.erp.inventory.mapper.StockInventoryMapper;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InventoryCostServiceImpl extends ServiceImpl<InventoryCostMapper, InventoryCost>
        implements InventoryCostService {

    private final StockInventoryMapper inventoryMapper;
    private final FinanceSupport support;

    public InventoryCostServiceImpl(StockInventoryMapper inventoryMapper, FinanceSupport support) {
        this.inventoryMapper = inventoryMapper;
        this.support = support;
    }

    @Override
    public PageResult<InventoryCostVO> pageCosts(FinanceQueryDTO query) {
        QueryWrapper<InventoryCost> wrapper = new QueryWrapper<>();
        if (query.getItemId() != null) {
            wrapper.eq("item_id", query.getItemId());
        }
        if (query.getWarehouseId() != null) {
            wrapper.eq("warehouse_id", query.getWarehouseId());
        }
        wrapper.orderByDesc("total_cost");
        Page<InventoryCost> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<InventoryCost> rows = result.getRecords();
        Map<Long, Item> items = support.items(rows.stream().map(InventoryCost::getItemId).toList());
        Map<Long, Warehouse> warehouses = support.warehouses(rows.stream()
                .map(InventoryCost::getWarehouseId).toList());
        List<InventoryCostVO> list = rows.stream().map(row -> {
            InventoryCostVO vo = new InventoryCostVO();
            vo.setId(row.getId());
            vo.setItemId(row.getItemId());
            Item item = items.get(row.getItemId());
            if (item != null) {
                vo.setItemCode(item.getItemCode());
                vo.setItemName(item.getItemName());
                vo.setUnit(item.getUnit());
            }
            vo.setWarehouseId(row.getWarehouseId());
            Warehouse warehouse = warehouses.get(row.getWarehouseId());
            vo.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());
            vo.setQuantity(row.getQuantity());
            vo.setAvgCost(row.getAvgCost());
            vo.setTotalCost(row.getTotalCost());
            vo.setLastCalcDate(row.getLastCalcDate());
            return vo;
        }).toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public int generate() {
        List<Inventory> stocks = inventoryMapper.selectList(new QueryWrapper<>());
        Map<Long, Item> items = support.items(stocks.stream()
                .map(Inventory::getItemId).collect(Collectors.toSet()));
        Map<String, BigDecimal> quantities = new HashMap<>();
        Map<String, Long[]> keys = new HashMap<>();
        for (Inventory stock : stocks) {
            String key = stock.getItemId() + "|" + stock.getWarehouseId();
            quantities.merge(key, nvl(stock.getQuantity()), BigDecimal::add);
            keys.putIfAbsent(key, new Long[]{stock.getItemId(), stock.getWarehouseId()});
        }
        remove(new QueryWrapper<>());
        LocalDate today = LocalDate.now();
        List<InventoryCost> rows = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : quantities.entrySet()) {
            Long[] key = keys.get(entry.getKey());
            Item item = items.get(key[0]);
            BigDecimal avgCost = item == null ? BigDecimal.ZERO
                    : (item.getCostPrice() != null ? item.getCostPrice() : nvl(item.getPurchasePrice()));
            BigDecimal total = entry.getValue().multiply(avgCost).setScale(2, RoundingMode.HALF_UP);
            InventoryCost cost = new InventoryCost();
            cost.setRecordId(RecordIdGenerator.generate("inventory_cost",
                    key[0] + "|" + key[1] + "|" + today));
            cost.setItemId(key[0]);
            cost.setWarehouseId(key[1]);
            cost.setQuantity(entry.getValue());
            cost.setAvgCost(avgCost);
            cost.setTotalCost(total);
            cost.setLastCalcDate(today);
            rows.add(cost);
        }
        if (!rows.isEmpty()) {
            saveBatch(rows);
        }
        return rows.size();
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
