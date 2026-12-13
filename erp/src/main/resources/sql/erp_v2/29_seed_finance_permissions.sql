-- ============================================================
-- erp_v2 29 成本与财务权限及编码规则补充（阶段 9）
-- 新增应收/应付/收付款/成本/收支按钮权限与单号规则；可重复执行
-- ============================================================

USE `erp_v2`;

INSERT IGNORE INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `path`, `visible`, `sort_order`, `status`) VALUES
(7011, MD5(UUID()), 701, 'finance:receivable:add', '新增应收账', 3, 'finance', NULL, 0, 1, 1),
(7012, MD5(UUID()), 701, 'finance:receivable:edit', '编辑应收账', 3, 'finance', NULL, 0, 2, 1),
(7013, MD5(UUID()), 701, 'finance:receivable:delete', '删除应收账', 3, 'finance', NULL, 0, 3, 1),
(7021, MD5(UUID()), 702, 'finance:payable:add', '新增应付账', 3, 'finance', NULL, 0, 1, 1),
(7022, MD5(UUID()), 702, 'finance:payable:edit', '编辑应付账', 3, 'finance', NULL, 0, 2, 1),
(7023, MD5(UUID()), 702, 'finance:payable:delete', '删除应付账', 3, 'finance', NULL, 0, 3, 1),
(7031, MD5(UUID()), 703, 'finance:payment:add', '登记收付款', 3, 'finance', NULL, 0, 1, 1),
(7032, MD5(UUID()), 703, 'finance:payment:delete', '删除收付款', 3, 'finance', NULL, 0, 2, 1),
(7041, MD5(UUID()), 704, 'finance:workOrderCost:generate', '核算工单成本', 3, 'finance', NULL, 0, 1, 1),
(7051, MD5(UUID()), 705, 'finance:salesOrderCost:add', '新增订单成本', 3, 'finance', NULL, 0, 1, 1),
(7052, MD5(UUID()), 705, 'finance:salesOrderCost:edit', '编辑订单成本', 3, 'finance', NULL, 0, 2, 1),
(7053, MD5(UUID()), 705, 'finance:salesOrderCost:delete', '删除订单成本', 3, 'finance', NULL, 0, 3, 1),
(7061, MD5(UUID()), 706, 'finance:inventoryCost:generate', '重新核算库存价值', 3, 'finance', NULL, 0, 1, 1),
(7071, MD5(UUID()), 707, 'finance:transaction:add', '新增经营收支', 3, 'finance', NULL, 0, 1, 1),
(7072, MD5(UUID()), 707, 'finance:transaction:edit', '编辑经营收支', 3, 'finance', NULL, 0, 2, 1),
(7073, MD5(UUID()), 707, 'finance:transaction:delete', '删除经营收支', 3, 'finance', NULL, 0, 3, 1);

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission`
WHERE `id` BETWEEN 7011 AND 7073 AND `module` = 'finance';

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission`
WHERE `id` BETWEEN 7011 AND 7073 AND `module` = 'finance';

INSERT IGNORE INTO `coding_rules` (`id`, `record_id`, `rule_code`, `rule_name`, `module`, `target_type`, `prefix`, `date_pattern`, `seq_length`, `seq_current`, `reset_cycle`, `status`) VALUES
(13, MD5(UUID()), 'RULE-AR', '应收单号规则', 'finance', 'receivables', 'AR', 'yyyyMMdd', 3, 0, 2, 1),
(14, MD5(UUID()), 'RULE-AP', '应付单号规则', 'finance', 'payables', 'AP', 'yyyyMMdd', 3, 0, 2, 1),
(15, MD5(UUID()), 'RULE-PAY', '收付款单号规则', 'finance', 'payment_records', 'PAY', 'yyyyMMdd', 3, 0, 2, 1),
(16, MD5(UUID()), 'RULE-FT', '收支单号规则', 'finance', 'financial_transactions', 'FT', 'yyyyMMdd', 3, 0, 2, 1);
