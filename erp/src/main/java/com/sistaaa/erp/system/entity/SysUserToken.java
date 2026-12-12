package com.sistaaa.erp.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user_token")
public class SysUserToken {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String tokenId;
    private Long userId;
    private Integer tokenType;
    private String tokenHash;
    private LocalDateTime issuedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime revokedAt;
    private String ip;
    private String userAgent;
    private LocalDateTime createdAt;
}
