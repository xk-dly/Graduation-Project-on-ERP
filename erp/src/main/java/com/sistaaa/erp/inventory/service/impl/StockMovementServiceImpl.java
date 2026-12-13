package com.sistaaa.erp.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.entity.StockMovement;
import com.sistaaa.erp.inventory.mapper.StockMovementMapper;
import com.sistaaa.erp.inventory.service.InventorySupport;
import com.sistaaa.erp.inventory.service.StockMovementService;
import com.sistaaa.erp.inventory.vo.StockMovementVO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.system.entity.SysUser;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
public class StockMovementServiceImpl extends ServiceImpl<StockMovementMapper, StockMovement>
        implements StockMovementService {

    private static final String[] TYPE_TEXT = {"", "采购入库", "生产入库", "其他入库",
            "生产领料", "销售出库", "其他出库", "盘盈", "盘亏", "调整"};

    private final InventorySupport support;

    public StockMovementServiceImpl(InventorySupport support) {
        this.support = support;
    }

    @Override
    public PageResult<StockMovementVO> pageMovements(InventoryQueryDTO query) {
        QueryWrapper<StockMovement> wrapper = new QueryWrapper<>();
        if (query.getItemId() != null) {
            wrapper.eq("item_id", query.getItemId());
        }
        if (query.getWarehouseId() != null) {
            wrapper.eq("warehouse_id", query.getWarehouseId());
        }
        if (query.getMovementType() != null) {
            wrapper.eq("movement_type", query.getMovementType());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like("reference_no", query.getKeyword().trim())
                    .or().like("remark", query.getKeyword().trim()));
        }
        if (query.getStartDate() != null) {
            wrapper.ge("created_at", query.getStartDate().atStartOfDay());
        }
        if (query.getEndDate() != null) {
            wrapper.lt("created_at", query.getEndDate().plusDays(1).atStartOfDay());
        }
        wrapper.orderByDesc("id");
        Page<StockMovement> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<StockMovement> rows = result.getRecords();

        Map<Long, Item> items = support.items(rows.stream().map(StockMovement::getItemId).toList());
        Map<Long, Warehouse> warehouses = support.warehouses(rows.stream()
                .map(StockMovement::getWarehouseId).toList());
        Map<Long, WarehouseLocation> locations = support.locations(rows.stream()
                .map(StockMovement::getLocationId).toList());
        Map<Long, SysUser> users = support.users(rows.stream()
                .map(StockMovement::getOperatorId).toList());

        List<StockMovementVO> list = rows.stream().map(row -> {
            StockMovementVO vo = new StockMovementVO();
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
            vo.setLocationId(row.getLocationId());
            WarehouseLocation location = locations.get(row.getLocationId());
            vo.setLocationCode(location == null ? null : location.getLocationCode());
            vo.setBatchNo(row.getBatchNo());
            vo.setMovementType(row.getMovementType());
            vo.setMovementTypeText(typeText(row.getMovementType()));
            vo.setQuantity(row.getQuantity());
            vo.setBeforeQuantity(row.getBeforeQuantity());
            vo.setAfterQuantity(row.getAfterQuantity());
            vo.setUnitCost(row.getUnitCost());
            vo.setTotalCost(row.getTotalCost());
            vo.setReferenceType(row.getReferenceType());
            vo.setReferenceId(row.getReferenceId());
            vo.setReferenceNo(row.getReferenceNo());
            vo.setOperatorId(row.getOperatorId());
            SysUser user = row.getOperatorId() == null ? null : users.get(row.getOperatorId());
            vo.setOperatorName(user == null ? null : user.getRealName());
            vo.setRemark(row.getRemark());
            vo.setCreatedAt(row.getCreatedAt());
            return vo;
        }).toList();

        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    private String typeText(Integer type) {
        if (type == null || type < 0 || type >= TYPE_TEXT.length) {
            return "-";
        }
        return TYPE_TEXT[type];
    }
}
