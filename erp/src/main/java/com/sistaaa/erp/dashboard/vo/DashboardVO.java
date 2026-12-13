package com.sistaaa.erp.dashboard.vo;

import com.sistaaa.erp.finance.vo.FinanceMonthlyVO;
import com.sistaaa.erp.production.vo.WorkOrderProgressVO;
import lombok.Data;

import java.util.List;

@Data
public class DashboardVO {
    private List<TodoItemVO> todos;
    private DashboardKpiVO kpi;
    private List<FinanceMonthlyVO> monthly;
    private List<InventoryAlertVO> inventoryAlerts;
    private List<WorkOrderProgressVO> workOrderProgress;
}
