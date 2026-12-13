package com.sistaaa.erp.finance.service;

import java.util.List;
import java.util.Map;

public interface FinanceReferenceService {

    List<Map<String, Object>> salesOrders();

    List<Map<String, Object>> customers();
}
