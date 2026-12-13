package com.sistaaa.erp.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.TransactionDTO;
import com.sistaaa.erp.finance.entity.FinancialTransaction;
import com.sistaaa.erp.finance.mapper.FinancialTransactionMapper;
import com.sistaaa.erp.finance.service.FinanceSupport;
import com.sistaaa.erp.finance.service.TransactionService;
import com.sistaaa.erp.finance.vo.TransactionVO;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class TransactionServiceImpl extends ServiceImpl<FinancialTransactionMapper, FinancialTransaction>
        implements TransactionService {

    private final FinanceSupport support;
    private final CodingRuleService codingRuleService;

    public TransactionServiceImpl(FinanceSupport support, CodingRuleService codingRuleService) {
        this.support = support;
        this.codingRuleService = codingRuleService;
    }

    @Override
    public PageResult<TransactionVO> pageTransactions(FinanceQueryDTO query) {
        QueryWrapper<FinancialTransaction> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like("transaction_no", query.getKeyword().trim())
                    .or().like("category", query.getKeyword().trim()));
        }
        if (query.getType() != null) {
            wrapper.eq("transaction_type", query.getType());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("transaction_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("transaction_date", query.getEndDate());
        }
        wrapper.orderByDesc("transaction_date").orderByDesc("id");
        Page<FinancialTransaction> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<FinancialTransaction> rows = result.getRecords();
        Map<Long, SysDept> depts = support.depts(rows.stream()
                .map(FinancialTransaction::getDeptId).toList());
        Map<Long, Employee> employees = support.employees(rows.stream()
                .map(FinancialTransaction::getOperatorId).toList());
        List<TransactionVO> list = rows.stream()
                .map(row -> toVO(row, depts, employees))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public TransactionVO createTransaction(TransactionDTO dto) {
        FinancialTransaction row = new FinancialTransaction();
        String no = dto.getTransactionNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("financial_transactions");
        }
        if (count(new QueryWrapper<FinancialTransaction>().eq("transaction_no", no)) > 0) {
            throw new ServiceException("收支单号已存在");
        }
        row.setRecordId(RecordIdGenerator.generate("financial_transactions", no));
        row.setTransactionNo(no);
        apply(row, dto);
        save(row);
        return getVO(row.getId());
    }

    @Override
    @Transactional
    public TransactionVO updateTransaction(Long id, TransactionDTO dto) {
        FinancialTransaction row = getById(id);
        if (row == null) {
            throw new ServiceException("收支记录不存在");
        }
        if (row.getPaymentRecordId() != null) {
            throw new ServiceException("收付款自动生成的收支记录不能修改");
        }
        if (StringUtils.hasText(dto.getTransactionNo())
                && !dto.getTransactionNo().equals(row.getTransactionNo())
                && count(new QueryWrapper<FinancialTransaction>()
                .eq("transaction_no", dto.getTransactionNo())) > 0) {
            throw new ServiceException("收支单号已存在");
        }
        if (StringUtils.hasText(dto.getTransactionNo())) {
            row.setTransactionNo(dto.getTransactionNo());
        }
        apply(row, dto);
        updateById(row);
        return getVO(id);
    }

    @Override
    @Transactional
    public void deleteTransaction(Long id) {
        FinancialTransaction row = getById(id);
        if (row == null) {
            throw new ServiceException("收支记录不存在");
        }
        if (row.getPaymentRecordId() != null) {
            throw new ServiceException("收付款自动生成的收支记录请在收付款管理中删除");
        }
        removeById(id);
    }

    private void apply(FinancialTransaction row, TransactionDTO dto) {
        if (dto.getTransactionType() != 1 && dto.getTransactionType() != 2) {
            throw new ServiceException("收支类型不合法");
        }
        LoginUser user = LoginUserContext.getOrThrow();
        row.setTransactionType(dto.getTransactionType());
        row.setCategory(dto.getCategory());
        row.setAmount(dto.getAmount());
        row.setTransactionDate(dto.getTransactionDate() == null
                ? LocalDate.now() : dto.getTransactionDate());
        row.setRelatedType(dto.getRelatedType());
        row.setRelatedId(dto.getRelatedId());
        row.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        row.setOperatorId(dto.getOperatorId() == null ? user.getEmployeeId() : dto.getOperatorId());
        row.setRemark(dto.getRemark());
    }

    private TransactionVO getVO(Long id) {
        FinancialTransaction row = getById(id);
        return toVO(row,
                support.depts(List.of(row.getDeptId() == null ? 0L : row.getDeptId())),
                support.employees(List.of(row.getOperatorId() == null ? 0L : row.getOperatorId())));
    }

    private TransactionVO toVO(FinancialTransaction row,
                               Map<Long, SysDept> depts,
                               Map<Long, Employee> employees) {
        TransactionVO vo = new TransactionVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setTransactionNo(row.getTransactionNo());
        vo.setTransactionType(row.getTransactionType());
        vo.setTransactionTypeText(row.getTransactionType() != null && row.getTransactionType() == 1
                ? "收入" : "支出");
        vo.setCategory(row.getCategory());
        vo.setAmount(row.getAmount());
        vo.setTransactionDate(row.getTransactionDate());
        vo.setRelatedType(row.getRelatedType());
        vo.setRelatedId(row.getRelatedId());
        vo.setPaymentRecordId(row.getPaymentRecordId());
        vo.setDeptId(row.getDeptId());
        SysDept dept = row.getDeptId() == null ? null : depts.get(row.getDeptId());
        vo.setDeptName(dept == null ? null : dept.getDeptName());
        vo.setOperatorId(row.getOperatorId());
        Employee operator = row.getOperatorId() == null ? null : employees.get(row.getOperatorId());
        vo.setOperatorName(operator == null ? null : operator.getName());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        return vo;
    }
}
