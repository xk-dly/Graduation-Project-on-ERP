package com.sistaaa.erp.production.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.inventory.dto.OutboundDTO;
import com.sistaaa.erp.inventory.dto.OutboundItemDTO;
import com.sistaaa.erp.inventory.service.InventoryService;
import com.sistaaa.erp.inventory.service.InventorySupport;
import com.sistaaa.erp.inventory.service.OutboundService;
import com.sistaaa.erp.inventory.vo.InventoryVO;
import com.sistaaa.erp.masterdata.entity.Bom;
import com.sistaaa.erp.masterdata.entity.BomItem;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.mapper.BomItemMapper;
import com.sistaaa.erp.masterdata.mapper.MasterBomMapper;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.dto.WorkOrderDTO;
import com.sistaaa.erp.production.entity.ProductionReport;
import com.sistaaa.erp.production.entity.WorkOrder;
import com.sistaaa.erp.production.entity.WorkOrderCompletion;
import com.sistaaa.erp.production.entity.WorkOrderMaterial;
import com.sistaaa.erp.production.mapper.ProductionReportMapper;
import com.sistaaa.erp.production.mapper.WorkOrderCompletionMapper;
import com.sistaaa.erp.production.mapper.WorkOrderMapper;
import com.sistaaa.erp.production.mapper.WorkOrderMaterialMapper;
import com.sistaaa.erp.production.service.ProductionSupport;
import com.sistaaa.erp.production.service.WorkOrderService;
import com.sistaaa.erp.production.vo.SalesShortageVO;
import com.sistaaa.erp.production.vo.WorkOrderMaterialVO;
import com.sistaaa.erp.production.vo.WorkOrderVO;
import com.sistaaa.erp.sales.entity.Customer;
import com.sistaaa.erp.sales.entity.SalesOrder;
import com.sistaaa.erp.sales.entity.SoItem;
import com.sistaaa.erp.sales.mapper.CustomerMapper;
import com.sistaaa.erp.sales.mapper.SalesOrderMapper;
import com.sistaaa.erp.sales.mapper.SoItemMapper;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WorkOrderServiceImpl extends ServiceImpl<WorkOrderMapper, WorkOrder>
        implements WorkOrderService {

    private static final String[] STATUS_TEXT = {"待下达", "已下达", "生产中", "已完工", "已取消"};
    private static final String[] PRIORITY_TEXT = {"", "普通", "紧急"};

    private final WorkOrderMaterialMapper materialMapper;
    private final WorkOrderCompletionMapper completionMapper;
    private final ProductionReportMapper reportMapper;
    private final MasterBomMapper bomMapper;
    private final BomItemMapper bomItemMapper;
    private final CodingRuleService codingRuleService;
    private final ProductionSupport support;
    private final InventoryService inventoryService;
    private final InventorySupport inventorySupport;
    private final OutboundService outboundService;
    private final SalesOrderMapper salesOrderMapper;
    private final SoItemMapper soItemMapper;
    private final CustomerMapper customerMapper;

    public WorkOrderServiceImpl(WorkOrderMaterialMapper materialMapper,
                                WorkOrderCompletionMapper completionMapper,
                                ProductionReportMapper reportMapper,
                                MasterBomMapper bomMapper,
                                BomItemMapper bomItemMapper,
                                CodingRuleService codingRuleService,
                                ProductionSupport support,
                                InventoryService inventoryService,
                                InventorySupport inventorySupport,
                                OutboundService outboundService,
                                SalesOrderMapper salesOrderMapper,
                                SoItemMapper soItemMapper,
                                CustomerMapper customerMapper) {
        this.materialMapper = materialMapper;
        this.completionMapper = completionMapper;
        this.reportMapper = reportMapper;
        this.bomMapper = bomMapper;
        this.bomItemMapper = bomItemMapper;
        this.codingRuleService = codingRuleService;
        this.support = support;
        this.inventoryService = inventoryService;
        this.inventorySupport = inventorySupport;
        this.outboundService = outboundService;
        this.salesOrderMapper = salesOrderMapper;
        this.soItemMapper = soItemMapper;
        this.customerMapper = customerMapper;
    }

    @Override
    public PageResult<WorkOrderVO> pageWorkOrders(ProductionQueryDTO query) {
        QueryWrapper<WorkOrder> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("order_no", query.getKeyword().trim());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getPriority() != null) {
            wrapper.eq("priority", query.getPriority());
        }
        if (query.getProductId() != null) {
            wrapper.eq("product_id", query.getProductId());
        }
        if (query.getDeptId() != null) {
            wrapper.eq("dept_id", query.getDeptId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("planned_start_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("planned_start_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<WorkOrder> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<WorkOrder> rows = result.getRecords();
        Map<Long, BigDecimal[]> completionStats = completionStats(rows.stream()
                .map(WorkOrder::getId).collect(Collectors.toSet()));
        Map<Long, BigDecimal[]> reportStats = reportStats(rows.stream()
                .map(WorkOrder::getId).collect(Collectors.toSet()));
        List<WorkOrderVO> list = rows.stream()
                .map(row -> toVO(row, null, completionStats.get(row.getId()),
                        reportStats.get(row.getId()),
                        support.items(List.of(row.getProductId())),
                        support.depts(List.of(row.getDeptId() == null ? 0L : row.getDeptId())),
                        support.employees(List.of(row.getOperatorId() == null ? 0L : row.getOperatorId())),
                        Collections.emptyMap(), Collections.emptyMap()))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public WorkOrderVO getWorkOrder(Long id) {
        WorkOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        List<WorkOrderMaterial> materials = materialMapper.selectList(new QueryWrapper<WorkOrderMaterial>()
                .eq("work_order_id", id).orderByAsc("id"));
        Map<Long, Item> items = support.items(materials.stream()
                .map(WorkOrderMaterial::getItemId).toList());
        Map<Long, BigDecimal> available = new HashMap<>();
        for (WorkOrderMaterial material : materials) {
            BigDecimal sum = inventoryService.listStock(null, material.getItemId()).stream()
                    .map(InventoryVO::getAvailableQuantity)
                    .map(value -> value == null ? BigDecimal.ZERO : value)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            available.put(material.getItemId(), sum);
        }
        Bom bom = order.getBomId() == null ? null : bomMapper.selectById(order.getBomId());
        return toVO(order, materials,
                completionStats(Set.of(id)).get(id), reportStats(Set.of(id)).get(id),
                support.items(List.of(order.getProductId())),
                support.depts(List.of(order.getDeptId() == null ? 0L : order.getDeptId())),
                support.employees(List.of(order.getOperatorId() == null ? 0L : order.getOperatorId())),
                available, items);
    }

    @Override
    @Transactional
    public WorkOrderVO createWorkOrder(WorkOrderDTO dto) {
        support.requireItem(dto.getProductId());
        WorkOrder order = new WorkOrder();
        String no = dto.getOrderNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("work_orders");
        }
        if (count(new QueryWrapper<WorkOrder>().eq("order_no", no)) > 0) {
            throw new ServiceException("生产工单号已存在");
        }
        order.setRecordId(RecordIdGenerator.generate("work_orders", no));
        order.setOrderNo(no);
        apply(order, dto);
        order.setStatus(0);
        save(order);
        expandMaterials(order);
        updateById(order);
        return getWorkOrder(order.getId());
    }

    @Override
    @Transactional
    public WorkOrderVO updateWorkOrder(Long id, WorkOrderDTO dto) {
        WorkOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        if (order.getStatus() != 0) {
            throw new ServiceException("只有待下达的工单可以修改");
        }
        support.requireItem(dto.getProductId());
        if (StringUtils.hasText(dto.getOrderNo()) && !dto.getOrderNo().equals(order.getOrderNo())
                && count(new QueryWrapper<WorkOrder>().eq("order_no", dto.getOrderNo())) > 0) {
            throw new ServiceException("生产工单号已存在");
        }
        if (StringUtils.hasText(dto.getOrderNo())) {
            order.setOrderNo(dto.getOrderNo());
        }
        apply(order, dto);
        updateById(order);
        materialMapper.delete(new QueryWrapper<WorkOrderMaterial>().eq("work_order_id", id));
        expandMaterials(order);
        updateById(order);
        return getWorkOrder(id);
    }

    @Override
    @Transactional
    public void deleteWorkOrder(Long id) {
        WorkOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 4) {
            throw new ServiceException("只有待下达或已取消的工单可以删除");
        }
        materialMapper.delete(new QueryWrapper<WorkOrderMaterial>().eq("work_order_id", id));
        removeById(id);
    }

    @Override
    @Transactional
    public WorkOrderVO releaseWorkOrder(Long id) {
        WorkOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        if (order.getStatus() != 0) {
            throw new ServiceException("只有待下达的工单可以下达");
        }
        order.setStatus(1);
        updateById(order);
        return getWorkOrder(id);
    }

    @Override
    @Transactional
    public WorkOrderVO startWorkOrder(Long id) {
        WorkOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        if (order.getStatus() != 1) {
            throw new ServiceException("只有已下达的工单可以开始生产");
        }
        order.setStatus(2);
        if (order.getActualStartDate() == null) {
            order.setActualStartDate(LocalDate.now());
        }
        updateById(order);
        return getWorkOrder(id);
    }

    @Override
    @Transactional
    public WorkOrderVO cancelWorkOrder(Long id) {
        WorkOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new ServiceException("只有待下达或已下达的工单可以取消");
        }
        order.setStatus(4);
        updateById(order);
        return getWorkOrder(id);
    }

    @Override
    @Transactional
    public com.sistaaa.erp.inventory.vo.OutboundOrderVO issueMaterials(Long id, Long warehouseId) {
        WorkOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new ServiceException("只有已下达或生产中的工单可以领料");
        }
        if (warehouseId == null) {
            throw new ServiceException("请选择领料仓库");
        }
        WarehouseLocation location = inventorySupport.firstLocation(warehouseId);
        if (location == null) {
            throw new ServiceException("所选仓库没有启用的库位，请先维护库位");
        }
        List<WorkOrderMaterial> materials = materialMapper.selectList(new QueryWrapper<WorkOrderMaterial>()
                .eq("work_order_id", id));
        List<OutboundItemDTO> items = new ArrayList<>();
        List<WorkOrderMaterial> issuing = new ArrayList<>();
        for (WorkOrderMaterial material : materials) {
            BigDecimal remaining = nvl(material.getRequiredQuantity())
                    .subtract(nvl(material.getIssuedQuantity()));
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            OutboundItemDTO item = new OutboundItemDTO();
            item.setItemId(material.getItemId());
            item.setLocationId(location.getId());
            item.setBatchNo("");
            item.setQuantity(remaining);
            item.setUnitCost(material.getUnitCost());
            item.setRemark("生产工单 " + order.getOrderNo() + " 领料");
            items.add(item);
            issuing.add(material);
        }
        if (items.isEmpty()) {
            throw new ServiceException("工单物料已全部领齐");
        }
        OutboundDTO outbound = new OutboundDTO();
        outbound.setOutboundType(1);
        outbound.setWarehouseId(warehouseId);
        outbound.setOutboundDate(LocalDate.now());
        outbound.setSourceOrderId(order.getId());
        outbound.setSourceOrderNo(order.getOrderNo());
        outbound.setDeptId(order.getDeptId());
        outbound.setOperatorId(order.getOperatorId());
        outbound.setRemark("生产工单 " + order.getOrderNo() + " BOM 展开领料");
        outbound.setItems(items);
        com.sistaaa.erp.inventory.vo.OutboundOrderVO result = outboundService.createOutbound(outbound);
        for (WorkOrderMaterial material : issuing) {
            material.setIssuedQuantity(nvl(material.getIssuedQuantity())
                    .add(nvl(material.getRequiredQuantity()).subtract(nvl(material.getIssuedQuantity()))));
            materialMapper.updateById(material);
        }
        return result;
    }

    private void apply(WorkOrder order, WorkOrderDTO dto) {
        LoginUser user = LoginUserContext.getOrThrow();
        order.setProductId(dto.getProductId());
        order.setBomId(dto.getBomId());
        order.setSalesOrderId(dto.getSalesOrderId());
        order.setQuantity(dto.getQuantity());
        order.setPlannedStartDate(dto.getPlannedStartDate());
        order.setPlannedEndDate(dto.getPlannedEndDate());
        order.setPriority(dto.getPriority() == null ? 1 : dto.getPriority());
        order.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        order.setOperatorId(dto.getOperatorId() == null ? user.getEmployeeId() : dto.getOperatorId());
        order.setRemark(dto.getRemark());
    }

    private void expandMaterials(WorkOrder order) {
        Bom bom = null;
        if (order.getBomId() != null) {
            bom = bomMapper.selectById(order.getBomId());
        }
        if (bom == null) {
            bom = bomMapper.selectOne(new QueryWrapper<Bom>()
                    .eq("parent_item_id", order.getProductId())
                    .eq("status", 1)
                    .orderByDesc("id")
                    .last("LIMIT 1"));
        }
        if (bom == null) {
            order.setBomId(null);
            return;
        }
        order.setBomId(bom.getId());
        BigDecimal output = bom.getOutputQty() == null || bom.getOutputQty().compareTo(BigDecimal.ZERO) <= 0
                ? BigDecimal.ONE : bom.getOutputQty();
        BigDecimal factor = order.getQuantity().divide(output, 6, RoundingMode.HALF_UP);
        List<BomItem> lines = bomItemMapper.selectList(new QueryWrapper<BomItem>()
                .eq("bom_id", bom.getId()).orderByAsc("id"));
        for (BomItem line : lines) {
            BigDecimal required = line.getQuantity().multiply(factor);
            if (line.getLossRate() != null) {
                required = required.multiply(BigDecimal.ONE.add(
                        line.getLossRate().divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)));
            }
            required = required.setScale(4, RoundingMode.HALF_UP);
            Item item = support.requireItem(line.getChildItemId());
            BigDecimal cost = item.getCostPrice() != null ? item.getCostPrice()
                    : (item.getPurchasePrice() == null ? BigDecimal.ZERO : item.getPurchasePrice());
            WorkOrderMaterial row = new WorkOrderMaterial();
            row.setRecordId(RecordIdGenerator.generate("work_order_materials",
                    order.getOrderNo() + "|" + line.getChildItemId()));
            row.setWorkOrderId(order.getId());
            row.setItemId(line.getChildItemId());
            row.setRequiredQuantity(required);
            row.setIssuedQuantity(BigDecimal.ZERO);
            row.setConsumedQuantity(BigDecimal.ZERO);
            row.setLossQuantity(BigDecimal.ZERO);
            row.setUnitCost(cost);
            row.setAmount(cost.multiply(required).setScale(2, RoundingMode.HALF_UP));
            row.setRemark("BOM 展开");
            materialMapper.insert(row);
        }
    }

    @Override
    public List<SalesShortageVO> salesShortage() {
        List<SalesOrder> salesOrders = salesOrderMapper.selectList(new QueryWrapper<SalesOrder>()
                .in("status", 1, 2).orderByDesc("id"));
        if (salesOrders.isEmpty()) {
            return List.of();
        }
        Map<Long, SalesOrder> orderMap = salesOrders.stream()
                .collect(Collectors.toMap(SalesOrder::getId, order -> order, (a, b) -> a));
        List<SoItem> soItems = soItemMapper.selectList(new QueryWrapper<SoItem>()
                .in("order_id", orderMap.keySet()));
        if (soItems.isEmpty()) {
            return List.of();
        }
        Set<Long> itemIds = soItems.stream().map(SoItem::getItemId).collect(Collectors.toSet());
        Map<Long, Item> itemMap = support.items(new ArrayList<>(itemIds));

        Map<Long, BigDecimal> availableByItem = new HashMap<>();
        for (Long itemId : itemIds) {
            BigDecimal sum = inventoryService.listStock(null, itemId).stream()
                    .map(InventoryVO::getAvailableQuantity)
                    .map(this::nvl)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            availableByItem.put(itemId, sum);
        }

        List<WorkOrder> activeOrders = list(new QueryWrapper<WorkOrder>().in("status", 0, 1, 2));
        Map<Long, BigDecimal[]> completionStats = completionStats(activeOrders.stream()
                .map(WorkOrder::getId).collect(Collectors.toSet()));
        Map<Long, BigDecimal> inProductionByProduct = new HashMap<>();
        for (WorkOrder workOrder : activeOrders) {
            BigDecimal[] stats = completionStats.get(workOrder.getId());
            BigDecimal completed = stats == null ? BigDecimal.ZERO : stats[0];
            BigDecimal remain = nvl(workOrder.getQuantity()).subtract(nvl(completed));
            if (remain.compareTo(BigDecimal.ZERO) > 0) {
                inProductionByProduct.merge(workOrder.getProductId(), remain, BigDecimal::add);
            }
        }

        Set<Long> customerIds = salesOrders.stream().map(SalesOrder::getCustomerId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> customerNames = new HashMap<>();
        if (!customerIds.isEmpty()) {
            for (Customer customer : customerMapper.selectBatchIds(customerIds)) {
                customerNames.put(customer.getId(), customer.getCustomerName());
            }
        }

        List<SalesShortageVO> result = new ArrayList<>();
        for (SoItem soItem : soItems) {
            SalesOrder order = orderMap.get(soItem.getOrderId());
            if (order == null) {
                continue;
            }
            BigDecimal ordered = nvl(soItem.getQuantity());
            BigDecimal shipped = nvl(soItem.getShippedQuantity());
            BigDecimal remain = ordered.subtract(shipped);
            if (remain.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal available = availableByItem.getOrDefault(soItem.getItemId(), BigDecimal.ZERO);
            BigDecimal inProduction = inProductionByProduct.getOrDefault(soItem.getItemId(), BigDecimal.ZERO);
            BigDecimal suggested = remain.subtract(available).subtract(inProduction);
            if (suggested.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            SalesShortageVO vo = new SalesShortageVO();
            vo.setSalesOrderId(order.getId());
            vo.setSalesOrderNo(order.getOrderNo());
            vo.setCustomerId(order.getCustomerId());
            vo.setCustomerName(customerNames.get(order.getCustomerId()));
            vo.setExpectedDate(order.getExpectedDate());
            vo.setItemId(soItem.getItemId());
            Item item = itemMap.get(soItem.getItemId());
            if (item != null) {
                vo.setItemCode(item.getItemCode());
                vo.setItemName(item.getItemName());
                vo.setUnit(item.getUnit());
            }
            vo.setOrderQuantity(ordered);
            vo.setShippedQuantity(shipped);
            vo.setOrderedRemaining(remain);
            vo.setAvailableStock(available);
            vo.setInProductionQuantity(inProduction);
            vo.setSuggestedQuantity(suggested);
            result.add(vo);
        }
        return result;
    }

    private Map<Long, BigDecimal[]> completionStats(Set<Long> workOrderIds) {
        if (workOrderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return completionMapper.selectList(new QueryWrapper<WorkOrderCompletion>()
                        .in("work_order_id", workOrderIds))
                .stream().collect(Collectors.groupingBy(WorkOrderCompletion::getWorkOrderId,
                        Collectors.reducing(new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO},
                                row -> new BigDecimal[]{nvl(row.getQuantity()), nvl(row.getQualifiedQuantity())},
                                (a, b) -> new BigDecimal[]{a[0].add(b[0]), a[1].add(b[1])})));
    }

    private Map<Long, BigDecimal[]> reportStats(Set<Long> workOrderIds) {
        if (workOrderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return reportMapper.selectList(new QueryWrapper<ProductionReport>()
                        .in("work_order_id", workOrderIds))
                .stream().collect(Collectors.groupingBy(ProductionReport::getWorkOrderId,
                        Collectors.reducing(new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO},
                                row -> new BigDecimal[]{nvl(row.getGoodQuantity()),
                                        nvl(row.getBadQuantity()), nvl(row.getWorkHours())},
                                (a, b) -> new BigDecimal[]{a[0].add(b[0]), a[1].add(b[1]), a[2].add(b[2])})));
    }

    private WorkOrderVO toVO(WorkOrder row,
                             List<WorkOrderMaterial> materials,
                             BigDecimal[] completionStat,
                             BigDecimal[] reportStat,
                             Map<Long, Item> products,
                             Map<Long, SysDept> depts,
                             Map<Long, Employee> employees,
                             Map<Long, BigDecimal> available,
                             Map<Long, Item> materialItems) {
        WorkOrderVO vo = new WorkOrderVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setOrderNo(row.getOrderNo());
        vo.setProductId(row.getProductId());
        Item product = products.get(row.getProductId());
        if (product != null) {
            vo.setProductCode(product.getItemCode());
            vo.setProductName(product.getItemName());
            vo.setUnit(product.getUnit());
        }
        vo.setBomId(row.getBomId());
        Bom bom = row.getBomId() == null ? null : bomMapper.selectById(row.getBomId());
        vo.setBomCode(bom == null ? null : bom.getBomCode());
        vo.setSalesOrderId(row.getSalesOrderId());
        vo.setQuantity(row.getQuantity());
        vo.setPlannedStartDate(row.getPlannedStartDate());
        vo.setPlannedEndDate(row.getPlannedEndDate());
        vo.setActualStartDate(row.getActualStartDate());
        vo.setActualEndDate(row.getActualEndDate());
        vo.setStatus(row.getStatus());
        vo.setStatusText(statusText(row.getStatus()));
        vo.setPriority(row.getPriority());
        vo.setPriorityText(priorityText(row.getPriority()));
        vo.setDeptId(row.getDeptId());
        SysDept dept = row.getDeptId() == null ? null : depts.get(row.getDeptId());
        vo.setDeptName(dept == null ? null : dept.getDeptName());
        vo.setOperatorId(row.getOperatorId());
        Employee operator = row.getOperatorId() == null ? null : employees.get(row.getOperatorId());
        vo.setOperatorName(operator == null ? null : operator.getName());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());

        BigDecimal completed = completionStat == null ? BigDecimal.ZERO : completionStat[0];
        vo.setCompletedQuantity(completed);
        if (reportStat != null) {
            vo.setGoodQuantity(reportStat[0]);
            vo.setBadQuantity(reportStat[1]);
            vo.setWorkHours(reportStat[2]);
        } else {
            vo.setGoodQuantity(BigDecimal.ZERO);
            vo.setBadQuantity(BigDecimal.ZERO);
            vo.setWorkHours(BigDecimal.ZERO);
        }
        vo.setProgressPct(row.getQuantity() == null || row.getQuantity().compareTo(BigDecimal.ZERO) <= 0
                ? BigDecimal.ZERO
                : completed.multiply(BigDecimal.valueOf(100))
                .divide(row.getQuantity(), 2, RoundingMode.HALF_UP));

        if (materials != null) {
            List<WorkOrderMaterialVO> materialVOs = new ArrayList<>();
            for (WorkOrderMaterial material : materials) {
                WorkOrderMaterialVO itemVO = new WorkOrderMaterialVO();
                itemVO.setId(material.getId());
                itemVO.setRecordId(material.getRecordId());
                itemVO.setItemId(material.getItemId());
                Item item = materialItems.get(material.getItemId());
                if (item != null) {
                    itemVO.setItemCode(item.getItemCode());
                    itemVO.setItemName(item.getItemName());
                    itemVO.setUnit(item.getUnit());
                }
                itemVO.setRequiredQuantity(material.getRequiredQuantity());
                itemVO.setIssuedQuantity(material.getIssuedQuantity());
                itemVO.setConsumedQuantity(material.getConsumedQuantity());
                itemVO.setLossQuantity(material.getLossQuantity());
                itemVO.setUnitCost(material.getUnitCost());
                itemVO.setAmount(material.getAmount());
                BigDecimal stock = available.getOrDefault(material.getItemId(), BigDecimal.ZERO);
                itemVO.setAvailableQuantity(stock);
                BigDecimal outstanding = nvl(material.getRequiredQuantity())
                        .subtract(nvl(material.getIssuedQuantity()));
                itemVO.setShortage(stock.compareTo(outstanding) < 0);
                itemVO.setRemark(material.getRemark());
                materialVOs.add(itemVO);
            }
            vo.setMaterials(materialVOs);
        }
        return vo;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String statusText(Integer status) {
        if (status == null || status < 0 || status >= STATUS_TEXT.length) {
            return "-";
        }
        return STATUS_TEXT[status];
    }

    private String priorityText(Integer priority) {
        if (priority == null || priority < 0 || priority >= PRIORITY_TEXT.length) {
            return "-";
        }
        return PRIORITY_TEXT[priority];
    }
}
