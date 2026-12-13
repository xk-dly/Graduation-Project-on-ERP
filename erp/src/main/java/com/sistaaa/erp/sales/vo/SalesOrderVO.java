package com.sistaaa.erp.sales.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SalesOrderVO {
    private Long id;
    private String recordId;
    private String orderNo;
    private Long customerId;
    private String customerName;
    private LocalDate orderDate;
    private LocalDate expectedDate;
    private BigDecimal totalAmount;
    private Integer status;
    private String statusText;
    private Long deptId;
    private String deptName;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private LocalDateTime createdAt;
    private Integer itemCount;
    private List<SoItemVO> items;
}
