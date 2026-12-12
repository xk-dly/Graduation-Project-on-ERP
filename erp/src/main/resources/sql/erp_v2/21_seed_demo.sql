-- ============================================================
-- erp_v2 21 演示业务数据
-- 覆盖：物料/BOM/工序、员工排班、采购、库存、销售、生产、财务
-- 说明：演示数据 record_id 使用 MD5(UUID()) 占位；
--       应用层新增数据按 MD5(名称+创建时间) 生成。
-- ============================================================

USE `erp_v2`;

-- 职位
INSERT INTO `positions` (`id`, `record_id`, `position_code`, `position_name`, `position_level`, `base_hour_rate`, `work_scope`, `dept_id`, `status`) VALUES
(1, MD5(UUID()), 'POS001', '总经理', 'M1', 100.0000, '公司经营管理', 1, 1),
(2, MD5(UUID()), 'POS002', '销售经理', 'M2', 80.0000, '销售与客户管理', 2, 1),
(3, MD5(UUID()), 'POS003', '采购专员', 'P3', 50.0000, '采购执行与供应商维护', 3, 1),
(4, MD5(UUID()), 'POS004', '仓库管理员', 'P3', 45.0000, '仓库与库位管理', 4, 1),
(5, MD5(UUID()), 'POS005', '生产主管', 'M2', 60.0000, '生产计划与工单管理', 5, 1),
(6, MD5(UUID()), 'POS006', '操作工', 'P1', 35.0000, '生产操作与报工', 5, 1),
(7, MD5(UUID()), 'POS007', '财务主管', 'M2', 70.0000, '成本与财务核算', 6, 1),
(8, MD5(UUID()), 'POS008', '人事专员', 'P3', 45.0000, '人事与考勤', 7, 1),
(9, MD5(UUID()), 'POS009', '质检员', 'P3', 40.0000, '来料与成品检验', 8, 1),
(10, MD5(UUID()), 'POS010', '研发工程师', 'P4', 75.0000, '产品研发', 9, 1);

-- 员工
INSERT INTO `employees` (`id`, `record_id`, `employee_no`, `name`, `gender`, `phone`, `dept_id`, `position_id`, `hire_date`, `status`, `work_scope`) VALUES
(1, MD5(UUID()), 'EMP001', '张伟', 1, '13800000001', 1, 1, '2020-01-01', 1, '公司经营管理'),
(2, MD5(UUID()), 'EMP002', '李娜', 0, '13800000002', 2, 2, '2021-03-15', 1, '销售与客户管理'),
(3, MD5(UUID()), 'EMP003', '王强', 1, '13800000003', 3, 3, '2021-05-20', 1, '采购执行'),
(4, MD5(UUID()), 'EMP004', '赵敏', 0, '13800000004', 4, 4, '2022-02-10', 1, '仓库管理'),
(5, MD5(UUID()), 'EMP005', '陈磊', 1, '13800000005', 5, 5, '2020-08-01', 1, '生产管理'),
(6, MD5(UUID()), 'EMP006', '刘洋', 1, '13800000006', 5, 6, '2023-03-01', 1, '生产操作'),
(7, MD5(UUID()), 'EMP007', '周静', 0, '13800000007', 6, 7, '2021-09-01', 1, '财务核算'),
(8, MD5(UUID()), 'EMP008', '孙丽', 0, '13800000008', 7, 8, '2022-06-15', 1, '人事考勤'),
(9, MD5(UUID()), 'EMP009', '吴刚', 1, '13800000009', 8, 9, '2022-11-01', 1, '质量检验'),
(10, MD5(UUID()), 'EMP010', '郑浩', 1, '13800000010', 9, 10, '2023-01-10', 1, '产品研发');

-- 回填部门负责人、用户关联员工
UPDATE `sys_dept` SET `leader_id` = 1 WHERE `id` = 1;
UPDATE `sys_dept` SET `leader_id` = 2 WHERE `id` = 2;
UPDATE `sys_dept` SET `leader_id` = 3 WHERE `id` = 3;
UPDATE `sys_dept` SET `leader_id` = 4 WHERE `id` = 4;
UPDATE `sys_dept` SET `leader_id` = 5 WHERE `id` = 5;
UPDATE `sys_dept` SET `leader_id` = 7 WHERE `id` = 6;
UPDATE `sys_dept` SET `leader_id` = 8 WHERE `id` = 7;
UPDATE `sys_dept` SET `leader_id` = 9 WHERE `id` = 8;
UPDATE `sys_dept` SET `leader_id` = 10 WHERE `id` = 9;
UPDATE `sys_user` SET `employee_id` = 1 WHERE `id` = 1;
UPDATE `sys_user` SET `employee_id` = 2 WHERE `id` = 2;
UPDATE `sys_user` SET `employee_id` = 3 WHERE `id` = 3;
UPDATE `sys_user` SET `employee_id` = 4 WHERE `id` = 4;
UPDATE `sys_user` SET `employee_id` = 6 WHERE `id` = 5;
UPDATE `sys_user` SET `employee_id` = 7 WHERE `id` = 6;
UPDATE `sys_user` SET `employee_id` = 8 WHERE `id` = 7;

