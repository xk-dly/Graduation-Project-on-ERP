-- ============================================================
-- erp_v2 07 生产管理（5 张）
-- production_equipment / work_orders / work_order_materials
-- production_reports / work_order_completions
-- ============================================================

USE `erp_v2`;

-- 生产设备
CREATE TABLE IF NOT EXISTS `production_equipment` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `equipment_code`  VARCHAR(50) NOT NULL COMMENT '设备编码',
    `equipment_name`  VARCHAR(100) NOT NULL COMMENT '设备名称',
    `model`           VARCHAR(50) NULL COMMENT '型号',
    `manufacturer`    VARCHAR(100) NULL COMMENT '制造商',
    `purchase_date`   DATE NULL COMMENT '购买日期',
    `location`        VARCHAR(100) NULL COMMENT '存放位置',
    `work_center_id`  BIGINT UNSIGNED NULL COMMENT '所属工作中心',
    `status`          TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 2维修中 3报废',
    `remark`          VARCHAR(255) NULL COMMENT '备注',
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`      BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`      BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`      TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_equip_record` (`record_id`),
    UNIQUE KEY `uk_equip_code` (`equipment_code`),
    KEY `idx_equip_wc` (`work_center_id`),
    KEY `idx_equip_status` (`status`),
    CONSTRAINT `fk_equip_wc` FOREIGN KEY (`work_center_id`) REFERENCES `work_centers` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='生产设备表';

