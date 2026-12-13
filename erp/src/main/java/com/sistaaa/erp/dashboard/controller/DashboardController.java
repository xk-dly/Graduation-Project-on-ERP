package com.sistaaa.erp.dashboard.controller;

import com.sistaaa.erp.dashboard.service.DashboardService;
import com.sistaaa.erp.dashboard.vo.DashboardVO;
import com.sistaaa.erp.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public Result<DashboardVO> summary() {
        return Result.success(dashboardService.summary());
    }
}
