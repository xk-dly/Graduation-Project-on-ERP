-- ============================================================
-- erp_v2 10 统计视图（4 个）
-- ============================================================

USE `erp_v2`;

-- 工单进度
CREATE OR REPLACE VIEW `v_work_order_progress` AS
SELECT
    wo.id AS work_order_id,
    wo.order_no,
    wo.product_id,
    i.item_name AS product_name,
    wo.quantity AS planned_quantity,
    COALESCE(c.completed_qty, 0) AS completed_quantity,
    ROUND(COALESCE(c.completed_qty, 0) / NULLIF(wo.quantity, 0) * 100, 2) AS progress_pct,
    COALESCE(r.good_qty, 0) AS good_quantity,
    COALESCE(r.bad_qty, 0) AS bad_quantity,
    COALESCE(r.work_hours, 0) AS work_hours,
    wo.status
FROM work_orders wo
LEFT JOIN items i ON wo.product_id = i.id
LEFT JOIN (
    SELECT work_order_id, SUM(quantity) AS completed_qty
    FROM work_order_completions
    GROUP BY work_order_id
) c ON c.work_order_id = wo.id
LEFT JOIN (
    SELECT work_order_id,
           SUM(good_quantity) AS good_qty,
           SUM(bad_quantity) AS bad_qty,
           SUM(work_hours) AS work_hours
    FROM production_reports
    GROUP BY work_order_id
) r ON r.work_order_id = wo.id;

-- 每日生产统计
CREATE OR REPLACE VIEW `v_production_daily` AS
SELECT
    report_date,
    SUM(good_quantity) AS good_quantity,
    SUM(bad_quantity) AS bad_quantity,
    SUM(work_hours) AS work_hours,
    SUM(labor_cost) AS labor_cost
FROM production_reports
GROUP BY report_date;

-- 库存预警
CREATE OR REPLACE VIEW `v_inventory_alert` AS
SELECT
    inv.id,
    inv.item_id,
    i.item_code,
    i.item_name,
    inv.warehouse_id,
    w.warehouse_name,
    inv.location_id,
    l.location_code,
    inv.quantity,
    inv.reserved_quantity,
    inv.available_quantity,
    i.safety_stock,
    CASE WHEN inv.available_quantity < i.safety_stock THEN 1 ELSE 0 END AS alert_flag
FROM inventory inv
JOIN items i ON inv.item_id = i.id
JOIN warehouses w ON inv.warehouse_id = w.id
JOIN warehouse_locations l ON inv.location_id = l.id
WHERE i.safety_stock > 0 AND i.is_deleted = 0;

-- 月度经营收支
CREATE OR REPLACE VIEW `v_financial_summary` AS
SELECT
    DATE_FORMAT(transaction_date, '%Y-%m') AS period,
    SUM(CASE WHEN transaction_type = 1 THEN amount ELSE 0 END) AS income_amount,
    SUM(CASE WHEN transaction_type = 2 THEN amount ELSE 0 END) AS expense_amount,
    SUM(CASE WHEN transaction_type = 1 THEN amount ELSE -amount END) AS net_amount
FROM financial_transactions
GROUP BY DATE_FORMAT(transaction_date, '%Y-%m');
