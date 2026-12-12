-- ============================================================
-- erp_v2 01 系统管理（11 张）
-- sys_dept / sys_user / sys_role / sys_permission
-- sys_user_role / sys_role_permission / sys_user_permission
-- sys_role_dept / sys_user_dept_scope / sys_user_token / sys_operation_log
-- ============================================================

USE `erp_v2`;

-- 部门树
CREATE TABLE IF NOT EXISTS `sys_dept` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`   CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `parent_id`   BIGINT UNSIGNED NULL COMMENT '上级部门，NULL 为根',
    `dept_code`   VARCHAR(32)  NOT NULL COMMENT '部门编码',
    `dept_name`   VARCHAR(64)  NOT NULL COMMENT '部门名称',
    `dept_type`   TINYINT      NOT NULL DEFAULT 1 COMMENT '1公司 2部门 3班组',
    `leader_id`   BIGINT UNSIGNED NULL COMMENT '负责人(员工ID，约束后加)',
    `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '排序',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`      VARCHAR(255) NULL COMMENT '备注',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`  BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`  BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`  TINYINT      NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dept_record` (`record_id`),
    UNIQUE KEY `uk_dept_code` (`dept_code`),
    KEY `idx_dept_parent` (`parent_id`),
    KEY `idx_dept_status` (`status`),
    CONSTRAINT `fk_dept_parent` FOREIGN KEY (`parent_id`) REFERENCES `sys_dept` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- 用户（登录账号）
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id`                   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`            CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `username`             VARCHAR(50)  NOT NULL COMMENT '登录账号',
    `password_hash`        VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    `real_name`            VARCHAR(50)  NOT NULL COMMENT '姓名',
    `employee_id`          BIGINT UNSIGNED NULL COMMENT '关联员工(约束后加)',
    `dept_id`              BIGINT UNSIGNED NULL COMMENT '所属部门',
    `email`                VARCHAR(100) NULL COMMENT '邮箱',
    `phone`                VARCHAR(20)  NULL COMMENT '手机号',
    `avatar`               VARCHAR(255) NULL COMMENT '头像',
    `status`               TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审核 1启用 2停用 3审核拒绝',
    `apply_reason`         VARCHAR(255) NULL COMMENT '注册申请理由',
    `audit_user_id`        BIGINT UNSIGNED NULL COMMENT '审核人',
    `audit_at`             DATETIME     NULL COMMENT '审核时间',
    `audit_remark`         VARCHAR(255) NULL COMMENT '审核备注',
    `must_change_password` TINYINT      NOT NULL DEFAULT 0 COMMENT '1下次登录必须改密',
    `data_scope_override`  TINYINT      NULL COMMENT '用户数据范围覆盖：1全部 2本部门 3本部门及以下 4本人 5自定义',
    `login_fail_count`     INT          NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
    `locked_until`         DATETIME     NULL COMMENT '锁定截止时间',
    `password_updated_at`  DATETIME     NULL COMMENT '密码最后修改时间',
    `last_login_at`        DATETIME     NULL COMMENT '最后登录时间',
    `remark`               VARCHAR(255) NULL COMMENT '备注',
    `created_at`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`           BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`           BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`           TINYINT      NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_record` (`record_id`),
    UNIQUE KEY `uk_user_username` (`username`),
    UNIQUE KEY `uk_user_email` (`email`),
    KEY `idx_user_dept` (`dept_id`),
    KEY `idx_user_employee` (`employee_id`),
    KEY `idx_user_status` (`status`),
    KEY `idx_user_phone` (`phone`),
    CONSTRAINT `fk_user_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_user_audit` FOREIGN KEY (`audit_user_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`   CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `role_code`   VARCHAR(50)  NOT NULL COMMENT '角色编码',
    `role_name`   VARCHAR(64)  NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255) NULL COMMENT '描述',
    `role_level`  INT          NOT NULL DEFAULT 1 COMMENT '授权边界层级，越大越高；超管=99',
    `data_scope`  TINYINT      NOT NULL DEFAULT 1 COMMENT '1全部 2本部门 3本部门及以下 4本人 5自定义',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `is_builtin`  TINYINT      NOT NULL DEFAULT 0 COMMENT '1内置角色不可删除',
    `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '排序',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`  BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`  BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`  TINYINT      NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_record` (`record_id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_role_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 权限项（目录/菜单/按钮/接口）
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `parent_id`       BIGINT UNSIGNED NULL COMMENT '上级权限项',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码，如 system:user:add',
    `permission_name` VARCHAR(64)  NOT NULL COMMENT '权限名称',
    `permission_type` TINYINT      NOT NULL COMMENT '1目录 2菜单 3按钮 4接口',
    `module`          VARCHAR(50)  NULL COMMENT '所属模块',
    `path`            VARCHAR(255) NULL COMMENT '前端路由',
    `component`       VARCHAR(255) NULL COMMENT '前端组件',
    `icon`            VARCHAR(64)  NULL COMMENT '图标',
    `api_method`      VARCHAR(10)  NULL COMMENT '接口方法',
    `api_path`        VARCHAR(255) NULL COMMENT '接口路径',
    `visible`         TINYINT      NOT NULL DEFAULT 1 COMMENT '菜单是否可见',
    `sort_order`      INT          NOT NULL DEFAULT 0 COMMENT '排序',
    `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`      BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`      BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`      TINYINT      NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_perm_record` (`record_id`),
    UNIQUE KEY `uk_perm_code` (`permission_code`),
    KEY `idx_perm_parent` (`parent_id`),
    KEY `idx_perm_type` (`permission_type`),
    KEY `idx_perm_module` (`module`),
    CONSTRAINT `fk_perm_parent` FOREIGN KEY (`parent_id`) REFERENCES `sys_permission` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限项表';

-- 用户-角色
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `role_id`     BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    `source_type` TINYINT NOT NULL DEFAULT 1 COMMENT '1手动 2职位变动',
    `granted_by`  BIGINT UNSIGNED NULL COMMENT '授予人',
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`user_id`, `role_id`),
    KEY `idx_ur_role` (`role_id`),
    CONSTRAINT `fk_ur_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_ur_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 角色-权限模板
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `role_id`       BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT UNSIGNED NOT NULL COMMENT '权限ID',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`    BIGINT UNSIGNED NULL COMMENT '创建人',
    PRIMARY KEY (`role_id`, `permission_id`),
    KEY `idx_rp_perm` (`permission_id`),
    CONSTRAINT `fk_rp_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rp_perm` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限模板表';

