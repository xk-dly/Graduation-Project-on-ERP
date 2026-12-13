package com.sistaaa.erp.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.masterdata.dto.CodingRuleDTO;
import com.sistaaa.erp.masterdata.entity.CodingRule;
import com.sistaaa.erp.masterdata.mapper.CodingRuleMapper;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.masterdata.vo.CodingRuleVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CodingRuleServiceImpl extends ServiceImpl<CodingRuleMapper, CodingRule>
        implements CodingRuleService {

    @Override
    public List<CodingRuleVO> listRules() {
        return list(new QueryWrapper<CodingRule>().orderByAsc("id"))
                .stream().map(this::toVO).toList();
    }

    @Override
    @Transactional
    public CodingRuleVO createRule(CodingRuleDTO dto) {
        if (count(new QueryWrapper<CodingRule>().eq("rule_code", dto.getRuleCode())) > 0) {
            throw new ServiceException("规则编码已存在");
        }
        CodingRule rule = new CodingRule();
        rule.setRecordId(RecordIdGenerator.generate("coding_rules", dto.getRuleCode()));
        apply(rule, dto);
        save(rule);
        return toVO(rule);
    }

    @Override
    @Transactional
    public CodingRuleVO updateRule(Long id, CodingRuleDTO dto) {
        CodingRule rule = getById(id);
        if (rule == null) {
            throw new ServiceException("编码规则不存在");
        }
        if (!rule.getRuleCode().equals(dto.getRuleCode())
                && count(new QueryWrapper<CodingRule>().eq("rule_code", dto.getRuleCode())) > 0) {
            throw new ServiceException("规则编码已存在");
        }
        apply(rule, dto);
        updateById(rule);
        return toVO(rule);
    }

    @Override
    @Transactional
    public void deleteRule(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("编码规则不存在");
        }
        removeById(id);
    }

    @Override
    @Transactional
    public String generateCode(String targetType) {
        CodingRule rule = getOne(new QueryWrapper<CodingRule>()
                .eq("target_type", targetType)
                .eq("status", 1)
                .orderByAsc("id")
                .last("LIMIT 1"));
        if (rule == null) {
            throw new ServiceException("未配置 " + targetType + " 的编码规则");
        }
        long seq = (rule.getSeqCurrent() == null ? 0L : rule.getSeqCurrent()) + 1;
        String date = "";
        if (StringUtils.hasText(rule.getDatePattern())) {
            try {
                date = LocalDate.now().format(DateTimeFormatter.ofPattern(rule.getDatePattern()));
            } catch (IllegalArgumentException ignored) {
                date = "";
            }
        }
        int length = rule.getSeqLength() == null ? 4 : rule.getSeqLength();
        String code = (rule.getPrefix() == null ? "" : rule.getPrefix())
                + date
                + String.format("%0" + length + "d", seq);
        rule.setSeqCurrent(seq);
        updateById(rule);
        return code;
    }

    private void apply(CodingRule rule, CodingRuleDTO dto) {
        rule.setRuleCode(dto.getRuleCode());
        rule.setRuleName(dto.getRuleName());
        rule.setModule(dto.getModule());
        rule.setTargetType(dto.getTargetType());
        rule.setPrefix(dto.getPrefix());
        rule.setDatePattern(dto.getDatePattern());
        rule.setSeqLength(dto.getSeqLength() == null ? 4 : dto.getSeqLength());
        rule.setSeqCurrent(dto.getSeqCurrent() == null ? 0L : dto.getSeqCurrent());
        rule.setResetCycle(dto.getResetCycle() == null ? 1 : dto.getResetCycle());
        rule.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        rule.setRemark(dto.getRemark());
    }

    private CodingRuleVO toVO(CodingRule rule) {
        CodingRuleVO vo = new CodingRuleVO();
        vo.setId(rule.getId());
        vo.setRecordId(rule.getRecordId());
        vo.setRuleCode(rule.getRuleCode());
        vo.setRuleName(rule.getRuleName());
        vo.setModule(rule.getModule());
        vo.setTargetType(rule.getTargetType());
        vo.setPrefix(rule.getPrefix());
        vo.setDatePattern(rule.getDatePattern());
        vo.setSeqLength(rule.getSeqLength());
        vo.setSeqCurrent(rule.getSeqCurrent());
        vo.setResetCycle(rule.getResetCycle());
        vo.setStatus(rule.getStatus());
        vo.setRemark(rule.getRemark());
        return vo;
    }
}
