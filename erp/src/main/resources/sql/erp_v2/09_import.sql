-- ============================================================
-- erp_v2 09 批量导入（1 张）
-- import_batches
-- ============================================================

USE `erp_v2`;

CREATE TABLE IF NOT EXISTS `import_batches` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`     CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `batch_no`      VARCHAR(50) NOT NULL COMMENT '导入批次号',
    `module`        VARCHAR(50) NOT NULL COMMENT '导入模块',
    `file_name`     VARCHAR(255) NOT NULL COMMENT '文件名',
    `template_type` VARCHAR(50) NULL COMMENT '模板类型',
    `total_rows`    INT NOT NULL DEFAULT 0 COMMENT '总行数',
    `success_rows`  INT NOT NULL DEFAULT 0 COMMENT '成功行数',
    `fail_rows`     INT NOT NULL DEFAULT 0 COMMENT '失败行数',
    `status`        TINYINT NOT NULL DEFAULT 0 COMMENT '0处理中 1成功 2部分成功 3失败',
    `error_detail`  JSON NULL COMMENT '错误明细',
    `operator_id`   BIGINT UNSIGNED NULL COMMENT '操作人(sys_user.id)',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_import_record` (`record_id`),
    UNIQUE KEY `uk_import_no` (`batch_no`),
    KEY `idx_import_module` (`module`),
    KEY `idx_import_status` (`status`),
    KEY `idx_import_time` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='批量导入批次表';
