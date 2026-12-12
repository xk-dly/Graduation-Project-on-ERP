-- ============================================================
-- erp_v2 02 基础数据（11 张）
-- item_categories / coding_rules / items / work_centers / process
-- bom / bom_item / process_route / suppliers / warehouses / warehouse_locations
-- ============================================================

USE `erp_v2`;

-- 物料分类树
CREATE TABLE IF NOT EXISTS `item_categories` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`     CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `parent_id`     BIGINT UNSIGNED NULL COMMENT '上级分类，NULL 为根',
    `category_code` VARCHAR(32) NOT NULL COMMENT '分类编码',
    `category_name` VARCHAR(64) NOT NULL COMMENT '分类名称',
    `level`         TINYINT NOT NULL DEFAULT 1 COMMENT '层级',
    `sort_order`    INT NOT NULL DEFAULT 0 COMMENT '排序',
    `status`        TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`        VARCHAR(255) NULL COMMENT '备注',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`    BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`    BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`    TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_cat_record` (`record_id`),
    UNIQUE KEY `uk_cat_code` (`category_code`),
    KEY `idx_cat_parent` (`parent_id`),
    KEY `idx_cat_status` (`status`),
    CONSTRAINT `fk_cat_parent` FOREIGN KEY (`parent_id`) REFERENCES `item_categories` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物料分类表';

