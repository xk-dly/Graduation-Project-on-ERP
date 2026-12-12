-- ============================================
-- 数据库测试数据插入脚本
-- 目标数据库：company_management
-- 注意：请确保先执行了建表脚本 (CREATE TABLE)
-- ============================================

USE `erp`;

-- 禁用外键检查（可选，防止插入顺序问题，但推荐按顺序插入）
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- 1. 基础数据模块 (Users, Permissions, Employees)
-- ============================================

-- 1.1 用户表 (users)
INSERT INTO `users` (`user_id`, `username`, `password`, `email`, `status`, `last_login_at`)
VALUES (1, 'admin', '123456', 'admin@company.com', 1, '2025-01-10 09:00:00'),
       (2, 'sales_li', '123456', 'sales@company.com', 1, '2025-01-10 08:30:00'),
       (3, 'warehouse_zhang', '123456', 'warehouse@company.com', 1, '2025-01-10 08:00:00'),
       (4, 'worker_wang', '123456', 'worker@company.com', 1, '2025-01-09 18:00:00');

-- 1.2 权限表 (permission)
INSERT INTO `permission` (`permission_id`, `permission_name`, `permission_code`, `module`)
VALUES (1, '管理员', 'role:admin', 'system'),
       (2, '销售经理', 'role:sales', 'sales'),
       (3, '仓库管理员', 'role:warehouse', 'inventory'),
       (4, '生产员工', 'role:worker', 'production');

-- 1.3 员工表 (employees) - 关联 user_id
INSERT INTO `employees` (`employee_id`, `user_id`, `employee_no`, `name`, `department`, `status`, `hire_date`)
VALUES (1, 1, 'EMP001', '张伟', '管理部', 1, '2020-01-01'),
       (2, 2, 'EMP002', '李娜', '销售部', 1, '2021-03-15'),
       (3, 3, 'EMP003', '王强', '仓储部', 1, '2022-05-20'),
       (4, 4, 'EMP004', '赵敏', '生产部', 1, '2023-06-10');

-- 1.4 员工任职表 (positions) - 一人多职
INSERT INTO `positions` (`position_id`, `employee_id`, `position_name`, `is_primary`)
VALUES (1, 1, '系统管理员', 1),
       (2, 2, '高级销售顾问', 1),
       (3, 3, '仓库主管', 1),
       (4, 4, '产线组长', 1),
       (5, 1, 'IT 技术顾问', 0);


-- 1.5 用户日志表 (user_log)
INSERT INTO `user_log` (`log_id`, `user_id`, `action`, `module`, `ip_address`)
VALUES (1, 1, '登录系统', 'system', '192.168.1.101'),
       (2, 2, '创建销售订单', 'sales', '192.168.1.102'),
       (3, 3, '审批采购入库', 'inventory', '192.168.1.103');

-- ============================================
-- 2. 物料与库存模块 (Items, Warehouses, Inventory)
-- ============================================

-- 2.1 物料表 (items) - 原材料与成品
INSERT INTO `items` (`item_id`, `item_code`, `item_name`, `category`, `class`, `specification`, `unit`, `status`)
VALUES (1, 'MAT-TP-B08', '镀锌白铁皮', '加工原材料', '钢材', '42cm*21cm*0.8mm', '片', 1),
       (2, 'MAT-TP-H12', '冷轧黑铁皮', '加工原材料', '钢材', '42cm*21cm*1.2mm', '片', 1),
       (3, 'MAT-TX-H07', 'Q195黑铁圆线', '加工原材料', '钢材', 'Φ7mm', '米', 1),
       (4, 'MAT-TX-B07', '热镀锌圆线', '加工原材料', '钢材', 'Φ7mm', '米', 1),
       (5, 'PACK-ZX-001', '纸箱', '包装材料', '纸类', '400x240x240mm', '个', 1),
       (6, 'PACK-FY-B40', '白色防锈蜡纸', '包装材料', '纸类', '40g 787x1092mm', '张', 1),

       (7, 'PACK-ZK-001', '车载摆件包装壳', '包装材料', '纸类', '80x80mm', '个', 1),
       (8, 'MAT-CH-A05', '太阳能转轴', '半成品', '合金零件', '标准转轴', '个', 1),
       (9, 'MAT-SC-B08', '圆环', '半成品', '合金零件', '外径70mm*线径7mm', '个', 1),
       (10, 'MAT-HS-W03', '圆弧外壳', '半成品', '塑胶', '标准外壳', '个', 1),
       (11, 'PRO-WT-V101', '光能车载摆件', '成品', '电子产品', 'V101型号', '个', 1),

       (12, 'PCB-M06', '微型电路板', '半成品', '电子产品', '微型PCB板', '个', 1),
       (13, 'LD-L09', '灯芯', '半成品', '电子产品', 'LED灯芯', '个', 1),
       (14, 'HS-L04', '塑料外壳', '半成品', '塑胶', '通用塑料壳', '个', 1),
       (15, 'PRO-SL-A202', '智能感应灯', '成品', '电子产品', 'A202型号', '个', 1)

