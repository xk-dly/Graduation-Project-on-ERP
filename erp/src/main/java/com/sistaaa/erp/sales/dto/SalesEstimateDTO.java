package com.sistaaa.erp.sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class SalesEstimateDTO {

    @Valid
    @NotEmpty(message = "请至少提供一条明细")
    private List<EstimateItemDTO> items;
}
