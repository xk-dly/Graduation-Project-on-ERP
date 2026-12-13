package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class BomDTO {
    @NotBlank(message = "BOM 编码不能为空")
    private String bomCode;

    @NotNull(message = "父件物料不能为空")
    private Long parentItemId;

    private String version = "1.0";
    private BigDecimal outputQty;
    private String outputUnit;
    private Integer status = 0;
    private LocalDate effectiveDate;
    private LocalDate expireDate;
    private String remark;
    private List<BomItemDTO> items;
}
