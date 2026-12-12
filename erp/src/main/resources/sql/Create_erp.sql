# -- 数据库初始化
# CREATE DATABASE IF NOT EXISTS `erp` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
# USE `erp`;
#
# SET FOREIGN_KEY_CHECKS = 0;
#
# -- 🧱 系统/权限/基础
#
#
# CREATE TABLE `employees` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `code` VARCHAR(30) UNIQUE NOT NULL COMMENT '工号',
#     `name` VARCHAR(50) NOT NULL COMMENT '姓名',
#     `phone` VARCHAR(20) COMMENT '手机号',
#     `status` TINYINT DEFAULT 0 COMMENT '状态 0入职 1上班 2下班 3加班 4离职',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0
# ) ENGINE=InnoDB COMMENT='员工表';
#
# CREATE TABLE `positions` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `emp_id` BIGINT COMMENT '员工关联',
#     `position` VARCHAR(50) NOT NULL COMMENT '岗位名称',
# #     `rate_amt` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '基础工时费率',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '软删除',
#     CONSTRAINT `fk_pos_emp` FOREIGN KEY (`emp_id`) REFERENCES `employees`(`id`) ON DELETE SET NULL ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='员工任职表';
#
# CREATE TABLE `users` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '账号',
#     `pwd_hash` VARCHAR(100) NOT NULL COMMENT '密码哈希',
#     `name` VARCHAR(10) NOT NULL COMMENT '昵称',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
#     `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '软删除'
# ) ENGINE=InnoDB COMMENT='用户表（登录）';
#
# CREATE TABLE `permission` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `user_id` BIGINT COMMENT '用户关联',
#     `data_scope` TINYINT DEFAULT 0 COMMENT '数据权限范围 (0:游客 1:全部 2:自定义 3:本部门 4:本部门及以下 5:仅本人)',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
# #     `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '软删除',
#     CONSTRAINT `fk_per_users` FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='权限表';
#
# -- 📦 销售 & 采购
# CREATE TABLE `customers` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
# #     `code` VARCHAR(30) UNIQUE NOT NULL COMMENT '客户编码',
#     `cust_name` VARCHAR(50) NOT NULL COMMENT '客户名称',
#     `erp_name` VARCHAR(100) NOT NULL COMMENT '企业名称',
#     `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
#     `source` ENUM('web','exhib','referral','offline') COMMENT '获客渠道 网站 展览会 中介介绍 线下店',
#     `notes` VARCHAR(200) COMMENT '客户备注',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0
# ) ENGINE=InnoDB COMMENT='客户表';
#
# CREATE TABLE `sales_orders` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `so_no` VARCHAR(30) UNIQUE NOT NULL COMMENT '销售单号',
#     `cust_id` BIGINT COMMENT '客户关联',
#     `order_date` DATETIME NOT NULL COMMENT '下单时间',
#     `ship_date` DATETIME COMMENT '要求交期',
#     `total_amt` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '订单总额',
#     `status` TINYINT DEFAULT 0 COMMENT '状态 0待审核 1已审核 2待发货 3已发货 4待验收 5完成 6已取消 7被取消',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_so_cust` FOREIGN KEY (`cust_id`) REFERENCES `customers`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='销售订单表';
#
# -- 先创建物料表 统计有多少物料耗材（铁皮 纸箱 包装纸 零件 等等
# CREATE TABLE `items` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `code` VARCHAR(30) UNIQUE NOT NULL COMMENT '物料编码(对应采购单号)',
#     `name` VARCHAR(100) NOT NULL COMMENT '物料名称',
#     `type` ENUM('raw','part','finish') NOT NULL COMMENT '类型(原材料 零件 成品)',
#     `spec` VARCHAR(100) COMMENT '规格型号',
#     `count` DECIMAL(10,3) NOT NULL COMMENT '数量',
#     `unit` VARCHAR(10) NOT NULL COMMENT '计量单位',
# #     `is_showroom` TINYINT(1) DEFAULT 0 COMMENT '是否产品目录展示',
# #     `std_cost` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '标准成本',
# #     `ext_props` JSON COMMENT '扩展属性',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0
# ) ENGINE=InnoDB COMMENT='物料主数据表';
#
# CREATE TABLE `order_items` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `so_id` BIGINT NOT NULL COMMENT '订单关联',
#     `item_id` BIGINT NOT NULL COMMENT '物料关联',
#     `qty` DECIMAL(10,3) NOT NULL COMMENT '订单数量',
#     `unit_price` DECIMAL(12,2) NOT NULL COMMENT '销售单价',
#     `line_amt` DECIMAL(12,2) NOT NULL COMMENT '行金额',
#     `snap_cost` DECIMAL(12,2) NOT NULL COMMENT '冻结标准成本',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_oi_so` FOREIGN KEY (`so_id`) REFERENCES `sales_orders`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#     CONSTRAINT `fk_oi_item` FOREIGN KEY (`item_id`) REFERENCES `items`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='采购订单明细表';
#
# CREATE TABLE `suppliers` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `code` VARCHAR(30) UNIQUE NOT NULL COMMENT '供应商编码',
#     `name` VARCHAR(100) NOT NULL COMMENT '企业名称',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0
# ) ENGINE=InnoDB COMMENT='供应商表';
#
# CREATE TABLE `purchase_orders` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `po_no` VARCHAR(30) UNIQUE NOT NULL COMMENT '采购单号',
#     `sup_id` BIGINT COMMENT '供应商关联',
#     `order_date` DATETIME NOT NULL COMMENT '采购日期',
#     `total_amt` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '采购总额',
#     `status` TINYINT DEFAULT 0 COMMENT '状态 0待审核 1已审核 2待发货 3已发货 4待验收 5完成 6已取消 7被取消',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_po_sup` FOREIGN KEY (`sup_id`) REFERENCES `suppliers`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='采购订单表';
#
# CREATE TABLE `po_items` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `po_id` BIGINT COMMENT '采购单关联',
#     `item_id` BIGINT NOT NULL COMMENT '原料/耗材',
#     `qty` DECIMAL(10,3) NOT NULL COMMENT '采购量',
#     `price` DECIMAL(12,2) NOT NULL COMMENT '采购单价',
#     `recv_qty` DECIMAL(10,3) NOT NULL DEFAULT 0.000 COMMENT '已收数量',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_pi_po` FOREIGN KEY (`po_id`) REFERENCES `purchase_orders`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#     CONSTRAINT `fk_pi_item` FOREIGN KEY (`item_id`) REFERENCES `items`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='采购订单明细表';
#
#
# -- 🏭 生产 & 仓储
# CREATE TABLE `warehouses` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `code` VARCHAR(30) UNIQUE NOT NULL COMMENT '库区编码',
#     `name` VARCHAR(50) NOT NULL COMMENT '仓库名称',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0
# ) ENGINE=InnoDB COMMENT='仓库表';
#
# CREATE TABLE `bom` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `parent_id` BIGINT NOT NULL COMMENT '父物料',
#     `child_id` BIGINT NOT NULL COMMENT '子物料',
#     `req_qty` DECIMAL(10,3) NOT NULL COMMENT '理论用量',
#     `loss` DECIMAL(5,2) DEFAULT 0.00 COMMENT '损耗率',
#     `status` TINYINT DEFAULT 0 COMMENT '状态',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_bom_parent` FOREIGN KEY (`parent_id`) REFERENCES `items`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#     CONSTRAINT `fk_bom_child` FOREIGN KEY (`child_id`) REFERENCES `items`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='BOM清单表';
#
# CREATE TABLE `work_orders` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `wo_no` VARCHAR(30) UNIQUE NOT NULL COMMENT '生产工单号',
#     `so_id` BIGINT COMMENT '关联销售单',
#     `item_id` BIGINT NOT NULL COMMENT '产出成品',
#     `plan_qty` DECIMAL(10,3) NOT NULL COMMENT '计划数量',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_wo_so` FOREIGN KEY (`so_id`) REFERENCES `sales_orders`(`id`) ON DELETE SET NULL ON UPDATE CASCADE,
#     CONSTRAINT `fk_wo_item` FOREIGN KEY (`item_id`) REFERENCES `items`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='生产工单表';
#
# CREATE TABLE `process_steps` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `code` VARCHAR(20) UNIQUE NOT NULL COMMENT '工序编码',
#     `std_hrs` DECIMAL(8,2) NOT NULL COMMENT '标准工时',
#     `machine_type` VARCHAR(30) COMMENT '设备类型',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0
# ) ENGINE=InnoDB COMMENT='工序主数据表';
#
# CREATE TABLE `production_reports` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `wo_id` BIGINT NOT NULL COMMENT '工单关联',
#     `step_id` BIGINT NOT NULL COMMENT '工序关联',
#     `emp_id` BIGINT NOT NULL COMMENT '员工关联',
#     `report_date` DATETIME NOT NULL COMMENT '报工时间',
#     `good_qty` DECIMAL(10,3) NOT NULL COMMENT '良品数量',
#     `bad_qty` DECIMAL(10,3) NOT NULL DEFAULT 0.000 COMMENT '废品数量',
#     `act_hrs` DECIMAL(8,2) NOT NULL COMMENT '实际工时',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_pr_wo` FOREIGN KEY (`wo_id`) REFERENCES `work_orders`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#         CONSTRAINT `fk_pr_step` FOREIGN KEY (`step_id`) REFERENCES `process_steps`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#     CONSTRAINT `fk_pr_emp` FOREIGN KEY (`emp_id`) REFERENCES `employees`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='生产报表';
#
# CREATE TABLE `inventory` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `item_id` BIGINT NOT NULL COMMENT '物料关联',
#     `wh_id` BIGINT NOT NULL COMMENT '仓库关联',
#     `qty` DECIMAL(10,3) NOT NULL DEFAULT 0.000 COMMENT '实时可用量',
#     `status` TINYINT DEFAULT 0 COMMENT '状态',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     UNIQUE KEY `uk_item_wh` (`item_id`, `wh_id`),
#     CONSTRAINT `fk_inv_item` FOREIGN KEY (`item_id`) REFERENCES `items`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#     CONSTRAINT `fk_inv_wh` FOREIGN KEY (`wh_id`) REFERENCES `warehouses`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='实时库存表';
#
# CREATE TABLE `stock_movements` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `item_id` BIGINT NOT NULL COMMENT '物料关联',
#     `wh_id` BIGINT NOT NULL COMMENT '仓库关联',
#     `type` ENUM('recv','pick','in','out','scrap','adj') NOT NULL COMMENT '流水类型',
#     `ref_no` VARCHAR(30) COMMENT '关联单号',
#     `qty` DECIMAL(10,3) NOT NULL COMMENT '变动数量',
#     `cost` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '单位成本',
#     `batch_no` VARCHAR(30) COMMENT '批次号',
#     `move_date` DATETIME NOT NULL COMMENT '变动时间',
#     `operator_id` BIGINT COMMENT '操作人',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     KEY `idx_ref` (`ref_no`),
#     CONSTRAINT `fk_sm_item` FOREIGN KEY (`item_id`) REFERENCES `items`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#     CONSTRAINT `fk_sm_wh` FOREIGN KEY (`wh_id`) REFERENCES `warehouses`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#     CONSTRAINT `fk_sm_emp` FOREIGN KEY (`operator_id`) REFERENCES `employees`(`id`) ON DELETE SET NULL ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='库存流水表';
#
#
# -- 💰 财务
# CREATE TABLE `receivables` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `so_id` BIGINT UNIQUE NOT NULL COMMENT '销售单关联',
#     `cust_id` BIGINT NOT NULL COMMENT '客户关联',
#     `due_date` DATETIME COMMENT '账期截止',
#     `total_amt` DECIMAL(12,2) NOT NULL COMMENT '应收总额',
#     `paid_amt` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '已收金额',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_ar_so` FOREIGN KEY (`so_id`) REFERENCES `sales_orders`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#     CONSTRAINT `fk_ar_cust` FOREIGN KEY (`cust_id`) REFERENCES `customers`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='应收账款表';
#
# CREATE TABLE `payables` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `po_id` BIGINT UNIQUE NOT NULL COMMENT '采购单关联',
#     `sup_id` BIGINT NOT NULL COMMENT '供应商关联',
#     `due_date` DATETIME COMMENT '付款截止',
#     `total_amt` DECIMAL(12,2) NOT NULL COMMENT '应付总额',
#     `paid_amt` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '已付金额',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_ap_po` FOREIGN KEY (`po_id`) REFERENCES `purchase_orders`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
#     CONSTRAINT `fk_ap_sup` FOREIGN KEY (`sup_id`) REFERENCES `suppliers`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='应付账款表';
#
# CREATE TABLE `order_costs` (
#     `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
#     `so_id` BIGINT UNIQUE NOT NULL COMMENT '销售单关联',
#     `mat_cost` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '材料成本',
#     `labor_cost` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '人工成本',
#     `overhead` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '分摊制造费用',
#     `total_cost` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '订单总成本',
#     `calc_date` DATETIME COMMENT '核算时间',
#     `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
#     `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     `is_deleted` TINYINT(1) DEFAULT 0,
#     CONSTRAINT `fk_oc_so` FOREIGN KEY (`so_id`) REFERENCES `sales_orders`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE
# ) ENGINE=InnoDB COMMENT='订单成本核算表';
#
# SET FOREIGN_KEY_CHECKS = 1;
