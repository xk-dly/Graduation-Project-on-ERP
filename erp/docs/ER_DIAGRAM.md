# erp_v2 ER 图（Mermaid）

> 65 张表 + 4 个统计视图。Mermaid 语法可在 GitHub、VS Code（Mermaid 插件）或支持 Mermaid 的浏览器中直接查看。
> 图中只列主键、`record_id`、关键业务字段和外键；完整字段见 `erp/src/main/resources/sql/erp_v2/` 下的建表脚本。
> 生成日期：2026-12-13

## 模块总览

| 模块 | 表数 | 表 |
|------|------|----|
| 系统管理 | 11 | `sys_dept`、`sys_user`、`sys_role`、`sys_permission`、`sys_user_role`、`sys_role_permission`、`sys_user_permission`、`sys_role_dept`、`sys_user_dept_scope`、`sys_user_token`、`sys_operation_log` |
| 基础数据 | 11 | `item_categories`、`coding_rules`、`items`、`work_centers`、`process`、`bom`、`bom_item`、`process_route`、`suppliers`、`warehouses`、`warehouse_locations` |
| 员工与排班 | 9 | `positions`、`employees`、`shifts`、`teams`、`team_members`、`schedule_plans`、`schedule_details`、`employee_attendance`、`salary` |
| 采购 | 8 | `purchase_requisitions`、`purchase_requisition_items`、`purchase_orders`、`po_items`、`purchase_order_changes`、`goods_receipts`、`goods_receipt_items`、`supplier_prices` |
| 库存 | 8 | `inventory`、`stock_movements`、`inbound_orders`、`inbound_order_items`、`outbound_orders`、`outbound_order_items`、`inventory_counts`、`inventory_count_items` |
| 销售附加 | 3 | `customers`、`sales_orders`、`so_items` |
| 生产 | 5 | `production_equipment`、`work_orders`、`work_order_materials`、`production_reports`、`work_order_completions` |
| 成本财务 | 9 | `cost_rates`、`manufacturing_overheads`、`inventory_cost`、`receivables`、`payables`、`payment_records`、`sales_order_costs`、`work_order_costs`、`financial_transactions` |
| 批量导入 | 1 | `import_batches` |
| **合计** | **65** | |

---

## 1. 系统管理

```mermaid
erDiagram
    sys_dept ||--o{ sys_dept : parent
    sys_dept ||--o{ sys_user : has
    sys_user ||--o{ sys_user_role : has
    sys_role ||--o{ sys_user_role : assigned
    sys_role ||--o{ sys_role_permission : template
    sys_permission ||--o{ sys_role_permission : granted
    sys_user ||--o{ sys_user_permission : override
    sys_permission ||--o{ sys_user_permission : grants
    sys_role ||--o{ sys_role_dept : scope
    sys_dept ||--o{ sys_role_dept : scope
    sys_user ||--o{ sys_user_dept_scope : scope
    sys_dept ||--o{ sys_user_dept_scope : scope
    sys_user ||--o{ sys_user_token : tokens
    sys_user ||--o{ sys_operation_log : logs
    employees ||--o{ sys_dept : leads
    employees ||--o{ sys_user : owns

    sys_dept {
        bigint id PK
        char record_id UK
        bigint parent_id FK
        varchar dept_code UK
        varchar dept_name
        bigint leader_id FK
        tinyint status
    }
    sys_user {
        bigint id PK
        char record_id UK
        varchar username UK
        varchar password_hash
        bigint employee_id FK
        bigint dept_id FK
        tinyint status
        tinyint data_scope_override
    }
    sys_role {
        bigint id PK
        char record_id UK
        varchar role_code UK
        varchar role_name
        int role_level
        tinyint data_scope
    }
    sys_permission {
        bigint id PK
        char record_id UK
        bigint parent_id FK
        varchar permission_code UK
        tinyint permission_type
        varchar path
        varchar api_path
    }
    sys_user_role {
        bigint user_id PK
        bigint role_id PK
        tinyint source_type
    }
    sys_role_permission {
        bigint role_id PK
        bigint permission_id PK
    }
    sys_user_permission {
        bigint user_id PK
        bigint permission_id PK
        tinyint effect
        bigint source_role_id
    }
    sys_role_dept {
        bigint role_id PK
        bigint dept_id PK
    }
    sys_user_dept_scope {
        bigint user_id PK
        bigint dept_id PK
    }
    sys_user_token {
        bigint id PK
        char token_id UK
        bigint user_id FK
        tinyint token_type
        datetime expires_at
        datetime revoked_at
    }
    sys_operation_log {
        bigint id PK
        tinyint log_type
        bigint user_id
        varchar module
        varchar action
        tinyint target_type
        bigint target_id
    }
    employees {
        bigint id PK
        varchar name
    }
```

