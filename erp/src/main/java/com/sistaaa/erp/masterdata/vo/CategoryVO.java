package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

import java.util.List;

@Data
public class CategoryVO {
    private Long id;
    private String recordId;
    private Long parentId;
    private String categoryCode;
    private String categoryName;
    private Integer level;
    private Integer sortOrder;
    private Integer status;
    private String remark;
    private List<CategoryVO> children;
}
