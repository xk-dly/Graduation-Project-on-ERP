package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.masterdata.dto.CodingRuleDTO;
import com.sistaaa.erp.masterdata.entity.CodingRule;
import com.sistaaa.erp.masterdata.vo.CodingRuleVO;

import java.util.List;

public interface CodingRuleService extends IService<CodingRule> {

    List<CodingRuleVO> listRules();

    CodingRuleVO createRule(CodingRuleDTO dto);

    CodingRuleVO updateRule(Long id, CodingRuleDTO dto);

    void deleteRule(Long id);

    String generateCode(String targetType);
}
