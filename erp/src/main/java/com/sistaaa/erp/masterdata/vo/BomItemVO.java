package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BomItemVO {
    private Long id;
    private Long childItemId;
    private String childItemCode;
    private String childItemName;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal lossRate;
    private Long processId;
    private String processName;
    private Integer sortOrder;
    private String remark;
}
