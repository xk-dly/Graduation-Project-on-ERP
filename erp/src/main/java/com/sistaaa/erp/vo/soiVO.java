package com.sistaaa.erp.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class soiVO {
    private Integer customerId;
    private String companyName;
    private String customerCode;
    private String customerName;
    private String customerPhone;
    private Integer orderId;
    private Integer orderItemId;
    private String orderNo;
    private LocalDateTime orderDate;
    private LocalDateTime expectedDate;
    private BigDecimal totalAmount;
    private Integer salesEmployeeId;
    private String salesEmployeeName;
    private String orderStatus;
    private String soRemark;

    private Integer productId;
    private String productName;
    private BigDecimal unitPrice;
    private int quantity;
    private BigDecimal subtotalAmount;
    private int shippedQuantity;
    private String remark;
}
