package com.sistaaa.erp.security;

import com.sistaaa.erp.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量 JWT（HS256）实现，避免额外依赖；只用于本项目的 access token。
 */
@Component
public class JwtUtil {

    private static final String ALG = "HmacSHA256";
    private static final Pattern STRING_FIELD = Pattern.compile("\"([a-zA-Z]+)\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern LONG_FIELD = Pattern.compile("\"([a-zA-Z]+)\"\\s*:\\s*(\\d+)");

    @Value("${erp.jwt.secret:erp-graduation-project-default-secret-change-me}")
    private String secret;

    @Value("${erp.jwt.access-token-seconds:1800}")
    private long accessTokenSeconds;

    @Value("${erp.jwt.refresh-token-seconds:604800}")
    private long refreshTokenSeconds;

    public String generateAccessToken(Long userId, String username, String jti) {
        long now = System.currentTimeMillis() / 1000;
        long exp = now + accessTokenSeconds;
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payload = "{\"sub\":" + userId
                + ",\"username\":\"" + escape(username) + "\""
                + ",\"jti\":\"" + jti + "\""
                + ",\"type\":\"access\""
                + ",\"iat\":" + now
                + ",\"exp\":" + exp + "}";
        String encodedHeader = base64Url(header);
        String encodedPayload = base64Url(payload);
        String signingInput = encodedHeader + "." + encodedPayload;
        return signingInput + "." + sign(signingInput);
    }

    public JwtPayload parse(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("未登录");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new UnauthorizedException("无效令牌");
        }
        String signingInput = parts[0] + "." + parts[1];
        String expected = sign(signingInput);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8))) {
            throw new UnauthorizedException("令牌签名无效");
        }
        String payload;
        try {
            payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("无效令牌");
        }
        long exp = extractLong(payload, "exp");
        if (exp * 1000L <= System.currentTimeMillis()) {
            throw new UnauthorizedException("令牌已过期");
        }
        Long userId = extractLong(payload, "sub");
        String username = extractString(payload, "username");
        String jti = extractString(payload, "jti");
        String type = extractString(payload, "type");
        if (userId == null || jti == null) {
            throw new UnauthorizedException("无效令牌");
        }
        return new JwtPayload(userId, username, jti, type, exp);
    }

    public long getAccessTokenSeconds() {
        return accessTokenSeconds;
    }

    public long getRefreshTokenSeconds() {
        return refreshTokenSeconds;
    }

    private String sign(String input) {
        try {
            Mac mac = Mac.getInstance(ALG);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALG));
            byte[] bytes = mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("JWT sign failed", e);
        }
    }

    private String base64Url(String input) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String extractString(String json, String key) {
        Matcher matcher = STRING_FIELD.matcher(json);
        while (matcher.find()) {
            if (key.equals(matcher.group(1))) {
                return matcher.group(2);
            }
        }
        return null;
    }

    private Long extractLong(String json, String key) {
        Matcher matcher = LONG_FIELD.matcher(json);
        while (matcher.find()) {
            if (key.equals(matcher.group(1))) {
                return Long.parseLong(matcher.group(2));
            }
        }
        return null;
    }
}