-- 生产工单
CREATE TABLE IF NOT EXISTS `work_orders` (
    `id`                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`          CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `order_no`           VARCHAR(50) NOT NULL COMMENT '工单号',
    `product_id`         BIGINT UNSIGNED NOT NULL COMMENT '产品ID',
    `bom_id`             BIGINT UNSIGNED NULL COMMENT 'BOM ID',
    `sales_order_id`     BIGINT UNSIGNED NULL COMMENT '关联销售订单',
    `quantity`           DECIMAL(18,4) NOT NULL COMMENT '计划产量',
    `planned_start_date` DATE NULL COMMENT '计划开始日期',
    `planned_end_date`   DATE NULL COMMENT '计划结束日期',
    `actual_start_date`  DATE NULL COMMENT '实际开始日期',
    `actual_end_date`    DATE NULL COMMENT '实际结束日期',
    `status`             TINYINT NOT NULL DEFAULT 0 COMMENT '0待下达 1已下达 2生产中 3已完工 4已取消',
    `priority`           TINYINT NOT NULL DEFAULT 1 COMMENT '1普通 2紧急',
    `dept_id`            BIGINT UNSIGNED NULL COMMENT '生产部门',
    `operator_id`        BIGINT UNSIGNED NULL COMMENT '负责人(员工ID)',
    `remark`             VARCHAR(255) NULL COMMENT '备注',
    `created_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`         BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`         BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_wo_record` (`record_id`),
    UNIQUE KEY `uk_wo_no` (`order_no`),
    KEY `idx_wo_product` (`product_id`),
    KEY `idx_wo_bom` (`bom_id`),
    KEY `idx_wo_so` (`sales_order_id`),
    KEY `idx_wo_status` (`status`),
    KEY `idx_wo_plan_date` (`planned_start_date`),
    CONSTRAINT `fk_wo_product` FOREIGN KEY (`product_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_wo_bom` FOREIGN KEY (`bom_id`) REFERENCES `bom` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_wo_so` FOREIGN KEY (`sales_order_id`) REFERENCES `sales_orders` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_wo_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_wo_operator` FOREIGN KEY (`operator_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='生产工单表';

-- 工单物料需求/领料
CREATE TABLE IF NOT EXISTS `work_order_materials` (
    `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`         CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `work_order_id`     BIGINT UNSIGNED NOT NULL COMMENT '工单ID',
    `item_id`           BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `required_quantity` DECIMAL(18,4) NOT NULL COMMENT '需求数量',
    `issued_quantity`   DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '已领数量',
    `consumed_quantity` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '已耗数量',
    `loss_quantity`     DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '损耗数量',
    `unit_cost`         DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '单位成本',
    `amount`            DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '金额',
    `remark`            VARCHAR(255) NULL COMMENT '备注',
    `created_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_wom_record` (`record_id`),
    UNIQUE KEY `uk_wom_wo_item` (`work_order_id`, `item_id`),
    KEY `idx_wom_item` (`item_id`),
    CONSTRAINT `fk_wom_wo` FOREIGN KEY (`work_order_id`) REFERENCES `work_orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_wom_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单物料需求表';

-- 生产报工
CREATE TABLE IF NOT EXISTS `production_reports` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `report_no`       VARCHAR(50) NOT NULL COMMENT '报工单号',
    `work_order_id`   BIGINT UNSIGNED NOT NULL COMMENT '工单ID',
    `process_id`      BIGINT UNSIGNED NOT NULL COMMENT '工序ID',
    `employee_id`     BIGINT UNSIGNED NOT NULL COMMENT '报工员工',
    `equipment_id`    BIGINT UNSIGNED NULL COMMENT '使用设备',
    `report_date`     DATE NOT NULL COMMENT '报工日期',
    `good_quantity`   DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '良品数量',
    `bad_quantity`    DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '废品数量',
    `work_hours`      DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '实际工时',
    `hour_rate`       DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '工时单价',
    `labor_cost`      DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '人工成本',
    `remark`          VARCHAR(255) NULL COMMENT '备注',
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`      BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`      BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pr_record` (`record_id`),
    UNIQUE KEY `uk_pr_no` (`report_no`),
    KEY `idx_pr_wo` (`work_order_id`),
    KEY `idx_pr_process` (`process_id`),
    KEY `idx_pr_emp_date` (`employee_id`, `report_date`),
    KEY `idx_pr_equip` (`equipment_id`),
    CONSTRAINT `fk_pr_wo` FOREIGN KEY (`work_order_id`) REFERENCES `work_orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_pr_process` FOREIGN KEY (`process_id`) REFERENCES `process` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_pr_emp` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_pr_equip` FOREIGN KEY (`equipment_id`) REFERENCES `production_equipment` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='生产报工表';

-- 完工入库
CREATE TABLE IF NOT EXISTS `work_order_completions` (
    `id`                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`          CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `completion_no`      VARCHAR(50) NOT NULL COMMENT '完工单号',
    `work_order_id`      BIGINT UNSIGNED NOT NULL COMMENT '工单ID',
    `product_id`         BIGINT UNSIGNED NOT NULL COMMENT '产品ID',
    `warehouse_id`       BIGINT UNSIGNED NOT NULL COMMENT '入库仓库',
    `location_id`        BIGINT UNSIGNED NOT NULL COMMENT '入库库位',
    `quantity`           DECIMAL(18,4) NOT NULL COMMENT '完工数量',
    `qualified_quantity` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '合格数量',
    `completion_date`    DATE NOT NULL COMMENT '完工日期',
    `inbound_order_id`   BIGINT UNSIGNED NULL COMMENT '关联入库单',
    `remark`             VARCHAR(255) NULL COMMENT '备注',
    `created_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`         BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`         BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_woc_record` (`record_id`),
    UNIQUE KEY `uk_woc_no` (`completion_no`),
    KEY `idx_woc_wo` (`work_order_id`),
    KEY `idx_woc_product` (`product_id`),
    KEY `idx_woc_wh` (`warehouse_id`),
    KEY `idx_woc_inbound` (`inbound_order_id`),
    CONSTRAINT `fk_woc_wo` FOREIGN KEY (`work_order_id`) REFERENCES `work_orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_woc_product` FOREIGN KEY (`product_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_woc_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_woc_loc` FOREIGN KEY (`location_id`) REFERENCES `warehouse_locations` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_woc_inbound` FOREIGN KEY (`inbound_order_id`) REFERENCES `inbound_orders` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='完工入库表';