---

## 2. 基础数据

```mermaid
erDiagram
    item_categories ||--o{ item_categories : parent
    item_categories ||--o{ items : classifies
    items ||--o{ bom : parent
    bom ||--o{ bom_item : contains
    items ||--o{ bom_item : child
    process ||--o{ bom_item : process
    work_centers ||--o{ process : default
    items ||--o{ process_route : product
    bom ||--o{ process_route : route
    process ||--o{ process_route : step
    work_centers ||--o{ process_route : center
    warehouses ||--o{ warehouse_locations : has
    sys_dept ||--o{ work_centers : owns
    employees ||--o{ warehouses : manages

    item_categories {
        bigint id PK
        char record_id UK
        bigint parent_id FK
        varchar category_code UK
        varchar category_name
    }
    coding_rules {
        bigint id PK
        char record_id UK
        varchar rule_code UK
        varchar target_type
        varchar prefix
    }
    items {
        bigint id PK
        char record_id UK
        varchar item_code UK
        varchar item_name
        bigint category_id FK
        tinyint item_type
        decimal safety_stock
        decimal cost_price
    }
    work_centers {
        bigint id PK
        char record_id UK
        varchar center_code UK
        varchar center_name
        bigint dept_id FK
        decimal capacity_per_day
        decimal machine_hour_rate
    }
    process {
        bigint id PK
        char record_id UK
        varchar process_code UK
        varchar process_name
        decimal standard_hours
        bigint work_center_id FK
    }
    bom {
        bigint id PK
        char record_id UK
        varchar bom_code UK
        bigint parent_item_id FK
        varchar version
        decimal output_qty
        tinyint status
    }
    bom_item {
        bigint id PK
        char record_id UK
        bigint bom_id FK
        bigint child_item_id FK
        decimal quantity
        decimal loss_rate
        bigint process_id FK
    }
    process_route {
        bigint id PK
        char record_id UK
        bigint item_id FK
        bigint bom_id FK
        bigint process_id FK
        int sequence_no
        bigint work_center_id FK
    }
    suppliers {
        bigint id PK
        char record_id UK
        varchar supplier_code UK
        varchar supplier_name
    }
    warehouses {
        bigint id PK
        char record_id UK
        varchar warehouse_code UK
        varchar warehouse_name
        bigint manager_id FK
    }
    warehouse_locations {
        bigint id PK
        char record_id UK
        bigint warehouse_id FK
        varchar location_code
        varchar location_name
    }
    sys_dept {
        bigint id PK
        varchar dept_name
    }
    employees {
        bigint id PK
        varchar name
    }
```

---

## 3. 员工与排班

