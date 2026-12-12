-- ============================================
-- 数据库创建脚本
-- 创建时间：2025-01-10
-- 数据库类型：MySQL 8.0+
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `erp`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci
    DEFAULT ENCRYPTION = 'N';

USE `erp`;

-- ============================================
-- 1. 用户与权限模块
-- ============================================

-- 用户表（登录）
CREATE TABLE `users`
(
    `user_id`       INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    `username`      VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
#     `password_hash` VARCHAR(255) NOT NULL COMMENT '密码哈希',
    `password`      VARCHAR(255) NOT NULL COMMENT '密码',
    `email`         VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    `phone`         VARCHAR(20) COMMENT '手机号',
    `status`        TINYINT  DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `created_at`    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `last_login_at` DATETIME COMMENT '最后登录时间',
    INDEX idx_username (`username`),
    INDEX idx_email (`email`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表（登录）';

-- 权限表
CREATE TABLE `permission`
(
    `permission_id`   INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '权限ID',
    `permission_name` VARCHAR(50)  NOT NULL UNIQUE COMMENT '权限名称',
    `permission_code` VARCHAR(100) NOT NULL UNIQUE COMMENT '权限代码',
    `description`     VARCHAR(255) COMMENT '权限描述',
    `module`          VARCHAR(50) COMMENT '所属模块',
    `created_at`      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_permission_code (`permission_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='权限表';

-- 员工表
CREATE TABLE `employees`
(
    `employee_id` INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '员工ID',
    `user_id`     INT UNSIGNED DEFAULT NULL COMMENT '关联用户ID',
    `employee_no` VARCHAR(20) NOT NULL UNIQUE COMMENT '员工编号',
    `name`        VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender`      TINYINT      DEFAULT 1 COMMENT '性别：1-男 0-女',
    `id_card`     VARCHAR(20) COMMENT '身份证号',
    `phone`       VARCHAR(20) COMMENT '手机号',
    `email`       VARCHAR(100) COMMENT '邮箱',
    `department`  VARCHAR(50) COMMENT '部门',
    `position`    VARCHAR(50) COMMENT '职位',
    `hire_date`   DATE COMMENT '入职日期',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态：1-在职 0-离职',
    `created_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL,
    INDEX idx_employee_no (`employee_no`),
    INDEX idx_department (`department`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='员工表';

-- 员工任职表（一人多职）
CREATE TABLE `positions`
(
    `position_id`   INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '任职ID',
    `employee_id`   INT UNSIGNED NOT NULL COMMENT '员工ID',
    `position_name` VARCHAR(50)  NOT NULL COMMENT '职位名称',
    `is_primary`    TINYINT  DEFAULT 1 COMMENT '是否主职：1-是 0-否',
    `start_date`    DATE COMMENT '任职开始日期',
    `end_date`      DATE COMMENT '任职结束日期',
    `created_at`    DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE CASCADE,
    INDEX idx_employee_id (`employee_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='员工任职表';

-- 用户日志表（记录留痕）
CREATE TABLE `user_log`
(
    `log_id`     INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    `user_id`    INT UNSIGNED NOT NULL COMMENT '用户ID',
    `action`     VARCHAR(100) NOT NULL COMMENT '操作行为',
    `module`     VARCHAR(50) COMMENT '操作模块',
    `ip_address` VARCHAR(50) COMMENT 'IP 地址',
    `user_agent` VARCHAR(255) COMMENT '浏览器信息',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
    INDEX idx_user_id (`user_id`),
    INDEX idx_created_at (`created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户日志表';

-- ============================================
-- 2. 员工考勤与薪资模块
-- ============================================

-- 员工打卡记录表
CREATE TABLE `employee_attendance`
(
    `attendance_id`  INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '打卡 ID',
    `employee_id`    INT UNSIGNED NOT NULL COMMENT '员工 ID',
    `check_in_time`  TIME COMMENT '打卡时间',
    `check_out_time` TIME COMMENT '下班时间',
    `work_date`      DATE         NOT NULL COMMENT '工作日期',
    `status`         TINYINT  DEFAULT 1 COMMENT '状态：1-正常 2-迟到 3-早退 4-缺勤',
    `location`       VARCHAR(100) COMMENT '打卡位置',
    `created_at`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE CASCADE,
    UNIQUE KEY uk_employee_date (`employee_id`, `work_date`),
    INDEX idx_work_date (`work_date`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='员工打卡记录表';

-- 工资表
CREATE TABLE `salary`
(
    `salary_id`     INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '工资 ID',
    `employee_id`   INT UNSIGNED   NOT NULL COMMENT '员工 ID',
    `salary_date`   DATE           NOT NULL COMMENT '工资月份',
    `base_salary`   DECIMAL(10, 2) NOT NULL COMMENT '基本工资',
    `bonus`         DECIMAL(10, 2) DEFAULT 0 COMMENT '奖金',
    `deduction`     DECIMAL(10, 2) DEFAULT 0 COMMENT '扣款',
    `tax`           DECIMAL(10, 2) DEFAULT 0 COMMENT '个税',
    `actual_amount` DECIMAL(10, 2) NOT NULL COMMENT '实发金额',
    `status`        TINYINT        DEFAULT 0 COMMENT '状态：0-未发放 1-已发放',
    `created_at`    DATETIME       DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE CASCADE,
    UNIQUE KEY uk_employee_month (`employee_id`, `salary_date`),
    INDEX idx_salary_date (`salary_date`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='工资表';

-- ============================================
-- 3. 物料与库存模块
-- ============================================

-- 物料表
CREATE TABLE `items`
(
    `item_id`        INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '物料 ID',
    `item_code`      VARCHAR(50)  NOT NULL UNIQUE COMMENT '物料编码',
    `item_name`      VARCHAR(100) NOT NULL COMMENT '物料名称',
    `category`       VARCHAR(50) COMMENT '物料分类',
    `class`          VARCHAR(50) COMMENT '物料类别',
    `specification`  VARCHAR(100) COMMENT '规格型号',
    `unit`           VARCHAR(20)  NOT NULL COMMENT '单位',
#     `purchase_price` DECIMAL(10, 2) COMMENT '采购价格',
#     `sale_price`     DECIMAL(10, 2) COMMENT '销售价格',
#     `cost_price`     DECIMAL(10, 2) COMMENT '成本价格',
    `status`         TINYINT  DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `created_at`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_item_code (`item_code`),
    INDEX idx_category (`category`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='物料表';

-- 仓库表
CREATE TABLE `warehouses`
(
    `warehouse_id`   INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '仓库 ID',
    `warehouse_code` VARCHAR(50)  NOT NULL UNIQUE COMMENT '仓库编码',
    `warehouse_name` VARCHAR(100) NOT NULL COMMENT '仓库名称',
    `location`       VARCHAR(100) COMMENT '仓库位置',
    `manager_id`     INT UNSIGNED COMMENT '仓库管理员 ID',
    `capacity`       INT COMMENT '容量',
    `status`         TINYINT  DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `created_at`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`manager_id`) REFERENCES `employees` (`employee_id`) ON DELETE SET NULL,
    INDEX idx_warehouse_code (`warehouse_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='仓库表';

-- 实时库存表
CREATE TABLE `inventory`
(
    `inventory_id`       INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '库存 ID',
    `item_id`            INT UNSIGNED NOT NULL COMMENT '物料 ID',
    `warehouse_id`       INT UNSIGNED NOT NULL COMMENT '仓库 ID',
    `quantity`           INT          NOT NULL DEFAULT 0 COMMENT '库存数量',
    `reserved_quantity`  INT                   DEFAULT 0 COMMENT '预留数量',
    `available_quantity` INT AS (`quantity` - `reserved_quantity`) VIRTUAL COMMENT '可用数量',
    `last_updated_at`    DATETIME              DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`) ON DELETE CASCADE,
    FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE CASCADE,
    UNIQUE KEY uk_item_warehouse (`item_id`, `warehouse_id`),
    INDEX idx_item_id (`item_id`),
    INDEX idx_warehouse_id (`warehouse_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='库存表';

-- 库存成本表（减少后端计算资源）
# CREATE TABLE `inventory_cost` (
#     `ic_id` INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '物品id',
#     `item_code` varchar(50) NOT NULL COMMENT '物料编码',
#     `current_stock` decimal(15,4) DEFAULT 0.0000 COMMENT '当前库存数量',
#     `avg_cost_price` decimal(15,4) DEFAULT 0.0000 COMMENT '平均成本单价（）',
#     `total_cost` decimal(15,4) DEFAULT 0.0000 COMMENT '库存总成本',
#     `last_update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
#     UNIQUE KEY `item_code_unique` (`item_code`)
# ) ENGINE=InnoDB
#   DEFAULT CHARSET = utf8mb4 COMMENT='库存成本表';

-- 库存流水表
CREATE TABLE `stock_movements`
(
    `movement_id`     INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '流水 ID',
    `item_id`         INT UNSIGNED NOT NULL COMMENT '物料 ID',
    `warehouse_id`    INT UNSIGNED NOT NULL COMMENT '仓库 ID',
    `movement_type`   TINYINT      NOT NULL COMMENT '类型：1-入库 2-出库 3-调整',
    `quantity`        INT          NOT NULL COMMENT '变动数量',
    `before_quantity` INT COMMENT '变动前数量',
    `after_quantity`  INT COMMENT '变动后数量',
    `reference_type`  VARCHAR(50) COMMENT '关联单类型',
    `reference_id`    INT UNSIGNED COMMENT '关联单 ID',
    `operator_id`     INT UNSIGNED COMMENT '操作人 ID',
    `remark`          VARCHAR(255) DEFAULT '无' COMMENT '备注',
    `created_at`      DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`) ON DELETE CASCADE,
    FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`warehouse_id`) ON DELETE CASCADE,
    FOREIGN KEY (`operator_id`) REFERENCES `employees` (`employee_id`) ON DELETE SET NULL,
    INDEX idx_item_date (`item_id`, `created_at`),
    INDEX idx_type (`movement_type`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='库存流水表';

-- ============================================
-- 4. 采购管理模块
-- ============================================

-- 供应商表
CREATE TABLE `suppliers`
(
    `supplier_id`    INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '供应商 ID',
    `supplier_code`  VARCHAR(50)  NOT NULL UNIQUE COMMENT '供应商编码',
    `supplier_name`  VARCHAR(100) NOT NULL COMMENT '供应商名称',
    `contact_person` VARCHAR(50) COMMENT '联系人',
    `phone`          VARCHAR(20) COMMENT '联系电话',
    `email`          VARCHAR(100) COMMENT '联系邮箱',
    `address`        VARCHAR(255) COMMENT '地址',
    `payment_terms`  VARCHAR(50) COMMENT '付款条款',
    `status`         TINYINT  DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `created_at`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_supplier_code (`supplier_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='供应商表';

-- 采购订单表
CREATE TABLE `purchase_orders`
(
    `order_id`      INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '采购订单 ID',
    `order_no`      VARCHAR(50)  NOT NULL UNIQUE COMMENT '采购单号',
    `supplier_id`   INT UNSIGNED NOT NULL COMMENT '供应商 ID',
    `order_date`    DATE         NOT NULL COMMENT '下单日期',
    `expected_date` DATE COMMENT '预计到货日期',
    `total_amount`  DECIMAL(12, 2) DEFAULT 0 COMMENT '订单总金额',
    `status`        TINYINT        DEFAULT 0 COMMENT '状态：0-待确认 1-已确认 2-已发货 3-已完成 4-已取消',
    `operator_id`   INT UNSIGNED COMMENT '操作员 ID',
    `remark`        VARCHAR(255) DEFAULT '无' COMMENT '备注',
    `created_at`    DATETIME       DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT,
    FOREIGN KEY (`operator_id`) REFERENCES `employees` (`employee_id`) ON DELETE SET NULL,
    INDEX idx_order_no (`order_no`),
    INDEX idx_supplier_id (`supplier_id`),
    INDEX idx_status (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='采购订单表';

-- 采购订单明细表
CREATE TABLE `po_items`
(
    `po_item_id`        INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '采购明细 ID',
    `order_id`          INT UNSIGNED   NOT NULL COMMENT '采购订单 ID',
    `item_id`           INT UNSIGNED   NOT NULL COMMENT '物料 ID',
    `quantity`          INT            NOT NULL COMMENT '订购数量',
    `unit_price`        DECIMAL(10, 2) NOT NULL COMMENT '单价',
    `amount`            DECIMAL(12, 2) NOT NULL COMMENT '小计金额',
    `received_quantity` INT      DEFAULT 0 COMMENT '已收数量',
    `remark`            VARCHAR(255) DEFAULT '无' COMMENT '备注',
    `created_at`        DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`order_id`) REFERENCES `purchase_orders` (`order_id`) ON DELETE CASCADE,
    FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT,
    INDEX idx_order_id (`order_id`),
    INDEX idx_item_id (`item_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='采购订单明细表';

-- ============================================
-- 5. 销售管理模块
-- ============================================

-- 客户表
CREATE TABLE `customers`
(
    `customer_id`    INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '客户 ID',
    `customer_code`  VARCHAR(50)  NOT NULL UNIQUE COMMENT '客户编码',
    `customer_name`  VARCHAR(100) NOT NULL COMMENT '客户名称',
    `contact_person` VARCHAR(50) COMMENT '联系人',
    `phone`          VARCHAR(20) COMMENT '联系电话',
    `email`          VARCHAR(100) COMMENT '联系邮箱',
    `address`        VARCHAR(255) COMMENT '地址',
    `credit_limit`   DECIMAL(12, 2) DEFAULT 0 COMMENT '信用额度',
    `status`         TINYINT        DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
    `created_at`     DATETIME       DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_customer_code (`customer_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='客户表';

-- 销售订单表
CREATE TABLE `sales_orders`
(
    `order_id`      INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '销售订单 ID',
    `order_no`      VARCHAR(50)  NOT NULL UNIQUE COMMENT '销售单号',
    `customer_id`   INT UNSIGNED NOT NULL COMMENT '客户 ID',
    `order_date`    DATE         NOT NULL COMMENT '下单日期',
    `expected_date` DATE COMMENT '预计发货日期',
    `total_amount`  DECIMAL(12, 2) DEFAULT 0 COMMENT '订单总金额',
    `status`        TINYINT        DEFAULT 0 COMMENT '状态：0-待确认 1-已确认 2-已发货 3-已完成 4-已取消',
    `operator_id`   INT UNSIGNED COMMENT '操作员 ID',
    `remark`        VARCHAR(255) DEFAULT '无' COMMENT '备注',
    `created_at`    DATETIME       DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`) ON DELETE RESTRICT,
    FOREIGN KEY (`operator_id`) REFERENCES `employees` (`employee_id`) ON DELETE SET NULL,
    INDEX idx_order_no (`order_no`),
    INDEX idx_customer_id (`customer_id`),
    INDEX idx_status (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='销售订单表';

-- 销售订单明细表
CREATE TABLE `so_items`
(
    `so_item_id`       INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '销售明细 ID',
    `order_id`         INT UNSIGNED   NOT NULL COMMENT '销售订单 ID',
    `item_id`          INT UNSIGNED   NOT NULL COMMENT '物料 ID',
    `quantity`         INT            NOT NULL COMMENT '订购数量',
    `unit_price`       DECIMAL(10, 2) NOT NULL COMMENT '单价',
    `amount`           DECIMAL(12, 2) NOT NULL COMMENT '小计金额',
    `shipped_quantity` INT      DEFAULT 0 COMMENT '已发数量',
    `remark`           VARCHAR(255) DEFAULT '无' COMMENT '备注',
    `created_at`       DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`order_id`) REFERENCES `sales_orders` (`order_id`) ON DELETE CASCADE,
    FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT,
    INDEX idx_order_id (`order_id`),
    INDEX idx_item_id (`item_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='销售订单明细表';

-- ============================================
-- 6. 生产管理模块
-- ============================================

-- 生产工单表
CREATE TABLE `work_orders`
(
    `order_id`           INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '工单 ID',
    `order_no`           VARCHAR(50)  NOT NULL UNIQUE COMMENT '工单号',
    `product_id`         INT UNSIGNED NOT NULL COMMENT '产品 ID（父件）',
    `quantity`           INT          NOT NULL COMMENT '计划产量',
    `planned_start_date` DATE COMMENT '计划开始日期',
    `planned_end_date`   DATE COMMENT '计划结束日期',
    `actual_start_date`  DATE COMMENT '实际开始日期',
    `actual_end_date`    DATE COMMENT '实际结束日期',
    `status`             TINYINT  DEFAULT 0 COMMENT '状态：0-待生产 1-生产中 2-已完成 3-已取消',
    `priority`           TINYINT  DEFAULT 1 COMMENT '优先级：1-普通 2-紧急',
    `remark`             VARCHAR(255) DEFAULT '无' COMMENT '备注',
    `created_at`         DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at`         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`product_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT,
    INDEX idx_order_no (`order_no`),
    INDEX idx_status (`status`),
    INDEX idx_planned_date (`planned_start_date`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='生产工单表';

-- 生产工单明细表
CREATE TABLE `wo_items`
(
    `wo_item_id`        INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '工单明细 ID',
    `order_id`          INT UNSIGNED NOT NULL COMMENT '生产工单 ID',
    `item_id`           INT UNSIGNED NOT NULL COMMENT '子件物料 ID',
    `quantity`          INT          NOT NULL COMMENT '需求数量',
    `consumed_quantity` INT      DEFAULT 0 COMMENT '已消耗数量',
    `remark`            VARCHAR(255) DEFAULT '无' COMMENT '备注',
    `created_at`        DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`order_id`) REFERENCES `work_orders` (`order_id`) ON DELETE CASCADE,
    FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT,
    INDEX idx_order_id (`order_id`),
    INDEX idx_item_id (`item_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='生产工单明细表';

-- 生产工具设备表
CREATE TABLE `production_equipment`
(
    `equipment_id`   INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '设备 ID',
    `equipment_code` VARCHAR(50)  NOT NULL UNIQUE COMMENT '设备编码',
    `equipment_name` VARCHAR(100) NOT NULL COMMENT '设备名称',
    `model`          VARCHAR(50) COMMENT '型号',
    `manufacturer`   VARCHAR(100) COMMENT '制造商',
    `purchase_date`  DATE COMMENT '购买日期',
    `location`       VARCHAR(100) COMMENT '存放位置',
    `status`         TINYINT  DEFAULT 1 COMMENT '状态：1-正常 2-维修中 3-报废',
    `created_at`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_equipment_code (`equipment_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='生产工具设备表';

-- BOM 表（父件与子件的关系）
CREATE TABLE `bom`
(
    `bom_id`         INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT 'BOM ID',
    `parent_item_id` INT UNSIGNED   NOT NULL COMMENT '父件物料 ID',
    `child_item_id`  INT UNSIGNED   NOT NULL COMMENT '子件物料 ID',
    `quantity`       DECIMAL(12, 4) NOT NULL COMMENT '材料用量',
    `output`       DECIMAL(12, 4) NOT NULL COMMENT '产出量',
    `pe_id`          INT UNSIGNED   NOT NULL COMMENT '工艺',
    `efficiency`     DECIMAL(5, 2) DEFAULT 100.00 COMMENT '损耗率%',
    `version`        VARCHAR(20)   DEFAULT '1.0' COMMENT '版本号',
    `is_active`      TINYINT       DEFAULT 1 COMMENT '是否启用',
    `created_at`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`parent_item_id`) REFERENCES `items` (`item_id`) ON DELETE CASCADE,
    FOREIGN KEY (`pe_id`) REFERENCES `production_equipment` (`equipment_id`) ON DELETE CASCADE,
    FOREIGN KEY (`child_item_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT,
    UNIQUE KEY uk_parent_child (`parent_item_id`, `child_item_id`, `version`),
    INDEX idx_parent_item (`parent_item_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='BOM 表（父件与子件的关系）';

-- 员工生产记录表
CREATE TABLE `production_log`
(
    `log_id`       INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '生产记录 ID',
    `employee_id`  INT UNSIGNED NOT NULL COMMENT '员工 ID',
    `order_id`     INT UNSIGNED NOT NULL COMMENT '生产工单 ID',
    `equipment_id` INT UNSIGNED COMMENT '使用的设备 ID',
    `product_id`   INT UNSIGNED NOT NULL COMMENT '生产产品 ID',
    `quantity`     INT          NOT NULL COMMENT '产量',
    `quality_rate` DECIMAL(5, 2) DEFAULT 100.00 COMMENT '合格率%',
    `work_hours`   DECIMAL(10, 2) COMMENT '工作时长（小时）',
    `remark`       VARCHAR(255) DEFAULT '无' COMMENT '备注',
    `created_at`   DATETIME      DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE CASCADE,
    FOREIGN KEY (`order_id`) REFERENCES `work_orders` (`order_id`) ON DELETE CASCADE,
    FOREIGN KEY (`equipment_id`) REFERENCES `production_equipment` (`equipment_id`) ON DELETE SET NULL,
    FOREIGN KEY (`product_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT,
    INDEX idx_employee_date (`employee_id`, `created_at`),
    INDEX idx_order_id (`order_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='员工生产记录表';

-- 每日生产报表
CREATE TABLE `production_reports`
(
    `report_id`            INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '报表 ID',
    `report_date`          DATE NOT NULL COMMENT '报表日期',
    `total_orders`         INT            DEFAULT 0 COMMENT '总工单数',
    `completed_orders`     INT            DEFAULT 0 COMMENT '已完成工单数',
    `total_production`     INT            DEFAULT 0 COMMENT '总产量',
    `total_material_cost`  DECIMAL(12, 2) DEFAULT 0 COMMENT '材料成本',
    `total_labor_cost`     DECIMAL(12, 2) DEFAULT 0 COMMENT '人工成本',
    `total_equipment_cost` DECIMAL(12, 2) DEFAULT 0 COMMENT '设备损耗成本',
    `total_cost`           DECIMAL(12, 2) DEFAULT 0 COMMENT '总成本',
    `created_at`           DATETIME       DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_report_date (`report_date`),
    INDEX idx_report_date (`report_date`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='每日生产报表';

-- ============================================
-- 7. 财务模块
-- ============================================

-- 应收账款表
CREATE TABLE `receivables`
(
    `receivable_id`  INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '应收 ID',
    `order_id`       INT UNSIGNED   NOT NULL COMMENT '销售订单 ID',
    `customer_id`    INT UNSIGNED   NOT NULL COMMENT '客户 ID',
    `amount`         DECIMAL(12, 2) NOT NULL COMMENT '应收金额',
    `paid_amount`    DECIMAL(12, 2) DEFAULT 0 COMMENT '已付金额',
    `balance_amount` DECIMAL(12, 2) AS (`amount` - `paid_amount`) VIRTUAL COMMENT '应收余额',
    `due_date`       DATE COMMENT '到期日期',
    `payment_status` TINYINT        DEFAULT 0 COMMENT '状态：0-未付 1-部分支付 2-已付清',
    `created_at`     DATETIME       DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`order_id`) REFERENCES `sales_orders` (`order_id`) ON DELETE CASCADE,
    FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`) ON DELETE RESTRICT,
    INDEX idx_customer (`customer_id`),
    INDEX idx_due_date (`due_date`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='应收账款表';

-- 应付账款表
CREATE TABLE `payables`
(
    `payable_id`     INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '应付 ID',
    `order_id`       INT UNSIGNED   NOT NULL COMMENT '采购订单 ID',
    `supplier_id`    INT UNSIGNED   NOT NULL COMMENT '供应商 ID',
    `amount`         DECIMAL(12, 2) NOT NULL COMMENT '应付金额',
    `paid_amount`    DECIMAL(12, 2) DEFAULT 0 COMMENT '已付金额',
    `balance_amount` DECIMAL(12, 2) AS (`amount` - `paid_amount`) VIRTUAL COMMENT '应付余额',
    `due_date`       DATE COMMENT '到期日期',
    `payment_status` TINYINT        DEFAULT 0 COMMENT '状态：0-未付 1-部分支付 2-已付清',
    `created_at`     DATETIME       DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`order_id`) REFERENCES `purchase_orders` (`order_id`) ON DELETE CASCADE,
    FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`) ON DELETE RESTRICT,
    INDEX idx_supplier (`supplier_id`),
    INDEX idx_due_date (`due_date`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='应付账款表';

-- 订单成本核算表
CREATE TABLE `order_costs`
(
    `cost_id`        INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '成本 ID',
    `order_id`       INT UNSIGNED NOT NULL COMMENT '关联订单 ID',
    `order_type`     VARCHAR(20)  NOT NULL COMMENT '订单类型：sales-销售 采购',
    `estimated_cost` DECIMAL(12, 2) DEFAULT 0 COMMENT '预计成本',
    `actual_cost`    DECIMAL(12, 2) DEFAULT 0 COMMENT '实际成本',
    `material_cost`  DECIMAL(12, 2) DEFAULT 0 COMMENT '材料成本',
    `labor_cost`     DECIMAL(12, 2) DEFAULT 0 COMMENT '人工成本',
    `equipment_cost` DECIMAL(12, 2) DEFAULT 0 COMMENT '设备损耗成本',
    `overhead_cost`  DECIMAL(12, 2) DEFAULT 0 COMMENT '间接费用',
    `profit_margin`  DECIMAL(5, 2)  DEFAULT 0 COMMENT '利润率%',
    `created_at`     DATETIME       DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_order_type (`order_id`, `order_type`),
    FOREIGN KEY (`order_id`) REFERENCES `sales_orders` (`order_id`) ON DELETE CASCADE,
    INDEX idx_order_type (`order_type`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='订单成本核算表';
