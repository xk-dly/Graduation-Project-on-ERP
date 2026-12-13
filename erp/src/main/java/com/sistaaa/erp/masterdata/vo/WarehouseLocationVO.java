package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

@Data
public class WarehouseLocationVO {
    private Long id;
    private String recordId;
    private Long warehouseId;
    private String warehouseName;
    private String locationCode;
    private String locationName;
    private String zone;
    private Integer status;
    private String remark;
}
