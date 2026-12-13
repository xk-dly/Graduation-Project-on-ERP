package com.sistaaa.erp.masterdata.vo;

import lombok.Data;

@Data
public class CodingRuleVO {
    private Long id;
    private String recordId;
    private String ruleCode;
    private String ruleName;
    private String module;
    private String targetType;
    private String prefix;
    private String datePattern;
    private Integer seqLength;
    private Long seqCurrent;
    private Integer resetCycle;
    private Integer status;
    private String remark;
}
