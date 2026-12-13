package com.sistaaa.erp.masterdata.dto;

import lombok.Data;

@Data
public class PageQueryDTO {
    private long page = 1;
    private long pageSize = 10;
    private String keyword;
    private Integer status;
    private Long categoryId;
    private Integer itemType;
    private Long warehouseId;
    private Long workCenterId;
    private Long itemId;
    private Long processId;
}
