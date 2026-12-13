-- ============================================================
-- erp_v2 26 采购管理权限与编码规则补充（阶段 6）
-- 新增采购按钮权限、采购申请/变更/验收单编码规则；可重复执行
-- ============================================================

USE `erp_v2`;

INSERT IGNORE INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `path`, `visible`, `sort_order`, `status`) VALUES
(4011, MD5(UUID()), 401, 'purchase:requisition:add', '新增采购申请', 3, 'purchase', NULL, 0, 1, 1),
(4012, MD5(UUID()), 401, 'purchase:requisition:edit', '编辑采购申请', 3, 'purchase', NULL, 0, 2, 1),
(4013, MD5(UUID()), 401, 'purchase:requisition:delete', '删除采购申请', 3, 'purchase', NULL, 0, 3, 1),
(4014, MD5(UUID()), 401, 'purchase:requisition:submit', '提交采购申请', 3, 'purchase', NULL, 0, 4, 1),
(4015, MD5(UUID()), 401, 'purchase:requisition:audit', '审批采购申请', 3, 'purchase', NULL, 0, 5, 1),
(4021, MD5(UUID()), 402, 'purchase:order:add', '新增采购订单', 3, 'purchase', NULL, 0, 1, 1),
(4022, MD5(UUID()), 402, 'purchase:order:edit', '编辑采购订单', 3, 'purchase', NULL, 0, 2, 1),
(4023, MD5(UUID()), 402, 'purchase:order:delete', '删除采购订单', 3, 'purchase', NULL, 0, 3, 1),
(4024, MD5(UUID()), 402, 'purchase:order:confirm', '确认/取消采购订单', 3, 'purchase', NULL, 0, 4, 1),
(4025, MD5(UUID()), 402, 'purchase:order:change', '采购订单变更', 3, 'purchase', NULL, 0, 5, 1),
(4031, MD5(UUID()), 403, 'purchase:receipt:add', '登记到货验收', 3, 'purchase', NULL, 0, 1, 1),
(4032, MD5(UUID()), 403, 'purchase:receipt:edit', '编辑到货验收', 3, 'purchase', NULL, 0, 2, 1),
(4033, MD5(UUID()), 403, 'purchase:receipt:delete', '删除到货验收', 3, 'purchase', NULL, 0, 3, 1),
(4034, MD5(UUID()), 403, 'purchase:receipt:complete', '完成/取消到货验收', 3, 'purchase', NULL, 0, 4, 1),
(4041, MD5(UUID()), 404, 'purchase:price:add', '新增历史价格', 3, 'purchase', NULL, 0, 1, 1),
(4042, MD5(UUID()), 404, 'purchase:price:edit', '编辑历史价格', 3, 'purchase', NULL, 0, 2, 1),
(4043, MD5(UUID()), 404, 'purchase:price:delete', '删除历史价格', 3, 'purchase', NULL, 0, 3, 1);

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission`
WHERE `id` BETWEEN 4011 AND 4043 AND `module` = 'purchase';

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission`
WHERE `id` BETWEEN 4011 AND 4043 AND `module` = 'purchase';

INSERT IGNORE INTO `coding_rules` (`id`, `record_id`, `rule_code`, `rule_name`, `module`, `target_type`, `prefix`, `date_pattern`, `seq_length`, `seq_current`, `reset_cycle`, `status`) VALUES
(5, MD5(UUID()), 'RULE-PR', '采购申请单号规则', 'purchase', 'purchase_requisitions', 'PR', 'yyyyMMdd', 3, 0, 2, 1),
(6, MD5(UUID()), 'RULE-PC', '采购变更单号规则', 'purchase', 'purchase_order_changes', 'PC', 'yyyyMMdd', 3, 0, 2, 1),
(7, MD5(UUID()), 'RULE-GR', '到货验收单号规则', 'purchase', 'goods_receipts', 'GR', 'yyyyMMdd', 3, 0, 2, 1);
