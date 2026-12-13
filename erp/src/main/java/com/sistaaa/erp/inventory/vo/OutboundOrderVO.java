package com.sistaaa.erp.inventory.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OutboundOrderVO {
    private Long id;
    private String recordId;
    private String outboundNo;
    private Integer outboundType;
    private String outboundTypeText;
    private Long warehouseId;
    private String warehouseName;
    private Long sourceOrderId;
    private String sourceOrderNo;
    private LocalDate outboundDate;
    private Integer status;
    private String statusText;
    private Long deptId;
    private String deptName;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private LocalDateTime createdAt;
    private Integer itemCount;
    private BigDecimal totalAmount;
    private List<OutboundItemVO> items;
}
