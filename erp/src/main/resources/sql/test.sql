use erp;

-- 查询bom表
select * from bom;
select * from items;
select * from production_equipment;
SELECT
  b.bom_id as bomId,
  b.parent_item_id AS productId,
  p.item_name AS productName,
  p.item_code AS productCode,
  p.class AS productClass,
  p.specification AS productSpecification,
  b.child_item_id as materialId,
  c.item_name AS materialName,
  c.item_code AS materialCode,
  c.class AS materialClass,
  c.specification AS materialSpecification,
  b.quantity AS quantity,
  c.unit AS quantityUnit,
  b.output AS output,
  p.unit AS outputUnit,
  b.pe_id as peId,
  pe.equipment_name as equipmentName,
  b.version AS version,
  b.is_active AS is_active
FROM bom b
-- 左连接：父项（成品）
LEFT JOIN items p
  ON b.parent_item_id = p.item_id
-- 左连接：子项（材料）
LEFT JOIN items c
  ON b.child_item_id = c.item_id
-- 连接 工艺制程
LEFT JOIN production_equipment pe
  ON b.pe_id = pe.equipment_id
-- 排序
ORDER BY b.parent_item_id, b.bom_id;


-- 查询

-- select * from customers;
-- select * from sales_orders;
-- select * from so_items;
-- select * from employees;
-- select * from items;

-- -- 查询订单情况 客户 + 销售员 + 销售订单 + 订单明细 + 产品 五表连接查询
-- SELECT
--     -- 客户表字段
--     c.customer_id as customerId,
--     c.customer_name as companyName,
--     c.customer_code as customerCode,
--     c.contact_person as customerName,
--     c.phone as customerPhone,
--     so.order_id as orderId,
--     soi.so_item_id as orderItemId,
--     so.order_no as orderNo,
--     so.order_date as orderDate,
--     so.expected_date as expectedDate,
--     so.total_amount as totalAmount,
--     emp.employee_id as salesEmployeeId,
--     emp.name as salesEmployeeName,
--     CASE so.status
--         WHEN 0 THEN '待确认'
--         WHEN 1 THEN '待发货'
--         WHEN 2 THEN '已发货'
--         WHEN 3 THEN '已完成'
--         WHEN 4 THEN '已取消'
--         ELSE '未知状态'
--         END AS orderStatus,
-- 	so.remark as soRemark,
-- 	i.item_id as productId,
--     i.item_name as productName,
--     soi.unit_price as unitPrice,
--     soi.quantity as quantity,
--     soi.amount as subtotalAmount,
--     soi.shipped_quantity as shippedQuantity,
--     soi.remark as remark
-- FROM
--     sales_orders so
--     LEFT JOIN customers c ON so.customer_id = c.customer_id
--     LEFT JOIN so_items soi ON so.order_id = soi.order_id
--     LEFT JOIN employees emp ON so.operator_id = emp.employee_id
--     LEFT JOIN items i ON soi.item_id = i.item_id
-- -- 排序：按订单创建时间倒序
-- ORDER BY
--     so.created_at DESC;


-- select * from warehouses;
-- select * from stock_movements;
-- select * from inventory;

-- select 
-- 	i.inventory_id as inventoryId,
--     i.item_id as itemiId,
-- 	item.item_name as itemName,
--     i.quantity as quantity,
--     i.warehouse_id as warehouseId,
--     w.warehouse_name as warehouseName
-- from inventory as i
-- left join items item on i.item_id = item.item_id
-- left join warehouses w on i.warehouse_id = w.warehouse_id
























