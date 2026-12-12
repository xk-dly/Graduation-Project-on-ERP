-- ============================================================
-- erp_v2 08 成本与财务（9 张）
-- cost_rates / manufacturing_overheads / inventory_cost
-- receivables / payables / payment_records
-- sales_order_costs / work_order_costs / financial_transactions
-- ============================================================

USE `erp_v2`;

-- 成本费率参数
CREATE TABLE IF NOT EXISTS `cost_rates` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `rate_code`      VARCHAR(32) NOT NULL COMMENT '费率编码',
    `rate_name`      VARCHAR(64) NOT NULL COMMENT '费率名称',
    `rate_type`      TINYINT NOT NULL COMMENT '1工时单价 2制造费用率 3机器费率',
    `rate_value`     DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '费率值',
    `unit`           VARCHAR(20) NULL COMMENT '单位',
    `effective_date` DATE NOT NULL COMMENT '生效日期',
    `expire_date`    DATE NULL COMMENT '失效日期',
    `status`         TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    `is_deleted`     TINYINT NOT NULL DEFAULT 0 COMMENT '1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rate_record` (`record_id`),
    UNIQUE KEY `uk_rate_code` (`rate_code`),
    KEY `idx_rate_type` (`rate_type`, `effective_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成本费率表';

-- 制造费用池
CREATE TABLE IF NOT EXISTS `manufacturing_overheads` (
    `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`         CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `period`            VARCHAR(7) NOT NULL COMMENT '期间 yyyy-MM',
    `overhead_type`     VARCHAR(50) NOT NULL COMMENT '费用类型',
    `amount`            DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '金额',
    `allocation_basis`  TINYINT NOT NULL DEFAULT 1 COMMENT '1工时分摊 2产量分摊 3人工成本分摊',
    `allocation_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未分摊 1已分摊',
    `remark`            VARCHAR(255) NULL COMMENT '备注',
    `created_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`        BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`        BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_overhead_record` (`record_id`),
    KEY `idx_overhead_period` (`period`),
    KEY `idx_overhead_status` (`allocation_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='制造费用表';

-- 库存均价/价值
CREATE TABLE IF NOT EXISTS `inventory_cost` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`     CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `item_id`       BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `warehouse_id`  BIGINT UNSIGNED NOT NULL COMMENT '仓库ID',
    `quantity`      DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '库存数量',
    `avg_cost`      DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '平均成本单价',
    `total_cost`    DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '库存总成本',
    `last_calc_date` DATE NULL COMMENT '最后核算日期',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_invcost_record` (`record_id`),
    UNIQUE KEY `uk_invcost_item_wh` (`item_id`, `warehouse_id`),
    KEY `idx_invcost_item` (`item_id`),
    CONSTRAINT `fk_invcost_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_invcost_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存成本表';

-- 应收账款
CREATE TABLE IF NOT EXISTS `receivables` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `receivable_no`   VARCHAR(50) NOT NULL COMMENT '应收单号',
    `sales_order_id`  BIGINT UNSIGNED NOT NULL COMMENT '销售订单ID',
    `customer_id`     BIGINT UNSIGNED NOT NULL COMMENT '客户ID',
    `amount`          DECIMAL(18,2) NOT NULL COMMENT '应收金额',
    `received_amount` DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '已收金额',
    `balance_amount`  DECIMAL(18,2) GENERATED ALWAYS AS (`amount` - `received_amount`) VIRTUAL COMMENT '应收余额',
    `due_date`        DATE NULL COMMENT '到期日期',
    `status`          TINYINT NOT NULL DEFAULT 0 COMMENT '0未收 1部分收款 2已收清 3逾期',
    `dept_id`         BIGINT UNSIGNED NULL COMMENT '部门ID',
    `remark`          VARCHAR(255) NULL COMMENT '备注',
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`      BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`      BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ar_record` (`record_id`),
    UNIQUE KEY `uk_ar_no` (`receivable_no`),
    KEY `idx_ar_so` (`sales_order_id`),
    KEY `idx_ar_customer` (`customer_id`),
    KEY `idx_ar_due` (`due_date`),
    KEY `idx_ar_status` (`status`),
    CONSTRAINT `fk_ar_so` FOREIGN KEY (`sales_order_id`) REFERENCES `sales_orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_ar_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_ar_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='应收账款表';

-- 应付账款
CREATE TABLE IF NOT EXISTS `payables` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`       CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `payable_no`      VARCHAR(50) NOT NULL COMMENT '应付单号',
    `purchase_order_id` BIGINT UNSIGNED NOT NULL COMMENT '采购订单ID',
    `supplier_id`     BIGINT UNSIGNED NOT NULL COMMENT '供应商ID',
    `amount`          DECIMAL(18,2) NOT NULL COMMENT '应付金额',
    `paid_amount`     DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '已付金额',
    `balance_amount`  DECIMAL(18,2) GENERATED ALWAYS AS (`amount` - `paid_amount`) VIRTUAL COMMENT '应付余额',
    `due_date`        DATE NULL COMMENT '到期日期',
    `status`          TINYINT NOT NULL DEFAULT 0 COMMENT '0未付 1部分付款 2已付清 3逾期',
    `dept_id`         BIGINT UNSIGNED NULL COMMENT '部门ID',
    `remark`          VARCHAR(255) NULL COMMENT '备注',
    `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`      BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`      BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ap_record` (`record_id`),
    UNIQUE KEY `uk_ap_no` (`payable_no`),
    KEY `idx_ap_po` (`purchase_order_id`),
    KEY `idx_ap_supplier` (`supplier_id`),
    KEY `idx_ap_due` (`due_date`),
    KEY `idx_ap_status` (`status`),
    CONSTRAINT `fk_ap_po` FOREIGN KEY (`purchase_order_id`) REFERENCES `purchase_orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_ap_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_ap_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='应付账款表';

-- 收付款流水
CREATE TABLE IF NOT EXISTS `payment_records` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `payment_no`     VARCHAR(50) NOT NULL COMMENT '收付款单号',
    `payment_type`   TINYINT NOT NULL COMMENT '1收款 2付款',
    `receivable_id`  BIGINT UNSIGNED NULL COMMENT '应收ID',
    `payable_id`     BIGINT UNSIGNED NULL COMMENT '应付ID',
    `amount`         DECIMAL(18,2) NOT NULL COMMENT '金额',
    `payment_method` VARCHAR(30) NULL COMMENT '收付方式',
    `payment_date`   DATE NOT NULL COMMENT '收付日期',
    `operator_id`    BIGINT UNSIGNED NULL COMMENT '操作员(员工ID)',
    `reference_no`   VARCHAR(50) NULL COMMENT '外部流水号',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pay_record` (`record_id`),
    UNIQUE KEY `uk_pay_no` (`payment_no`),
    KEY `idx_pay_ar` (`receivable_id`),
    KEY `idx_pay_ap` (`payable_id`),
    KEY `idx_pay_date` (`payment_date`),
    CONSTRAINT `fk_pay_ar` FOREIGN KEY (`receivable_id`) REFERENCES `receivables` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_pay_ap` FOREIGN KEY (`payable_id`) REFERENCES `payables` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_pay_operator` FOREIGN KEY (`operator_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收付款流水表';

-- 销售订单成本/毛利
CREATE TABLE IF NOT EXISTS `sales_order_costs` (
    `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`        CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `sales_order_id`   BIGINT UNSIGNED NOT NULL COMMENT '销售订单ID',
    `revenue_amount`   DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '收入金额',
    `material_cost`    DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '材料成本',
    `labor_cost`       DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '人工成本',
    `overhead_cost`    DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '制造费用',
    `total_cost`       DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '总成本',
    `gross_profit`     DECIMAL(18,2) GENERATED ALWAYS AS (`revenue_amount` - `total_cost`) VIRTUAL COMMENT '毛利',
    `gross_margin_rate` DECIMAL(8,2) NOT NULL DEFAULT 0 COMMENT '毛利率%',
    `calc_date`        DATE NULL COMMENT '核算日期',
    `remark`           VARCHAR(255) NULL COMMENT '备注',
    `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_soc_record` (`record_id`),
    UNIQUE KEY `uk_soc_so` (`sales_order_id`),
    CONSTRAINT `fk_soc_so` FOREIGN KEY (`sales_order_id`) REFERENCES `sales_orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售订单成本表';

-- 工单成本
CREATE TABLE IF NOT EXISTS `work_order_costs` (
    `id`                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`          CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `work_order_id`      BIGINT UNSIGNED NOT NULL COMMENT '工单ID',
    `material_cost`      DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '材料成本',
    `labor_cost`         DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '人工成本',
    `overhead_cost`      DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '制造费用',
    `total_cost`         DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '总成本',
    `unit_cost`          DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '单位成本',
    `completed_quantity` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '完工数量',
    `calc_date`          DATE NULL COMMENT '核算日期',
    `remark`             VARCHAR(255) NULL COMMENT '备注',
    `created_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_wocost_record` (`record_id`),
    UNIQUE KEY `uk_wocost_wo` (`work_order_id`),
    CONSTRAINT `fk_wocost_wo` FOREIGN KEY (`work_order_id`) REFERENCES `work_orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单成本表';

-- 经营收支流水
CREATE TABLE IF NOT EXISTS `financial_transactions` (
    `id`                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`          CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `transaction_no`     VARCHAR(50) NOT NULL COMMENT '收支单号',
    `transaction_type`   TINYINT NOT NULL COMMENT '1收入 2支出',
    `category`           VARCHAR(50) NOT NULL COMMENT '收支类别',
    `amount`             DECIMAL(18,2) NOT NULL COMMENT '金额',
    `transaction_date`   DATE NOT NULL COMMENT '收支日期',
    `related_type`       VARCHAR(50) NULL COMMENT '关联类型',
    `related_id`         BIGINT UNSIGNED NULL COMMENT '关联单据ID',
    `payment_record_id`  BIGINT UNSIGNED NULL COMMENT '关联收付款流水',
    `dept_id`            BIGINT UNSIGNED NULL COMMENT '部门ID',
    `operator_id`        BIGINT UNSIGNED NULL COMMENT '操作员(员工ID)',
    `remark`             VARCHAR(255) NULL COMMENT '备注',
    `created_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`         BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`         BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ft_record` (`record_id`),
    UNIQUE KEY `uk_ft_no` (`transaction_no`),
    KEY `idx_ft_type_date` (`transaction_type`, `transaction_date`),
    KEY `idx_ft_pay` (`payment_record_id`),
    KEY `idx_ft_dept` (`dept_id`),
    CONSTRAINT `fk_ft_pay` FOREIGN KEY (`payment_record_id`) REFERENCES `payment_records` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_ft_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_ft_operator` FOREIGN KEY (`operator_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='经营收支流水表';
