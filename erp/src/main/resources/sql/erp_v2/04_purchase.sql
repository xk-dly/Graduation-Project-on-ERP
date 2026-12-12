-- ============================================================
-- erp_v2 04 采购管理（8 张）
-- purchase_requisitions / purchase_requisition_items
-- purchase_orders / po_items / purchase_order_changes
-- goods_receipts / goods_receipt_items / supplier_prices
-- ============================================================

USE `erp_v2`;

-- 采购申请
CREATE TABLE IF NOT EXISTS `purchase_requisitions` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `requisition_no` VARCHAR(50) NOT NULL COMMENT '申请单号',
    `dept_id`        BIGINT UNSIGNED NULL COMMENT '申请部门',
    `applicant_id`   BIGINT UNSIGNED NULL COMMENT '申请人(员工ID)',
    `apply_date`     DATE NOT NULL COMMENT '申请日期',
    `required_date`  DATE NULL COMMENT '需求日期',
    `status`         TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1待审批 2已审批 3已拒绝 4已转订单 5已取消',
    `audited_by`     BIGINT UNSIGNED NULL COMMENT '审批人',
    `audited_at`     DATETIME NULL COMMENT '审批时间',
    `audit_remark`   VARCHAR(255) NULL COMMENT '审批意见',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_req_record` (`record_id`),
    UNIQUE KEY `uk_req_no` (`requisition_no`),
    KEY `idx_req_dept` (`dept_id`),
    KEY `idx_req_applicant` (`applicant_id`),
    KEY `idx_req_status` (`status`),
    CONSTRAINT `fk_req_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_req_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购申请表';

-- 采购申请明细
CREATE TABLE IF NOT EXISTS `purchase_requisition_items` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `requisition_id` BIGINT UNSIGNED NOT NULL COMMENT '申请单ID',
    `item_id`        BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `quantity`       DECIMAL(18,4) NOT NULL COMMENT '申请数量',
    `estimated_price` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '预估单价',
    `amount`         DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '预估金额',
    `purpose`        VARCHAR(255) NULL COMMENT '用途',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_reqitem_record` (`record_id`),
    KEY `idx_reqitem_req` (`requisition_id`),
    KEY `idx_reqitem_item` (`item_id`),
    CONSTRAINT `fk_reqitem_req` FOREIGN KEY (`requisition_id`) REFERENCES `purchase_requisitions` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_reqitem_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购申请明细表';

-- 采购订单
CREATE TABLE IF NOT EXISTS `purchase_orders` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`      CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `order_no`       VARCHAR(50) NOT NULL COMMENT '采购单号',
    `supplier_id`    BIGINT UNSIGNED NOT NULL COMMENT '供应商ID',
    `requisition_id` BIGINT UNSIGNED NULL COMMENT '采购申请ID',
    `order_date`     DATE NOT NULL COMMENT '下单日期',
    `expected_date`  DATE NULL COMMENT '预计到货日期',
    `total_amount`   DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '订单总金额',
    `status`         TINYINT NOT NULL DEFAULT 0 COMMENT '0待确认 1已确认 2部分到货 3已完成 4已取消',
    `dept_id`        BIGINT UNSIGNED NULL COMMENT '采购部门',
    `operator_id`    BIGINT UNSIGNED NULL COMMENT '操作员(员工ID)',
    `audited_by`     BIGINT UNSIGNED NULL COMMENT '审批人',
    `audited_at`     DATETIME NULL COMMENT '审批时间',
    `audit_remark`   VARCHAR(255) NULL COMMENT '审批意见',
    `remark`         VARCHAR(255) NULL COMMENT '备注',
    `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`     BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`     BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_po_record` (`record_id`),
    UNIQUE KEY `uk_po_no` (`order_no`),
    KEY `idx_po_supplier` (`supplier_id`),
    KEY `idx_po_req` (`requisition_id`),
    KEY `idx_po_status` (`status`),
    KEY `idx_po_date` (`order_date`),
    CONSTRAINT `fk_po_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_po_req` FOREIGN KEY (`requisition_id`) REFERENCES `purchase_requisitions` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_po_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_po_operator` FOREIGN KEY (`operator_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购订单表';

