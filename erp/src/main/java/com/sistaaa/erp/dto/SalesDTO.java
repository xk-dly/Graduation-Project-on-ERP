package com.sistaaa.erp.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SalesDTO {

    private Integer orderId;            // 销售订单id 添加为空
    private Integer customerId;         // 客户id
    private Integer salesEmployeeId;    //销售员id

    private String orderNo;             // 订单编号，与id双重核验
    private LocalDateTime orderDate;    //下单时间
    private LocalDateTime expectedDate; //交货时间
    private Byte Status;        //状态
    private String soRemark;            //订单总备注


    private Integer soId;               //销售明细id 添加为空
    private Integer itemId;             //物品id
    private BigDecimal Price;           //单价
    private int quantity;               //数量
    private int shippedQuantity;        //已发货数量
    private String remark;              //子备注

}