-- 用户权限微调/增量
CREATE TABLE IF NOT EXISTS `sys_user_permission` (
    `user_id`        BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `permission_id`  BIGINT UNSIGNED NOT NULL COMMENT '权限ID',
    `effect`         TINYINT NOT NULL DEFAULT 1 COMMENT '1额外授予 2显式拒绝',
    `source_role_id` BIGINT UNSIGNED NULL COMMENT '来源角色(微调时记录)',
    `expires_at`     DATETIME NULL COMMENT '临时权限到期时间',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    PRIMARY KEY (`user_id`, `permission_id`),
    KEY `idx_up_perm` (`permission_id`),
    CONSTRAINT `fk_up_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_up_perm` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户权限微调/增量表';

-- 角色自定义数据范围
CREATE TABLE IF NOT EXISTS `sys_role_dept` (
    `role_id` BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    `dept_id` BIGINT UNSIGNED NOT NULL COMMENT '部门ID',
    PRIMARY KEY (`role_id`, `dept_id`),
    KEY `idx_rd_dept` (`dept_id`),
    CONSTRAINT `fk_rd_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rd_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色自定义数据范围';

-- 用户自定义数据范围
CREATE TABLE IF NOT EXISTS `sys_user_dept_scope` (
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `dept_id` BIGINT UNSIGNED NOT NULL COMMENT '部门ID',
    PRIMARY KEY (`user_id`, `dept_id`),
    KEY `idx_uds_dept` (`dept_id`),
    CONSTRAINT `fk_uds_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_uds_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户自定义数据范围';

-- 登录令牌（access / refresh 双 token）
CREATE TABLE IF NOT EXISTS `sys_user_token` (
    `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `token_id`   CHAR(36) NOT NULL COMMENT 'JWT jti (UUID)',
    `user_id`    BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `token_type` TINYINT NOT NULL DEFAULT 1 COMMENT '1 access 2 refresh',
    `token_hash` CHAR(64) NOT NULL COMMENT 'SHA-256(token)',
    `issued_at`  DATETIME NOT NULL COMMENT '签发时间',
    `expires_at` DATETIME NOT NULL COMMENT '过期时间',
    `revoked_at` DATETIME NULL COMMENT '吊销时间',
    `ip`         VARCHAR(50) NULL COMMENT '登录IP',
    `user_agent` VARCHAR(255) NULL COMMENT '浏览器信息',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_token_id` (`token_id`),
    UNIQUE KEY `uk_token_hash` (`token_hash`),
    KEY `idx_token_user` (`user_id`),
    KEY `idx_token_expires` (`expires_at`),
    CONSTRAINT `fk_token_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录令牌表';

-- 统一操作日志（登录/退出/授权/数据变更/非法访问）
CREATE TABLE IF NOT EXISTS `sys_operation_log` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `log_type`       TINYINT NOT NULL COMMENT '1登录 2退出 3授权 4数据变更 5非法访问',
    `user_id`        BIGINT UNSIGNED NULL COMMENT '用户ID',
    `username`       VARCHAR(50) NULL COMMENT '用户名',
    `module`         VARCHAR(50) NULL COMMENT '模块',
    `action`         VARCHAR(100) NULL COMMENT '操作',
    `target_type`    TINYINT NULL COMMENT '1用户 2角色 3权限 4业务单据',
    `target_id`      BIGINT UNSIGNED NULL COMMENT '目标ID',
    `before_data`    JSON NULL COMMENT '变更前',
    `after_data`     JSON NULL COMMENT '变更后',
    `request_method` VARCHAR(10) NULL COMMENT '请求方法',
    `request_uri`    VARCHAR(255) NULL COMMENT '请求路径',
    `request_params` TEXT NULL COMMENT '脱敏后的参数JSON',
    `response_code`  INT NULL COMMENT '响应码',
    `status`         TINYINT NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
    `error_msg`      VARCHAR(1000) NULL COMMENT '错误信息',
    `ip`             VARCHAR(50) NULL COMMENT 'IP',
    `user_agent`     VARCHAR(255) NULL COMMENT '浏览器信息',
    `duration_ms`    BIGINT NULL COMMENT '耗时(毫秒)',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_op_type_time` (`log_type`, `created_at`),
    KEY `idx_op_user` (`user_id`, `created_at`),
    KEY `idx_op_module` (`module`, `created_at`),
    KEY `idx_op_target` (`target_type`, `target_id`),
    KEY `idx_op_time` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='统一操作日志表';
