-- ============================================================
-- erp_v2 23b 补充：23 脚本在 BOM 外键索引处中断后的剩余部分
-- 仅用于当前已执行过 23 前半段的数据库；新库直接执行修正后的 23
-- ============================================================

USE `erp_v2`;

-- BOM：先补 parent_item_id 普通索引，再删除被外键依赖的旧唯一索引
ALTER TABLE `bom` ADD KEY `idx_bom_parent` (`parent_item_id`);
ALTER TABLE `bom` DROP INDEX `uk_bom_parent_version`;
ALTER TABLE `bom` ADD UNIQUE KEY `uk_bom_active_code` (`active_bom_code`);
ALTER TABLE `bom` ADD UNIQUE KEY `uk_bom_active_parent_version` (`active_parent_item_id`, `active_version`);
ALTER TABLE `bom` ADD KEY `idx_bom_code` (`bom_code`);

-- 工序
ALTER TABLE `process`
    ADD COLUMN `active_process_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `process_code`, NULL)) STORED;
ALTER TABLE `process` DROP INDEX `uk_process_code`;
ALTER TABLE `process` ADD UNIQUE KEY `uk_process_active_code` (`active_process_code`);
ALTER TABLE `process` ADD KEY `idx_process_code` (`process_code`);

-- 工作中心
ALTER TABLE `work_centers`
    ADD COLUMN `active_center_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `center_code`, NULL)) STORED;
ALTER TABLE `work_centers` DROP INDEX `uk_wc_code`;
ALTER TABLE `work_centers` ADD UNIQUE KEY `uk_wc_active_code` (`active_center_code`);
ALTER TABLE `work_centers` ADD KEY `idx_wc_code` (`center_code`);

-- 供应商
ALTER TABLE `suppliers`
    ADD COLUMN `active_supplier_code` VARCHAR(50)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `supplier_code`, NULL)) STORED;
ALTER TABLE `suppliers` DROP INDEX `uk_supplier_code`;
ALTER TABLE `suppliers` ADD UNIQUE KEY `uk_supplier_active_code` (`active_supplier_code`);
ALTER TABLE `suppliers` ADD KEY `idx_supplier_code` (`supplier_code`);

-- 仓库
ALTER TABLE `warehouses`
    ADD COLUMN `active_warehouse_code` VARCHAR(50)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `warehouse_code`, NULL)) STORED;
ALTER TABLE `warehouses` DROP INDEX `uk_wh_code`;
ALTER TABLE `warehouses` ADD UNIQUE KEY `uk_wh_active_code` (`active_warehouse_code`);
ALTER TABLE `warehouses` ADD KEY `idx_wh_code` (`warehouse_code`);

-- 库位
ALTER TABLE `warehouse_locations`
    ADD COLUMN `active_location_code` VARCHAR(32)
        GENERATED ALWAYS AS (IF(`is_deleted` = 0, `location_code`, NULL)) STORED;
ALTER TABLE `warehouse_locations` DROP INDEX `uk_loc_code`;
ALTER TABLE `warehouse_locations` ADD UNIQUE KEY `uk_loc_active_code` (`warehouse_id`, `active_location_code`);
ALTER TABLE `warehouse_locations` ADD KEY `idx_loc_code` (`location_code`);