```mermaid
erDiagram
    sys_dept ||--o{ positions : has
    sys_dept ||--o{ employees : has
    positions ||--o{ employees : primary
    sys_dept ||--o{ teams : has
    employees ||--o{ teams : leads
    teams ||--o{ team_members : has
    employees ||--o{ team_members : joins
    schedule_plans ||--o{ schedule_details : contains
    employees ||--o{ schedule_details : assigned
    shifts ||--o{ schedule_details : shift
    work_orders ||--o{ schedule_details : produces
    employees ||--o{ employee_attendance : attends
    schedule_details ||--o{ employee_attendance : follows
    employees ||--o{ salary : earns

    positions {
        bigint id PK
        char record_id UK
        varchar position_code UK
        varchar position_name
        varchar position_level
        decimal base_hour_rate
        bigint dept_id FK
    }
    employees {
        bigint id PK
        char record_id UK
        varchar employee_no UK
        varchar name
        bigint dept_id FK
        bigint position_id FK
        tinyint status
    }
    shifts {
        bigint id PK
        char record_id UK
        varchar shift_code UK
        time start_time
        time end_time
    }
    teams {
        bigint id PK
        char record_id UK
        varchar team_code UK
        bigint dept_id FK
        bigint leader_id FK
    }
    team_members {
        bigint team_id PK
        bigint employee_id PK
        date join_date
    }
    schedule_plans {
        bigint id PK
        char record_id UK
        varchar plan_code UK
        date start_date
        date end_date
        tinyint status
    }
    schedule_details {
        bigint id PK
        char record_id UK
        bigint plan_id FK
        bigint employee_id FK
        bigint shift_id FK
        bigint work_order_id FK
        date schedule_date
    }
    employee_attendance {
        bigint id PK
        char record_id UK
        bigint employee_id FK
        bigint schedule_id FK
        date work_date
        decimal actual_hours
        decimal overtime_hours
        tinyint status
    }
    salary {
        bigint id PK
        char record_id UK
        bigint employee_id FK
        date salary_month
        decimal actual_amount
    }
    sys_dept {
        bigint id PK
        varchar dept_name
    }
    work_orders {
        bigint id PK
        varchar order_no
    }
```

---

## 4. 采购

```mermaid
erDiagram
    purchase_requisitions ||--o{ purchase_requisition_items : contains
    items ||--o{ purchase_requisition_items : requested
    purchase_requisitions ||--o{ purchase_orders : becomes
    suppliers ||--o{ purchase_orders : supplies
    purchase_orders ||--o{ po_items : contains
    items ||--o{ po_items : ordered
    purchase_orders ||--o{ purchase_order_changes : changes
    purchase_orders ||--o{ goods_receipts : receives
    warehouses ||--o{ goods_receipts : stores
    goods_receipts ||--o{ goods_receipt_items : contains
    po_items ||--o{ goods_receipt_items : checks
    items ||--o{ goods_receipt_items : received
    suppliers ||--o{ supplier_prices : quotes
    items ||--o{ supplier_prices : priced
    employees ||--o{ purchase_requisitions : applies
    employees ||--o{ purchase_orders : operates
    employees ||--o{ goods_receipts : inspects
    sys_dept ||--o{ purchase_requisitions : owns
    sys_dept ||--o{ purchase_orders : owns
    sys_dept ||--o{ goods_receipts : owns

    purchase_requisitions {
        bigint id PK
        char record_id UK
        varchar requisition_no UK
        bigint dept_id FK
        bigint applicant_id FK
        tinyint status
    }
    purchase_requisition_items {
        bigint id PK
        char record_id UK
        bigint requisition_id FK
        bigint item_id FK
        decimal quantity
    }
    purchase_orders {
        bigint id PK
        char record_id UK
        varchar order_no UK
        bigint supplier_id FK
        bigint requisition_id FK
        tinyint status
        decimal total_amount
    }
    po_items {
        bigint id PK
        char record_id UK
        bigint order_id FK
        bigint item_id FK
        decimal quantity
        decimal unit_price
        decimal received_quantity
    }
    purchase_order_changes {
        bigint id PK
        char record_id UK
        bigint order_id FK
        varchar change_no UK
        tinyint change_type
        tinyint status
    }
    goods_receipts {
        bigint id PK
        char record_id UK
        varchar receipt_no UK
        bigint order_id FK
        bigint warehouse_id FK
        tinyint status
    }
    goods_receipt_items {
        bigint id PK
        char record_id UK
        bigint receipt_id FK
        bigint po_item_id FK
        bigint item_id FK
        decimal received_qty
        decimal qualified_qty
        decimal rejected_qty
    }
    supplier_prices {
        bigint id PK
        char record_id UK
        bigint supplier_id FK
        bigint item_id FK
        decimal price
        date effective_date
    }
    items {
        bigint id PK
        varchar item_code
        varchar item_name
    }
    suppliers {
        bigint id PK
        varchar supplier_code
        varchar supplier_name
    }
    warehouses {
        bigint id PK
        varchar warehouse_name
    }
    employees {
        bigint id PK
        varchar name
    }
    sys_dept {
        bigint id PK
        varchar dept_name
    }
```

