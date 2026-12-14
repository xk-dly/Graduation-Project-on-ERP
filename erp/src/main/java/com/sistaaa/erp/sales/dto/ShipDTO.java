package com.sistaaa.erp.sales.dto;

import jakarta.validation.Valid;
import lombok.Data;

import java.util.List;

@Data
public class ShipDTO {
    @Valid
    private List<ShipItemDTO> items;
    private String remark;
}
