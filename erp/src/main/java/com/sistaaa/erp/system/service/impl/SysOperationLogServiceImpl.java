package com.sistaaa.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.system.dto.LogQueryDTO;
import com.sistaaa.erp.system.entity.SysOperationLog;
import com.sistaaa.erp.system.mapper.SysOperationLogMapper;
import com.sistaaa.erp.system.service.SysOperationLogService;
import com.sistaaa.erp.system.vo.LogVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SysOperationLogServiceImpl extends ServiceImpl<SysOperationLogMapper, SysOperationLog>
        implements SysOperationLogService {

    @Override
    public PageResult<LogVO> pageLogs(LogQueryDTO query) {
        QueryWrapper<SysOperationLog> wrapper = new QueryWrapper<>();
        if (query.getLogType() != null) {
            wrapper.eq("log_type", query.getLogType());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("username", keyword)
                    .or().like("module", keyword)
                    .or().like("action", keyword)
                    .or().like("request_uri", keyword));
        }
        if (query.getStartDate() != null) {
            wrapper.ge("created_at", query.getStartDate().atStartOfDay());
        }
        if (query.getEndDate() != null) {
            wrapper.le("created_at", query.getEndDate().plusDays(1).atStartOfDay());
        }
        wrapper.orderByDesc("id");
        Page<SysOperationLog> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<LogVO> list = result.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<LogVO> listAuthorizationHistory(String uriKeyword) {
        return list(new QueryWrapper<SysOperationLog>()
                .eq("module", "权限管理")
                .like("request_uri", uriKeyword)
                .orderByDesc("id")
                .last("LIMIT 50")).stream().map(this::toVO).toList();
    }

    private LogVO toVO(SysOperationLog log) {
        LogVO vo = new LogVO();
        vo.setId(log.getId());
        vo.setLogType(log.getLogType());
        vo.setUserId(log.getUserId());
        vo.setUsername(log.getUsername());
        vo.setModule(log.getModule());
        vo.setAction(log.getAction());
        vo.setTargetType(log.getTargetType());
        vo.setTargetId(log.getTargetId());
        vo.setRequestMethod(log.getRequestMethod());
        vo.setRequestUri(log.getRequestUri());
        vo.setStatus(log.getStatus());
        vo.setErrorMsg(log.getErrorMsg());
        vo.setIp(log.getIp());
        vo.setDurationMs(log.getDurationMs());
        vo.setCreatedAt(log.getCreatedAt());
        return vo;
    }
}
