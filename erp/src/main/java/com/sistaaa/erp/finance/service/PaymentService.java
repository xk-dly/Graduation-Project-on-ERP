package com.sistaaa.erp.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.PaymentDTO;
import com.sistaaa.erp.finance.entity.PaymentRecord;
import com.sistaaa.erp.finance.vo.PaymentVO;

public interface PaymentService extends IService<PaymentRecord> {

    PageResult<PaymentVO> pagePayments(FinanceQueryDTO query);

    PaymentVO createPayment(PaymentDTO dto);

    void deletePayment(Long id);
}