-- 班次
INSERT INTO `shifts` (`id`, `record_id`, `shift_code`, `shift_name`, `start_time`, `end_time`, `rest_minutes`, `is_cross_day`, `status`) VALUES
(1, MD5(UUID()), 'SHIFT-DAY', '白班', '08:00:00', '17:00:00', 60, 0, 1),
(2, MD5(UUID()), 'SHIFT-MID', '中班', '16:00:00', '00:00:00', 60, 1, 1),
(3, MD5(UUID()), 'SHIFT-NIGHT', '夜班', '00:00:00', '08:00:00', 60, 0, 1);

-- 班组
INSERT INTO `teams` (`id`, `record_id`, `team_code`, `team_name`, `dept_id`, `leader_id`, `status`) VALUES
(1, MD5(UUID()), 'TEAM-P1', '生产一组', 5, 5, 1),
(2, MD5(UUID()), 'TEAM-P2', '生产二组', 5, 6, 1),
(3, MD5(UUID()), 'TEAM-QC', '质检组', 8, 9, 1);

INSERT INTO `team_members` (`team_id`, `employee_id`, `role_in_team`, `join_date`) VALUES
(1, 5, '组长', '2023-01-01'),
(1, 6, '组员', '2023-03-01'),
(2, 6, '组长', '2023-03-01'),
(2, 10, '组员', '2023-03-01'),
(3, 9, '组长', '2023-01-01');

-- 物料分类
INSERT INTO `item_categories` (`id`, `record_id`, `parent_id`, `category_code`, `category_name`, `level`, `sort_order`, `status`) VALUES
(1, MD5(UUID()), NULL, 'CAT-RAW', '原材料', 1, 1, 1),
(2, MD5(UUID()), 1, 'CAT-STEEL', '钢材', 2, 1, 1),
(3, MD5(UUID()), 1, 'CAT-PACK', '包装材料', 2, 2, 1),
(4, MD5(UUID()), 1, 'CAT-SEMI', '半成品', 2, 3, 1),
(5, MD5(UUID()), 1, 'CAT-FINISH', '成品', 2, 4, 1),
(6, MD5(UUID()), 4, 'CAT-ELEC', '电子元件', 3, 1, 1);

-- 编码规则
INSERT INTO `coding_rules` (`id`, `record_id`, `rule_code`, `rule_name`, `module`, `target_type`, `prefix`, `date_pattern`, `seq_length`, `seq_current`, `reset_cycle`, `status`) VALUES
(1, MD5(UUID()), 'RULE-ITEM', '物料编码规则', 'masterdata', 'items', 'MAT', NULL, 4, 10, 1, 1),
(2, MD5(UUID()), 'RULE-PO', '采购单号规则', 'purchase', 'purchase_orders', 'PO', 'yyyyMMdd', 3, 2, 2, 1),
(3, MD5(UUID()), 'RULE-SO', '销售单号规则', 'sales', 'sales_orders', 'SO', 'yyyyMMdd', 3, 2, 2, 1),
(4, MD5(UUID()), 'RULE-WO', '工单号规则', 'production', 'work_orders', 'WO', 'yyyyMMdd', 3, 2, 2, 1);

-- 物料
INSERT INTO `items` (`id`, `record_id`, `item_code`, `item_name`, `category_id`, `item_type`, `specification`, `unit`, `purchase_price`, `sale_price`, `cost_price`, `safety_stock`, `status`) VALUES
(1, MD5(UUID()), 'MAT-TP-08', '镀锌铁皮', 2, 1, '0.8mm', '张', 10.0000, 0.0000, 10.0000, 100.0000, 1),
(2, MD5(UUID()), 'MAT-TX-07', 'Q195 铁线', 2, 1, 'Φ7mm', '米', 5.0000, 0.0000, 5.0000, 200.0000, 1),
(3, MD5(UUID()), 'PACK-ZX-001', '纸箱', 3, 4, '400x240x240mm', '个', 2.0000, 0.0000, 2.0000, 50.0000, 1),
(4, MD5(UUID()), 'SEMI-HS-001', '圆弧外壳', 4, 2, '标准外壳', '个', 0.0000, 20.0000, 8.0000, 30.0000, 1),
(5, MD5(UUID()), 'SEMI-LD-001', '灯芯', 6, 2, 'LED 灯芯', '个', 0.0000, 10.0000, 4.0000, 40.0000, 1),
(6, MD5(UUID()), 'PRO-LAMP-001', '智能感应灯', 5, 3, 'A202', '个', 0.0000, 80.0000, 40.0000, 10.0000, 1),
(7, MD5(UUID()), 'PRO-CAR-001', '光能车载摆件', 5, 3, 'V101', '个', 0.0000, 50.0000, 25.0000, 10.0000, 1),
(8, MD5(UUID()), 'MAT-PCB-001', '微型电路板', 6, 1, '微型 PCB', '个', 15.0000, 0.0000, 15.0000, 50.0000, 1),
(9, MD5(UUID()), 'MAT-HS-002', '塑料外壳', 6, 1, '通用塑料壳', '个', 6.0000, 0.0000, 6.0000, 60.0000, 1),
(10, MD5(UUID()), 'PACK-FY-001', '防锈纸', 3, 4, '40g', '张', 1.0000, 0.0000, 1.0000, 100.0000, 1);

