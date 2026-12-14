package com.sistaaa.erp.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.ReceivableDTO;
import com.sistaaa.erp.finance.entity.PaymentRecord;
import com.sistaaa.erp.finance.entity.Receivable;
import com.sistaaa.erp.finance.mapper.PaymentRecordMapper;
import com.sistaaa.erp.finance.mapper.ReceivableMapper;
import com.sistaaa.erp.finance.mapper.SalesRefMapper;
import com.sistaaa.erp.finance.service.FinanceSupport;
import com.sistaaa.erp.finance.service.ReceivableService;
import com.sistaaa.erp.finance.vo.AgingBucketVO;
import com.sistaaa.erp.finance.vo.ReceivableAgingVO;
import com.sistaaa.erp.finance.vo.ReceivableVO;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReceivableServiceImpl extends ServiceImpl<ReceivableMapper, Receivable>
        implements ReceivableService {

    private static final String[] STATUS_TEXT = {"未收", "部分收款", "已收清", "逾期"};

    private final SalesRefMapper salesRefMapper;
    private final PaymentRecordMapper paymentMapper;
    private final FinanceSupport support;
    private final CodingRuleService codingRuleService;

    public ReceivableServiceImpl(SalesRefMapper salesRefMapper,
                                 PaymentRecordMapper paymentMapper,
                                 FinanceSupport support,
                                 CodingRuleService codingRuleService) {
        this.salesRefMapper = salesRefMapper;
        this.paymentMapper = paymentMapper;
        this.support = support;
        this.codingRuleService = codingRuleService;
    }

    @Override
    public PageResult<ReceivableVO> pageReceivables(FinanceQueryDTO query) {
        QueryWrapper<Receivable> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("receivable_no", query.getKeyword().trim());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getCustomerId() != null) {
            wrapper.eq("customer_id", query.getCustomerId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("due_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("due_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<Receivable> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);

        Map<Long, String> orderNos = salesRefMapper.salesOrders().stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row.get("id")).longValue(),
                        row -> String.valueOf(row.get("orderNo"))));
        Map<Long, String> customers = salesRefMapper.customers().stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row.get("id")).longValue(),
                        row -> String.valueOf(row.get("customerName"))));
        Map<Long, SysDept> depts = support.depts(result.getRecords().stream()
                .map(Receivable::getDeptId).toList());

        List<ReceivableVO> list = result.getRecords().stream()
                .map(row -> toVO(row, orderNos, customers, depts))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public ReceivableVO getReceivable(Long id) {
        Receivable row = getById(id);
        if (row == null) {
            throw new ServiceException("应收账款不存在");
        }
        Map<String, Object> order = salesRefMapper.salesOrder(row.getSalesOrderId());
        Map<Long, String> orderNos = order == null ? Map.of()
                : Map.of(row.getSalesOrderId(), String.valueOf(order.get("orderNo")));
        Map<Long, String> customers = salesRefMapper.customers().stream()
                .collect(Collectors.toMap(
                        item -> ((Number) item.get("id")).longValue(),
                        item -> String.valueOf(item.get("customerName"))));
        return toVO(row, orderNos, customers, support.depts(List.of(
                row.getDeptId() == null ? 0L : row.getDeptId())));
    }

    @Override
    @Transactional
    public ReceivableVO createReceivable(ReceivableDTO dto) {
        if (salesRefMapper.salesOrder(dto.getSalesOrderId()) == null) {
            throw new ServiceException("销售订单不存在");
        }
        boolean customerExists = salesRefMapper.customers().stream()
                .anyMatch(row -> ((Number) row.get("id")).longValue() == dto.getCustomerId());
        if (!customerExists) {
            throw new ServiceException("客户不存在");
        }
        Receivable row = new Receivable();
        String no = dto.getReceivableNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("receivables");
        }
        if (count(new QueryWrapper<Receivable>().eq("receivable_no", no)) > 0) {
            throw new ServiceException("应收单号已存在");
        }
        row.setRecordId(RecordIdGenerator.generate("receivables", no));
        row.setReceivableNo(no);
        apply(row, dto);
        row.setReceivedAmount(BigDecimal.ZERO);
        row.setStatus(0);
        save(row);
        return getReceivable(row.getId());
    }

    @Override
    @Transactional
    public ReceivableVO updateReceivable(Long id, ReceivableDTO dto) {
        Receivable row = getById(id);
        if (row == null) {
            throw new ServiceException("应收账款不存在");
        }
        if (nvl(row.getReceivedAmount()).compareTo(BigDecimal.ZERO) > 0) {
            throw new ServiceException("已有收款记录的应收账不能修改");
        }
        if (salesRefMapper.salesOrder(dto.getSalesOrderId()) == null) {
            throw new ServiceException("销售订单不存在");
        }
        if (StringUtils.hasText(dto.getReceivableNo())
                && !dto.getReceivableNo().equals(row.getReceivableNo())
                && count(new QueryWrapper<Receivable>().eq("receivable_no", dto.getReceivableNo())) > 0) {
            throw new ServiceException("应收单号已存在");
        }
        if (StringUtils.hasText(dto.getReceivableNo())) {
            row.setReceivableNo(dto.getReceivableNo());
        }
        apply(row, dto);
        updateById(row);
        return getReceivable(id);
    }

    @Override
    @Transactional
    public void deleteReceivable(Long id) {
        Receivable row = getById(id);
        if (row == null) {
            throw new ServiceException("应收账款不存在");
        }
        if (nvl(row.getReceivedAmount()).compareTo(BigDecimal.ZERO) > 0) {
            throw new ServiceException("已有收款记录的应收账不能删除");
        }
        long payments = paymentMapper.selectCount(new QueryWrapper<PaymentRecord>()
                .eq("receivable_id", id));
        if (payments > 0) {
            throw new ServiceException("该应收账存在收付款流水，不能删除");
        }
        removeById(id);
    }

    @Override
    public ReceivableAgingVO aging() {
        String[] labels = {"未到期", "逾期 1-30 天", "逾期 31-60 天", "逾期 61-90 天", "逾期 90 天以上"};
        BigDecimal[] amounts = new BigDecimal[labels.length];
        long[] counts = new long[labels.length];
        for (int i = 0; i < labels.length; i++) {
            amounts[i] = BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        LocalDate today = LocalDate.now();
        for (Receivable row : list(new QueryWrapper<>())) {
            BigDecimal balance = nvl(row.getAmount()).subtract(nvl(row.getReceivedAmount()));
            if (balance.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            int index = 0;
            if (row.getDueDate() != null && row.getDueDate().isBefore(today)) {
                long days = ChronoUnit.DAYS.between(row.getDueDate(), today);
                if (days <= 30) {
                    index = 1;
                } else if (days <= 60) {
                    index = 2;
                } else if (days <= 90) {
                    index = 3;
                } else {
                    index = 4;
                }
            }
            amounts[index] = amounts[index].add(balance);
            counts[index]++;
            total = total.add(balance);
        }
        List<AgingBucketVO> buckets = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            AgingBucketVO bucket = new AgingBucketVO();
            bucket.setLabel(labels[i]);
            bucket.setAmount(amounts[i]);
            bucket.setCount(counts[i]);
            buckets.add(bucket);
        }
        ReceivableAgingVO vo = new ReceivableAgingVO();
        vo.setTotal(total);
        vo.setBuckets(buckets);
        return vo;
    }

    private void apply(Receivable row, ReceivableDTO dto) {
        LoginUser user = LoginUserContext.getOrThrow();
        row.setSalesOrderId(dto.getSalesOrderId());
        row.setCustomerId(dto.getCustomerId());
        row.setAmount(dto.getAmount());
        row.setDueDate(dto.getDueDate());
        row.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        row.setRemark(dto.getRemark());
    }

    private ReceivableVO toVO(Receivable row,
                              Map<Long, String> orderNos,
                              Map<Long, String> customers,
                              Map<Long, SysDept> depts) {
        ReceivableVO vo = new ReceivableVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setReceivableNo(row.getReceivableNo());
        vo.setSalesOrderId(row.getSalesOrderId());
        vo.setSalesOrderNo(orderNos.get(row.getSalesOrderId()));
        vo.setCustomerId(row.getCustomerId());
        vo.setCustomerName(customers.get(row.getCustomerId()));
        vo.setAmount(row.getAmount());
        vo.setReceivedAmount(row.getReceivedAmount());
        BigDecimal balance = nvl(row.getAmount()).subtract(nvl(row.getReceivedAmount()));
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

    private String statusText(Receivable row, BigDecimal balance) {
        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            return "已收清";
        }
        if (row.getDueDate() != null && row.getDueDate().isBefore(LocalDate.now())) {
            return "逾期";
        }
        if (nvl(row.getReceivedAmount()).compareTo(BigDecimal.ZERO) > 0) {
            return "部分收款";
        }
        return STATUS_TEXT[0];
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
