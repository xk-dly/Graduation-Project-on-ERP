package com.sistaaa.erp.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * record_id 生成器：MD5(表名 + "|" + 业务名称 + "|" + 当前毫秒)。
 * MD5 只用于生成唯一标识，不用于密码。
 */
public final class RecordIdGenerator {

    private RecordIdGenerator() {
    }

    public static String generate(String table, String businessName) {
        String base = (table == null ? "" : table)
                + "|" + (businessName == null ? "" : businessName)
                + "|" + System.currentTimeMillis();
        return md5(base);
    }

    public static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 not available", e);
        }
    }
}