-- 工作中心
INSERT INTO `work_centers` (`id`, `record_id`, `center_code`, `center_name`, `dept_id`, `center_type`, `capacity_per_day`, `machine_hour_rate`, `status`) VALUES
(1, MD5(UUID()), 'WC-ASSEMBLY', '组装线A', 5, 2, 16.00, 30.0000, 1),
(2, MD5(UUID()), 'WC-MACHINE', '机加工车间', 5, 1, 24.00, 50.0000, 1),
(3, MD5(UUID()), 'WC-PACK', '包装工位', 4, 3, 8.00, 20.0000, 1);

-- 工序
INSERT INTO `process` (`id`, `record_id`, `process_code`, `process_name`, `process_type`, `standard_hours`, `machine_type`, `work_center_id`, `status`) VALUES
(1, MD5(UUID()), 'PROC-CUT', '下料', 1, 0.0200, '切割机', 2, 1),
(2, MD5(UUID()), 'PROC-STAMP', '冲压', 1, 0.0500, '冲压机', 2, 1),
(3, MD5(UUID()), 'PROC-ASSEMBLE', '组装', 2, 0.1000, '组装线', 1, 1),
(4, MD5(UUID()), 'PROC-TEST', '检测', 3, 0.0300, '检测台', 1, 1),
(5, MD5(UUID()), 'PROC-PACK', '包装', 4, 0.0200, '包装机', 3, 1);

-- BOM 主表
INSERT INTO `bom` (`id`, `record_id`, `bom_code`, `parent_item_id`, `version`, `output_qty`, `output_unit`, `status`, `effective_date`) VALUES
(1, MD5(UUID()), 'BOM-LAMP-V1', 6, '1.0', 1.0000, '个', 1, '2026-01-01'),
(2, MD5(UUID()), 'BOM-CAR-V1', 7, '1.0', 1.0000, '个', 1, '2026-01-01'),
(3, MD5(UUID()), 'BOM-HS-V1', 4, '1.0', 1.0000, '个', 1, '2026-01-01'),
(4, MD5(UUID()), 'BOM-LD-V1', 5, '1.0', 1.0000, '个', 1, '2026-01-01');

-- BOM 明细
INSERT INTO `bom_item` (`id`, `record_id`, `bom_id`, `child_item_id`, `quantity`, `loss_rate`, `process_id`, `sort_order`) VALUES
(1, MD5(UUID()), 1, 4, 1.0000, 1.00, 3, 1),
(2, MD5(UUID()), 1, 5, 1.0000, 1.00, 3, 2),
(3, MD5(UUID()), 1, 8, 1.0000, 1.00, 3, 3),
(4, MD5(UUID()), 1, 9, 1.0000, 1.00, 3, 4),
(5, MD5(UUID()), 1, 3, 1.0000, 0.00, 5, 5),
(6, MD5(UUID()), 2, 1, 0.2000, 2.00, 2, 1),
(7, MD5(UUID()), 2, 2, 0.5000, 2.00, 1, 2),
(8, MD5(UUID()), 2, 4, 1.0000, 1.00, 3, 3),
(9, MD5(UUID()), 2, 3, 1.0000, 0.00, 5, 4),
(10, MD5(UUID()), 3, 1, 0.2000, 2.00, 2, 1),
(11, MD5(UUID()), 3, 2, 0.1000, 2.00, 1, 2),
(12, MD5(UUID()), 4, 8, 1.0000, 1.00, 3, 1),
(13, MD5(UUID()), 4, 9, 1.0000, 1.00, 3, 2);

-- 工艺路线
INSERT INTO `process_route` (`id`, `record_id`, `item_id`, `bom_id`, `process_id`, `sequence_no`, `standard_hours`, `work_center_id`) VALUES
(1, MD5(UUID()), 6, 1, 1, 1, 0.0200, 2),
(2, MD5(UUID()), 6, 1, 2, 2, 0.0500, 2),
(3, MD5(UUID()), 6, 1, 3, 3, 0.1000, 1),
(4, MD5(UUID()), 6, 1, 4, 4, 0.0300, 1),
(5, MD5(UUID()), 6, 1, 5, 5, 0.0200, 3),
(6, MD5(UUID()), 7, 2, 1, 1, 0.0200, 2),
(7, MD5(UUID()), 7, 2, 2, 2, 0.0500, 2),
(8, MD5(UUID()), 7, 2, 3, 3, 0.1200, 1),
(9, MD5(UUID()), 7, 2, 4, 4, 0.0300, 1),
(10, MD5(UUID()), 7, 2, 5, 5, 0.0200, 3);

-- 供应商
INSERT INTO `suppliers` (`id`, `record_id`, `supplier_code`, `supplier_name`, `contact_person`, `phone`, `email`, `payment_terms`, `status`) VALUES
(1, MD5(UUID()), 'SUP001', '华东金属材料有限公司', '陈经理', '13900001111', 'chen@steel.com', '月结30天', 1),
(2, MD5(UUID()), 'SUP002', '深圳电子元件厂', '刘经理', '13900002222', 'liu@elec.com', '月结15天', 1),
(3, MD5(UUID()), 'SUP003', '广州包装材料公司', '黄经理', '13900003333', 'huang@pack.com', '现结', 1);

