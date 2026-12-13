package com.sistaaa.erp.masterdata.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coding_rules")
public class CodingRule extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
