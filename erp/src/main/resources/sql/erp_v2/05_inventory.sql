-- ============================================================
-- erp_v2 05 库存管理（8 张）
-- inventory / stock_movements
-- inbound_orders / inbound_order_items
-- outbound_orders / outbound_order_items
-- inventory_counts / inventory_count_items
-- ============================================================

USE `erp_v2`;

-- 实时库存
CREATE TABLE IF NOT EXISTS `inventory` (
    `id`                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`          CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `item_id`            BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `warehouse_id`       BIGINT UNSIGNED NOT NULL COMMENT '仓库ID',
    `location_id`        BIGINT UNSIGNED NOT NULL COMMENT '库位ID',
    `batch_no`           VARCHAR(50) NOT NULL DEFAULT '' COMMENT '批次号',
    `quantity`           DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '库存数量',
    `reserved_quantity`  DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '预留数量',
    `available_quantity` DECIMAL(18,4) GENERATED ALWAYS AS (`quantity` - `reserved_quantity`) VIRTUAL COMMENT '可用数量',
    `last_updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_inv_record` (`record_id`),
    UNIQUE KEY `uk_inv_item_wh_loc_batch` (`item_id`, `warehouse_id`, `location_id`, `batch_no`),
    KEY `idx_inv_item` (`item_id`),
    KEY `idx_inv_wh` (`warehouse_id`),
    KEY `idx_inv_loc` (`location_id`),
    CONSTRAINT `fk_inv_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_inv_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_inv_loc` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实时库存表';

-- 库存流水
CREATE TABLE IF NOT EXISTS `stock_movements` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `item_id`        BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `warehouse_id`   BIGINT UNSIGNED NOT NULL COMMENT '仓库ID',
    `location_id`    BIGINT UNSIGNED NOT NULL COMMENT '库位ID',
    `batch_no`       VARCHAR(50) NOT NULL DEFAULT '' COMMENT '批次号',
    `movement_type`  TINYINT NOT NULL COMMENT '1采购入库 2生产入库 3其他入库 4生产领料 5销售出库 6其他出库 7盘盈 8盘亏 9调整',
    `quantity`       DECIMAL(18,4) NOT NULL COMMENT '变动数量(正数)',
    `before_quantity` DECIMAL(18,4) NULL COMMENT '变动前数量',
    `after_quantity` DECIMAL(18,4) NULL COMMENT '变动后数量',
    `unit_cost`      DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '单位成本',
    `total_cost`     DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '变动金额',
    `reference_type` VARCHAR(50) NULL COMMENT '来源类型',
    `reference_id`   BIGINT UNSIGNED NULL COMMENT '来源单据ID',
    `reference_no`   VARCHAR(50) NULL COMMENT '来源单号',
    `operator_id`    BIGINT UNSIGNED NULL COMMENT '操作人(sys_user.id)',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_sm_item_time` (`item_id`, `created_at`),
    KEY `idx_sm_type` (`movement_type`),
    KEY `idx_sm_ref` (`reference_type`, `reference_id`),
    KEY `idx_sm_wh` (`warehouse_id`),
    CONSTRAINT `fk_sm_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_sm_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_sm_loc` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存流水表';

-- 入库单
CREATE TABLE IF NOT EXISTS `inbound_orders` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `inbound_no`      VARCHAR(50) NOT NULL COMMENT '入库单号',
    `inbound_type`    TINYINT NOT NULL COMMENT '1采购入库 2生产完工入库 3其他入库',
    `warehouse_id`    BIGINT UNSIGNED NOT NULL COMMENT '仓库ID',
    `source_order_id` BIGINT UNSIGNED NULL COMMENT '来源单据ID',
    `source_order_no` VARCHAR(50) NULL COMMENT '来源单号',
    `inbound_date`    DATE NOT NULL COMMENT '入库日期',
    `status`          TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1待审核 2已完成 3已取消',
    `dept_id`         BIGINT UNSIGNED NULL COMMENT '部门ID',
    `operator_id`     BIGINT UNSIGNED NULL COMMENT '操作员(员工ID)',
    `remark`          VARCHAR(255) NULL COMMENT '备注',
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`      BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`      BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_in_record` (`record_id`),
    UNIQUE KEY `uk_in_no` (`inbound_no`),
    KEY `idx_in_type` (`inbound_type`),
    KEY `idx_in_wh` (`warehouse_id`),
    KEY `idx_in_status` (`status`),
    KEY `idx_in_source` (`source_order_id`),
    CONSTRAINT `fk_in_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_in_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_in_operator` FOREIGN KEY (`operator_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入库单表';

-- 入库明细
CREATE TABLE IF NOT EXISTS `inbound_order_items` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`   CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `inbound_id`  BIGINT UNSIGNED NOT NULL COMMENT '入库单ID',
    `item_id`     BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `location_id` BIGINT UNSIGNED NOT NULL COMMENT '库位ID',
    `batch_no`    VARCHAR(50) NOT NULL DEFAULT '' COMMENT '批次号',
    `quantity`    DECIMAL(18,4) NOT NULL COMMENT '入库数量',
    `unit_cost`   DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '单位成本',
    `amount`      DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '金额',
    `remark`      VARCHAR(255) NULL COMMENT '备注',
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_initem_record` (`record_id`),
    KEY `idx_initem_in` (`inbound_id`),
    KEY `idx_initem_item` (`item_id`),
    KEY `idx_initem_loc` (`location_id`),
    CONSTRAINT `fk_initem_in` FOREIGN KEY (`inbound_id`) REFERENCES `inbound_orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_initem_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_initem_loc` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入库明细表';

-- 出库单
CREATE TABLE IF NOT EXISTS `outbound_orders` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `outbound_no`     VARCHAR(50) NOT NULL COMMENT '出库单号',
    `outbound_type`   TINYINT NOT NULL COMMENT '1生产领料 2销售出库 3其他出库',
    `warehouse_id`    BIGINT UNSIGNED NOT NULL COMMENT '仓库ID',
    `source_order_id` BIGINT UNSIGNED NULL COMMENT '来源单据ID',
    `source_order_no` VARCHAR(50) NULL COMMENT '来源单号',
    `outbound_date`   DATE NOT NULL COMMENT '出库日期',
    `status`          TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1待审核 2已完成 3已取消',
    `dept_id`         BIGINT UNSIGNED NULL COMMENT '部门ID',
    `operator_id`     BIGINT UNSIGNED NULL COMMENT '操作员(员工ID)',
    `remark`          VARCHAR(255) NULL COMMENT '备注',
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`      BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`      BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_out_record` (`record_id`),
    UNIQUE KEY `uk_out_no` (`outbound_no`),
    KEY `idx_out_type` (`outbound_type`),
    KEY `idx_out_wh` (`warehouse_id`),
    KEY `idx_out_status` (`status`),
    KEY `idx_out_source` (`source_order_id`),
    CONSTRAINT `fk_out_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_out_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_out_operator` FOREIGN KEY (`operator_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出库单表';

-- 出库明细
CREATE TABLE IF NOT EXISTS `outbound_order_items` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`   CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `outbound_id` BIGINT UNSIGNED NOT NULL COMMENT '出库单ID',
    `item_id`     BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `location_id` BIGINT UNSIGNED NOT NULL COMMENT '库位ID',
    `batch_no`    VARCHAR(50) NOT NULL DEFAULT '' COMMENT '批次号',
    `quantity`    DECIMAL(18,4) NOT NULL COMMENT '出库数量',
    `unit_cost`   DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '单位成本',
    `amount`      DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '金额',
    `remark`      VARCHAR(255) NULL COMMENT '备注',
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_outitem_record` (`record_id`),
    KEY `idx_outitem_out` (`outbound_id`),
    KEY `idx_outitem_item` (`item_id`),
    KEY `idx_outitem_loc` (`location_id`),
    CONSTRAINT `fk_outitem_out` FOREIGN KEY (`outbound_id`) REFERENCES `outbound_orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_outitem_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_outitem_loc` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出库明细表';

-- 盘点单
CREATE TABLE IF NOT EXISTS `inventory_counts` (
    `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`    CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `count_no`     VARCHAR(50) NOT NULL COMMENT '盘点单号',
    `warehouse_id` BIGINT UNSIGNED NOT NULL COMMENT '仓库ID',
    `count_date`   DATE NOT NULL COMMENT '盘点日期',
    `status`       TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1盘点中 2待审核 3已完成 4已取消',
    `dept_id`      BIGINT UNSIGNED NULL COMMENT '部门ID',
    `operator_id`  BIGINT UNSIGNED NULL COMMENT '操作员(员工ID)',
    `remark`       VARCHAR(255) NULL COMMENT '备注',
    `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`   BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`   BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_count_record` (`record_id`),
    UNIQUE KEY `uk_count_no` (`count_no`),
    KEY `idx_count_wh` (`warehouse_id`),
    KEY `idx_count_date` (`count_date`),
    KEY `idx_count_status` (`status`),
    CONSTRAINT `fk_count_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_count_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_count_operator` FOREIGN KEY (`operator_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='盘点单表';

-- 盘点明细
CREATE TABLE IF NOT EXISTS `inventory_count_items` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `count_id`       BIGINT UNSIGNED NOT NULL COMMENT '盘点单ID',
    `item_id`        BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `location_id`    BIGINT UNSIGNED NOT NULL COMMENT '库位ID',
    `batch_no`       VARCHAR(50) NOT NULL DEFAULT '' COMMENT '批次号',
    `book_quantity`  DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '账面数量',
    `actual_quantity` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '实盘数量',
    `diff_quantity`  DECIMAL(18,4) GENERATED ALWAYS AS (`actual_quantity` - `book_quantity`) VIRTUAL COMMENT '差异数量',
    `unit_cost`      DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '单位成本',
    `diff_amount`    DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '差异金额',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_countitem_record` (`record_id`),
    KEY `idx_countitem_count` (`count_id`),
    KEY `idx_countitem_item` (`item_id`),
    KEY `idx_countitem_loc` (`location_id`),
    CONSTRAINT `fk_countitem_count` FOREIGN KEY (`count_id`) REFERENCES `inventory_counts` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_countitem_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_countitem_loc` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='盘点明细表';