-- 仓库
INSERT INTO `warehouses` (`id`, `record_id`, `warehouse_code`, `warehouse_name`, `location`, `manager_id`, `capacity`, `status`) VALUES
(1, MD5(UUID()), 'WH001', '主仓库', '厂区A', 4, 10000.00, 1),
(2, MD5(UUID()), 'WH002', '成品仓', '厂区B', 4, 5000.00, 1),
(3, MD5(UUID()), 'WH003', '原料仓', '厂区C', 4, 8000.00, 1);

-- 库位
INSERT INTO `warehouse_locations` (`id`, `record_id`, `warehouse_id`, `location_code`, `location_name`, `zone`, `status`) VALUES
(1, MD5(UUID()), 1, 'A01', '主仓库 A 区 01', 'A', 1),
(2, MD5(UUID()), 1, 'A02', '主仓库 A 区 02', 'A', 1),
(3, MD5(UUID()), 2, 'B01', '成品仓 B 区 01', 'B', 1),
(4, MD5(UUID()), 3, 'C01', '原料仓 C 区 01', 'C', 1),
(5, MD5(UUID()), 3, 'C02', '原料仓 C 区 02', 'C', 1);

-- 客户
INSERT INTO `customers` (`id`, `record_id`, `customer_code`, `customer_name`, `contact_person`, `phone`, `credit_limit`, `status`) VALUES
(1, MD5(UUID()), 'CUST001', '广州光能科技有限公司', '王总', '13700004444', 50000.00, 1),
(2, MD5(UUID()), 'CUST002', '深圳智能家居有限公司', '李总', '13600005555', 30000.00, 1),
(3, MD5(UUID()), 'CUST003', '佛山照明有限公司', '张总', '13500006666', 20000.00, 1);

-- 销售订单
INSERT INTO `sales_orders` (`id`, `record_id`, `order_no`, `customer_id`, `order_date`, `expected_date`, `total_amount`, `status`, `dept_id`, `operator_id`, `remark`) VALUES
(1, MD5(UUID()), 'SO202612001', 1, '2026-12-01', '2026-12-20', 16000.00, 1, 2, 2, '年底备货订单'),
(2, MD5(UUID()), 'SO202612002', 2, '2026-12-03', '2026-12-25', 8000.00, 0, 2, 2, '待确认订单');

INSERT INTO `so_items` (`id`, `record_id`, `order_id`, `item_id`, `quantity`, `unit_price`, `amount`, `shipped_quantity`) VALUES
(1, MD5(UUID()), 1, 6, 100.0000, 80.0000, 8000.00, 0.0000),
(2, MD5(UUID()), 1, 7, 160.0000, 50.0000, 8000.00, 0.0000),
(3, MD5(UUID()), 2, 6, 100.0000, 80.0000, 8000.00, 0.0000);

-- 采购申请
INSERT INTO `purchase_requisitions` (`id`, `record_id`, `requisition_no`, `dept_id`, `applicant_id`, `apply_date`, `required_date`, `status`, `audited_by`, `audited_at`, `audit_remark`) VALUES
(1, MD5(UUID()), 'PR202612001', 5, 5, '2026-12-01', '2026-12-10', 2, 1, '2026-12-01 10:00:00', '同意采购');

INSERT INTO `purchase_requisition_items` (`id`, `record_id`, `requisition_id`, `item_id`, `quantity`, `estimated_price`, `amount`, `purpose`) VALUES
(1, MD5(UUID()), 1, 1, 500.0000, 10.0000, 5000.00, '生产备料'),
(2, MD5(UUID()), 1, 2, 1000.0000, 5.0000, 5000.00, '生产备料'),
(3, MD5(UUID()), 1, 8, 200.0000, 15.0000, 3000.00, '生产备料'),
(4, MD5(UUID()), 1, 9, 300.0000, 6.0000, 1800.00, '生产备料');

-- 采购订单
INSERT INTO `purchase_orders` (`id`, `record_id`, `order_no`, `supplier_id`, `requisition_id`, `order_date`, `expected_date`, `total_amount`, `status`, `dept_id`, `operator_id`, `audited_by`, `audited_at`) VALUES
(1, MD5(UUID()), 'PO202612001', 1, 1, '2026-12-02', '2026-12-08', 10000.00, 3, 3, 3, 1, '2026-12-02 11:00:00'),
(2, MD5(UUID()), 'PO202612002', 2, 1, '2026-12-03', '2026-12-10', 3000.00, 1, 3, 3, 1, '2026-12-03 09:30:00');

INSERT INTO `po_items` (`id`, `record_id`, `order_id`, `item_id`, `quantity`, `unit_price`, `amount`, `received_quantity`) VALUES
(1, MD5(UUID()), 1, 1, 500.0000, 10.0000, 5000.00, 500.0000),
(2, MD5(UUID()), 1, 2, 1000.0000, 5.0000, 5000.00, 1000.0000),
(3, MD5(UUID()), 2, 8, 200.0000, 15.0000, 3000.00, 200.0000);