-- 采购订单明细
CREATE TABLE IF NOT EXISTS `po_items` (
    `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`         CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `order_id`          BIGINT UNSIGNED NOT NULL COMMENT '采购订单ID',
    `item_id`           BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `quantity`          DECIMAL(18,4) NOT NULL COMMENT '订购数量',
    `unit_price`        DECIMAL(18,4) NOT NULL COMMENT '单价',
    `amount`            DECIMAL(18,2) NOT NULL COMMENT '小计金额',
    `received_quantity` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '已收数量',
    `remark`            VARCHAR(255) NULL COMMENT '备注',
    `created_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_poitem_record` (`record_id`),
    KEY `idx_poitem_order` (`order_id`),
    KEY `idx_poitem_item` (`item_id`),
    CONSTRAINT `fk_poitem_order` FOREIGN KEY (`order_id`) REFERENCES `purchase_orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_poitem_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购订单明细表';

-- 采购订单变更历史
CREATE TABLE IF NOT EXISTS `purchase_order_changes` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`     CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `order_id`      BIGINT UNSIGNED NOT NULL COMMENT '采购订单ID',
    `change_no`     VARCHAR(50) NOT NULL COMMENT '变更单号',
    `change_type`   TINYINT NOT NULL COMMENT '1数量 2单价 3交期 4供应商 5其他',
    `before_data`   JSON NULL COMMENT '变更前',
    `after_data`    JSON NULL COMMENT '变更后',
    `change_reason` VARCHAR(255) NULL COMMENT '变更原因',
    `status`        TINYINT NOT NULL DEFAULT 0 COMMENT '0待审批 1已通过 2已拒绝',
    `audited_by`    BIGINT UNSIGNED NULL COMMENT '审批人',
    `audited_at`    DATETIME NULL COMMENT '审批时间',
    `audit_remark`  VARCHAR(255) NULL COMMENT '审批意见',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`    BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`    BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_poc_record` (`record_id`),
    UNIQUE KEY `uk_poc_no` (`change_no`),
    KEY `idx_poc_order` (`order_id`),
    KEY `idx_poc_status` (`status`),
    CONSTRAINT `fk_poc_order` FOREIGN KEY (`order_id`) REFERENCES `purchase_orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购订单变更表';

-- 到货/验收单
CREATE TABLE IF NOT EXISTS `goods_receipts` (
    `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`    CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `receipt_no`   VARCHAR(50) NOT NULL COMMENT '验收单号',
    `order_id`     BIGINT UNSIGNED NOT NULL COMMENT '采购订单ID',
    `warehouse_id` BIGINT UNSIGNED NOT NULL COMMENT '入库仓库',
    `receipt_date` DATE NOT NULL COMMENT '到货日期',
    `receiver_id`  BIGINT UNSIGNED NULL COMMENT '验收人(员工ID)',
    `dept_id`      BIGINT UNSIGNED NULL COMMENT '部门ID',
    `status`       TINYINT NOT NULL DEFAULT 0 COMMENT '0待验收 1验收中 2已完成 3已取消',
    `remark`       VARCHAR(255) NULL COMMENT '备注',
    `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`   BIGINT UNSIGNED NULL COMMENT '创建人',
    `updated_by`   BIGINT UNSIGNED NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_gr_record` (`record_id`),
    UNIQUE KEY `uk_gr_no` (`receipt_no`),
    KEY `idx_gr_order` (`order_id`),
    KEY `idx_gr_wh` (`warehouse_id`),
    KEY `idx_gr_status` (`status`),
    CONSTRAINT `fk_gr_order` FOREIGN KEY (`order_id`) REFERENCES `purchase_orders` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_gr_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_gr_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `employees` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_gr_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_dept` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='到货验收单表';

-- 验收明细
CREATE TABLE IF NOT EXISTS `goods_receipt_items` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`     CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `receipt_id`    BIGINT UNSIGNED NOT NULL COMMENT '验收单ID',
    `po_item_id`    BIGINT UNSIGNED NOT NULL COMMENT '采购明细ID',
    `item_id`       BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `received_qty`  DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '到货数量',
    `qualified_qty` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '合格数量',
    `rejected_qty`  DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '不合格数量',
    `remark`        VARCHAR(255) NULL COMMENT '备注',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_gri_record` (`record_id`),
    KEY `idx_gri_receipt` (`receipt_id`),
    KEY `idx_gri_poitem` (`po_item_id`),
    KEY `idx_gri_item` (`item_id`),
    CONSTRAINT `fk_gri_receipt` FOREIGN KEY (`receipt_id`) REFERENCES `goods_receipts` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_gri_poitem` FOREIGN KEY (`po_item_id`) REFERENCES `po_items` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_gri_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='验收明细表';

-- 供应商历史价格
CREATE TABLE IF NOT EXISTS `supplier_prices` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`   CHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL COMMENT '业务唯一标识(MD5)',
    `supplier_id` BIGINT UNSIGNED NOT NULL COMMENT '供应商ID',
    `item_id`     BIGINT UNSIGNED NOT NULL COMMENT '物料ID',
    `price`       DECIMAL(18,4) NOT NULL COMMENT '价格',
    `currency`    VARCHAR(10) NOT NULL DEFAULT 'CNY' COMMENT '币种',
    `effective_date` DATE NOT NULL COMMENT '生效日期',
    `expire_date` DATE NULL COMMENT '失效日期',
    `source_type` TINYINT NOT NULL DEFAULT 1 COMMENT '1采购订单 2手工录入',
    `order_id`    BIGINT UNSIGNED NULL COMMENT '来源采购订单ID',
    `status`      TINYINT NOT NULL DEFAULT 1 COMMENT '1有效 0失效',
    `remark`      VARCHAR(255) NULL COMMENT '备注',
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `created_by`  BIGINT UNSIGNED NULL COMMENT '创建人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sp_record` (`record_id`),
    KEY `idx_sp_supplier_item` (`supplier_id`, `item_id`, `effective_date`),
    KEY `idx_sp_order` (`order_id`),
    CONSTRAINT `fk_sp_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_sp_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_sp_order` FOREIGN KEY (`order_id`) REFERENCES `purchase_orders` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='供应商历史价格表';
