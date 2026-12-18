-- ============================================================
-- erp_v2 31 出库部分出库支持
-- outbound_order_items.shipped_quantity
-- outbound_orders.status 新增 4=部分出库
-- ============================================================

USE `erp_v2`;

ALTER TABLE `outbound_order_items`
    ADD COLUMN `shipped_quantity` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '已出库数量' AFTER `quantity`;

UPDATE `outbound_order_items` i
JOIN `outbound_orders` o ON o.`id` = i.`outbound_id`
SET i.`shipped_quantity` = i.`quantity`
WHERE o.`status` = 2;

ALTER TABLE `outbound_orders`
    MODIFY COLUMN `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1待审核 2已完成 3已取消 4部分出库';