-- 编码规则
CREATE TABLE IF NOT EXISTS `coding_rules` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`     CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `rule_code`     VARCHAR(32) NOT NULL COMMENT '规则编码',
    `rule_name`     VARCHAR(64) NOT NULL COMMENT '规则名称',
    `module`        VARCHAR(50) NOT NULL COMMENT '适用模块',
    `target_type`   VARCHAR(50) NOT NULL COMMENT '适用对象，如 items/purchase_orders',
    `prefix`        VARCHAR(20) NULL COMMENT '前缀',
    `date_pattern`  VARCHAR(20) NULL COMMENT '日期格式，如 yyyyMMdd',
    `seq_length`    INT NOT NULL DEFAULT 4 COMMENT '流水号长度',
    `seq_current`   BIGINT NOT NULL DEFAULT 0 COMMENT '当前流水号',
    `reset_cycle`   TINYINT NOT NULL DEFAULT 1 COMMENT '1不重置 2按日 3按月 4按年',
    `status`        TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`        VARCHAR(255) NULL COMMENT '备注',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`    BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`    BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`    TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rule_record` (`record_id`),
    UNIQUE KEY `uk_rule_code` (`rule_code`),
    KEY `idx_rule_target` (`target_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='编码规则表';

-- 物料主数据
CREATE TABLE IF NOT EXISTS `items` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `item_code`      VARCHAR(50) NOT NULL COMMENT '物料编码',
    `item_name`      VARCHAR(100) NOT NULL COMMENT '物料名称',
    `category_id`    BIGINT UNSIGNED NULL COMMENT '分类ID',
    `item_type`      TINYINT NOT NULL DEFAULT 1 COMMENT '1原材料 2半成品 3成品 4包装材料 5其他',
    `specification`  VARCHAR(100) NULL COMMENT '规格型号',
    `unit`           VARCHAR(20) NOT NULL COMMENT '计量单位',
    `purchase_price` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '参考采购价',
    `sale_price`     DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '参考销售价',
    `cost_price`     DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '当前平均成本',
    `safety_stock`   DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '安全库存',
    `status`         TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`     TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_item_record` (`record_id`),
    UNIQUE KEY `uk_item_code` (`item_code`),
    KEY `idx_item_category` (`category_id`),
    KEY `idx_item_type` (`item_type`),
    KEY `idx_item_status` (`status`),
    CONSTRAINT `fk_item_category` FOREIGN KEY (`category_id`) REFERENCES `item_categories` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物料主数据表';

-- 工作中心/产能
CREATE TABLE IF NOT EXISTS `work_centers` (
    `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`         CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `center_code`       VARCHAR(32) NOT NULL COMMENT '工作中心编码',
    `center_name`       VARCHAR(64) NOT NULL COMMENT '工作中心名称',
    `dept_id`           BIGINT UNSIGNED NULL COMMENT '所属部门',
    `center_type`       TINYINT NOT NULL DEFAULT 1 COMMENT '1车间 2产线 3工位',
    `capacity_per_day`  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '日可用工时',
    `machine_hour_rate` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '机器工时费率',
    `status`            TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`            VARCHAR(255) NULL COMMENT '备注',
    `created_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`        BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`        BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`        TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_wc_record` (`record_id`),
    UNIQUE KEY `uk_wc_code` (`center_code`),
    KEY `idx_wc_dept` (`dept_id`),
    KEY `idx_wc_status` (`status`),
    CONSTRAINT `fk_wc_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工作中心/产能表';

-- 工序主数据
CREATE TABLE IF NOT EXISTS `process` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `process_code`    VARCHAR(32) NOT NULL COMMENT '工序编码',
    `process_name`    VARCHAR(64) NOT NULL COMMENT '工序名称',
    `process_type`    TINYINT NOT NULL DEFAULT 1 COMMENT '1机加工 2组装 3检验 4包装 5其他',
    `standard_hours`  DECIMAL(10,4) NOT NULL DEFAULT 0 COMMENT '标准工时(小时/件)',
    `machine_type`    VARCHAR(50) NULL COMMENT '设备类型',
    `work_center_id`  BIGINT UNSIGNED NULL COMMENT '默认工作中心',
    `description`     VARCHAR(255) NULL COMMENT '说明',
    `status`          TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`      BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`      BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`      TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_process_record` (`record_id`),
    UNIQUE KEY `uk_process_code` (`process_code`),
    KEY `idx_process_wc` (`work_center_id`),
    KEY `idx_process_status` (`status`),
    CONSTRAINT `fk_process_wc` FOREIGN KEY (`work_center_id`) REFERENCES `work_centers` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工序主数据表';

-- BOM 主表
CREATE TABLE IF NOT EXISTS `bom` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `bom_code`       VARCHAR(50) NOT NULL COMMENT 'BOM 编码',
    `parent_item_id` BIGINT UNSIGNED NOT NULL COMMENT '父件(产品)ID',
    `version`        VARCHAR(20) NOT NULL DEFAULT '1.0' COMMENT '版本号',
    `output_qty`     DECIMAL(18,4) NOT NULL DEFAULT 1 COMMENT '产出数量',
    `output_unit`    VARCHAR(20) NULL COMMENT '产出单位',
    `status`         TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1启用 2停用',
    `effective_date` DATE NULL COMMENT '生效日期',
    `expire_date`    DATE NULL COMMENT '失效日期',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`     TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_bom_record` (`record_id`),
    UNIQUE KEY `uk_bom_code` (`bom_code`),
    UNIQUE KEY `uk_bom_parent_version` (`parent_item_id`, `version`),
    KEY `idx_bom_status` (`status`),
    CONSTRAINT `fk_bom_parent` FOREIGN KEY (`parent_item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='BOM 主表';

-- BOM 明细
CREATE TABLE IF NOT EXISTS `bom_item` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`     CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `bom_id`        BIGINT UNSIGNED NOT NULL COMMENT 'BOM ID',
    `child_item_id` BIGINT UNSIGNED NOT NULL COMMENT '子件物料ID',
    `quantity`      DECIMAL(18,4) NOT NULL COMMENT '用量',
    `loss_rate`     DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '损耗率%',
    `process_id`    BIGINT UNSIGNED NULL COMMENT '关联工序',
    `sort_order`    INT NOT NULL DEFAULT 0 COMMENT '排序',
    `remark`        VARCHAR(255) NULL COMMENT '备注',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`    BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`    BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_bomitem_record` (`record_id`),
    UNIQUE KEY `uk_bomitem_child` (`bom_id`, `child_item_id`),
    KEY `idx_bomitem_item` (`child_item_id`),
    KEY `idx_bomitem_process` (`process_id`),
    CONSTRAINT `fk_bomitem_bom` FOREIGN KEY (`bom_id`) REFERENCES `bom` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_bomitem_child` FOREIGN KEY (`child_item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_bomitem_process` FOREIGN KEY (`process_id`) REFERENCES `process` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='BOM 明细表';

-- 工艺路线
CREATE TABLE IF NOT EXISTS `process_route` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `item_id`        BIGINT UNSIGNED NOT NULL COMMENT '产品/父件ID',
    `bom_id`         BIGINT UNSIGNED NULL COMMENT '关联BOM',
    `process_id`     BIGINT UNSIGNED NOT NULL COMMENT '工序ID',
    `sequence_no`    INT NOT NULL COMMENT '工序顺序',
    `standard_hours` DECIMAL(10,4) NOT NULL DEFAULT 0 COMMENT '标准工时',
    `work_center_id` BIGINT UNSIGNED NULL COMMENT '工作中心',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`     TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_route_record` (`record_id`),
    UNIQUE KEY `uk_route_seq` (`item_id`, `sequence_no`),
    KEY `idx_route_bom` (`bom_id`),
    KEY `idx_route_process` (`process_id`),
    KEY `idx_route_wc` (`work_center_id`),
    CONSTRAINT `fk_route_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_route_bom` FOREIGN KEY (`bom_id`) REFERENCES `bom` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_route_process` FOREIGN KEY (`process_id`) REFERENCES `process` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_route_wc` FOREIGN KEY (`work_center_id`) REFERENCES `work_centers` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工艺路线表';

-- 供应商
CREATE TABLE IF NOT EXISTS `suppliers` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `supplier_code`  VARCHAR(50) NOT NULL COMMENT '供应商编码',
    `supplier_name`  VARCHAR(100) NOT NULL COMMENT '供应商名称',
    `contact_person` VARCHAR(50) NULL COMMENT '联系人',
    `phone`          VARCHAR(20) NULL COMMENT '联系电话',
    `email`          VARCHAR(100) NULL COMMENT '邮箱',
    `address`        VARCHAR(255) NULL COMMENT '地址',
    `payment_terms`  VARCHAR(50) NULL COMMENT '付款条款',
    `status`         TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`     TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_supplier_record` (`record_id`),
    UNIQUE KEY `uk_supplier_code` (`supplier_code`),
    KEY `idx_supplier_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='供应商表';

-- 仓库
CREATE TABLE IF NOT EXISTS `warehouses` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `warehouse_code` VARCHAR(50) NOT NULL COMMENT '仓库编码',
    `warehouse_name` VARCHAR(100) NOT NULL COMMENT '仓库名称',
    `location`       VARCHAR(100) NULL COMMENT '仓库位置',
    `manager_id`     BIGINT UNSIGNED NULL COMMENT '仓库管理员(员工ID，约束后加)',
    `capacity`       DECIMAL(18,2) NULL COMMENT '容量',
    `status`         TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`     TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_wh_record` (`record_id`),
    UNIQUE KEY `uk_wh_code` (`warehouse_code`),
    KEY `idx_wh_manager` (`manager_id`),
    KEY `idx_wh_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='仓库表';

-- 库位
CREATE TABLE IF NOT EXISTS `warehouse_locations` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`     CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `warehouse_id`  BIGINT UNSIGNED NOT NULL COMMENT '仓库ID',
    `location_code` VARCHAR(32) NOT NULL COMMENT '库位编码',
    `location_name` VARCHAR(64) NOT NULL COMMENT '库位名称',
    `zone`          VARCHAR(32) NULL COMMENT '库区',
    `status`        TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`        VARCHAR(255) NULL COMMENT '备注',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`    BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`    BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`    TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_loc_record` (`record_id`),
    UNIQUE KEY `uk_loc_code` (`warehouse_id`, `location_code`),
    KEY `idx_loc_wh` (`warehouse_id`),
    KEY `idx_loc_status` (`status`),
    CONSTRAINT `fk_loc_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库位表';
