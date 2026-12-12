package com.sistaaa.erp.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LogVO {
    private Long id;
    private Integer logType;
    private Long userId;
    private String username;
    private String module;
    private String action;
    private Integer targetType;
    private Long targetId;
    private String requestMethod;
    private String requestUri;
    private Integer status;
    private String errorMsg;
    private String ip;
    private Long durationMs;
    private LocalDateTime createdAt;
}