#        (16, 'PCB-ROAD-01', '路灯电路板', '半成品', '电子产品', '路灯专用PCB', '个', 1),
#        (17, 'LD-ROAD-01', '路灯灯芯', '半成品', '电子产品', '路灯大功率灯芯', '个', 1),
#        (18, 'HS-ROAD-01', '路灯灯罩', '半成品', '塑胶', '路灯防水灯罩', '个', 1),
#        (19, 'PRO-ROAD-01', '路灯', '成品', '电子产品', '市政路灯标准款', '个', 1)
;

-- 2.2 仓库表 (warehouses)
INSERT INTO `warehouses` (`warehouse_id`, `warehouse_code`, `warehouse_name`, `location`, `manager_id`)
VALUES (1, 'WH001', '主仓库', 'A 区 01 号', 3);
-- 仓库管理员是员工 3

-- 2.3 实时库存表 (inventory) - 关联 item_id & warehouse_id
INSERT INTO `inventory` (`inventory_id`, `item_id`, `warehouse_id`, `quantity`, `reserved_quantity`)
VALUES (1, 1, 1, 1000, 0), -- 芯片 1000 个
       (2, 2, 1, 500, 0),  -- 屏幕 500 个
       (3, 3, 1, 2000, 0), -- 外壳 2000 个
       (4, 4, 1, 0, 0);
-- 成品初始为 0，待生产

-- ============================================
-- 3. 供应链模块 (Suppliers, Customers, Orders)
-- ============================================

-- 3.1 供应商表 (suppliers)
INSERT INTO `suppliers` (`supplier_id`, `supplier_code`, `supplier_name`, `contact_person`, `phone`, `status`)
VALUES (1, 'SUP001', '电子元件厂', '陈经理', '13800001111', 1),
       (2, 'SUP002', '包装材料公司', '刘经理', '13900002222', 1);

-- 3.2 采购订单表 (purchase_orders)
INSERT INTO `purchase_orders` (`order_id`, `order_no`, `supplier_id`, `order_date`, `total_amount`, `status`,
                               `operator_id`)
VALUES (1, 'PO20250101001', 1, '2025-01-01', 10000.00, 3, 3);
-- 状态 3 已完成

-- 3.3 采购订单明细 (po_items)
INSERT INTO `po_items` (`po_item_id`, `order_id`, `item_id`, `quantity`, `unit_price`, `amount`)
VALUES (1, 1, 1, 1000, 10.00, 10000.00);

-- 3.4 客户表 (customers)
INSERT INTO `customers` (`customer_id`, `customer_code`, `customer_name`, `contact_person`, `phone`, `email`, `address`,
                         `credit_limit`)
VALUES (1, 'CUST001', '公司 A', '王总', '13700003333', 'wang@163.com', '广州天河区xxxxxx', 50000.00),
       (2, 'CUST002', '公司 B', '李总', '13600004444', 'li123@qq.com', '深圳宝岗区xxxxxx', 30000.00);

-- 3.5 销售订单表 (sales_orders)
INSERT INTO `sales_orders` (`order_no`, `customer_id`, `order_date`, `expected_date`, `total_amount`, `status`,
                            `operator_id`)
VALUES ('SO25010501', 1, '2025-01-05', '2025-02-20', 16000.00, 2, 2),
       ('SO25030101', 2, '2025-03-01', '2025-03-20', 2000.00, 2, 2),
       ('SO26042001', 2, '2026-04-20', '2025-05-20', 6000.00, 1, 2);
-- 状态 2 已发货

-- 3.6 销售订单明细 (so_items)
INSERT INTO `so_items` (`order_id`, `item_id`, `quantity`, `unit_price`, `amount`, `shipped_quantity`)
VALUES (1, 15, 200, 80, 16000, 200),
       (2, 11, 100, 20, 2000, 100),
       (3, 11, 300, 20, 6000, 0);
-- 哪个订单 哪个物品 多少数量 多少单价 总计多少 发货多少 

-- ============================================
-- 4. 生产模块 (BOM, Production, Equipment)
-- ============================================

-- 4.1 生产工具设备表 (production_equipment)
INSERT INTO `production_equipment` (`equipment_id`, `equipment_code`, `equipment_name`, `location`, `status`)
VALUES (1, 'EQP001', '数控车床', '车间 A', 1),
       (2, 'EQP002', '组装流水线', '车间 B', 1),
       (3, 'EQP003', '冲压机', '车间 C', 1);

-- 4.2 BOM 表 (bom)
INSERT INTO `bom` (`parent_item_id`, `child_item_id`, `quantity`,`output`, `pe_id`, `version`, `is_active`)
VALUES (9, 3, 1, 4, 1, 1, 1),   # 铁线加工成零件 1米做4个
       (10, 1, 1, 6, 1, 1, 1),  # 铁片加工成外壳 1片做6个
       (11, 7, 1, 1, 2, 1, 1),
       (11, 8, 1, 1, 2, 1, 1),
       (11, 9, 1, 1, 2, 1, 1),
       (11, 10, 1, 1, 2, 1, 1),
