package com.sistaaa.erp.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.ReceivableDTO;
import com.sistaaa.erp.finance.entity.Receivable;
import com.sistaaa.erp.finance.vo.ReceivableAgingVO;
import com.sistaaa.erp.finance.vo.ReceivableVO;

public interface ReceivableService extends IService<Receivable> {

    PageResult<ReceivableVO> pageReceivables(FinanceQueryDTO query);

    ReceivableVO getReceivable(Long id);

    ReceivableVO createReceivable(ReceivableDTO dto);

    ReceivableVO updateReceivable(Long id, ReceivableDTO dto);

    void deleteReceivable(Long id);

    ReceivableAgingVO aging();
}
