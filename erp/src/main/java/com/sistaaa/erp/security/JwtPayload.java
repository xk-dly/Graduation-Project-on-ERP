package com.sistaaa.erp.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtPayload {
    private Long userId;
    private String username;
    private String jti;
    private String type;
    private long exp;
}
