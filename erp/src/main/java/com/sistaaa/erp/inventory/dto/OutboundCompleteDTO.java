package com.sistaaa.erp.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class OutboundCompleteDTO {
    @Valid
    @NotEmpty(message = "至少需要一条本次实出明细")
    private List<OutboundCompleteItemDTO> items;
}
