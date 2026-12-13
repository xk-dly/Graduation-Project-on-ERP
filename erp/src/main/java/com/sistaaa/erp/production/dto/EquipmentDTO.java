package com.sistaaa.erp.production.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EquipmentDTO {
    @NotBlank(message = "设备编码不能为空")
    private String equipmentCode;

    @NotBlank(message = "设备名称不能为空")
    private String equipmentName;

    private String model;
    private String manufacturer;
    private LocalDate purchaseDate;
    private String location;
    private Long workCenterId;
    private Integer status;
    private String remark;
}