INSERT INTO `purchase_order_changes` (`id`, `record_id`, `order_id`, `change_no`, `change_type`, `before_data`, `after_data`, `change_reason`, `status`, `audited_by`, `audited_at`) VALUES
(1, MD5(UUID()), 2, 'CHG202612001', 2, '{"unit_price":15.0000}', '{"unit_price":14.5000}', '供应商降价', 1, 1, '2026-12-04 10:00:00');

-- 到货验收
INSERT INTO `goods_receipts` (`id`, `record_id`, `receipt_no`, `order_id`, `warehouse_id`, `receipt_date`, `receiver_id`, `dept_id`, `status`) VALUES
(1, MD5(UUID()), 'GR202612001', 1, 3, '2026-12-08', 4, 3, 2),
(2, MD5(UUID()), 'GR202612002', 2, 3, '2026-12-10', 4, 3, 2);

INSERT INTO `goods_receipt_items` (`id`, `record_id`, `receipt_id`, `po_item_id`, `item_id`, `received_qty`, `qualified_qty`, `rejected_qty`) VALUES
(1, MD5(UUID()), 1, 1, 1, 500.0000, 500.0000, 0.0000),
(2, MD5(UUID()), 1, 2, 2, 1000.0000, 1000.0000, 0.0000),
(3, MD5(UUID()), 2, 3, 8, 200.0000, 190.0000, 10.0000);

-- 供应商历史价格
INSERT INTO `supplier_prices` (`id`, `record_id`, `supplier_id`, `item_id`, `price`, `effective_date`, `source_type`, `order_id`, `status`) VALUES
(1, MD5(UUID()), 1, 1, 10.0000, '2026-12-02', 1, 1, 1),
(2, MD5(UUID()), 1, 2, 5.0000, '2026-12-02', 1, 1, 1),
(3, MD5(UUID()), 2, 8, 15.0000, '2026-12-03', 1, 2, 1),
(4, MD5(UUID()), 3, 3, 2.0000, '2026-12-01', 2, NULL, 1),
(5, MD5(UUID()), 2, 9, 6.0000, '2026-12-03', 2, NULL, 1);

-- 实时库存
INSERT INTO `inventory` (`id`, `record_id`, `item_id`, `warehouse_id`, `location_id`, `batch_no`, `quantity`, `reserved_quantity`) VALUES
(1, MD5(UUID()), 1, 3, 4, '', 500.0000, 0.0000),
(2, MD5(UUID()), 2, 3, 4, '', 1000.0000, 0.0000),
(3, MD5(UUID()), 3, 1, 1, '', 493.0000, 0.0000),
(4, MD5(UUID()), 4, 1, 1, '', 95.0000, 0.0000),
(5, MD5(UUID()), 5, 1, 1, '', 95.0000, 0.0000),
(6, MD5(UUID()), 8, 3, 5, '', 195.0000, 0.0000),
(7, MD5(UUID()), 9, 3, 5, '', 295.0000, 0.0000),
(8, MD5(UUID()), 6, 2, 3, '', 0.0000, 0.0000),
(9, MD5(UUID()), 7, 2, 3, '', 0.0000, 0.0000),
(10, MD5(UUID()), 10, 1, 2, '', 100.0000, 0.0000);

-- 入库单
INSERT INTO `inbound_orders` (`id`, `record_id`, `inbound_no`, `inbound_type`, `warehouse_id`, `source_order_id`, `source_order_no`, `inbound_date`, `status`, `dept_id`, `operator_id`) VALUES
(1, MD5(UUID()), 'IN202612001', 1, 3, 1, 'PO202612001', '2026-12-08', 2, 3, 4),
(2, MD5(UUID()), 'IN202612002', 2, 2, 1, 'WO202612001', '2026-12-15', 2, 5, 5);

INSERT INTO `inbound_order_items` (`id`, `record_id`, `inbound_id`, `item_id`, `location_id`, `batch_no`, `quantity`, `unit_cost`, `amount`) VALUES
(1, MD5(UUID()), 1, 1, 4, '', 500.0000, 10.0000, 5000.00),
(2, MD5(UUID()), 1, 2, 4, '', 1000.0000, 5.0000, 5000.00),
(3, MD5(UUID()), 2, 6, 3, '', 5.0000, 40.0000, 200.00);

-- 出库单
INSERT INTO `outbound_orders` (`id`, `record_id`, `outbound_no`, `outbound_type`, `warehouse_id`, `source_order_id`, `source_order_no`, `outbound_date`, `status`, `dept_id`, `operator_id`) VALUES
(1, MD5(UUID()), 'OUT202612001', 1, 1, 1, 'WO202612001', '2026-12-12', 2, 5, 5),
(2, MD5(UUID()), 'OUT202612002', 1, 3, 1, 'WO202612001', '2026-12-12', 2, 5, 5),
(3, MD5(UUID()), 'OUT202612003', 2, 2, 1, 'SO202612001', '2026-12-18', 2, 2, 2);

