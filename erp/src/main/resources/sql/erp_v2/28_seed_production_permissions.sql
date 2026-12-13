-- ============================================================
-- erp_v2 28 生产管理权限与编码规则补充（阶段 8）
-- 新增工单/报工/完工/设备按钮权限与单号规则；可重复执行
-- ============================================================

USE `erp_v2`;

INSERT IGNORE INTO `sys_permission` (`id`, `record_id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `module`, `path`, `visible`, `sort_order`, `status`) VALUES
(6011, MD5(UUID()), 601, 'production:workOrder:add', '新增生产工单', 3, 'production', NULL, 0, 1, 1),
(6012, MD5(UUID()), 601, 'production:workOrder:edit', '编辑生产工单', 3, 'production', NULL, 0, 2, 1),
(6013, MD5(UUID()), 601, 'production:workOrder:delete', '删除生产工单', 3, 'production', NULL, 0, 3, 1),
(6014, MD5(UUID()), 601, 'production:workOrder:release', '下达/开始/取消工单', 3, 'production', NULL, 0, 4, 1),
(6015, MD5(UUID()), 601, 'production:workOrder:issue', '工单领料', 3, 'production', NULL, 0, 5, 1),
(6021, MD5(UUID()), 602, 'production:report:add', '新增报工', 3, 'production', NULL, 0, 1, 1),
(6022, MD5(UUID()), 602, 'production:report:edit', '编辑报工', 3, 'production', NULL, 0, 2, 1),
(6023, MD5(UUID()), 602, 'production:report:delete', '删除报工', 3, 'production', NULL, 0, 3, 1),
(6031, MD5(UUID()), 603, 'production:completion:add', '完工入库', 3, 'production', NULL, 0, 1, 1),
(6041, MD5(UUID()), 604, 'production:equipment:add', '新增设备', 3, 'production', NULL, 0, 1, 1),
(6042, MD5(UUID()), 604, 'production:equipment:edit', '编辑设备', 3, 'production', NULL, 0, 2, 1),
(6043, MD5(UUID()), 604, 'production:equipment:delete', '删除设备', 3, 'production', NULL, 0, 3, 1);

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission`
WHERE `id` BETWEEN 6011 AND 6043 AND `module` = 'production';

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission`
WHERE `id` BETWEEN 6011 AND 6043 AND `module` = 'production';

INSERT IGNORE INTO `coding_rules` (`id`, `record_id`, `rule_code`, `rule_name`, `module`, `target_type`, `prefix`, `date_pattern`, `seq_length`, `seq_current`, `reset_cycle`, `status`) VALUES
(11, MD5(UUID()), 'RULE-RP', '报工单号规则', 'production', 'production_reports', 'RP', 'yyyyMMdd', 3, 0, 2, 1),
(12, MD5(UUID()), 'RULE-WC', '完工单号规则', 'production', 'work_order_completions', 'WC', 'yyyyMMdd', 3, 0, 2, 1);
