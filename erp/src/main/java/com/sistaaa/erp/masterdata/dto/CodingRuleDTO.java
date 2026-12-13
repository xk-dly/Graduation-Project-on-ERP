package com.sistaaa.erp.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CodingRuleDTO {
    @NotBlank(message = "规则编码不能为空")
    private String ruleCode;

    @NotBlank(message = "规则名称不能为空")
    private String ruleName;

    private String module;
    private String targetType;
    private String prefix;
    private String datePattern;
    private Integer seqLength = 4;
    private Long seqCurrent = 0L;
    private Integer resetCycle = 1;
    private Integer status = 1;
    private String remark;
}