INSERT INTO `outbound_order_items` (`id`, `record_id`, `outbound_id`, `item_id`, `location_id`, `batch_no`, `quantity`, `unit_cost`, `amount`) VALUES
(1, MD5(UUID()), 1, 3, 1, '', 5.0000, 2.0000, 10.00),
(2, MD5(UUID()), 1, 4, 1, '', 5.0000, 8.0000, 40.00),
(3, MD5(UUID()), 1, 5, 1, '', 5.0000, 4.0000, 20.00),
(4, MD5(UUID()), 2, 8, 5, '', 5.0000, 15.0000, 75.00),
(5, MD5(UUID()), 2, 9, 5, '', 5.0000, 6.0000, 30.00),
(6, MD5(UUID()), 3, 6, 3, '', 5.0000, 40.0000, 200.00),
(7, MD5(UUID()), 3, 7, 3, '', 8.0000, 25.0000, 200.00);

-- 库存流水
INSERT INTO `stock_movements` (`item_id`, `warehouse_id`, `location_id`, `batch_no`, `movement_type`, `quantity`, `before_quantity`, `after_quantity`, `unit_cost`, `total_cost`, `reference_type`, `reference_id`, `reference_no`, `operator_id`, `created_at`) VALUES
(1, 3, 4, '', 1, 500.0000, 0.0000, 500.0000, 10.0000, 5000.00, 'inbound_order', 1, 'IN202612001', 4, '2026-12-08 10:00:00'),
(2, 3, 4, '', 1, 1000.0000, 0.0000, 1000.0000, 5.0000, 5000.00, 'inbound_order', 1, 'IN202612001', 4, '2026-12-08 10:00:00'),
(6, 2, 3, '', 2, 5.0000, 0.0000, 5.0000, 40.0000, 200.00, 'inbound_order', 2, 'IN202612002', 5, '2026-12-15 16:00:00'),
(3, 1, 1, '', 4, 5.0000, 498.0000, 493.0000, 2.0000, 10.00, 'outbound_order', 1, 'OUT202612001', 5, '2026-12-12 08:30:00'),
(4, 1, 1, '', 4, 5.0000, 100.0000, 95.0000, 8.0000, 40.00, 'outbound_order', 1, 'OUT202612001', 5, '2026-12-12 08:30:00'),
(5, 1, 1, '', 4, 5.0000, 100.0000, 95.0000, 4.0000, 20.00, 'outbound_order', 1, 'OUT202612001', 5, '2026-12-12 08:30:00'),
(8, 3, 5, '', 4, 5.0000, 200.0000, 195.0000, 15.0000, 75.00, 'outbound_order', 2, 'OUT202612002', 5, '2026-12-12 09:00:00'),
(9, 3, 5, '', 4, 5.0000, 300.0000, 295.0000, 6.0000, 30.00, 'outbound_order', 2, 'OUT202612002', 5, '2026-12-12 09:00:00'),
(6, 2, 3, '', 5, 5.0000, 5.0000, 0.0000, 40.0000, 200.00, 'outbound_order', 3, 'OUT202612003', 2, '2026-12-18 14:00:00'),
(7, 2, 3, '', 5, 8.0000, 8.0000, 0.0000, 25.0000, 200.00, 'outbound_order', 3, 'OUT202612003', 2, '2026-12-18 14:00:00');

-- 盘点单
INSERT INTO `inventory_counts` (`id`, `record_id`, `count_no`, `warehouse_id`, `count_date`, `status`, `dept_id`, `operator_id`) VALUES
(1, MD5(UUID()), 'COUNT202612001', 1, '2026-12-31', 2, 4, 4),
(2, MD5(UUID()), 'COUNT202612002', 2, '2026-12-31', 1, 4, 4);

INSERT INTO `inventory_count_items` (`id`, `record_id`, `count_id`, `item_id`, `location_id`, `batch_no`, `book_quantity`, `actual_quantity`, `unit_cost`, `diff_amount`) VALUES
(1, MD5(UUID()), 1, 3, 1, '', 495.0000, 493.0000, 2.0000, -4.00),
(2, MD5(UUID()), 1, 4, 1, '', 95.0000, 95.0000, 8.0000, 0.00),
(3, MD5(UUID()), 2, 6, 3, '', 0.0000, 0.0000, 40.0000, 0.00),
(4, MD5(UUID()), 2, 7, 3, '', 0.0000, 0.0000, 25.0000, 0.00);

-- 生产设备
INSERT INTO `production_equipment` (`id`, `record_id`, `equipment_code`, `equipment_name`, `model`, `manufacturer`, `work_center_id`, `status`) VALUES
(1, MD5(UUID()), 'EQ001', '数控车床', 'CK6140', '沈阳机床', 2, 1),
(2, MD5(UUID()), 'EQ002', '组装流水线', 'ASM-200', '本地制造', 1, 1),
(3, MD5(UUID()), 'EQ003', '包装机', 'PK-100', '广州包装设备', 3, 1),
(4, MD5(UUID()), 'EQ004', '冲压机', 'ST-80', '济南锻压', 2, 2);

-- 生产工单
INSERT INTO `work_orders` (`id`, `record_id`, `order_no`, `product_id`, `bom_id`, `sales_order_id`, `quantity`, `planned_start_date`, `planned_end_date`, `actual_start_date`, `status`, `priority`, `dept_id`, `operator_id`) VALUES
(1, MD5(UUID()), 'WO202612001', 6, 1, 1, 100.0000, '2026-12-10', '2026-12-20', '2026-12-10', 2, 1, 5, 5),
(2, MD5(UUID()), 'WO202612002', 7, 2, 1, 150.0000, '2026-12-12', '2026-12-25', NULL, 1, 1, 5, 5);

