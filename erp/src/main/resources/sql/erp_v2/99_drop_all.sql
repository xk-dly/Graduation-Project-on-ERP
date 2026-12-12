-- ============================================================
-- erp_v2 99 清理脚本（仅开发环境）
-- 按依赖反向删除全部视图与表
-- ============================================================

USE `erp_v2`;

SET FOREIGN_KEY_CHECKS = 0;

DROP VIEW IF EXISTS `v_financial_summary`;
DROP VIEW IF EXISTS `v_inventory_alert`;
DROP VIEW IF EXISTS `v_production_daily`;
DROP VIEW IF EXISTS `v_work_order_progress`;

DROP TABLE IF EXISTS `financial_transactions`;
DROP TABLE IF EXISTS `work_order_costs`;
DROP TABLE IF EXISTS `sales_order_costs`;
DROP TABLE IF EXISTS `payment_records`;
DROP TABLE IF EXISTS `payables`;
DROP TABLE IF EXISTS `receivables`;
DROP TABLE IF EXISTS `inventory_cost`;
DROP TABLE IF EXISTS `manufacturing_overheads`;
DROP TABLE IF EXISTS `cost_rates`;

DROP TABLE IF EXISTS `work_order_completions`;
DROP TABLE IF EXISTS `production_reports`;
DROP TABLE IF EXISTS `work_order_materials`;
DROP TABLE IF EXISTS `work_orders`;
DROP TABLE IF EXISTS `production_equipment`;

DROP TABLE IF EXISTS `so_items`;
DROP TABLE IF EXISTS `sales_orders`;
DROP TABLE IF EXISTS `customers`;

DROP TABLE IF EXISTS `inventory_count_items`;
DROP TABLE IF EXISTS `inventory_counts`;
DROP TABLE IF EXISTS `outbound_order_items`;
DROP TABLE IF EXISTS `outbound_orders`;
DROP TABLE IF EXISTS `inbound_order_items`;
DROP TABLE IF EXISTS `inbound_orders`;
DROP TABLE IF EXISTS `stock_movements`;
DROP TABLE IF EXISTS `inventory`;

DROP TABLE IF EXISTS `supplier_prices`;
DROP TABLE IF EXISTS `goods_receipt_items`;
DROP TABLE IF EXISTS `goods_receipts`;
DROP TABLE IF EXISTS `purchase_order_changes`;
DROP TABLE IF EXISTS `po_items`;
DROP TABLE IF EXISTS `purchase_orders`;
DROP TABLE IF EXISTS `purchase_requisition_items`;
DROP TABLE IF EXISTS `purchase_requisitions`;

DROP TABLE IF EXISTS `salary`;
DROP TABLE IF EXISTS `employee_attendance`;
DROP TABLE IF EXISTS `schedule_details`;
DROP TABLE IF EXISTS `schedule_plans`;
DROP TABLE IF EXISTS `team_members`;
DROP TABLE IF EXISTS `teams`;
DROP TABLE IF EXISTS `shifts`;
DROP TABLE IF EXISTS `employees`;
DROP TABLE IF EXISTS `positions`;

DROP TABLE IF EXISTS `warehouse_locations`;
DROP TABLE IF EXISTS `warehouses`;
DROP TABLE IF EXISTS `suppliers`;
DROP TABLE IF EXISTS `process_route`;
DROP TABLE IF EXISTS `bom_item`;
DROP TABLE IF EXISTS `bom`;
DROP TABLE IF EXISTS `process`;
DROP TABLE IF EXISTS `work_centers`;
DROP TABLE IF EXISTS `items`;
DROP TABLE IF EXISTS `coding_rules`;
DROP TABLE IF EXISTS `item_categories`;

DROP TABLE IF EXISTS `import_batches`;

DROP TABLE IF EXISTS `sys_operation_log`;
DROP TABLE IF EXISTS `sys_user_token`;
DROP TABLE IF EXISTS `sys_user_dept_scope`;
DROP TABLE IF EXISTS `sys_role_dept`;
DROP TABLE IF EXISTS `sys_user_permission`;
DROP TABLE IF EXISTS `sys_role_permission`;
DROP TABLE IF EXISTS `sys_user_role`;
DROP TABLE IF EXISTS `sys_permission`;
DROP TABLE IF EXISTS `sys_role`;
DROP TABLE IF EXISTS `sys_user`;
DROP TABLE IF EXISTS `sys_dept`;

SET FOREIGN_KEY_CHECKS = 1;
