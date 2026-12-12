package com.sistaaa.erp.vo;

import com.sistaaa.erp.entity.Bom;
import lombok.Data;

import java.util.List;

@Data
public class BomItemsVo {

    private BomVO bomVO;
    private List<itemPE> itemsPE;
}

//  备份
//@Data
//public class BomVO {
//
//    private Integer bomId;        //BOM记录主键
//    private Integer parentItemId; //父件ID
//    private String productName;   //名字
//    private String productCode;   //编号
//    private String productClass;   //类别
//    private String productSpecification;   //规格
//    private BigDecimal output;      //产出量
//    private String outputUnit;    //产出单位
//    private Integer peId;         //工艺ID
//    private String equipmentName;   //工艺
//    private String version;     //工艺版本
//    private Byte isActive;  // 是否启用
//
//    private Integer childItemId;  //子件ID
//    private String materialName;    //材料名字
//    private String materialCode;    //材料编号
//    private String materialClass;   //类别
//    private String materialSpecification;   //规格
//    private BigDecimal quantity;    //材料用量
//    private String quantityUnit;    // 用量单位
////    private List<BomMaterial> product;
////    private BigDecimal sale_price;  //销售价格
////    private BigDecimal cost_price;  //材料成本
////    private BigDecimal efficiency;     //效率
//
//}