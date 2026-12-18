# ERP 管理系统（毕业设计）

基于 Spring Boot + MyBatis-Plus + MySQL + Vue 3 + Element Plus 的 ERP 管理系统，覆盖任务书要求的九大功能模块，并保留销售模块作为附加模块。

- 后端：Java 17 + Spring Boot 4 + MyBatis-Plus + MySQL 8
- 前端：Vue 3 + Vite + Element Plus + Pinia + Vue Router + axios + ECharts
- 数据库：`erp_v2`（65 张表 + 4 个统计视图）
- 鉴权：自研 JWT 双 Token（access + refresh）+ 拦截器 + AOP 操作日志

## 功能模块

| 模块 | 说明 |
|------|------|
| 系统管理 | 登录/退出、双 Token 无感刷新、用户、角色、权限、部门、数据权限、操作日志 |
| 用户与角色 | 用户注册审核、角色授权、权限增量预览、用户权限微调 |
| 权限管理 | 目录/菜单/按钮/接口四类权限、动态菜单与路由、按钮指令、接口鉴权 |
| 基础数据 | 物料分类、编码规则、物料、BOM 主明细、工序、工艺路线、工作中心、供应商、仓库、库位、Excel 导入 |
| 员工与排班 | 职位、员工、班次、班组/成员、排班计划/明细、智能排班、考勤、工资 |
| 采购管理 | 采购申请与审批、采购订单/变更、到货验收、历史价格与比价 |
| 库存管理 | 库存查询与预警、入库、出库、盘点、库存流水，采购验收联动入库 |
| 生产管理 | 生产工单、BOM 展开领料、报工、完工入库、设备、生产统计 |
| 成本与财务 | 应收/应付/收付款、工单成本、订单成本、库存价值、经营收支、财务报表 |
| 销售管理（附加） | 客户、销售订单、发货登记、预估收益、生成应收 |

## 项目结构

```text
.
├── erp/                         Spring Boot 后端
│   ├── src/main/java/com/sistaaa/erp/
│   │   ├── common/ security/ system/ masterdata/ hr/
│   │   ├── purchase/ inventory/ production/ finance/ sales/ dashboard/
│   │   └── exception/ handler/ utils/
│   ├── src/main/resources/sql/erp_v2/   建库与初始化脚本
│   └── docs/ER_DIAGRAM.md               Mermaid ER 图
├── erpVue/                      Vue 3 前端
│   └── src/{api,components,directives,layout,router,stores,utils,views}
├── Iteration.md                 详细迭代记录（模块功能、API 清单、优化与验收记录）
├── DB_DESIGN.md                 数据库设计
├── TABLE_JUSTIFICATION.md       表清单与必要性说明
└── README.md                    本文件（项目介绍）
```

## 环境要求

- JDK 17+（注意：本机默认 `JAVA_HOME` 可能是 JDK 8，需先切换到 JDK 17）
- MySQL 8.0+
- Node.js 22+ / npm 10+
- Maven（可使用 `erp/mvnw` / `erp/mvnw.cmd`）

## 数据库初始化

1. 启动本机 MySQL；
2. 按顺序执行 `erp/src/main/resources/sql/erp_v2/` 下的脚本：

```text
00_database.sql
01_system.sql
02_masterdata.sql
03_hr.sql
04_purchase.sql
05_inventory.sql
06_sales.sql
07_production.sql
08_finance.sql
09_import.sql
10_views.sql
11_constraints.sql
20_seed_system.sql
21_seed_demo.sql
22_seed_masterdata_permissions.sql
23_active_code_unique.sql
24_seed_hr_permissions.sql
25_active_code_hr.sql
26_seed_purchase_permissions.sql
27_seed_inventory_permissions.sql
28_seed_production_permissions.sql
29_seed_finance_permissions.sql
30_seed_sales_permissions.sql
31_outbound_partial.sql
```

> `23b_active_code_unique_remaining.sql` 仅用于修复历史库，新库无需执行。

3. 后端数据源配置文件 `erp/src/main/resources/application.yaml` 为本地文件（已 `.gitignore`，不纳入版本管理），本地配置数据库账号口令并指向 `erp_v2`。

## 启动项目

### 后端

```bash
cd erp
# 确保使用 JDK 17
./mvnw spring-boot:run
```

默认端口：`8084`。

### 前端

```bash
cd erpVue
npm install
npm run dev
```

默认端口：`5173`（Vite 会自动选择可用端口）。开发环境 `/api` 代理到 `http://localhost:8084`。

## 演示账号

| 账号 | 密码 | 角色 |
|------|------|------|
| `admin` | `admin123` | 超级管理员（全部权限） |
| `sales_li` | `123456` | 普通员工（销售部） |
| `purchase_wang` | `123456` | 普通员工（采购部） |
| `warehouse_zhang` | `123456` | 普通员工（仓储部） |
| `worker_zhao` | `123456` | 普通员工（生产部） |
| `finance_chen` | `123456` | 部门经理（财务部） |
| `hr_liu` | `123456` | 部门经理（人事部） |

## 文档

- [Iteration.md](Iteration.md)：详细迭代记录 —— 各阶段功能说明、操作路径、API 清单、测试与优化记录。
- [DB_DESIGN.md](DB_DESIGN.md)：`erp_v2` 数据库设计（表、字段、索引、数据权限、Token 设计）。
- [TABLE_JUSTIFICATION.md](TABLE_JUSTIFICATION.md)：原始表清单逐表必要性说明与精简方案。
- [erp/docs/ER_DIAGRAM.md](erp/docs/ER_DIAGRAM.md)：Mermaid ER 图（九大模块）。
