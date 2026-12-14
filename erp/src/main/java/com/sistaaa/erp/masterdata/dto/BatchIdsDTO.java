package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BatchIdsDTO {
    @NotEmpty(message = "请选择记录")
    private List<Long> ids;
    private Integer status;
}