---

## 5. 库存

```mermaid
erDiagram
    items ||--o{ inventory : stocked
    warehouses ||--o{ inventory : holds
    warehouse_locations ||--o{ inventory : located
    items ||--o{ stock_movements : moves
    warehouses ||--o{ stock_movements : moves
    warehouse_locations ||--o{ stock_movements : moves
    warehouses ||--o{ inbound_orders : receives
    inbound_orders ||--o{ inbound_order_items : contains
    items ||--o{ inbound_order_items : inbound
    warehouse_locations ||--o{ inbound_order_items : located
    warehouses ||--o{ outbound_orders : issues
    outbound_orders ||--o{ outbound_order_items : contains
    items ||--o{ outbound_order_items : outbound
    warehouse_locations ||--o{ outbound_order_items : located
    warehouses ||--o{ inventory_counts : counts
    inventory_counts ||--o{ inventory_count_items : contains
    items ||--o{ inventory_count_items : counts
    warehouse_locations ||--o{ inventory_count_items : located
    employees ||--o{ inbound_orders : operates
    employees ||--o{ outbound_orders : operates
    employees ||--o{ inventory_counts : operates
    sys_dept ||--o{ inbound_orders : owns
    sys_dept ||--o{ outbound_orders : owns
    sys_dept ||--o{ inventory_counts : owns

    inventory {
        bigint id PK
        char record_id UK
        bigint item_id FK
        bigint warehouse_id FK
        bigint location_id FK
        varchar batch_no
        decimal quantity
        decimal reserved_quantity
        decimal available_quantity
    }
    stock_movements {
        bigint id PK
        bigint item_id FK
        bigint warehouse_id FK
        bigint location_id FK
        tinyint movement_type
        decimal quantity
        decimal before_quantity
        decimal after_quantity
        varchar reference_no
    }
    inbound_orders {
        bigint id PK
        char record_id UK
        varchar inbound_no UK
        tinyint inbound_type
        bigint warehouse_id FK
        tinyint status
    }
    inbound_order_items {
        bigint id PK
        char record_id UK
        bigint inbound_id FK
        bigint item_id FK
        bigint location_id FK
        decimal quantity
        decimal unit_cost
    }
    outbound_orders {
        bigint id PK
        char record_id UK
        varchar outbound_no UK
        tinyint outbound_type
        bigint warehouse_id FK
        tinyint status
    }
    outbound_order_items {
        bigint id PK
        char record_id UK
        bigint outbound_id FK
        bigint item_id FK
        bigint location_id FK
        decimal quantity
        decimal unit_cost
    }
    inventory_counts {
        bigint id PK
        char record_id UK
        varchar count_no UK
        bigint warehouse_id FK
        tinyint status
    }
    inventory_count_items {
        bigint id PK
        char record_id UK
        bigint count_id FK
        bigint item_id FK
        bigint location_id FK
        decimal book_quantity
        decimal actual_quantity
        decimal diff_quantity
    }
    items {
        bigint id PK
        varchar item_code
    }
    warehouses {
        bigint id PK
        varchar warehouse_name
    }
    warehouse_locations {
        bigint id PK
        varchar location_code
    }
    employees {
        bigint id PK
        varchar name
    }
    sys_dept {
        bigint id PK
        varchar dept_name
    }
```

