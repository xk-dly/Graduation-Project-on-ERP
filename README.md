# ERP 管理系统（毕业设计）

基于 Spring Boot + MyBatis-Plus + MySQL + Vue 3 + Element Plus 的 ERP 系统，覆盖任务书要求的九大模块，并保留现有销售模块作为附加模块。

> 当前阶段：**阶段 1（数据库设计与初始化）已完成**；系统管理（模块 1-3）后端与前端将在后续阶段实现。
> 本文档按模块分节；未完成模块保留标题、内容留空。

---

## 1. 项目简介与技术栈

| 层 | 技术 |
|----|------|
| 后端 | Java 17、Spring Boot 4、MyBatis-Plus 3.5、MySQL 8 |
| 前端 | Vue 3、Vite、Element Plus、axios、Pinia、Vue Router |
| 数据库 | MySQL 8.0，库名 `erp_v2` |
| 鉴权 | 自研 JWT 双 token（access + refresh）+ 拦截器 + AOP 操作日志 |
| 代码规范 | 严格 MVC：Controller → IService → ServiceImpl → Mapper；必须使用 VO/DTO 层；尽量用 MyBatis-Plus 减少样板代码 |

---

## 2. 环境要求与启动步骤

### 2.1 环境

- JDK 17+
- MySQL 8.0+
- Node.js 22+ / npm 10+
- Maven（可使用 `erp/mvnw.cmd` 或 `erp/mvnw`）

### 2.2 初始化数据库

1. 确认本机 MySQL 已启动；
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
```

3. `application.yaml` 已从 git 取消追踪（写入 `.gitignore`），本地可明文配置；当前 `url` 已指向 `erp_v2`，旧 `erp` 行保留为注释。

### 2.3 启动后端

```bash
cd erp
./mvnw spring-boot:run
```

默认端口：`8084`。

### 2.4 启动前端

```bash
cd erpVue
npm install
npm run dev
```

开发环境 `/api` 代理到 `http://localhost:8084`。

---

## 3. 数据库说明

- 数据库：`erp_v2`
- 规模：**65 张表 + 4 个统计视图**
- 表清单与字段：`erp/src/main/resources/sql/erp_v2/`
- ER 图：`erp/docs/ER_DIAGRAM.md`（Mermaid，可在 GitHub / VS Code 中查看）
- 设计文档：`DB_DESIGN.md`、`TABLE_JUSTIFICATION.md`
- 关键约定：
  - 每张业务表有 `id BIGINT` 自增主键；主数据/单据/明细有 `record_id CHAR(32)`（MD5(名称+创建时间)）；
  - 内部外键用 `id`，对外 API/前端用 `record_id`；
  - 主数据软删除；业务单据用状态作废；
  - 数据权限五级：全部 / 本部门 / 本部门及以下 / 本人 / 自定义；
  - 统一日志表 `sys_operation_log`，`log_type` 区分登录/退出/授权/数据变更/非法访问。

### 3.1 演示账号

| 账号 | 密码 | 角色 |
|------|------|------|
| `admin` | `admin123` | 超级管理员 |
| `sales_li` | `123456` | 普通员工（销售部） |
| `purchase_wang` | `123456` | 普通员工（采购部） |
| `warehouse_zhang` | `123456` | 普通员工（仓储部） |
| `worker_zhao` | `123456` | 普通员工（生产部） |
| `finance_chen` | `123456` | 部门经理（财务部） |
| `hr_liu` | `123456` | 部门经理（人事部） |

> 登录功能在阶段 2 实现后可用。

---

## 4. 系统管理（任务书模块 1）

<!-- 待完成：登录/退出、密码管理、操作日志。完成后在此补充功能、页面路径、API。 -->

---

## 5. 用户与角色管理（任务书模块 2）

<!-- 待完成：用户管理、注册审核、角色管理、角色授予、多角色与权限增量。 -->

---

## 6. 权限管理（任务书模块 3）

<!-- 待完成：权限项维护、动态菜单/路由、数据权限、授权边界、接口鉴权。 -->

---

## 7. 基础数据管理（任务书模块 4）

<!-- 待完成：物料分类、编码规则、物料、BOM、工序、工艺路线、工作中心、供应商、仓库、库位、Excel 导入。 -->

---

## 8. 员工与排班管理（任务书模块 5）

<!-- 待完成：员工、职位、班次、班组、智能排班、出勤与工时。 -->

---

## 9. 采购管理（任务书模块 6）

<!-- 待完成：采购申请与审批、采购订单与变更、到货验收、历史价格。 -->

---

## 10. 库存管理（任务书模块 7）

<!-- 待完成：入库、出库、盘点、库存查询与预警。 -->

---

## 11. 生产管理（任务书模块 8）

<!-- 待完成：生产工单、BOM 展开领料、报工、完工入库、生产统计。 -->

---

## 12. 成本与财务管理（任务书模块 9）

<!-- 待完成：材料成本、人工成本、制造费用、订单成本、库存价值、经营收支与报表。 -->

---

## 13. 销售附加模块

<!-- 待完成：客户管理、销售订单（现有功能逐步适配 erp_v2）。 -->

---

## 14. 账号与权限说明

- 超级管理员：全部权限，`role_level=99`；
- 系统管理员：系统管理模块权限，`role_level=90`；
- 部门经理：本部门数据范围，`role_level=50`；
- 普通员工：本部门业务操作，`role_level=10`；
- 只读用户：只读查询，`role_level=5`；
- 授权边界：只能授予不高于自身层级的角色/权限；违规操作写日志。

---

## 15. 未完成 / 待办

- [x] 阶段 1：数据库 `erp_v2`（65 表 + 4 视图）、演示数据、ER 图、README 骨架
- [ ] 阶段 2：系统管理后端（模块 1+2+3）
- [ ] 阶段 3：系统管理前端
- [ ] 阶段 4：基础数据（模块 4）
- [ ] 阶段 5：员工与排班（模块 5）
- [ ] 阶段 6：采购（模块 6）
- [ ] 阶段 7：库存（模块 7）
- [ ] 阶段 8：生产（模块 8）
- [ ] 阶段 9：成本与财务（模块 9）
- [ ] 阶段 10：销售适配 + 总验收