INSERT INTO `work_order_materials` (`id`, `record_id`, `work_order_id`, `item_id`, `required_quantity`, `issued_quantity`, `consumed_quantity`, `unit_cost`, `amount`) VALUES
(1, MD5(UUID()), 1, 4, 105.0000, 5.0000, 5.0000, 8.0000, 40.00),
(2, MD5(UUID()), 1, 5, 105.0000, 5.0000, 5.0000, 4.0000, 20.00),
(3, MD5(UUID()), 1, 8, 105.0000, 5.0000, 5.0000, 15.0000, 75.00),
(4, MD5(UUID()), 1, 9, 105.0000, 5.0000, 5.0000, 6.0000, 30.00),
(5, MD5(UUID()), 1, 3, 105.0000, 5.0000, 5.0000, 2.0000, 10.00),
(6, MD5(UUID()), 2, 1, 30.0000, 0.0000, 0.0000, 10.0000, 0.00),
(7, MD5(UUID()), 2, 2, 75.0000, 0.0000, 0.0000, 5.0000, 0.00),
(8, MD5(UUID()), 2, 4, 150.0000, 0.0000, 0.0000, 8.0000, 0.00),
(9, MD5(UUID()), 2, 3, 150.0000, 0.0000, 0.0000, 2.0000, 0.00);

INSERT INTO `production_reports` (`id`, `record_id`, `report_no`, `work_order_id`, `process_id`, `employee_id`, `equipment_id`, `report_date`, `good_quantity`, `bad_quantity`, `work_hours`, `hour_rate`, `labor_cost`) VALUES
(1, MD5(UUID()), 'RP202612001', 1, 3, 6, 2, '2026-12-12', 60.0000, 2.0000, 8.00, 35.0000, 280.00),
(2, MD5(UUID()), 'RP202612002', 1, 4, 9, 1, '2026-12-13', 58.0000, 2.0000, 4.00, 40.0000, 160.00);

INSERT INTO `work_order_completions` (`id`, `record_id`, `completion_no`, `work_order_id`, `product_id`, `warehouse_id`, `location_id`, `quantity`, `qualified_quantity`, `completion_date`, `inbound_order_id`) VALUES
(1, MD5(UUID()), 'WC202612001', 1, 6, 2, 3, 5.0000, 5.0000, '2026-12-15', 2);

-- 排班
INSERT INTO `schedule_plans` (`id`, `record_id`, `plan_code`, `plan_name`, `start_date`, `end_date`, `dept_id`, `status`) VALUES
(1, MD5(UUID()), 'PLAN202612001', '2026年12月第二周排班', '2026-12-08', '2026-12-14', 5, 1);

INSERT INTO `schedule_details` (`id`, `record_id`, `plan_id`, `employee_id`, `shift_id`, `work_order_id`, `schedule_date`, `planned_hours`, `status`) VALUES
(1, MD5(UUID()), 1, 6, 1, 1, '2026-12-12', 8.00, 1),
(2, MD5(UUID()), 1, 9, 1, 1, '2026-12-13', 4.00, 1),
(3, MD5(UUID()), 1, 5, 1, 2, '2026-12-14', 8.00, 1);

INSERT INTO `employee_attendance` (`id`, `record_id`, `employee_id`, `schedule_id`, `work_date`, `check_in_time`, `check_out_time`, `actual_hours`, `overtime_hours`, `status`) VALUES
(1, MD5(UUID()), 6, 1, '2026-12-12', '2026-12-12 07:55:00', '2026-12-12 17:30:00', 8.50, 0.50, 1),
(2, MD5(UUID()), 9, 2, '2026-12-13', '2026-12-13 08:00:00', '2026-12-13 12:00:00', 4.00, 0.00, 1),
(3, MD5(UUID()), 5, 3, '2026-12-14', NULL, NULL, 0.00, 0.00, 4);

INSERT INTO `salary` (`id`, `record_id`, `employee_id`, `salary_month`, `base_salary`, `work_hours`, `hour_rate`, `actual_amount`, `status`) VALUES
(1, MD5(UUID()), 1, '2026-12-01', 10000.00, 0.00, 100.0000, 10000.00, 0),
(2, MD5(UUID()), 6, '2026-12-01', 5000.00, 8.50, 35.0000, 5297.50, 0),
(3, MD5(UUID()), 7, '2026-12-01', 8000.00, 0.00, 100.0000, 8000.00, 0);

-- 成本费率
INSERT INTO `cost_rates` (`id`, `record_id`, `rate_code`, `rate_name`, `rate_type`, `rate_value`, `unit`, `effective_date`, `status`) VALUES
(1, MD5(UUID()), 'RATE-LABOR', '工时单价', 1, 35.0000, '元/小时', '2026-01-01', 1),
(2, MD5(UUID()), 'RATE-MACHINE', '机器费率', 3, 50.0000, '元/小时', '2026-01-01', 1),
(3, MD5(UUID()), 'RATE-OVERHEAD', '制造费用率', 2, 0.1500, '比例', '2026-01-01', 1);

