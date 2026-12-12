-- ============================================================
-- erp_v2 06 销售附加模块（3 张）
-- customers / sales_orders / so_items
-- ============================================================

USE `erp_v2`;

-- 客户
CREATE TABLE IF NOT EXISTS `customers` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `customer_code`  VARCHAR(50) NOT NULL COMMENT '客户编码',
    `customer_name`  VARCHAR(100) NOT NULL COMMENT '客户名称',
    `contact_person` VARCHAR(50) NULL COMMENT '联系人',
    `phone`          VARCHAR(20) NULL COMMENT '联系电话',
    `email`          VARCHAR(100) NULL COMMENT '邮箱',
    `address`        VARCHAR(255) NULL COMMENT '地址',
    `credit_limit`   DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '信用额度',
    `status`         TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0停用',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`     TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_cust_record` (`record_id`),
    UNIQUE KEY `uk_cust_code` (`customer_code`),
    KEY `idx_cust_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户表';

-- 销售订单
CREATE TABLE IF NOT EXISTS `sales_orders` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `order_no`       VARCHAR(50) NOT NULL COMMENT '销售单号',
    `customer_id`    BIGINT UNSIGNED NOT NULL COMMENT '客户ID',
    `order_date`     DATE NOT NULL COMMENT '下单日期',
    `expected_date`  DATE NULL COMMENT '预计发货日期',
    `total_amount`   DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '订单总金额',
    `status`         TINYINT NOT NULL DEFAULT 0 COMMENT '0待确认 1已确认 2部分发货 3已完成 4已取消',
    `dept_id`        BIGINT UNSIGNED NULL COMMENT '销售部门',
    `operator_id`    BIGINT UNSIGNED NULL COMMENT '销售员(员工ID)',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_so_record` (`record_id`),
    UNIQUE KEY `uk_so_no` (`order_no`),
    KEY `idx_so_customer` (`customer_id`),
    KEY `idx_so_status` (`status`),
    KEY `idx_so_date` (`order_date`),
    CONSTRAINT `fk_so_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_so_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_so_operator` FOREIGN KEY (`operator_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售订单表';

-- 销售订单明细
CREATE TABLE IF NOT EXISTS `so_items` (
    `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`        CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `order_id`         BIGINT UNSIGNED NOT NULL COMMENT '销售订单ID',
    `item_id`          BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `quantity`         DECIMAL(18,4) NOT NULL COMMENT '订购数量',
    `unit_price`       DECIMAL(18,4) NOT NULL COMMENT '单价',
    `amount`           DECIMAL(18,2) NOT NULL COMMENT '小计金额',
    `shipped_quantity` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '已发数量',
    `remark`           VARCHAR(255) NULL COMMENT '备注',
    `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_soitem_record` (`record_id`),
    KEY `idx_soitem_order` (`order_id`),
    KEY `idx_soitem_item` (`item_id`),
    CONSTRAINT `fk_soitem_order` FOREIGN KEY (`order_id`) REFERENCES `sales_orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_soitem_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售订单明细表';
