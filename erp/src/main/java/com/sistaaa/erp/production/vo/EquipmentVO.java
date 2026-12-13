package com.sistaaa.erp.production.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EquipmentVO {
    private Long id;
    private String recordId;
    private String equipmentCode;
    private String equipmentName;
    private String model;
    private String manufacturer;
    private LocalDate purchaseDate;
    private String location;
    private Long workCenterId;
    private String workCenterName;
    private Integer status;
    private String statusText;
    private String remark;
}