---

## 6. 销售附加模块

```mermaid
erDiagram
    customers ||--o{ sales_orders : places
    sales_orders ||--o{ so_items : contains
    items ||--o{ so_items : sold
    employees ||--o{ sales_orders : handles
    sys_dept ||--o{ sales_orders : owns

    customers {
        bigint id PK
        char record_id UK
        varchar customer_code UK
        varchar customer_name
        decimal credit_limit
    }
    sales_orders {
        bigint id PK
        char record_id UK
        varchar order_no UK
        bigint customer_id FK
        bigint dept_id FK
        bigint operator_id FK
        tinyint status
        decimal total_amount
    }
    so_items {
        bigint id PK
        char record_id UK
        bigint order_id FK
        bigint item_id FK
        decimal quantity
        decimal unit_price
        decimal amount
        decimal shipped_quantity
    }
    items {
        bigint id PK
        varchar item_code
    }
    employees {
        bigint id PK
        varchar name
    }
    sys_dept {
        bigint id PK
        varchar dept_name
    }
```

---

## 7. 生产

```mermaid
erDiagram
    items ||--o{ work_orders : produces
    bom ||--o{ work_orders : uses
    sales_orders ||--o{ work_orders : sources
    work_orders ||--o{ work_order_materials : requires
    items ||--o{ work_order_materials : material
    work_orders ||--o{ production_reports : reports
    process ||--o{ production_reports : step
    employees ||--o{ production_reports : reports
    production_equipment ||--o{ production_reports : uses
    work_orders ||--o{ work_order_completions : completes
    items ||--o{ work_order_completions : product
    warehouses ||--o{ work_order_completions : stores
    warehouse_locations ||--o{ work_order_completions : located
    inbound_orders ||--o{ work_order_completions : inbound
    work_centers ||--o{ production_equipment : owns
    employees ||--o{ work_orders : operates
    sys_dept ||--o{ work_orders : owns

    work_orders {
        bigint id PK
        char record_id UK
        varchar order_no UK
        bigint product_id FK
        bigint bom_id FK
        bigint sales_order_id FK
        decimal quantity
        tinyint status
    }
    work_order_materials {
        bigint id PK
        char record_id UK
        bigint work_order_id FK
        bigint item_id FK
        decimal required_quantity
        decimal issued_quantity
        decimal consumed_quantity
    }
    production_reports {
        bigint id PK
        char record_id UK
        varchar report_no UK
        bigint work_order_id FK
        bigint process_id FK
        bigint employee_id FK
        bigint equipment_id FK
        decimal good_quantity
        decimal bad_quantity
        decimal work_hours
    }
    work_order_completions {
        bigint id PK
        char record_id UK
        varchar completion_no UK
        bigint work_order_id FK
        bigint product_id FK
        bigint warehouse_id FK
        bigint location_id FK
        decimal quantity
        bigint inbound_order_id FK
    }
    production_equipment {
        bigint id PK
        char record_id UK
        varchar equipment_code UK
        varchar equipment_name
        bigint work_center_id FK
        tinyint status
    }
    items {
        bigint id PK
        varchar item_code
    }
    bom {
        bigint id PK
        varchar bom_code
    }
    sales_orders {
        bigint id PK
        varchar order_no
    }
    process {
        bigint id PK
        varchar process_code
    }
    employees {
        bigint id PK
        varchar name
    }
    work_centers {
        bigint id PK
        varchar center_code
    }
    warehouses {
        bigint id PK
        varchar warehouse_name
    }
    warehouse_locations {
        bigint id PK
        varchar location_code
    }
    inbound_orders {
        bigint id PK
        varchar inbound_no
    }
    sys_dept {
        bigint id PK
        varchar dept_name
    }
```

---

## 8. 成本与财务

