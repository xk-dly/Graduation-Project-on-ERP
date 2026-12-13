package com.sistaaa.erp.production.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.inventory.dto.InboundDTO;
import com.sistaaa.erp.inventory.dto.InboundItemDTO;
import com.sistaaa.erp.inventory.service.InboundService;
import com.sistaaa.erp.inventory.service.InventorySupport;
import com.sistaaa.erp.inventory.vo.InboundOrderVO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.production.dto.CompletionDTO;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.entity.WorkOrder;
import com.sistaaa.erp.production.entity.WorkOrderCompletion;
import com.sistaaa.erp.production.mapper.WorkOrderCompletionMapper;
import com.sistaaa.erp.production.mapper.WorkOrderMapper;
import com.sistaaa.erp.production.service.ProductionSupport;
import com.sistaaa.erp.production.service.WorkOrderCompletionService;
import com.sistaaa.erp.production.vo.CompletionVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WorkOrderCompletionServiceImpl
        extends ServiceImpl<WorkOrderCompletionMapper, WorkOrderCompletion>
        implements WorkOrderCompletionService {

    private final WorkOrderMapper workOrderMapper;
    private final CodingRuleService codingRuleService;
    private final ProductionSupport support;
    private final InboundService inboundService;
    private final InventorySupport inventorySupport;

    public WorkOrderCompletionServiceImpl(WorkOrderMapper workOrderMapper,
                                          CodingRuleService codingRuleService,
                                          ProductionSupport support,
                                          InboundService inboundService,
                                          InventorySupport inventorySupport) {
        this.workOrderMapper = workOrderMapper;
        this.codingRuleService = codingRuleService;
        this.support = support;
        this.inboundService = inboundService;
        this.inventorySupport = inventorySupport;
    }

    @Override
    public PageResult<CompletionVO> pageCompletions(ProductionQueryDTO query) {
        QueryWrapper<WorkOrderCompletion> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("completion_no", query.getKeyword().trim());
        }
        if (query.getWorkOrderId() != null) {
            wrapper.eq("work_order_id", query.getWorkOrderId());
        }
        if (query.getProductId() != null) {
            wrapper.eq("product_id", query.getProductId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("completion_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("completion_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<WorkOrderCompletion> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<WorkOrderCompletion> rows = result.getRecords();
        Map<Long, WorkOrder> orders = loadOrders(rows.stream()
                .map(WorkOrderCompletion::getWorkOrderId).collect(Collectors.toSet()));
        Map<Long, Item> items = support.items(rows.stream()
                .map(WorkOrderCompletion::getProductId).collect(Collectors.toSet()));
        Map<Long, Warehouse> warehouses = supportWarehouses(rows);
        Map<Long, WarehouseLocation> locations = supportLocations(rows);
        List<CompletionVO> list = rows.stream()
                .map(row -> toVO(row, orders, items, warehouses, locations))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public CompletionVO getCompletion(Long id) {
        WorkOrderCompletion row = getById(id);
        if (row == null) {
            throw new ServiceException("完工入库记录不存在");
        }
        WorkOrder order = workOrderMapper.selectById(row.getWorkOrderId());
        return toVO(row,
                order == null ? Collections.emptyMap() : Map.of(order.getId(), order),
                support.items(List.of(row.getProductId())),
                supportWarehouses(List.of(row)),
                supportLocations(List.of(row)));
    }

    @Override
    @Transactional
    public CompletionVO createCompletion(CompletionDTO dto) {
        WorkOrder order = workOrderMapper.selectById(dto.getWorkOrderId());
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new ServiceException("只有已下达或生产中的工单可以完工入库");
        }
        BigDecimal completed = nvl(list(new QueryWrapper<WorkOrderCompletion>()
                .eq("work_order_id", order.getId()))
                .stream().map(WorkOrderCompletion::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        BigDecimal remaining = nvl(order.getQuantity()).subtract(completed);
        if (dto.getQuantity().compareTo(remaining) > 0) {
            throw new ServiceException("完工数量超过工单剩余数量：" + remaining.stripTrailingZeros().toPlainString());
        }
        BigDecimal qualified = dto.getQualifiedQuantity() == null
                ? dto.getQuantity() : dto.getQualifiedQuantity();
        if (qualified.compareTo(dto.getQuantity()) > 0) {
            throw new ServiceException("合格数量不能大于完工数量");
        }
        inventorySupport.requireLocation(dto.getLocationId(), dto.getWarehouseId());
        Item product = support.requireItem(order.getProductId());

        String no = dto.getCompletionNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("work_order_completions");
        }
        if (count(new QueryWrapper<WorkOrderCompletion>().eq("completion_no", no)) > 0) {
            throw new ServiceException("完工单号已存在");
        }

        BigDecimal unitCost = product.getCostPrice() == null ? BigDecimal.ZERO : product.getCostPrice();
        InboundItemDTO inboundItem = new InboundItemDTO();
        inboundItem.setItemId(order.getProductId());
        inboundItem.setLocationId(dto.getLocationId());
        inboundItem.setBatchNo("");
        inboundItem.setQuantity(dto.getQuantity());
        inboundItem.setUnitCost(unitCost);
        inboundItem.setRemark("生产完工入库");
        InboundDTO inbound = new InboundDTO();
        inbound.setInboundType(2);
        inbound.setWarehouseId(dto.getWarehouseId());
        inbound.setInboundDate(dto.getCompletionDate());
        inbound.setSourceOrderId(order.getId());
        inbound.setSourceOrderNo(order.getOrderNo());
        inbound.setDeptId(order.getDeptId());
        inbound.setOperatorId(order.getOperatorId());
        inbound.setRemark("工单 " + order.getOrderNo() + " 完工入库");
        inbound.setItems(List.of(inboundItem));
        InboundOrderVO inboundOrder = inboundService.createInbound(inbound);
        inboundService.completeInbound(inboundOrder.getId());

        WorkOrderCompletion completion = new WorkOrderCompletion();
        completion.setRecordId(RecordIdGenerator.generate("work_order_completions", no));
        completion.setCompletionNo(no);
        completion.setWorkOrderId(order.getId());
        completion.setProductId(order.getProductId());
        completion.setWarehouseId(dto.getWarehouseId());
        completion.setLocationId(dto.getLocationId());
        completion.setQuantity(dto.getQuantity());
        completion.setQualifiedQuantity(qualified);
        completion.setCompletionDate(dto.getCompletionDate() == null
                ? LocalDate.now() : dto.getCompletionDate());
        completion.setInboundOrderId(inboundOrder.getId());
        completion.setRemark(dto.getRemark());
        save(completion);

        BigDecimal totalCompleted = completed.add(dto.getQuantity());
        if (order.getActualStartDate() == null) {
            order.setActualStartDate(completion.getCompletionDate());
        }
        if (totalCompleted.compareTo(nvl(order.getQuantity())) >= 0) {
            order.setStatus(3);
            order.setActualEndDate(completion.getCompletionDate());
        } else if (order.getStatus() == 1) {
            order.setStatus(2);
        }
        workOrderMapper.updateById(order);
        return getCompletion(completion.getId());
    }

    private Map<Long, WorkOrder> loadOrders(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return workOrderMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(WorkOrder::getId, java.util.function.Function.identity()));
    }

    private Map<Long, Warehouse> supportWarehouses(Collection<WorkOrderCompletion> rows) {
        return support.warehouses(rows.stream().map(WorkOrderCompletion::getWarehouseId).toList());
    }

    private Map<Long, WarehouseLocation> supportLocations(Collection<WorkOrderCompletion> rows) {
        return support.locations(rows.stream().map(WorkOrderCompletion::getLocationId).toList());
    }

    private CompletionVO toVO(WorkOrderCompletion row,
                              Map<Long, WorkOrder> orders,
                              Map<Long, Item> items,
                              Map<Long, Warehouse> warehouses,
                              Map<Long, WarehouseLocation> locations) {
        CompletionVO vo = new CompletionVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setCompletionNo(row.getCompletionNo());
        vo.setWorkOrderId(row.getWorkOrderId());
        WorkOrder order = orders.get(row.getWorkOrderId());
        vo.setOrderNo(order == null ? null : order.getOrderNo());
        vo.setProductId(row.getProductId());
        Item product = items.get(row.getProductId());
        if (product != null) {
            vo.setProductCode(product.getItemCode());
            vo.setProductName(product.getItemName());
            vo.setUnit(product.getUnit());
        }
        vo.setWarehouseId(row.getWarehouseId());
        Warehouse warehouse = warehouses.get(row.getWarehouseId());
        vo.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());
        vo.setLocationId(row.getLocationId());
        WarehouseLocation location = locations.get(row.getLocationId());
        vo.setLocationCode(location == null ? null : location.getLocationCode());
        vo.setQuantity(row.getQuantity());
        vo.setQualifiedQuantity(row.getQualifiedQuantity());
        vo.setCompletionDate(row.getCompletionDate());
        vo.setInboundOrderId(row.getInboundOrderId());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        return vo;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