INSERT INTO `manufacturing_overheads` (`id`, `record_id`, `period`, `overhead_type`, `amount`, `allocation_basis`, `allocation_status`) VALUES
(1, MD5(UUID()), '2026-12', '车间管理费', 5000.00, 1, 1),
(2, MD5(UUID()), '2026-12', '设备折旧', 3000.00, 1, 0);

INSERT INTO `inventory_cost` (`id`, `record_id`, `item_id`, `warehouse_id`, `quantity`, `avg_cost`, `total_cost`, `last_calc_date`) VALUES
(1, MD5(UUID()), 1, 3, 500.0000, 10.0000, 5000.00, '2026-12-31'),
(2, MD5(UUID()), 2, 3, 1000.0000, 5.0000, 5000.00, '2026-12-31'),
(3, MD5(UUID()), 3, 1, 493.0000, 2.0000, 986.00, '2026-12-31'),
(4, MD5(UUID()), 4, 1, 95.0000, 8.0000, 760.00, '2026-12-31'),
(5, MD5(UUID()), 5, 1, 95.0000, 4.0000, 380.00, '2026-12-31'),
(6, MD5(UUID()), 8, 3, 195.0000, 15.0000, 2925.00, '2026-12-31'),
(7, MD5(UUID()), 9, 3, 295.0000, 6.0000, 1770.00, '2026-12-31'),
(8, MD5(UUID()), 6, 2, 0.0000, 40.0000, 0.00, '2026-12-31'),
(9, MD5(UUID()), 7, 2, 0.0000, 25.0000, 0.00, '2026-12-31'),
(10, MD5(UUID()), 10, 1, 100.0000, 1.0000, 100.00, '2026-12-31');

-- 应收/应付/收付款
INSERT INTO `receivables` (`id`, `record_id`, `receivable_no`, `sales_order_id`, `customer_id`, `amount`, `received_amount`, `due_date`, `status`, `dept_id`) VALUES
(1, MD5(UUID()), 'AR202612001', 1, 1, 16000.00, 8000.00, '2027-01-20', 1, 2),
(2, MD5(UUID()), 'AR202612002', 2, 2, 8000.00, 0.00, '2027-01-25', 0, 2);

INSERT INTO `payables` (`id`, `record_id`, `payable_no`, `purchase_order_id`, `supplier_id`, `amount`, `paid_amount`, `due_date`, `status`, `dept_id`) VALUES
(1, MD5(UUID()), 'AP202612001', 1, 1, 10000.00, 10000.00, '2027-01-08', 2, 3),
(2, MD5(UUID()), 'AP202612002', 2, 2, 3000.00, 0.00, '2027-01-10', 0, 3);

INSERT INTO `payment_records` (`id`, `record_id`, `payment_no`, `payment_type`, `receivable_id`, `payable_id`, `amount`, `payment_method`, `payment_date`, `operator_id`) VALUES
(1, MD5(UUID()), 'PAY202612001', 1, 1, NULL, 8000.00, '银行转账', '2026-12-20', 7),
(2, MD5(UUID()), 'PAY202612002', 2, NULL, 1, 10000.00, '银行转账', '2026-12-09', 7);

-- 订单/工单成本
INSERT INTO `sales_order_costs` (`id`, `record_id`, `sales_order_id`, `revenue_amount`, `material_cost`, `labor_cost`, `overhead_cost`, `total_cost`, `gross_margin_rate`, `calc_date`) VALUES
(1, MD5(UUID()), 1, 16000.00, 2000.00, 500.00, 300.00, 2800.00, 82.50, '2026-12-21');

INSERT INTO `work_order_costs` (`id`, `record_id`, `work_order_id`, `material_cost`, `labor_cost`, `overhead_cost`, `total_cost`, `unit_cost`, `completed_quantity`, `calc_date`) VALUES
(1, MD5(UUID()), 1, 1000.00, 800.00, 400.00, 2200.00, 44.0000, 50.0000, '2026-12-16');

-- 经营收支
INSERT INTO `financial_transactions` (`id`, `record_id`, `transaction_no`, `transaction_type`, `category`, `amount`, `transaction_date`, `related_type`, `related_id`, `payment_record_id`, `dept_id`, `operator_id`) VALUES
(1, MD5(UUID()), 'FT202612001', 1, '销售回款', 8000.00, '2026-12-20', 'receivable', 1, 1, 2, 7),
(2, MD5(UUID()), 'FT202612002', 2, '采购付款', 10000.00, '2026-12-09', 'payable', 1, 2, 3, 7),
(3, MD5(UUID()), 'FT202612003', 2, '制造费用-车间管理费', 5000.00, '2026-12-31', 'overhead', 1, NULL, 5, 7);

-- 批量导入示例
INSERT INTO `import_batches` (`id`, `record_id`, `batch_no`, `module`, `file_name`, `template_type`, `total_rows`, `success_rows`, `fail_rows`, `status`, `error_detail`, `operator_id`) VALUES
(1, MD5(UUID()), 'IMP202612001', 'items', 'items-demo.xlsx', 'item', 3, 2, 1, 2, '[{"row":3,"error":"物料编码重复"}]', 1);
