package com.sistaaa.erp.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BomMaterial {
    private Integer childItemId;  //子件ID
    private String materialName;    //材料名字
    private String materialCode;    //材料编号
    private String materialClass;   //类别
    private String materialSpecification;   //规格
    private BigDecimal quantity;    //材料用量
    private String quantityUnit;    // 用量单位
}