#        (11, 5, 1, 1, 2, 1, 1),  # 装箱

       (15, 12, 1, 1, 2, 1, 1),
       (15, 13, 1, 1, 2, 1, 1),
       (15, 14, 1, 1, 2, 1, 1);
-- 父 子 数量 工艺 版本 是否启用


-- 4.3 生产工单表 (work_orders)
INSERT INTO `work_orders` (`order_id`, `order_no`, `product_id`, `quantity`, `status`, `planned_start_date`)
VALUES (1, 'WO20250102001', 4, 100, 2, '2025-01-02');
-- 生产 100 个手表，状态 2 已完成

-- 4.4 生产工单明细 (wo_items)
INSERT INTO `wo_items` (`wo_item_id`, `order_id`, `item_id`, `quantity`, `consumed_quantity`)
VALUES (1, 1, 1, 100, 100), -- 消耗芯片 100
       (2, 1, 2, 100, 100), -- 消耗屏幕 100
       (3, 1, 3, 100, 100);
-- 消耗外壳 100

-- 4.5 员工生产记录表 (production_log)
INSERT INTO `production_log` (`employee_id`, `order_id`, `equipment_id`, `product_id`, `quantity`, `work_hours`)
VALUES (4, 1, 1, 4, 100, 8.00);
-- 员工4 在生产工单1 用设备1 生产了手表 共计100个 耗时8小时

-- 4.6 每日生产报表 (production_reports)
INSERT INTO `production_reports` (`report_date`, `total_orders`, `completed_orders`, `total_production`,
                                  `total_material_cost`, `total_labor_cost`)
VALUES ('2025-01-02', 1, 1, 100, 7000.00, 200.00);

-- ============================================
-- 5. 财务与考勤模块 (Finance, Attendance, Salary)
-- ============================================

-- 5.1 员工打卡记录 (employee_attendance)
INSERT INTO `employee_attendance` (`employee_id`, `work_date`, `check_in_time`, `check_out_time`, `status`)
VALUES (1, '2025-01-10', '08:55:00', '18:55:00', 1),
       (4, '2025-01-02', '08:00:00', '18:00:00', 1);

-- 5.2 工资表 (salary)
INSERT INTO `salary` (`salary_id`, `employee_id`, `salary_date`, `base_salary`, `bonus`, `tax`, `actual_amount`,
                      `status`)
VALUES (1, 1, '2025-01-01', 20000.00, 5000.00, 1500.00, 23500.00, 1),
       (2, 4, '2025-01-02', 8000.00, 1000.00, 200.00, 8800.00, 1);

-- 5.3 应收账款 (receivables) - 关联销售订单
INSERT INTO `receivables` (`order_id`, `customer_id`, `amount`, `due_date`, `payment_status`)
VALUES (1, 1, 200.00, '2025-02-05', 0);
-- 未付

-- 5.4 应付账款 (payables) - 关联采购订单
INSERT INTO `payables` (`payable_id`, `order_id`, `supplier_id`, `amount`, `due_date`, `payment_status`)
VALUES (1, 1, 1, 10000.00, '2025-02-01', 1);
-- 已付清

-- 5.5 订单成本核算 (order_costs) - 关联销售订单
INSERT INTO `order_costs` (`cost_id`, `order_id`, `order_type`, `estimated_cost`, `actual_cost`, `material_cost`,
                           `labor_cost`, `profit_margin`)
VALUES (1, 1, 'sales', 70.00, 75.00, 70.00, 5.00, 62.50);
-- 利润率 (200-75)/200 = 62.5%

-- 5.6 库存流水表 (stock_movements) - 模拟出库事件
-- 注意：此处为了演示数据，手动插入流水。实际业务中可能由触发器或逻辑控制
INSERT INTO `stock_movements` (`movement_id`, `item_id`, `warehouse_id`, `movement_type`, `quantity`, `reference_type`,
                               `reference_id`)
VALUES (1, 4, 1, 2, 1, 'sales_order', 1);
-- 销售出库 1 个成品

-- ============================================
-- 启用外键检查
-- ============================================
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 验证数据插入结果 (可选)
-- ============================================
-- SELECT '用户数' as 'Table', COUNT(*) as 'Count'
-- FROM users
-- UNION ALL
-- SELECT '员工数', COUNT(*)
-- FROM employees
-- UNION ALL
-- SELECT '库存物料', COUNT(*)
-- FROM items
-- UNION ALL
-- SELECT '销售订单', COUNT(*)
-- FROM sales_orders
-- UNION ALL
-- SELECT '采购订单', COUNT(*)
-- FROM purchase_orders;
