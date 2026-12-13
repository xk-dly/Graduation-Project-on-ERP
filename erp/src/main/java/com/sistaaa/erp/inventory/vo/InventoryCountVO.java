package com.sistaaa.erp.inventory.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InventoryCountVO {
    private Long id;
    private String recordId;
    private String countNo;
    private Long warehouseId;
    private String warehouseName;
    private LocalDate countDate;
    private Integer status;
    private String statusText;
    private Long deptId;
    private String deptName;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private LocalDateTime createdAt;
    private Integer itemCount;
    private Integer diffCount;
    private List<CountItemVO> items;
}
