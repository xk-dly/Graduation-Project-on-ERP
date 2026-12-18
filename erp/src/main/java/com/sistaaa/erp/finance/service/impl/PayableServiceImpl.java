package com.sistaaa.erp.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.PayableDTO;
import com.sistaaa.erp.finance.entity.Payable;
import com.sistaaa.erp.finance.entity.PaymentRecord;
import com.sistaaa.erp.finance.mapper.PayableMapper;
import com.sistaaa.erp.finance.mapper.PaymentRecordMapper;
import com.sistaaa.erp.finance.service.FinanceSupport;
import com.sistaaa.erp.finance.service.PayableService;
import com.sistaaa.erp.finance.vo.PayableVO;
import com.sistaaa.erp.inventory.entity.InboundOrder;
import com.sistaaa.erp.inventory.entity.InboundOrderItem;
import com.sistaaa.erp.inventory.mapper.InboundOrderItemMapper;
import com.sistaaa.erp.inventory.mapper.InboundOrderMapper;
import com.sistaaa.erp.masterdata.entity.Supplier;
import com.sistaaa.erp.purchase.entity.GoodsReceipt;
import com.sistaaa.erp.purchase.mapper.GoodsReceiptMapper;
import com.sistaaa.erp.purchase.vo.PurchaseOrderVO;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.purchase.entity.PurchaseOrder;
import com.sistaaa.erp.purchase.service.PurchaseOrderService;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PayableServiceImpl extends ServiceImpl<PayableMapper, Payable>
        implements PayableService {

    private final PaymentRecordMapper paymentMapper;
    private final PurchaseOrderService purchaseOrderService;
    private final FinanceSupport support;
    private final CodingRuleService codingRuleService;
    private final GoodsReceiptMapper goodsReceiptMapper;
    private final InboundOrderMapper inboundOrderMapper;
    private final InboundOrderItemMapper inboundOrderItemMapper;

    public PayableServiceImpl(PaymentRecordMapper paymentMapper,
                              PurchaseOrderService purchaseOrderService,
                              FinanceSupport support,
                              CodingRuleService codingRuleService,
                              GoodsReceiptMapper goodsReceiptMapper,
                              InboundOrderMapper inboundOrderMapper,
                              InboundOrderItemMapper inboundOrderItemMapper) {
        this.paymentMapper = paymentMapper;
        this.purchaseOrderService = purchaseOrderService;
        this.support = support;
        this.codingRuleService = codingRuleService;
        this.goodsReceiptMapper = goodsReceiptMapper;
        this.inboundOrderMapper = inboundOrderMapper;
        this.inboundOrderItemMapper = inboundOrderItemMapper;
    }

    @Override
    public PageResult<PayableVO> pagePayables(FinanceQueryDTO query) {
        QueryWrapper<Payable> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("payable_no", query.getKeyword().trim());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getSupplierId() != null) {
            wrapper.eq("supplier_id", query.getSupplierId());
        }
        if (query.getPurchaseOrderId() != null) {
            wrapper.eq("purchase_order_id", query.getPurchaseOrderId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("due_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("due_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<Payable> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);

        Set<Long> orderIds = result.getRecords().stream()
                .map(Payable::getPurchaseOrderId).collect(Collectors.toSet());
        Map<Long, PurchaseOrder> orders = orderIds.isEmpty() ? Map.of()
                : purchaseOrderService.listByIds(orderIds).stream()
                .collect(Collectors.toMap(PurchaseOrder::getId, row -> row));
        Map<Long, Supplier> suppliers = support.suppliers(result.getRecords().stream()
                .map(Payable::getSupplierId).toList());
        Map<Long, SysDept> depts = support.depts(result.getRecords().stream()
                .map(Payable::getDeptId).toList());

        List<PayableVO> list = result.getRecords().stream()
                .map(row -> toVO(row, orders, suppliers, depts))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PayableVO getPayable(Long id) {
        Payable row = getById(id);
        if (row == null) {
            throw new ServiceException("应付账款不存在");
        }
        PurchaseOrder order = row.getPurchaseOrderId() == null ? null
                : purchaseOrderService.getById(row.getPurchaseOrderId());
        Map<Long, PurchaseOrder> orders = order == null ? Map.of() : Map.of(order.getId(), order);
        return toVO(row, orders,
                support.suppliers(List.of(row.getSupplierId())),
                support.depts(List.of(row.getDeptId() == null ? 0L : row.getDeptId())));
    }

    @Override
    @Transactional
    public PayableVO createPayable(PayableDTO dto) {
        PurchaseOrder order = purchaseOrderService.getById(dto.getPurchaseOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (!order.getSupplierId().equals(dto.getSupplierId())) {
            throw new ServiceException("供应商与采购订单不一致");
        }
        if (support.suppliers(List.of(dto.getSupplierId())).isEmpty()) {
            throw new ServiceException("供应商不存在");
        }
        Payable row = new Payable();
        String no = dto.getPayableNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("payables");
        }
        if (count(new QueryWrapper<Payable>().eq("payable_no", no)) > 0) {
            throw new ServiceException("应付单号已存在");
        }
        row.setRecordId(RecordIdGenerator.generate("payables", no));
        row.setPayableNo(no);
        apply(row, dto);
        row.setPaidAmount(BigDecimal.ZERO);
        row.setStatus(0);
        save(row);
        return getPayable(row.getId());
    }

    @Override
    @Transactional
    public PayableVO createFromPurchaseOrder(Long purchaseOrderId) {
        PurchaseOrder order = purchaseOrderService.getById(purchaseOrderId);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        long exists = count(new QueryWrapper<Payable>()
                .eq("purchase_order_id", purchaseOrderId));
        if (exists > 0) {
            throw new ServiceException("该采购订单已生成应付账款");
        }
        Payable row = new Payable();
        String no = codingRuleService.generateCode("payables");
        row.setRecordId(RecordIdGenerator.generate("payables", no));
        row.setPayableNo(no);
        row.setPurchaseOrderId(purchaseOrderId);
        row.setSupplierId(order.getSupplierId());
        row.setAmount(order.getTotalAmount());
        row.setPaidAmount(BigDecimal.ZERO);
        row.setDueDate(order.getOrderDate() == null
                ? LocalDate.now().plusDays(30) : order.getOrderDate().plusDays(30));
        row.setStatus(0);
        row.setDeptId(order.getDeptId());
        row.setRemark("由采购订单 " + order.getOrderNo() + " 生成");
        save(row);
        return getPayable(row.getId());
    }

    @Override
    @Transactional
    public PayableVO createFromPurchaseOrderIfAbsent(Long purchaseOrderId) {
        Payable existing = getOne(new QueryWrapper<Payable>()
                .eq("purchase_order_id", purchaseOrderId).last("LIMIT 1"));
        if (existing != null) {
            return getPayable(existing.getId());
        }
        return createFromPurchaseOrder(purchaseOrderId);
    }

    @Override
    @Transactional
    public PayableVO createFromPurchaseInbound(Long purchaseOrderId) {
        PurchaseOrder order = purchaseOrderService.getById(purchaseOrderId);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        BigDecimal inboundAmount = nvl(calcInboundAmounts(List.of(purchaseOrderId)).get(purchaseOrderId));
        if (inboundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("该采购订单尚无已完成的采购入库，不能生成应付");
        }
        Payable existing = getOne(new QueryWrapper<Payable>()
                .eq("purchase_order_id", purchaseOrderId).last("LIMIT 1"));
        if (existing == null) {
            Payable row = new Payable();
            String no = codingRuleService.generateCode("payables");
            row.setRecordId(RecordIdGenerator.generate("payables", no));
            row.setPayableNo(no);
            row.setPurchaseOrderId(purchaseOrderId);
            row.setSupplierId(order.getSupplierId());
            row.setAmount(inboundAmount);
            row.setPaidAmount(BigDecimal.ZERO);
            row.setDueDate(order.getOrderDate() == null
                    ? LocalDate.now().plusDays(30) : order.getOrderDate().plusDays(30));
            row.setStatus(0);
            row.setDeptId(order.getDeptId());
            row.setRemark("由采购订单 " + order.getOrderNo() + " 已入库金额生成");
            save(row);
            return getPayable(row.getId());
        }
        BigDecimal payableAmount = nvl(existing.getAmount());
        if (payableAmount.compareTo(inboundAmount) >= 0) {
            throw new ServiceException("该采购订单应付金额已覆盖当前已入库金额，无需重复生成");
        }
        if (nvl(existing.getPaidAmount()).compareTo(BigDecimal.ZERO) > 0) {
            throw new ServiceException("该应付已开始付款，新增入库差额请手动新增应付");
        }
        existing.setAmount(inboundAmount);
        existing.setRemark("按采购订单 " + order.getOrderNo() + " 已入库金额更新");
        updateById(existing);
        return getPayable(existing.getId());
    }

    @Override
    public void fillOrderInboundInfo(List<PurchaseOrderVO> orders) {
        if (orders == null || orders.isEmpty()) {
            return;
        }
        List<Long> orderIds = orders.stream().map(PurchaseOrderVO::getId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, BigDecimal> inboundAmounts = calcInboundAmounts(orderIds);
        Map<Long, Payable> payableMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            List<Payable> payables = baseMapper.selectList(new QueryWrapper<Payable>()
                    .in("purchase_order_id", orderIds).orderByAsc("id"));
            for (Payable payable : payables) {
                payableMap.putIfAbsent(payable.getPurchaseOrderId(), payable);
            }
        }
        for (PurchaseOrderVO vo : orders) {
            BigDecimal inbound = nvl(inboundAmounts.get(vo.getId()));
            vo.setInboundAmount(inbound);
            Payable payable = payableMap.get(vo.getId());
            if (payable != null) {
                vo.setPayableId(payable.getId());
                vo.setPayableAmount(nvl(payable.getAmount()));
                vo.setPayablePaidAmount(nvl(payable.getPaidAmount()));
            }
            boolean canGenerate = false;
            if (inbound.compareTo(BigDecimal.ZERO) > 0
                    && vo.getStatus() != null && vo.getStatus() != 0 && vo.getStatus() != 4) {
                if (payable == null) {
                    canGenerate = true;
                } else if (nvl(payable.getPaidAmount()).compareTo(BigDecimal.ZERO) == 0
                        && nvl(payable.getAmount()).compareTo(inbound) < 0) {
                    canGenerate = true;
                }
            }
            vo.setCanGeneratePayable(canGenerate);
        }
    }

    private Map<Long, BigDecimal> calcInboundAmounts(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<GoodsReceipt> receipts = goodsReceiptMapper.selectList(new QueryWrapper<GoodsReceipt>()
                .in("order_id", orderIds));
        if (receipts.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Long> receiptOrder = new HashMap<>();
        for (GoodsReceipt receipt : receipts) {
            receiptOrder.put(receipt.getId(), receipt.getOrderId());
        }
        List<InboundOrder> inbounds = inboundOrderMapper.selectList(new QueryWrapper<InboundOrder>()
                .eq("inbound_type", 1).eq("status", 2).in("source_order_id", receiptOrder.keySet()));
        Map<Long, Long> inboundToOrder = new HashMap<>();
        for (InboundOrder inbound : inbounds) {
            Long orderId = receiptOrder.get(inbound.getSourceOrderId());
            if (orderId != null) {
                inboundToOrder.put(inbound.getId(), orderId);
            }
        }
        if (inboundToOrder.isEmpty()) {
            return Collections.emptyMap();
        }
        List<InboundOrderItem> items = inboundOrderItemMapper.selectList(new QueryWrapper<InboundOrderItem>()
                .in("inbound_id", inboundToOrder.keySet()));
        Map<Long, BigDecimal> result = new HashMap<>();
        for (InboundOrderItem item : items) {
            Long orderId = inboundToOrder.get(item.getInboundId());
            if (orderId != null) {
                result.merge(orderId, nvl(item.getAmount()), BigDecimal::add);
            }
        }
        return result;
    }

    @Override
    @Transactional
    public PayableVO updatePayable(Long id, PayableDTO dto) {
        Payable row = getById(id);
        if (row == null) {
            throw new ServiceException("应付账款不存在");
        }
        if (nvl(row.getPaidAmount()).compareTo(BigDecimal.ZERO) > 0) {
            throw new ServiceException("已有付款记录的应付账不能修改");
        }
        PurchaseOrder order = purchaseOrderService.getById(dto.getPurchaseOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (StringUtils.hasText(dto.getPayableNo())
                && !dto.getPayableNo().equals(row.getPayableNo())
                && count(new QueryWrapper<Payable>().eq("payable_no", dto.getPayableNo())) > 0) {
            throw new ServiceException("应付单号已存在");
        }
        if (StringUtils.hasText(dto.getPayableNo())) {
            row.setPayableNo(dto.getPayableNo());
        }
        apply(row, dto);
        updateById(row);
        return getPayable(id);
    }

    @Override
    @Transactional
    public void deletePayable(Long id) {
        Payable row = getById(id);
        if (row == null) {
            throw new ServiceException("应付账款不存在");
        }
        if (nvl(row.getPaidAmount()).compareTo(BigDecimal.ZERO) > 0) {
            throw new ServiceException("已有付款记录的应付账不能删除");
        }
        long payments = paymentMapper.selectCount(new QueryWrapper<PaymentRecord>().eq("payable_id", id));
        if (payments > 0) {
            throw new ServiceException("该应付账存在收付款流水，不能删除");
        }
        removeById(id);
    }

    private void apply(Payable row, PayableDTO dto) {
        LoginUser user = LoginUserContext.getOrThrow();
        row.setPurchaseOrderId(dto.getPurchaseOrderId());
        row.setSupplierId(dto.getSupplierId());
        row.setAmount(dto.getAmount());
        row.setDueDate(dto.getDueDate());
        row.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        row.setRemark(dto.getRemark());
    }

    private PayableVO toVO(Payable row,
                           Map<Long, PurchaseOrder> orders,
                           Map<Long, Supplier> suppliers,
                           Map<Long, SysDept> depts) {
        PayableVO vo = new PayableVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setPayableNo(row.getPayableNo());
        vo.setPurchaseOrderId(row.getPurchaseOrderId());
        PurchaseOrder order = row.getPurchaseOrderId() == null ? null : orders.get(row.getPurchaseOrderId());
        vo.setPurchaseOrderNo(order == null ? null : order.getOrderNo());
        vo.setSupplierId(row.getSupplierId());
        Supplier supplier = suppliers.get(row.getSupplierId());
        vo.setSupplierName(supplier == null ? null : supplier.getSupplierName());
        vo.setAmount(row.getAmount());
        vo.setPaidAmount(row.getPaidAmount());
        BigDecimal balance = nvl(row.getAmount()).subtract(nvl(row.getPaidAmount()));
        vo.setBalanceAmount(balance);
        vo.setDueDate(row.getDueDate());
        vo.setStatus(row.getStatus());
        vo.setStatusText(statusText(row, balance));
        vo.setDeptId(row.getDeptId());
        SysDept dept = row.getDeptId() == null ? null : depts.get(row.getDeptId());
        vo.setDeptName(dept == null ? null : dept.getDeptName());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        return vo;
    }

    private String statusText(Payable row, BigDecimal balance) {
        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            return "已付清";
        }
        if (row.getDueDate() != null && row.getDueDate().isBefore(LocalDate.now())) {
            return "逾期";
        }
        if (nvl(row.getPaidAmount()).compareTo(BigDecimal.ZERO) > 0) {
            return "部分付款";
        }
        return "未付";
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
