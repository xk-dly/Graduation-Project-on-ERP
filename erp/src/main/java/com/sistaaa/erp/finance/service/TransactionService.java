package com.sistaaa.erp.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.TransactionDTO;
import com.sistaaa.erp.finance.entity.FinancialTransaction;
import com.sistaaa.erp.finance.vo.TransactionVO;

public interface TransactionService extends IService<FinancialTransaction> {

    PageResult<TransactionVO> pageTransactions(FinanceQueryDTO query);

    TransactionVO createTransaction(TransactionDTO dto);

    TransactionVO updateTransaction(Long id, TransactionDTO dto);

    void deleteTransaction(Long id);
}
