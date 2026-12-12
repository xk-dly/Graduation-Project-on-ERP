package com.sistaaa.erp.vo;

import com.sistaaa.erp.entity.Items;
import com.sistaaa.erp.entity.ProductionEquipment;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class itemPE {
    private Items item;
    private ProductionEquipment productionEquipment;
    private BigDecimal output;
    private String outputUnit;
}
