package com.sistaaa.erp.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.PaymentDTO;
import com.sistaaa.erp.finance.entity.FinancialTransaction;
import com.sistaaa.erp.finance.entity.Payable;
import com.sistaaa.erp.finance.entity.PaymentRecord;
import com.sistaaa.erp.finance.entity.Receivable;
import com.sistaaa.erp.finance.mapper.FinancialTransactionMapper;
import com.sistaaa.erp.finance.mapper.PayableMapper;
import com.sistaaa.erp.finance.mapper.PaymentRecordMapper;
import com.sistaaa.erp.finance.mapper.ReceivableMapper;
import com.sistaaa.erp.finance.service.FinanceSupport;
import com.sistaaa.erp.finance.service.PaymentService;
import com.sistaaa.erp.finance.vo.PaymentVO;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord>
        implements PaymentService {

    private final ReceivableMapper receivableMapper;
    private final PayableMapper payableMapper;
    private final FinancialTransactionMapper transactionMapper;
    private final FinanceSupport support;
    private final CodingRuleService codingRuleService;

    public PaymentServiceImpl(ReceivableMapper receivableMapper,
                              PayableMapper payableMapper,
                              FinancialTransactionMapper transactionMapper,
                              FinanceSupport support,
                              CodingRuleService codingRuleService) {
        this.receivableMapper = receivableMapper;
        this.payableMapper = payableMapper;
        this.transactionMapper = transactionMapper;
        this.support = support;
        this.codingRuleService = codingRuleService;
    }

    @Override
    public PageResult<PaymentVO> pagePayments(FinanceQueryDTO query) {
        QueryWrapper<PaymentRecord> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like("payment_no", query.getKeyword().trim())
                    .or().like("reference_no", query.getKeyword().trim()));
        }
        if (query.getType() != null) {
            wrapper.eq("payment_type", query.getType());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("payment_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("payment_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<PaymentRecord> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<PaymentRecord> rows = result.getRecords();

        Set<Long> receivableIds = rows.stream().map(PaymentRecord::getReceivableId)
                .filter(id -> id != null).collect(Collectors.toSet());
        Set<Long> payableIds = rows.stream().map(PaymentRecord::getPayableId)
                .filter(id -> id != null).collect(Collectors.toSet());
        Map<Long, Receivable> receivables = receivableIds.isEmpty() ? Map.of()
                : receivableMapper.selectBatchIds(receivableIds).stream()
                .collect(Collectors.toMap(Receivable::getId, row -> row));
        Map<Long, Payable> payables = payableIds.isEmpty() ? Map.of()
                : payableMapper.selectBatchIds(payableIds).stream()
                .collect(Collectors.toMap(Payable::getId, row -> row));
        Map<Long, Employee> employees = support.employees(rows.stream()
                .map(PaymentRecord::getOperatorId).toList());

        List<PaymentVO> list = rows.stream()
                .map(row -> toVO(row, receivables, payables, employees))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public PaymentVO createPayment(PaymentDTO dto) {
        LoginUser user = LoginUserContext.getOrThrow();
        PaymentRecord payment = new PaymentRecord();
        String no = codingRuleService.generateCode("payment_records");
        payment.setRecordId(RecordIdGenerator.generate("payment_records", no));
        payment.setPaymentNo(no);
        payment.setPaymentType(dto.getPaymentType());
        payment.setAmount(dto.getAmount());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setPaymentDate(dto.getPaymentDate() == null ? LocalDate.now() : dto.getPaymentDate());
        payment.setOperatorId(dto.getOperatorId() == null ? user.getEmployeeId() : dto.getOperatorId());
        payment.setReferenceNo(dto.getReferenceNo());
        payment.setRemark(dto.getRemark());

        Long deptId = null;
        String relatedType;
        Long relatedId;
        String category;
        if (dto.getPaymentType() == 1) {
            if (dto.getReceivableId() == null) {
                throw new ServiceException("请选择应收账");
            }
            Receivable receivable = receivableMapper.selectById(dto.getReceivableId());
            if (receivable == null) {
                throw new ServiceException("应收账款不存在");
            }
            BigDecimal received = nvl(receivable.getReceivedAmount());
            BigDecimal balance = nvl(receivable.getAmount()).subtract(received);
            if (dto.getAmount().compareTo(balance) > 0) {
                throw new ServiceException("收款金额不能超过应收余额：" + balance.stripTrailingZeros().toPlainString());
            }
            BigDecimal newReceived = received.add(dto.getAmount());
            receivable.setReceivedAmount(newReceived);
            receivable.setStatus(newReceived.compareTo(nvl(receivable.getAmount())) >= 0 ? 2 : 1);
            receivableMapper.updateById(receivable);
            payment.setReceivableId(receivable.getId());
            deptId = receivable.getDeptId();
            relatedType = "receivable";
            relatedId = receivable.getId();
            category = "销售回款";
        } else if (dto.getPaymentType() == 2) {
            if (dto.getPayableId() == null) {
                throw new ServiceException("请选择应付账");
            }
            Payable payable = payableMapper.selectById(dto.getPayableId());
            if (payable == null) {
                throw new ServiceException("应付账款不存在");
            }
            BigDecimal paid = nvl(payable.getPaidAmount());
            BigDecimal balance = nvl(payable.getAmount()).subtract(paid);
            if (dto.getAmount().compareTo(balance) > 0) {
                throw new ServiceException("付款金额不能超过应付余额：" + balance.stripTrailingZeros().toPlainString());
            }
            BigDecimal newPaid = paid.add(dto.getAmount());
            payable.setPaidAmount(newPaid);
            payable.setStatus(newPaid.compareTo(nvl(payable.getAmount())) >= 0 ? 2 : 1);
            payableMapper.updateById(payable);
            payment.setPayableId(payable.getId());
            deptId = payable.getDeptId();
            relatedType = "payable";
            relatedId = payable.getId();
            category = "采购付款";
        } else {
            throw new ServiceException("收付款类型不合法");
        }
        save(payment);

        FinancialTransaction transaction = new FinancialTransaction();
        String transactionNo = codingRuleService.generateCode("financial_transactions");
        transaction.setRecordId(RecordIdGenerator.generate("financial_transactions", transactionNo));
        transaction.setTransactionNo(transactionNo);
        transaction.setTransactionType(dto.getPaymentType());
        transaction.setCategory(category);
        transaction.setAmount(dto.getAmount());
        transaction.setTransactionDate(payment.getPaymentDate());
        transaction.setRelatedType(relatedType);
        transaction.setRelatedId(relatedId);
        transaction.setPaymentRecordId(payment.getId());
        transaction.setDeptId(deptId);
        transaction.setOperatorId(payment.getOperatorId());
        transaction.setRemark(payment.getRemark());
        transactionMapper.insert(transaction);

        return toVO(payment,
                payment.getReceivableId() == null ? Map.of()
                        : Map.of(payment.getReceivableId(), receivableMapper.selectById(payment.getReceivableId())),
                payment.getPayableId() == null ? Map.of()
                        : Map.of(payment.getPayableId(), payableMapper.selectById(payment.getPayableId())),
                support.employees(List.of(payment.getOperatorId() == null ? 0L : payment.getOperatorId())));
    }

    @Override
    @Transactional
    public void deletePayment(Long id) {
        PaymentRecord payment = getById(id);
        if (payment == null) {
            throw new ServiceException("收付款记录不存在");
        }
        if (payment.getReceivableId() != null) {
            Receivable receivable = receivableMapper.selectById(payment.getReceivableId());
            if (receivable != null) {
                BigDecimal received = nvl(receivable.getReceivedAmount()).subtract(nvl(payment.getAmount()));
                if (received.compareTo(BigDecimal.ZERO) < 0) {
                    received = BigDecimal.ZERO;
                }
                receivable.setReceivedAmount(received);
                receivable.setStatus(received.compareTo(BigDecimal.ZERO) <= 0 ? 0
                        : (received.compareTo(nvl(receivable.getAmount())) >= 0 ? 2 : 1));
                receivableMapper.updateById(receivable);
            }
        }
        if (payment.getPayableId() != null) {
            Payable payable = payableMapper.selectById(payment.getPayableId());
            if (payable != null) {
                BigDecimal paid = nvl(payable.getPaidAmount()).subtract(nvl(payment.getAmount()));
                if (paid.compareTo(BigDecimal.ZERO) < 0) {
                    paid = BigDecimal.ZERO;
                }
                payable.setPaidAmount(paid);
                payable.setStatus(paid.compareTo(BigDecimal.ZERO) <= 0 ? 0
                        : (paid.compareTo(nvl(payable.getAmount())) >= 0 ? 2 : 1));
                payableMapper.updateById(payable);
            }
        }
        transactionMapper.delete(new QueryWrapper<FinancialTransaction>()
                .eq("payment_record_id", id));
        removeById(id);
    }

    private PaymentVO toVO(PaymentRecord row,
                           Map<Long, Receivable> receivables,
                           Map<Long, Payable> payables,
                           Map<Long, Employee> employees) {
        PaymentVO vo = new PaymentVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setPaymentNo(row.getPaymentNo());
        vo.setPaymentType(row.getPaymentType());
        vo.setPaymentTypeText(row.getPaymentType() != null && row.getPaymentType() == 1 ? "收款" : "付款");
        vo.setReceivableId(row.getReceivableId());
        Receivable receivable = row.getReceivableId() == null ? null : receivables.get(row.getReceivableId());
        vo.setReceivableNo(receivable == null ? null : receivable.getReceivableNo());
        vo.setPayableId(row.getPayableId());
        Payable payable = row.getPayableId() == null ? null : payables.get(row.getPayableId());
        vo.setPayableNo(payable == null ? null : payable.getPayableNo());
        vo.setAmount(row.getAmount());
        vo.setPaymentMethod(row.getPaymentMethod());
        vo.setPaymentDate(row.getPaymentDate());
        vo.setOperatorId(row.getOperatorId());
        Employee operator = row.getOperatorId() == null ? null : employees.get(row.getOperatorId());
        vo.setOperatorName(operator == null ? null : operator.getName());
        vo.setReferenceNo(row.getReferenceNo());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        return vo;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
