package com.sistaaa.erp.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Integer logType;
    private Long userId;
    private String username;
    private String module;
    private String action;
    private Integer targetType;
    private Long targetId;
    private String beforeData;
    private String afterData;
    private String requestMethod;
    private String requestUri;
    private String requestParams;
    private Integer responseCode;
    private Integer status;
    private String errorMsg;
    private String ip;
    private String userAgent;
    private Long durationMs;
    private LocalDateTime createdAt;
}
