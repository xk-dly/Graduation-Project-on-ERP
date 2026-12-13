package com.sistaaa.erp.finance.service.impl;

import com.sistaaa.erp.finance.mapper.SalesRefMapper;
import com.sistaaa.erp.finance.service.FinanceReferenceService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FinanceReferenceServiceImpl implements FinanceReferenceService {

    private final SalesRefMapper salesRefMapper;

    public FinanceReferenceServiceImpl(SalesRefMapper salesRefMapper) {
        this.salesRefMapper = salesRefMapper;
    }

    @Override
    public List<Map<String, Object>> salesOrders() {
        return salesRefMapper.salesOrders();
    }

    @Override
    public List<Map<String, Object>> customers() {
        return salesRefMapper.customers();
    }
}
