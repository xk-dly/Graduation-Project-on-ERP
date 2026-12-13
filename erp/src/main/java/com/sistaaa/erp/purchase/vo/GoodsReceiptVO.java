package com.sistaaa.erp.purchase.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class GoodsReceiptVO {
    private Long id;
    private String recordId;
    private String receiptNo;
    private Long orderId;
    private String orderNo;
    private String supplierName;
    private Long warehouseId;
    private String warehouseName;
    private LocalDate receiptDate;
    private Long receiverId;
    private String receiverName;
    private Long deptId;
    private String deptName;
    private Integer status;
    private String statusText;
    private String remark;
    private LocalDateTime createdAt;
    private Integer itemCount;
    private Boolean inboundGenerated;
    private List<GoodsReceiptItemVO> items;
}