```mermaid
erDiagram
    sales_orders ||--o{ receivables : billed
    customers ||--o{ receivables : owes
    purchase_orders ||--o{ payables : billed
    suppliers ||--o{ payables : owed
    receivables ||--o{ payment_records : receipt
    payables ||--o{ payment_records : payment
    payment_records ||--o{ financial_transactions : source
    sales_orders ||--o{ sales_order_costs : costed
    work_orders ||--o{ work_order_costs : costed
    items ||--o{ inventory_cost : valued
    warehouses ||--o{ inventory_cost : valued
    employees ||--o{ payment_records : operates
    employees ||--o{ financial_transactions : operates
    sys_dept ||--o{ receivables : owns
    sys_dept ||--o{ payables : owns
    sys_dept ||--o{ financial_transactions : owns

    receivables {
        bigint id PK
        char record_id UK
        varchar receivable_no UK
        bigint sales_order_id FK
        bigint customer_id FK
        decimal amount
        decimal received_amount
        decimal balance_amount
        tinyint status
    }
    payables {
        bigint id PK
        char record_id UK
        varchar payable_no UK
        bigint purchase_order_id FK
        bigint supplier_id FK
        decimal amount
        decimal paid_amount
        decimal balance_amount
        tinyint status
    }
    payment_records {
        bigint id PK
        char record_id UK
        varchar payment_no UK
        tinyint payment_type
        bigint receivable_id FK
        bigint payable_id FK
        decimal amount
        date payment_date
    }
    sales_order_costs {
        bigint id PK
        char record_id UK
        bigint sales_order_id FK
        decimal revenue_amount
        decimal material_cost
        decimal labor_cost
        decimal overhead_cost
        decimal total_cost
        decimal gross_profit
        decimal gross_margin_rate
    }
    work_order_costs {
        bigint id PK
        char record_id UK
        bigint work_order_id FK
        decimal material_cost
        decimal labor_cost
        decimal overhead_cost
        decimal total_cost
        decimal unit_cost
    }
    cost_rates {
        bigint id PK
        char record_id UK
        varchar rate_code UK
        tinyint rate_type
        decimal rate_value
        date effective_date
    }
    manufacturing_overheads {
        bigint id PK
        char record_id UK
        varchar period
        varchar overhead_type
        decimal amount
        tinyint allocation_basis
    }
    inventory_cost {
        bigint id PK
        char record_id UK
        bigint item_id FK
        bigint warehouse_id FK
        decimal quantity
        decimal avg_cost
        decimal total_cost
    }
    financial_transactions {
        bigint id PK
        char record_id UK
        varchar transaction_no UK
        tinyint transaction_type
        varchar category
        decimal amount
        date transaction_date
        bigint payment_record_id FK
    }
    sales_orders {
        bigint id PK
        varchar order_no
    }
    purchase_orders {
        bigint id PK
        varchar order_no
    }
    work_orders {
        bigint id PK
        varchar order_no
    }
    customers {
        bigint id PK
        varchar customer_name
    }
    suppliers {
        bigint id PK
        varchar supplier_name
    }
    items {
        bigint id PK
        varchar item_code
    }
    warehouses {
        bigint id PK
        varchar warehouse_name
    }
    employees {
        bigint id PK
        varchar name
    }
    sys_dept {
        bigint id PK
        varchar dept_name
    }
```

---

## 9. 批量导入

```mermaid
erDiagram
    import_batches {
        bigint id PK
        char record_id UK
        varchar batch_no UK
        varchar module
        varchar file_name
        int total_rows
        int success_rows
        int fail_rows
        tinyint status
        json error_detail
    }
```

---

## 10. 统计视图

| 视图 | 用途 | 主要字段 |
|------|------|----------|
| `v_work_order_progress` | 工单进度 | 工单号、产品、计划数量、完工数量、进度%、良品/废品、工时、状态 |
| `v_production_daily` | 每日生产统计 | 日期、良品、废品、工时、人工成本 |
| `v_inventory_alert` | 库存预警 | 物料、仓库、库位、可用数量、安全库存、预警标记 |
| `v_financial_summary` | 月度经营收支 | 月份、收入、支出、净额 |
