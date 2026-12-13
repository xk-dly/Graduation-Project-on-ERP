# ERP 毕业设计项目 · Claude 工作笔记

> 本文件是 Claude 在本任务中的工作笔记：记录读过的文件、理解、现状、缺口、待确认问题与执行进度。
> 每完成一步都会同步更新本文件。**本轮（第 1 轮）只做调研和提问，不修改任何代码文件。**

- 任务来源：`C:\Project\springboot\taskList.txt`（毕业设计要求，9 大功能模块）
- 核心文档：本笔记｜[HANDOFF.md](HANDOFF.md)（跨上下文续接说明）｜[DB_DESIGN.md](DB_DESIGN.md)（数据库设计）｜[TABLE_JUSTIFICATION.md](TABLE_JUSTIFICATION.md)（逐表必要性）｜[PLAN.md](PLAN.md)（完整实施方案）
- **当前状态：阶段 1-6 已完成并验收（阶段 5 验收时发现列表筛选未生效，用户决定暂不修筛选，先做完全部基础功能）；阶段 7 库存管理进行中。下一轮先读 [HANDOFF.md](HANDOFF.md)。**
- 工作目录（本会话所在的 git worktree）：`C:\Project\springboot\.claude\worktrees\db-schema-requirements-4d09f7`
- 当前分支：`claude/db-schema-requirements-4d09f7`
- 记录日期：2026-12-13

---

## 1. 项目组成

| 目录 | 内容 | 用途 |
|------|------|------|
| `erp/` | Spring Boot 后端（Java 17） | 提供 `/api/**` REST 接口，MyBatis-Plus 访问 MySQL |
| `erpVue/` | Vue3 前端（Vite） | Element Plus + axios，开发时把 `/api` 代理到 `localhost:8084` |
| `design-system/` | 设计规范 | `erp-sales-orders/MASTER.md`，主要约束销售订单页面的视觉风格 |
| `taskList.txt` | 毕业设计任务书 | 9 大模块的功能验收标准（主路径下，不在 worktree 内） |

### 技术栈（实际版本）

- 后端：Spring Boot **4.0.5**、Java 17、MyBatis-Plus **3.5.16**（`mybatis-plus-spring-boot4-starter`）、MySQL 8、Lombok；**没有** Spring Security / JWT / 参数校验 / Swagger 依赖。
- 前端：Vue **3.5**、Vite **8**、Vue Router **5**、Pinia 3、Element Plus **2.13**、axios 1.15、echarts 6、xlsx。
- 数据库连接：`erp` 库，`localhost:3306`，账号 `root/****`（口令已脱敏；实际值见本机 `application.yaml`）。
- 后端端口 `8084`；前端通过 `vite.config.js` 的 proxy 转发 `/api`。

---

## 2. 已读文件清单（按读取顺序）

### 2.1 任务与配置

| 文件 | 用途 / 结论 |
|------|-------------|
| `C:\Project\springboot\taskList.txt` | 毕业设计要求全文，9 大模块：系统管理、用户与角色、权限管理、基础数据、员工与排班、采购、库存、生产、成本与财务。 |
| `erp/pom.xml` | Spring Boot 4.0.5 + MyBatis-Plus 3.5.16；无安全框架、无校验框架；含代码生成器依赖。 |
| `erp/src/main/resources/application.yaml` | 端口 8084；**已从 git 取消追踪**（`.gitignore`）；本地配置已指向 `erp_v2`（旧 `erp` 行注释保留）；MyBatis 下划线转驼峰、SQL 控制台打印。 |
| `erp/src/main/resources/sql/Create.sql` | **当前在建库脚本**，26 张表（见第 3 节）。 |
| `erp/src/main/resources/sql/Create_erp.sql` | 另一版**全部注释掉的旧草案**，字段名/命名体系与 Create.sql 完全不同，易混淆。 |
| `erp/src/main/resources/sql/data.sql` | 演示数据；用户密码明文 `123456`；`permission` 表实际写入的是 `role:admin` 等角色代码。 |
| `erp/src/main/resources/sql/test.sql` | 手工联调 SQL，包含 BOM 五表联查、销售订单五表联查等。 |

### 2.2 后端代码

| 文件/目录 | 用途 / 结论 |
|-----------|-------------|
| `com/sistaaa/erp/ErpApplication.java` | 启动类。 |
| `controller/*Controller.java`（25 个） | 基本是 MyBatis-Plus 生成的标准 CRUD：`/get`、`/add`、`/update`、`/delete/{id}`。**没有业务逻辑、没有分页、没有鉴权**。 |
| `UsersController.java` | **空控制器**（只有 `@RequestMapping("/api/user")` 和一个未使用的 service 字段），没有 `/get` 等接口；但前端 `api/user.ts` 正在调用 `/user/get`。 |
| `HomeController.java` | 空控制器。 |
| `entity/*.java`（26 个） | 与 Create.sql 表一一对应；部分命名不规范（如 `Bom.updated_at` 字段是下划线命名）。 |
| `service/impl/*.java`（26 个） | 基本只有 `findAll/add/update/delete` 的简单转发，无事务、无业务校验。 |
| `mapper/*.java` + `resources/mapper/*.xml` | 25 个 Mapper；部分复杂查询（BOM、销售订单）写在 XML 中。 |
| `utils/Result.java` | 统一返回 `{code,msg,data}`，成功 code=200。 |
| `handler/GlobalExceptionHandler.java` | 全局异常转 `Result.fail`；没有日志记录。 |
| `utils/MyBatisPlusGenerator.java` | MyBatis-Plus 代码生成器。 |
| `dto/`、`vo/` | 少量 DTO/VO（销售、用户、BOM、订单明细）。 |
| `entity/BomMaterial.java`、`vo/BomVO.java`、`vo/itemPE.java` | BOM 展示用 VO/临时实体。 |

### 2.2.1 环境实测与补充发现（2026-12-13）

| 项目 | 实测结果 |
|------|----------|
| MySQL | 本机 `MySQL 8.0.42` 可用，`root/****` 可连接；**`erp` 库存在且已有演示数据**（26 张表，users=4、items=18、sales_orders=6 等；warehouses/po_items/order_costs 等为空表） |
| 其它库 | 另有 `sistaaa_erp` 库（sys_user/sys_role/sys_permission 等 10 张表），是另一套简单 RBAC 结构，与当前 `erp` 库不同，可能是旧版本/参考资料 |
| Java | 本机 Java **22.0.2**（项目 target 17，可编译） |
| Maven | `mvn` 未加入 PATH，但项目自带 `erp/mvnw`、`mvnw.cmd`，可用 wrapper |
| Node | `v22.16.0`、`npm 10.9.2`；`erpVue/node_modules` **尚未安装** |
| 已有设计文档 | `erp/ERP系统ER图.drawio` + `erp/ERP系统ER图.png`，图中标注了“触发器：自动创建生产请求 / 记录生产消耗 / 自动填库存”等设想，但 SQL 中尚未实现触发器 |

### 2.3 前端代码

| 文件/目录 | 用途 / 结论 |
|-----------|-------------|
| `vite.config.js` | 开发代理 `/api` → `http://localhost:8084`。 |
| `src/main.js` / `App.vue` | 仅挂载 Pinia、Router、Element Plus；**无登录态初始化**。 |
| `src/router/index.js` | 静态路由，**无登录页、无路由守卫、无按权限动态路由**。 |
| `src/layout/Layout.vue` | 侧边栏菜单**硬编码**，没有按权限过滤；底部写死“管理员”。 |
| `src/utils/request.ts`、`request.js` | axios 封装；token 请求拦截器被注释掉；响应统一解包 `{code,data,msg}`。存在 `.js` / `.ts` 两份重复文件。 |
| `src/api/*.ts`（25 个）+ `api/index.ts` | 与后端表一一对应的 CRUD API。 |
| `src/views/User.vue` | 用户管理页；调用不存在的 `/user/get`；新增/保存是 `// 模拟保存`。 |
| `src/views/system/permissions.vue` | 只做 `permission` 表的普通 CRUD，没有角色/授权/权限树。 |
| `src/views/**`（约 25 个业务页） | 多数只有 20–100 行，属于**占位/展示页**；`product/bom.vue`(1057 行)、`sales/sales.vue`(1261 行) 是仅有的两个完整页面。 |
| `src/components/*` | AppTable / AppHeader / FormDialog / EmptyState 等通用组件。 |
| `design-system/erp-sales-orders/MASTER.md` | 销售订单页设计规范（颜色、字体、间距等），与数据库改造无直接关系。 |

---

## 3. 当前数据库结构（Create.sql，26 张表）

| 模块 | 表 | 说明 |
|------|----|------|
| 用户/权限 | `users`、`permission`、`employees`、`positions`、`user_log` | `permission` 实际是“角色”表；无角色-用户、角色-权限关联 |
| 人事 | `employee_attendance`、`salary` | 只有打卡与工资单，无班次/班组/排班 |
| 物料/库存 | `items`、`warehouses`、`inventory`、`stock_movements` | 无库位、安全库存、批次、盘点；`inventory_cost` 被注释 |
| 采购 | `suppliers`、`purchase_orders`、`po_items` | 无采购申请/审批、到货验收、历史价格表 |
| 销售 | `customers`、`sales_orders`、`so_items` | 相对完整 |
| 生产 | `work_orders`、`wo_items`、`production_equipment`、`bom`、`production_log`、`production_reports` | BOM 的 `pe_id` 外键指向“设备表”，把设备当工艺/工序；无工序、工艺路线、工时定额 |
| 财务 | `receivables`、`payables`、`order_costs` | 无收支流水、成本分摊、库存价值；`order_costs.order_id` 外键固定指向销售订单，却允许 `order_type=采购`（设计矛盾） |

### 已发现的数据库问题（初版清单）

1. **权限体系缺失/错位**：没有 `role`、`user_role`、`role_permission`、菜单/按钮权限树、部门表；`permission` 表存的是角色代码；没有数据权限范围字段；没有“可授予权限不高于自身”的层级字段；授权记录缺失。
2. **用户体系不完整**：密码明文；无注册/审核状态；无密码重置标记；无部门归属（员工表用字符串 `department`）；无登录/退出/改密接口。
3. **BOM/工艺语义错误**：`bom.pe_id → production_equipment.equipment_id`，设备表被当作工艺表；缺少工序表、工艺路线表、工时定额/产能参数表。
4. **库存能力不足**：无库位、安全库存/预警、批次、盘点单及盘点明细；`inventory.quantity` 是 `INT`，而 BOM 用量/计量单位允许小数（`DECIMAL`）。
5. **采购流程缺失**：无采购申请与审批、到货登记/验收单；无按“物料+供应商”记录历次价格的历史价格表（任务书明确要求）。
6. **生产流程缺失**：工单未关联销售订单；无工序级报工/良品废品/实际工时归集（`production_log` 只是员工生产记录）；无领料出库单、完工入库单；无工单进度/产量统计视图或表。
7. **成本财务缺失/矛盾**：`order_costs` 同时承载销售/采购但外键只指向销售订单；缺材料均价/价格历史、人工工时单价、制造费用分摊、库存价值、收支流水。
8. **人事排班缺失**：无班次、班组、排班表（含冲突校验所需的约束）；考勤无请假/加班/实际工时；薪资结构不足以支撑“按工时单价核算人工成本”。
9. **通用规范问题**：无软删除/乐观锁；外键 `ON DELETE CASCADE` 对业务流水过于激进；部分表缺 `updated_at`；操作人字段指向 `employees` 而非登录用户；索引（如 `reference_id`）不全；表/字段命名风格不统一；两套建库脚本并存。

---

## 4. 与 taskList 的差距矩阵（初判）

| 任务书模块 | 现有实现 | 差距 |
|-----------|----------|------|
| 1 系统管理（登录/退出/改密/重置/操作日志） | 仅 `users`、`user_log` 表 | 无登录、无权限拦截、无改密/重置、日志未真正记录 |
| 2 用户与角色（增删改查、注册审核、启停用、部门、角色模板、多角色、权限增量） | 仅用户基础 CRUD 表 | 角色、用户角色、部门、审核、授权模板/增量全部缺失 |
| 3 权限管理（菜单/按钮、动态路由、数据权限、授权边界、接口鉴权） | 单张 `permission` | 基本全部缺失 |
| 4 基础数据（物料分类/编码、BOM/工艺路线、供应商/仓库库位、工序/工时定额、Excel 导入） | 物料/BOM/供应商/仓库基础表 | 分类、编码规则、工序/工时、库位、Excel 导入缺失；BOM 工艺字段错误 |
| 5 员工与排班（员工/职位、班次班组、智能排班、出勤工时） | 员工、任职、打卡、工资 | 职位薪级/工作范围、班次、班组、排班、实际工时均缺失 |
| 6 采购（申请审批、订单、到货入库、历史价格） | 采购订单+明细 | 申请审批、到货验收、历史价格缺失 |
| 7 库存（入库、出库、盘点、查询预警） | 库存+流水 | 盘点、预警、安全库存、库位缺失；出入库单据缺失 |
| 8 生产（工单、BOM 展开领料、报工、完工入库、统计） | 工单+明细+设备+生产记录 | 工序报工、领料/完工单据、统计缺失 |
| 9 成本财务（材料/人工/制造费用、单位/订单成本、库存价值与毛利、收支流水报表） | 应收/应付/订单成本 | 大部分缺失，且现有 `order_costs` 设计矛盾 |

---

## 5. 本轮进度

- [x] 读取 taskList.txt
- [x] 梳理前后端目录与依赖
- [x] 阅读建库/数据脚本
- [x] 抽样阅读后端 Controller/Service/Entity/Mapper
- [x] 抽样阅读前端路由、请求封装、代表性页面
- [x] 形成数据库问题与需求差距初判
- [x] 第 1 轮 grilling（交付范围 / 数据库策略 / 旧代码处理 / 验收 / 文档 / 节奏）——用户已答复，见第 6 节
- [x] 第 2 轮 grilling（系统管理边界 / 数据库设计范围 / 鉴权方式 / 数据策略 / 建表规范 / 触发器）——用户已答复，见第 6 节
- [x] 编写 `erp_v2` 数据库设计方案草案 v0.1：见 [DB_DESIGN.md](DB_DESIGN.md)（待用户审核；尚未执行 SQL）
- [x] 第 3 轮 Q13-Q20 全部确认（Q13=A；Q14=B；Q15=A；Q16=A；Q17=A；Q18=双 token；Q19=65 张；Q20=A）
- [x] 编写《表清单必要性说明》并给出精简方案：见 [TABLE_JUSTIFICATION.md](TABLE_JUSTIFICATION.md)
- [x] 更新 `DB_DESIGN.md` v1.0（65 张、Q13 A、双 token、统一日志、注册审核合并）
- [x] 编写完整方案文档 [PLAN.md](PLAN.md)（已按 Q21-Q24 补充约定更新）
- [x] 复述最终执行流程，用户已确认（仅要求：新建 Mermaid ER 图、尽量用 MyBatis-Plus、不截图、必须用 VO/DTO）
- [x] 阶段 1：`erp_v2` 建库 + 65 表 + 4 视图 + 系统演示数据 + `erp/docs/ER_DIAGRAM.md` + README 骨架（2026-12-13 完成）
- [x] 阶段 2：系统管理后端（模块 1+2+3）已完成（2026-12-13）
- [x] 阶段 3：系统管理前端（登录页、动态菜单/路由、用户/角色/权限/部门/日志页面、按钮权限）已完成（2026-12-13）
- [x] 阶段 4：基础数据（物料分类、物料、BOM、工序、工艺路线、工作中心、供应商、仓库、库位、编码规则、Excel 导入）已完成（2026-12-13）
- [x] 阶段 5：员工与排班（员工、职位、班次、班组、排班、考勤、工资、智能排班）已完成（2026-12-13）
- [ ] 阶段 6-9：采购 → 库存 → 生产 → 成本财务
- [ ] 阶段 10：销售适配 + 总验收

**本轮约束：不修改任何代码文件，只创建/更新本笔记。**

---

## 6. 用户已确认的需求决策（第 1 轮，2026-12-13）

| 编号 | 决策 | 用户选择 |
|------|------|----------|
| Q1 | 最终交付范围 | **D**：先做“数据库 + 系统管理”，其余模块视时间再定（不追求一次做完九大模块） |
| Q2 | 数据库改造策略 | **C**：新建 `erp_v2` 库并行，逐步迁移，不直接覆盖旧 `erp` 库 |
| Q3 | 旧表与旧代码处理 | **A**：允许删除无用表、重命名字段、合并/替换表，并同步修改后端与前端 |
| Q4 | 验收环境 | **A**：需要在本机实际建库、启动后端和前端、逐模块联调 |
| Q5 | 文档交付物 | **A（简化）**：只做 `README.md`；每个模块都要有介绍；未完成的模块留空 |
| Q6 | 推进节奏 | **先 C 再 A**：先出完整方案文档并确认，再按阶段实施、每阶段停下确认 |

**由此确定的当前工作方式：**

1. 先把“完整方案文档”写清楚（含数据库目标模型、系统管理范围、阶段计划、README 结构），交用户确认；
2. 确认后再动工，第一阶段为“数据库 + 系统管理”；
3. 每完成一步同步本笔记，并在阶段节点向用户汇报；
4. 最终交付以根目录 `README.md` 为模块说明文档，未完成模块保留章节但内容留空。

**第 2 轮决策（Q7-Q12，2026-12-13）：**

| 编号 | 决策 | 用户选择 |
|------|------|----------|
| Q7 | 系统管理阶段边界 | **B**：模块 1+2+3 全做（登录/密码/日志 + 用户/角色/授权 + 权限项/数据权限/接口鉴权） |
| Q8 | 数据库设计范围 | 倾向 **A**（一次性设计九大模块完整模型），但要求先看到合格的数据库结构再确认 |
| Q9 | 鉴权实现方式 | **B**：自研 JWT + 拦截器 + AOP 操作日志，不引入 Spring Security |
| Q10 | `erp_v2` 数据策略 | **A**：重新生成演示数据；旧 `erp` 库保持不动 |
| Q11 | 数据库规范 | **A**：BIGINT 自增主键 + 审计字段 + 主数据软删除 + 系统表 `sys_*`；另加 `record_id`（MD5(名称+创建时间)）作为业务唯一标识，绝大部分场景绑定它 |
| Q12 | 自动化逻辑位置 | 严格沿用现有 MVC：Service 接口 + impl；自动化优先放 Spring Service 层，只有不方便时才退到 MySQL 触发器 |

**Git 工作方式（用户已授权）：**

- 每完成一个小模块/小进度，使用 `git add` + `git commit` + `git push` 存档；
- 当前分支：`claude/db-schema-requirements-4d09f7`；远程：`origin https://github.com/xk-dly/Graduation-Project-on-ERP.git`；
- 如后续需要回档重做，可在对应提交点回退/重建分支；推送过的提交优先用 `git revert`，未推送的本地提交可用 `git reset`。

**Git 推送认证现状（2026-12-13）：**

- 远程是 HTTPS；`credential.helper=manager`，`git push` 会触发 Git Credential Manager 的 GitHub OAuth（git-ecosystem），用户无法点击 Authorize。
- 本机没有 `gh` CLI、没有 `~/.ssh` 密钥、没有 `GH_TOKEN/GITHUB_TOKEN`。
- 已生成专用 SSH key：`~/.ssh/id_ed25519`（私钥）+ `~/.ssh/id_ed25519.pub`（公钥，ed25519）。
- **待用户在 GitHub → Settings → SSH and GPG keys 添加公钥**；添加后把 remote 切换为 `git@github.com:xk-dly/Graduation-Project-on-ERP.git` 并推送。
- 私钥不外传；公钥可以公开。

**Git 推送成功（2026-12-13）：** 用户已添加 SSH 公钥；`ssh -T git@github.com` 验证通过（Hi xk-dly）；remote 已切换为 SSH；`claude/db-schema-requirements-4d09f7` 分支已推送成功。后续小进度继续 `commit + push`。

---

## 7. 待确认问题（grilling 清单）

1. 任务范围：只做“数据库结构优化 + SQL 脚本”，还是要把 9 大模块的后端接口和前端页面全部补齐到可演示？
2. 数据库改造方式：推倒重建（DROP + CREATE + 重新生成实体）还是增量 ALTER 迁移？旧数据/旧演示数据是否保留？
3. 是否允许删除/重构现有表与字段（前端现有页面可能因此需要同步改）？`Create_erp.sql` 旧草案是否清理？
4. 鉴权方案：是否实现完整登录/JWT（或 Session）/Spring Security？还是只做“能演示”的简化鉴权？
5. 数据权限“按部门/按本人”是否要求真正落地到每个查询，还是先建表 + 关键接口示例？
6. 交付物是否包含：数据库设计说明书、ER 图、数据字典、初始化脚本、演示数据、API 文档？
7. 优先级与里程碑：按模块推进的顺序？本轮确认后先做哪一块？
8. 验收环境：是否需要我在本机实际建库/启动后端/前端验证？MySQL 是否可用、库是否可清空？
9. 命名/规范偏好：主键统一 BIGINT？是否引入软删除、乐观锁、审计字段？金额/数量精度标准？
10. 笔记文件位置：当前会话在 git worktree 中，笔记已放在 worktree 根目录 `NOTES.md`；是否需要同时复制到 `C:\Project\springboot\NOTES.md`？

**第 2 轮（进行中，依赖第 1 轮已确认的 D/C/A/A/A/C）：**

11. 系统管理阶段的边界：只做任务书模块 1（登录/退出/改密/重置/操作日志），还是把模块 1+2+3（用户、角色、权限、数据权限、接口鉴权）一起做完？
12. 数据库设计范围：现在一次性设计好九大模块的完整目标模型（SQL 全量建库、代码分阶段实现），还是只设计系统管理相关表、其余模块以后再加表？
13. 鉴权实现方式：Spring Security + JWT、自研 JWT + 拦截器、还是 Session？
14. `erp_v2` 的数据策略：重新生成演示数据、从 `erp` 迁移旧数据、还是只建空库？
15. 数据库规范：主键类型、审计字段、软删除、表名前缀（系统表 `sys_*`、业务表沿用原名）如何统一？
16. 库存流水/生产统计等自动化：用应用层事务实现，还是用数据库触发器（现有 ER 图曾标注触发器设想）？

**第 3 轮（待第 2 轮答案后展开）：**

17. 数据权限模型：只做“部门 / 本人”两级，还是做“全部 / 本部门 / 本部门及以下 / 本人 / 自定义”多级？
18. 菜单与按钮权限：后端返回菜单树 + 前端动态路由，还是前端静态路由按权限过滤？
19. 销售模块去留：任务书没有“销售管理”章节，但现有客户/销售订单表与应收、生产有关，是否保留为附加模块？
20. 模块开发优先级与时间预算；JWT 过期/刷新、密码策略、操作日志字段等细节。

**第 3 轮决策（Q14-Q20，2026-12-13）：**

| 编号 | 决策 | 用户选择 |
|------|------|----------|
| Q13 | `record_id` 绑定 | **A**：内部外键用自增 `id`，对外 API/前端使用 `record_id` |
| Q14 | 数据权限层级 | **B**：五级模型（全部 / 本部门 / 本部门及以下 / 本人 / 自定义） |
| Q15 | 菜单/按钮权限 | **A**：后端菜单树 + 前端动态路由 + `v-permission` + 接口注解鉴权 |
| Q16 | 销售模块 | **A**：保留为附加模块，暂不优先开发 |
| Q17 | 审批模型 | **A**：每种单据用 `status + audited_by/audited_at/audit_remark` 简单审批 |
| Q18 | 登录安全 | **JWT 双 token 无感认证**，重新做一个简单版：access token 短时 + refresh token 长时 + 刷新轮换 + `sys_user_token` 表；不使用 Redis，前端 axios 401 自动刷新一次 |
| Q19 | 表数量 | **65 张**：保留 `bom_item`、`work_centers`、`purchase_order_changes`、`production_equipment`、销售 3 张；删除 `employee_positions` 等 11 张 |
| Q20 | 阶段一验收 | **A**：清单全部真实可用 |

**本轮设计树已闭合：** Q1-Q20 全部确认。下一步：编写完整方案文档 `PLAN.md`，然后复述执行流程给用户最终确认（仍不写代码）。

**第 4 轮补充约定（2026-12-13，用户审阅方案后追加）：**

| 编号 | 约定 |
|------|------|
| Q21 | **新建 ER 图**，不更新旧图；采用 Mermaid Markdown（`erp/docs/ER_DIAGRAM.md`），GitHub/浏览器可查看，不生成无意义图片 |
| Q22 | 尽量用 **MyBatis-Plus** 减少代码量（`ServiceImpl`、`updateById`、`lambdaQuery`、`saveBatch`）；严格 MVC，**必须使用 VO/DTO 层** |
| Q23 | 不截图；浏览器演示后，在 `README.md` 用文字写清“在『某菜单 → 某页面』点击『某按钮』”的操作路径 |
| Q24 | 非必要不产出图片/图表，节省时间与算力 |
| Q25 | `application.yaml` 允许明文；**从 git 取消追踪**（写入 `.gitignore`）；本地注释旧 `erp` 行、新增 `erp_v2` 行；不新建 profile 文件 |

---

## 8. 最终执行流程

以 [PLAN.md](PLAN.md) 为准：阶段 0 需求与设计 → 阶段 1 `erp_v2` 建库 → 阶段 2 系统管理后端 → 阶段 3 系统管理前端 → 阶段 4-9 业务模块 → 阶段 10 销售适配与总验收。每阶段结束更新笔记/README、`git commit + push`、等用户确认。

---

## 9. 阶段 1 记录（2026-12-13，已完成）

### 9.1 产出文件

- SQL：`erp/src/main/resources/sql/erp_v2/` 下 `00_database.sql`、`01_system.sql`、`02_masterdata.sql`、`03_hr.sql`、`04_purchase.sql`、`05_inventory.sql`、`06_sales.sql`、`07_production.sql`、`08_finance.sql`、`09_import.sql`、`10_views.sql`、`11_constraints.sql`、`20_seed_system.sql`、`21_seed_demo.sql`、`99_drop_all.sql`。
- ER 图：`erp/docs/ER_DIAGRAM.md`（Mermaid，9 个模块 + 视图说明）。
- README：根目录 `README.md`（模块分节，未完成模块内容留空）。
- 设计文档：[DB_DESIGN.md](DB_DESIGN.md)、[TABLE_JUSTIFICATION.md](TABLE_JUSTIFICATION.md)、[PLAN.md](PLAN.md)。

### 9.2 校验结果

- 本机 MySQL 8.0.42 执行通过：**65 张表 + 4 个视图**。
- 外键 **129** 个；非主键索引 **307** 个。
- 生成列：`inventory.available_quantity`、`inventory_count_items.diff_quantity`、`receivables.balance_amount`、`payables.balance_amount`、`sales_order_costs.gross_profit`。
- 种子数据：9 部门、7 用户、5 角色、69 权限、10 员工、10 岗位、10 物料、4 BOM、13 BOM 明细、10 工艺路线、10 库存、10 库存流水、2 采购订单、2 销售订单、2 工单、2 报工、2 应收、2 应付、3 收支。
- 视图验证：工单进度、每日产量、库存预警（成品 2 条低于安全库存）、月度收支均返回数据。

### 9.3 未做 / 下一步

- 已按用户要求把 `application.yaml` 从 git 取消追踪（保留本地文件），本地注释旧 `erp` 行、启用 `erp_v2` 行；不新建 profile 文件。
- 下一步：阶段 2 系统管理后端（模块 1+2+3），完成后停下等用户验收。

---

## 10. 阶段 2 记录（2026-12-13，系统管理后端已完成）

### 10.1 依赖与配置

- 新增依赖：`spring-boot-starter-validation`、`org.aspectj:aspectjweaver`（Spring Boot 4 不提供 starter-aop）、`spring-security-crypto`（BCrypt）、`mybatis-plus-jsqlparser`（分页插件）。
- POM 增加 UTF-8 源文件编码；**编译/启动必须使用 JDK 17**（本机 `JAVA_HOME` 默认是 JDK 8，需要临时切换）。
- `application.yaml` 已从 git 取消追踪（`.gitignore`），本地指向 `erp_v2`，旧 `erp` 行保留注释；JWT 配置：access 1800s、refresh 604800s。

### 10.2 代码结构

- `com.sistaaa.erp.common`：`PageResult`、`RecordIdGenerator`、`TokenHashUtil`、`MybatisMetaObjectHandler`、`MybatisPlusConfig`、`PasswordConfig`、`WebMvcConfig`。
- `com.sistaaa.erp.security`：手写 JWT（HS256）、`LoginUser`/`LoginUserContext`、`AuthInterceptor`、`RequiresPermission`、`OperationLog` + AOP、`DataScopeHelper`。
- `com.sistaaa.erp.system`：11 张系统表的 Entity / Mapper / Service / ServiceImpl / Controller / DTO / VO。
- `ErpApplication` 的 `@MapperScan` 增加 `com.sistaaa.erp.system.mapper`。

### 10.3 已实现接口

- 认证：`/api/auth/login`、`/refresh`、`/register`、`/logout`、`/me`、`/menus`、`/change-password`。
- 用户：分页/详情/新增/编辑/删除/启停用/审核/重置密码/角色授予预览/角色授予/用户权限微调/用户角色。
- 角色：列表/详情/新增/编辑/删除/角色授权。
- 权限：树查询/新增/编辑/删除。
- 部门：树查询/新增/编辑/删除。
- 日志：统一日志分页查询（登录、退出、授权、数据变更、非法访问）。

### 10.4 实测结果

- 后端 `erp-0.0.1-SNAPSHOT.jar` 在 8084 启动成功（JDK 17）。
- `admin/admin123` 登录成功；`/me` 返回 69 个权限；`/menus` 返回 8 个根菜单。
- 用户分页、角色、权限树、部门树、日志分页均返回 200。
- **数据权限**：`sales_li/123456`（STAFF，data_scope=本人）查询用户列表只返回自己 1 条。
- **接口鉴权**：`sales_li` 调用新增用户接口返回 403，并写入 `sys_operation_log`（log_type=5）。
- **日志**：新增/编辑/删除用户、分配角色、登录/退出、非法访问均已写入 `sys_operation_log`。
- **令牌**：refresh 刷新成功；logout 后旧 access token 访问 `/me` 返回 401。
- **软删除**：删除测试用户后 `is_deleted=1`；测试数据已从数据库清理。

### 10.5 未做 / 下一步

- 前端系统管理页面未做（阶段 3）。
- 旧业务模块（items/sales 等）尚未适配 `erp_v2` 新字段，旧接口暂不可用。
- 下一步：阶段 3 系统管理前端（登录页、动态菜单/路由、系统管理页面、按钮权限），完成后停下等用户验收。

---

## 11. 阶段 3 记录（2026-12-13，系统管理前端已完成）

### 11.1 前端结构与文件

- `src/utils/auth.js`：token 本地存储（access/refresh）。
- `src/utils/request.ts`：请求自动带 Bearer token；401 时用 refresh token 无感刷新，并发请求排队；刷新失败清 token 跳登录。
- `src/api/auth.ts`、`src/api/system.ts`：认证与系统管理接口封装。
- `src/stores/user.js`：用户、角色、权限、菜单状态；登录、加载用户、退出。
- `src/directives/permission.js`：`v-permission` 按钮权限指令。
- `src/router/index.js`：公开路由 + 全局守卫；`src/router/dynamic.js`：菜单树转动态路由。
- `src/layout/Layout.vue`、`src/layout/SidebarItem.vue`：动态菜单、用户下拉、修改密码、退出登录、标签页。
- 页面：
  - `src/views/login/Login.vue`、`Register.vue`；
  - `src/views/system/users.vue`、`roles.vue`、`permissions.vue`、`depts.vue`、`logs.vue`；
  - `src/views/Home.vue`（新首页看板，不再调用旧 items/BOM 接口）；
  - `src/views/ComingSoon.vue`（未实现模块占位）、`src/views/error/403.vue`、`404.vue`。

### 11.2 已实现功能

- 登录/退出、Token 存储、401 自动刷新、刷新失败跳登录。
- 动态菜单与动态路由；未实现模块显示“该模块将在后续阶段实现”。
- 按钮权限 `v-permission`；接口权限由后端 `@RequiresPermission` 校验。
- 用户管理：分页/筛选/新增/编辑/删除/启停用/审核/重置密码/分配角色/权限增量预览。
- 角色管理：新增/编辑/删除/角色权限树模板/数据范围/层级。
- 权限管理：目录/菜单/按钮/接口权限树 CRUD。
- 部门管理：部门树 CRUD。
- 操作日志：类型/关键词/日期筛选与分页。
- 修改密码、个人信息、退出登录。

### 11.3 实测结果

- `npm run build` 构建通过。
- 本 worktree 前端启动在 **5174**（用户原有 5173 未停、未影响），后端 8084。
- Playwright（本机 Chrome）实测：
  - 登录成功，首页显示用户、角色、权限数量；
  - 直接访问 `/system/users`、`/system/roles`、`/system/permissions`、`/system/depts`、`/system/logs` 均正常（刷新页面也不 404）；
  - 破坏 access token 后访问页面，自动 refresh 成功，页面继续加载；
  - 通过 UI 新增用户并删除成功；
  - 角色新增弹窗权限树 **69** 个节点；权限/部门新增弹窗正常；
  - 注册页正常；
  - 退出登录后 token 清空并回到 `/login`；
  - `sales_li` 用户列表只显示本人 1 条，且看不到“新增角色”按钮；
  - 未实现模块（如 `/masterdata/items`）显示“该模块将在后续阶段实现”；
  - 控制台无异常，网络无失败（仅 token 刷新测试产生一次预期 401）。

### 11.4 未做 / 下一步

- 阶段 4-9 业务模块页面尚未实现，动态菜单中显示 ComingSoon 占位。
- 旧业务模块（items/sales 等）仍未适配 `erp_v2`，旧页面未启用。
- 下一步：阶段 4 基础数据（物料分类、物料、BOM、工序、工艺路线、工作中心、供应商、仓库、库位、Excel 导入）。

---

## 12. 阶段 4 记录（2026-12-13，基础数据已完成）

### 12.1 后端

- 新增 `com.sistaaa.erp.masterdata` 包：12 个 Entity、12 个 Mapper、10 个 Service/Impl、10 个 Controller、DTO/VO。
- 覆盖：物料分类、编码规则、物料、BOM 主表+明细、工序、工艺路线、工作中心、供应商、仓库、库位。
- Excel：`poi-ooxml 4.1.2`；物料模板下载、批量导入（按物料编码新增/更新、逐行校验、错误明细写入 `import_batches.error_detail`）。
- 权限：新增编码规则菜单 211 + 基础数据按钮 2011-2113；`22_seed_masterdata_permissions.sql` 补齐角色权限；admin 共 101 个权限。
- 软删除编码复用：新增 `23_active_code_unique.sql`，用 `active_*` 生成列 + 唯一索引，解决“软删除后同一编码无法重建”的唯一约束问题。
- 遇到并修复：
  - 旧/新 `BomController`、`BomServiceImpl`、`BomMapper` Bean 名冲突：新类显式命名 / Mapper 改名 `MasterBomMapper`；
  - Excel 导入错误信息含换行导致 JSON 列非法：错误消息清洗 + JSON 转义；
  - 软删除物料编码重复导入：增加包含已删除记录的查询与复活逻辑；
  - 编译必须使用 JDK 17（本机 `JAVA_HOME` 默认 JDK 8）。

### 12.2 前端

- `src/api/masterdata.ts`：全部基础数据接口 + 模板下载/导入。
- `src/components/masterdata/SimpleCrudPage.vue`：通用 CRUD 页面（搜索、分页、表单、权限按钮）。
- 页面：`views/masterdata/categories.vue`、`items.vue`、`bom.vue`、`processes.vue`、`routes.vue`、`workCenters.vue`、`suppliers.vue`、`warehouses.vue`、`locations.vue`、`codingRules.vue`、`import.vue`。
- 动态路由映射已加入全部 `/masterdata/*` 菜单路径。

### 12.3 实测

- 后端启动成功（8084），全部列表接口 200：分类 6、物料 10、BOM 4、工序 5、路线 10、工作中心 3、供应商 3、仓库 3、库位 5、编码规则 4。
- API：供应商 CRUD、BOM 创建/详情/更新/删除通过。
- Excel：模板下载 3.5KB；导入 2 行，成功 1、失败 1，错误明细正确返回。
- UI（Playwright + 本机 Chrome）：
  - 全部 11 个基础数据页面正常加载，无控制台错误；
  - 通用 CRUD 页面供应商新增/删除通过；
  - 物料新增/删除通过；
  - 数据导入页上传 Excel，显示“导入完成 成功 1 失败 1”；
  - 侧边栏基础数据菜单包含编码规则；BOM 弹窗明细行正常。

### 12.4 未做 / 下一步

- 阶段 4 只做基础数据；采购/库存/生产/财务尚未开始，动态菜单中仍显示 ComingSoon。
- 后端 8084、worktree 前端 5174 正在运行。
- 下一步：阶段 5 员工与排班（员工、职位、班次、班组、排班、考勤、工资、智能排班）。

---

## 13. 阶段 5 记录（2026-12-13，员工与排班已完成）

### 13.1 后端

- 新增 `com.sistaaa.erp.hr` 包：10 个 Entity、10 个 Mapper、7 个 Service/Impl、7 个 Controller、DTO/VO。
- 覆盖：职位、员工、班次、班组/成员、排班计划/明细、考勤、工资。
- 智能排班：
  - 输入日期范围/部门/可选工单；
  - 读取状态 1/2 的工单、工艺路线标准工时、启用员工与班次、已有排班占用；
  - 按工单计划日期与班次时长生成建议；同员工同一天只安排一次；
  - 返回“可排/冲突”建议，冲突行标注剩余工时或人员不足；
  - 应用建议时校验员工/班次启用、日期范围、同员工同日冲突，生成草稿计划。
- 权限：新增 HR 按钮 3011-3073（含 `hr:schedule:generate`）；admin 共 **123** 个权限。
- 软删除编码复用：新增 `25_active_code_hr.sql`（positions/employees/shifts/teams/schedule_plans）。

### 13.2 前端

- `src/api/hr.ts`：全部 HR 接口。
- 通用组件 `SimpleCrudPage` 增加 `time`/`datetime` 字段类型。
- 页面：
  - 职位、员工、班次、考勤、工资（通用 CRUD）；
  - 班组（班组 CRUD + 成员弹窗）；
  - 排班（计划列表、智能排班建议、勾选应用、计划详情人工增删明细、冲突提示）。
- 动态路由已映射全部 `/hr/*` 菜单路径。

### 13.3 实测

- 后端 HR 列表接口全部 200：职位 10、员工 10、班次 3、班组 3、考勤 3、工资 3、排班计划 1。
- 智能排班：日期 2026-12-15~20、部门 5，生成 8 条建议（含员工/班次/工单/工时）。
- 应用建议创建计划成功；重复计划编码返回“排班计划编码已存在”；同员工同日冲突返回“已有其他排班”。
- 班组成员查询 2 人，添加/移除员工通过。
- UI（Playwright + 本机 Chrome）：
  - 7 个 HR 页面全部正常加载，无控制台错误；
  - 员工新增成功（列表按 id 升序，新员工在第 2 页）；班次新增/删除通过；
  - 班组成员弹窗显示 2 人；
  - 排班详情显示 3 条明细，保存调整成功；
  - 智能排班弹窗正常打开，建议表正常显示。
- 测试数据已清理，保留种子数据。

### 13.4 未做 / 下一步

- 智能排班为启发式算法，未处理请假/调休与多工序并行等复杂约束。
- 后端 8084、worktree 前端 5174 正在运行。
- 下一步：阶段 6 采购管理（采购申请/审批、采购订单/变更、到货验收、历史价格）。

---

## 14. 阶段 5 验收结论与后续约定（2026-12-13）

### 14.1 用户验收意见

- 阶段 5（员工与排班）验收通过。
- 用户发现**前端列表筛选功能失效**（关键词/状态下拉等条件不生效）。
- 用户决定：**后续阶段不再处理筛选，先把九个模块的基础功能全部做完**；所有模块的细节优化与改进统一放到任务清单最后，等全部阶段完成后再与用户逐项对话。

### 14.2 筛选失效根因（已定位，暂不修）

- `erpVue/src/api/masterdata.ts`、`hr.ts` 等列表接口写成 `request.get<T>(url, params)`。
- axios 的 `get(url, config)` 第二个参数是配置对象，直接传查询参数会被忽略，实际请求没有带上 `keyword/pageSize/status` 等 query。
- 正确写法：`request.get(url, { params })`，或在 `request.ts` 增加 `get(url, params)` 包装统一处理。
- 影响范围：全部走 axios 的列表/筛选接口；后端分页接口本身正常（curl 带 query 可筛选）。
- **处理时机：全部阶段完成后的“模块细节优化”环节。**

### 14.3 执行约定（后续阶段遵守）

- 不做筛选功能；页面保留筛选表单，但不再投入时间修复。
- 每个阶段先保证增删改查、审批、状态流转、联动等基础功能可用。
- 在 `README.md` 末尾维护“模块细节优化与改进”章节，逐模块列待优化项；等用户确认后再动。
- 每阶段结束仍：更新 NOTES/README → git commit + push → 停下等验收。

### 14.4 阶段 6 开始

- 目标：采购管理（采购申请与审批、采购订单与变更、到货验收、历史价格）。
- 见 `README.md` 第 9 节与 `PLAN.md` 阶段 6。

---

## 15. 阶段 6 记录（2026-12-13，采购管理已完成，等待验收）

### 15.1 后端

- 新增 `com.sistaaa.erp.purchase` 包：8 Entity、8 Mapper、4 Service/Impl、4 Controller、10 DTO、8 VO。
- 覆盖：
  - 采购申请：草稿/提交/审批（通过、拒绝）、删除限制、已审批转订单、编辑草稿；
  - 采购订单：下单（可选来源申请自动关联）、确认（写历史价格）、取消、删除、编辑待确认订单；
  - 订单变更：数量/单价/交期/供应商/其他五类，变更单审批通过后自动应用（JSON before/after）；
  - 到货验收：登记、编辑、完成验收（累计已收数量、更新订单部分到货/已完成）、取消、删除；
  - 历史价格：分页、供应商+物料历史、手工维护（来源=手工录入）、订单确认自动写入（来源=采购订单）。
- 业务校验：申请状态流转、已转订单申请不可重复下单、订单剩余数量与超量到货校验、合格+不合格=到货、取消限制。
- 编码规则：新增 `RULE-PR`/`RULE-PC`/`RULE-GR`（migration 26），申请单号/变更单号/验收单号自动生成，订单继续用 `RULE-PO`。
- 权限：migration 26 新增采购按钮权限 4011-4043，授权给角色 1/2；`ErpApplication` 增加 `purchase.mapper` 扫描。
- 注意：Spring Boot 4 使用 Jackson 3，无法直接 import `com.fasterxml.jackson.databind`；变更 JSON 解析改用 `org.springframework.boot.json.JacksonJsonParser`。

### 15.2 前端

- `src/api/purchase.ts`：采购全部接口；列表接口使用 `{ params }`，采购模块筛选可正常发送 query。
- 新增页面：
  - `/purchase/requisitions`：列表、筛选、新增/编辑（部门树、申请人、明细）、详情、提交、审批、删除；
  - `/purchase/orders`：列表、筛选、新增/编辑（选来源申请自动带明细）、详情（含变更记录）、确认、变更（类型/物料/新值）、取消、删除、变更审批；
  - `/purchase/receipts`：列表、筛选、登记到货（选订单带出剩余数量）、编辑、详情、完成验收、取消、删除；
  - `/purchase/supplierPrices`：列表、筛选、新增/编辑/删除、按供应商+物料查看历史。
- 动态路由已映射 4 个采购菜单。

### 15.3 实测

- 接口（admin）：
  - 采购申请 PR20261213001 创建 → 提交(1) → 审批通过(2)；
  - 转采购订单 PO20261213003，总额 1300；申请状态变为 4；
  - 确认订单，历史价格新增 2 条（来源=采购订单）；
  - 数量变更 100→120，审批通过后订单总额 1510；
  - 到货验收 GR20261213001（到货 100、合格 98、不合格 2），完成验收后订单状态“部分到货”，已收数量 100；
  - 超量到货返回“到货数量超过采购订单剩余数量”。
- UI（Playwright + 本机 Chrome，窗口 1440×900）：
  - 侧边栏出现“采购管理”菜单；
  - 采购申请页新增草稿成功（PR20261213002），列表与详情正常；
  - 采购订单页列表与详情（含变更记录）正常；
  - 到货验收页详情正常；
  - 历史价格 7 条，历史弹窗显示 2 条；
  - 四个页面无控制台错误。
- 测试数据保留：申请 1-3、订单 1-3、验收 1-3、变更 1-2、历史价格 7。

### 15.4 未做 / 下一步

- 到货验收完成后生成库存入库单（阶段 7 库存联动）。
- 采购模块列表筛选已使用正确 `{ params }`，其余模块筛选仍待统一修复（见 README 第 19 节）。
- 后端 8084（任务 `b8vp3rl3j`）、前端 5174（任务 `bj597d2f1`）正在运行。
- 下一步：等用户验收阶段 6；通过后进入阶段 7 库存管理。


---

## 16. 阶段 6 验收结论与阶段 7 开始（2026-12-13）

- 用户验收通过阶段 6 采购管理，进入阶段 7 库存管理。
- 阶段 7 范围：入库（采购/生产/其他）、出库（领料/销售/其他）、盘点（账面/实盘/差异调整）、库存查询与安全库存预警、库存流水；采购到货验收完成可一键生成采购入库单。
- 继续遵守：暂不处理筛选（除新模块按正确 `{ params }` 编写）；每阶段完成后更新文档、commit+push、停下等验收。

---

## 17. 阶段 7 记录（2026-12-13，库存管理已完成，等待验收）

### 17.1 后端

- 新增 `com.sistaaa.erp.inventory` 包：8 Entity、8 Mapper、5 Service/Impl、5 Controller、7 DTO、8 VO，另有公共组件 `InventorySupport`（名称映射、库存行查询/加锁、流水写入）。
- 覆盖：
  - 库存查询：分页、按仓库/物料/关键词、预警过滤，可用数量 = 库存 - 预留；
  - 库存流水：九类变动、变动前后数量、来源单号、操作人；
  - 入库：采购/生产完工/其他，草稿→完成（增加库存 + 写流水），编辑/删除/取消；
  - 出库：生产领料/销售/其他，完成前校验可用库存并扣减，写流水；
  - 盘点：按仓库自动带出库存明细，录入实盘、差异金额，完成按差异调整库存并写盘盈/盘亏；
  - 采购联动：已完成到货验收单可生成采购入库草稿（带出合格数量与采购单价）。
- 编码规则：migration 27 新增 `RULE-IN`/`RULE-OUT`/`RULE-IC`；权限 5021-5044 授权角色 1/2。
- 坑：旧项目已有 `InventoryController`、`InventoryServiceImpl`、`InventoryMapper`，新类分别改用 bean 名 `inventoryStockController` / `inventoryStockServiceImpl` 和 Mapper 名 `StockInventoryMapper` 避免冲突。
- 生成列 `available_quantity`、`diff_quantity` 未映射到 Entity，VO 中在 Java 计算，避免写入生成列。

### 17.2 前端

- `src/api/inventory.ts`：库存全部接口（列表接口使用 `{ params }`）。
- 新增页面：`/inventory/stock`、`/inventory/inbound`、`/inventory/outbound`、`/inventory/counts`、`/inventory/movements`；
- 采购 → 到货验收页新增“生成入库单”按钮（已完成验收单显示）。

### 17.3 实测

- 接口（admin）：
  - 库存查询返回 10 条；预警过滤返回 2 条（PRO-CAR-001、PRO-LAMP-001 可用 0 < 安全库存 10）；
  - 入库单 IN20261213001（其他入库，10 个 MAT-TP-08）完成入库后库存 500 → 510；
  - 出库单 OUT20261213001 出库 5，完成后库存 505；超量出库返回“库存不足：镀锌铁皮，可用 505”；
  - 盘点单 COUNT20261213001 自动带出 4 条明细；纸箱实盘 +3，完成后库存 493 → 496，生成“盘盈”流水 1 条；
  - 到货验收单 GR20261213001 生成入库单 IN20261213002（1 条明细，合格数量 98）；重复生成返回“该到货验收单已生成入库单”。
- UI（Playwright + 本机 Chrome）：
  - 侧边栏出现“库存管理”；
  - 库存查询 10 行并显示“低于安全库存”标签；库存流水 10 行且含盘盈/入库类型；
  - 入库/出库/盘点列表与详情正常，盘点编辑弹窗显示实盘数量；
  - 到货验收页显示 3 个“生成入库单”按钮；
  - 五个页面无控制台错误。
- 测试数据保留：入库 3-5、出库 4、盘点 3、入库明细、流水等，供演示。

### 17.4 未做 / 下一步

- 入库/出库暂未做审核流（status 1 待审核保留但可直接完成）。
- 出库未做先进先出/批次自动选择，需要人工选择库位与批次。
- 后端 8084（任务 `b0zk4a2c0`）、前端 5174（任务 `bj597d2f1`）正在运行。
- 下一步：等用户验收阶段 7；通过后进入阶段 8 生产管理。

---

## 18. 阶段 8 记录（2026-12-13，生产管理已完成，等待验收）

### 18.1 后端

- 新增 `com.sistaaa.erp.production` 包：5 Entity、6 Mapper（含统计 Mapper）、5 Service/Impl、5 Controller、5 DTO、8 VO，公共组件 `ProductionSupport`。
- 覆盖：
  - 工单：创建/编辑时按 BOM 自动展开 `work_order_materials`（按产出比例与损耗率计算需求、单位成本、金额）；
  - 工单状态：待下达 → 下达 → 生产（报工自动推进）→ 完工（完工入库自动推进）/取消；
  - 领料：按剩余未领数量生成“生产领料”出库草稿，并回写已领数量；
  - 报工：按工序/员工/设备登记良品、废品、工时；工时单价缺省取员工职位基础工时单价；自动计算人工成本；报工自动把已下达工单推进为生产中；
  - 完工入库：校验工单剩余数量，自动创建并完成“生产完工入库”，增加库存并写库存流水，回写完工数量与工单状态；
  - 设备：设备档案 CRUD（软删除）；
  - 统计：工单总览、工单进度视图、每日产量视图（含人工成本）。
- 权限：migration 28 新增生产按钮权限 6011-6043，授权角色 1/2；编码规则 RULE-RP、RULE-WC。
- 坑：旧项目已有 `ProductionEquipmentController`/`ProductionEquipmentServiceImpl`/`ProductionEquipmentMapper`；新类使用 bean 名 `productionEquipmentManageController`、`productionEquipmentService`，Mapper 改名 `EquipmentMapper`。

### 18.2 前端

- `src/api/production.ts`：生产全部接口（列表使用 `{ params }`）。
- 新增页面：
  - `/production/workOrders`：工单列表/筛选、新增/编辑（产品 + BOM + 数量 + 日期 + 优先级）、详情（物料需求、可用库存、缺口、进度）、下达/开始/领料/取消/删除；
  - `/production/reports`：报工列表/筛选、新增/编辑、自动计算人工成本；
  - `/production/completions`：完工列表、完工入库（选工单/仓库/库位/数量，自动生成入库）；
  - `/production/equipment`：设备 CRUD（通用页面）；
  - `/production/statistics`：工单总览卡片、每日产量 ECharts 趋势图、工单进度表、每日明细表。

### 18.3 实测

- 接口（admin）：
  - 工单列表 2 条；WO202612001 详情 5 条物料需求；
  - 新建工单 WO20261213003（产品 6、BOM1、数量 10）自动展开 5 条物料需求；
  - 下达 → 开始生产（实际开始日期）；
  - 报工 RP20261213001（工时单价自动 35、人工成本 70），第二条人工成本 120；
  - 领料生成 OUT20261213003（5 条明细），工单已领数量回写为需求数量；
  - 完工入库 WC20261213001，自动生成入库单并完成，工单变为已完工（10/10）、实际结束日期写入；
  - 重复完工返回“只有已下达或生产中的工单可以完工入库”；
  - 设备新增/编辑（维修中）/删除通过；
  - 统计：工单 3、计划 260、完工 15；进度 5%/0%/100%；每日产量 4 天含工时与人工成本。
- UI（Playwright + 本机 Chrome）：
  - 侧边栏出现“生产管理”；
  - 工单页 3 行、详情含物料需求；报工页 4 行；完工页显示 WC20261213001；设备页 4 行；
  - 统计页卡片、ECharts 图表（canvas）、工单进度与每日明细正常；
  - 五个页面无控制台错误。
- 测试数据保留：工单 3、报工 3-4、领料出库 6、完工 2、入库单 5，供演示。

### 18.4 未做 / 下一步

- BOM 展开为单层展开，未递归多级 BOM。
- 领料出库单为草稿，需到库存管理完成出库；已领数量在生成领料单时回写，未与出库完成状态联动。
- 后端 8084（任务 `bh9dzu8s9`）、前端 5174（任务 `bj597d2f1`）正在运行。
- 下一步：等用户验收阶段 8；通过后进入阶段 9 成本与财务。

---

## 19. 阶段 9 记录（2026-12-13，成本与财务已完成，等待验收）

### 19.1 后端

- 新增 `com.sistaaa.erp.finance` 包：9 Entity、11 Mapper（含销售参照/财务报表 Mapper）、8 Service/Impl、9 Controller、6 DTO、11 VO，公共组件 `FinanceSupport`。
- 覆盖：
  - 应收：CRUD、客户/销售订单关联、收款核销、余额与逾期状态展示；
  - 应付：CRUD、采购订单关联、付款核销、按采购订单一键生成应付；
  - 收付款：登记收款/付款自动回写应收已收/应付已付与状态，并自动生成经营收支记录；删除收付款自动回滚金额与关联收支；
  - 工单成本：材料成本（耗用/领料 × 单位成本）+ 人工成本（报工人工成本）+ 制造费用（按当月费用池与工时比例分摊），生成单位成本与完工数量；
  - 库存价值：按库存数量与物料成本价重新核算，按物料+仓库汇总；
  - 销售订单成本：收入/材料/人工/制造费用、总成本、毛利与毛利率；
  - 经营收支：手工收支 CRUD + 报表；
  - 财务报表：应收/应付余额、期间收入/支出/净额、月度汇总、类别汇总；销售参照（销售订单/客户）只读接口。
- 权限：migration 29 新增财务按钮 7011-7073，授权角色 1/2；编码规则 RULE-AR/AP/PAY/FT。
- 生成列 `balance_amount`、`gross_profit` 未映射到 Entity，VO 中在 Java 计算。

### 19.2 前端

- `src/api/finance.ts`：财务全部接口（列表使用 `{ params }`）。
- 新增页面：
  - `/finance/receivables`：应收列表/筛选、新增/编辑、收款弹窗、删除；
  - `/finance/payables`：应付列表/筛选、新增/编辑（采购订单自动带供应商/金额）、付款弹窗、删除；
  - `/finance/payments`：收付款流水列表与删除（自动回滚）；
  - `/finance/workOrderCosts`：工单成本列表、单工单重新核算、批量核算；
  - `/finance/salesOrderCosts`：订单成本 CRUD、实时显示毛利/毛利率；
  - `/finance/inventoryCost`：库存价值列表、重新核算、合计行；
  - `/finance/transactions`：经营收支 CRUD，自动生成的记录禁止编辑/删除；
  - `/finance/reports`：应收/应付/净收支卡片、月度收支 ECharts 图、月度与类别明细表。

### 19.3 实测

- 接口（admin）：
  - 应收 2 条、应付 2 条；新增应收 AR20261213001（5000），收款 2000 后余额 3000、状态“部分收款”；
  - 采购订单 3 生成应付 AP20261213001（1510），付款 500 后余额 1010、状态“部分付款”；
  - 批量核算工单成本 3 个：WO202612001 材料 175 + 人工 440 + 制造费用 5647.06 = 6262.06；WO20261213003 材料 353.3 + 人工 190 + 制造费用 2352.94 = 2896.24；
  - 库存价值核算 10 条（MAT-TP-08 仓库原料仓 505 / 5050）；
  - 销售订单成本 SO202612002：收入 8000、成本 1300、毛利 6700、毛利率 83.75%；改为 1500 后毛利率 81.25%；
  - 手工收支新增/修改/删除通过；
  - 报表：收入 10000、支出 15500、净额 -5500；月度 2026-12；类别含销售回款、采购付款、制造费用。
- UI（Playwright + 本机 Chrome）：
  - 8 个财务页面全部加载，数据行正常；报表页 ECharts 图正常；无控制台错误。

### 19.4 未做 / 下一步

- 工单成本为单层 BOM 成本汇总，制造费用按工时分摊，未实现更细的作业成本法。
- 阶段 10：销售模块适配（客户/销售订单/明细页面与 erp_v2 对接）+ 总验收 + README 补全。
- 后端 8084（任务 `brfxdpr18`）、前端 5174（任务 `bj597d2f1`）正在运行。

---

## 20. 阶段 10 记录（2026-12-13，销售适配 + 总验收，等待最终验收）

### 20.1 后端

- 新增 `com.sistaaa.erp.sales` 包：3 Entity、3 Mapper、2 Service/Impl、2 Controller、4 DTO、3 VO。
- 覆盖：
  - 客户：分页/新增/编辑/软删除、编码唯一、客户状态；
  - 销售订单：主表 + 明细、客户与物料校验、金额与总额自动计算、订单号按 `RULE-SO` 生成；
  - 状态流转：待确认 → 确认 → 取消；只有待确认可编辑，待确认/已取消可删除；
  - 与财务联动：销售订单页可一键生成应收（前端调用财务应收接口）。
- 权限：migration 30 新增客户/销售订单按钮 8011-8024，授权角色 1/2。

### 20.2 前端

- `src/api/sales.ts`：客户与销售订单接口（列表使用 `{ params }`）。
- 页面：
  - `/sales/customers`：客户 CRUD（通用页面）；
  - `/sales/orders`：订单列表/筛选、新增/编辑（客户、日期、部门、销售员、明细）、详情、确认、取消、删除、生成应收。
- 动态路由映射 `/sales/*`。

### 20.3 实测

- 接口：
  - 客户 3 条；新增 CUST_TEST、编辑通过；
  - 销售订单 2 条；SO202612001 明细 2 条；
  - 新建 SO20261213003（客户 1，2 条明细，总额 2100）→ 确认；生成应收 AR20261213002（2100）。
- 全系统接口冒烟：48 个 GET 接口（系统/基础数据/HR/采购/库存/生产/财务/销售）全部 200。
- UI 全量回归（Playwright + 本机 Chrome）：47 个页面逐页加载，标题/数据正常，**0 控制台错误**。
- 测试数据保留：客户 CUST_TEST、销售订单 3、应收 AR20261213002。

### 20.4 收尾事项

- README 已补全全部模块、API、演示账号与操作路径；第 19 节保留“细节优化”待办（按用户约定，全部阶段完成后再逐项处理）。
- 后端 8084（任务 `bdqodrnz4`）、前端 5174（任务 `bj597d2f1`）正在运行。
- 等待用户最终验收；验收后进入第 19 节细节优化讨论。

---

## 21. 筛选问题修复（2026-12-14）

- 用户反馈系统管理、基础数据、员工与排班三个模块列表筛选失效。
- 根因确认：`erpVue/src/api/{system,masterdata,hr}.ts` 中列表接口写成 `request.get(url, params)`，axios 第二参数是 config，查询参数未发送。
- 修复内容：
  - `system.ts`：用户分页、操作日志分页改为 `{ params }`；
  - `masterdata.ts`：物料、BOM、工序、工艺路线、工作中心、供应商、仓库、库位分页改为 `{ params }`；编码规则生成参数改为 `{ params: { targetType } }`；
  - `hr.ts`：职位、员工、班次、班组、排班计划、考勤、工资分页改为 `{ params }`；
  - 补充 HR 状态筛选选项：考勤（正常/迟到/早退/缺勤/请假/加班）、工资（未发放/已发放）、员工（在职/离职），避免沿用“启用/停用”。
- 验证（Playwright + 网络请求）：
  - 用户关键词 `sales` 7→1 且 URL 带 `keyword=sales`；
  - 物料关键词 `MAT-TP` 10→1；供应商状态筛选 URL 带 `status=1`；
  - 员工关键词 `李` 10→1；操作日志关键词 URL 带 `keyword=admin`；
  - 排班计划关键词 URL 带 `keyword=PLAN2026`；
  - 考勤/工资员工筛选 URL 带 `employeeId=`；员工状态选项显示“在职/离职”。
- 说明：采购、库存、生产、财务、销售模块在开发时已使用 `{ params }`，不受影响。

---

## 22. 第二轮使用体验优化（2026-12-14，feature/ux-experience）

### 22.1 销售订单预估收益（后端计算）

- 新增 `SalesEstimateService` 与 `POST /api/sales/orders/estimate`（只读）：
  - 单层 BOM 展开材料成本（子件用量 × 损耗率 × 成本价/采购价）；
  - 人工成本 = 工艺路线标准工时 × 数量 × 工时单价（`cost_rates` 工时单价，缺省 35）；
  - 无 BOM 回退物料成本价并标注；
  - 收入、成本、毛利、毛利率及每行明细一次返回。
- 前端销售订单创建/编辑弹窗实时试算（300ms 防抖）、详情页汇总；毛利率 <0 红、0–10% 橙、>10% 绿；保存前若毛利率 <10% 二次确认并显示毛利率。
- 确认销售订单时可选择“确认并生成应收”（重复生成自动跳过）。

### 22.2 采购申请转采购订单

- 审批对话框支持“通过并转采购订单草稿”并选择供应商；已审批申请行新增“转采购订单”按钮，可事后补转。
- 新增 `POST /api/purchase/requisitions/{id}/convert`，按申请明细自动生成采购订单草稿，申请状态更新为“已转订单”。

### 22.3 确认订单生成应付/应收

- 采购订单确认：`confirm?generatePayable=true`，自动生成应付（已存在则复用）；前端确认弹窗提供“确认并生成应付/仅确认”。
- 销售订单确认：`confirm?generateReceivable=true`，自动生成应收；前端同样双按钮确认。

### 22.4 到货验收生成入库草稿

- 完成验收弹窗提供“完成并生成入库/仅完成”，默认生成采购入库草稿；入库仍需到库存管理点“完成入库”。
- `GoodsReceiptVO.inboundGenerated` 标记是否已生成入库单，已生成时隐藏“生成入库单”按钮，避免重复。

### 22.5 首页待办中心与经营看板

- 新增 `GET /api/dashboard/summary`，按当前账号数据权限过滤（全部/本部门及以下/本人/自定义）：
  - 待办：采购申请待审批、采购订单待确认、到货验收待完成、工单待下达/已下达、销售订单待确认、应收逾期、库存安全预警；
  - KPI：本月收入/支出/净额、应收余额、应付余额、库存预警数、在制工单数、待办总数；
  - 近 6 个月收入/支出/净额；库存预警 TOP5；工单进度 TOP5。
- 首页重构：KPI 卡片 + 待办中心（点击跳转并带状态筛选）+ 收支图 + 库存预警 + 工单进度；原快捷入口与账号信息保留。
- 目标列表页支持通过 URL 参数初始化筛选（采购申请/订单/验收、生产工单、销售订单、库存预警）。

### 22.6 财务盈亏叠加图

- 报表页改为“同基线重叠柱”：蓝色为收支重叠部分，收入超出支出部分绿色（盈利）、支出超出收入部分红色（亏损），柱顶显示净额；范围提供“近 6 月/本年”。
- 修复 KPI 卡片布局（标签与数值纵向排列）。

### 22.7 生产统计增强

- 每日趋势增加良品率折线（右轴 0–100%），tooltip 同时显示良品/废品/工时。
- 新增设备产出 TOP5、员工工时 TOP5 柱状图；后端新增 `/statistics/equipment`、`/statistics/employees`。

### 22.8 自测记录

- 接口：预估（PRO-LAMP-001 材料 353.3 + 人工 77 = 430.3，毛利率 46.21%）、采购申请审批转单、采购订单确认生成应付、销售订单确认生成应收、验收自动生成入库草稿、首页汇总、生产统计设备/员工 TOP5 全部通过。
- UI（Playwright + 本机 Chrome）：首页看板、销售预估弹窗、采购申请转单、验收自动入库、财务报表、生产统计均正常；全量 47 个页面回归 0 控制台错误。
- 截图：临时目录 `ux-home-final.png`、`ux-sales-estimate-final.png`、`ux-requisition-convert.png`、`ux-finance-final.png`、`ux-production-final.png`。

---

## 23. 第 19 节剩余细节优化（2026-12-14）

- 通用能力：
  - 新增 `src/utils/export.js` CSV 导出（UTF-8 BOM，支持列格式化）；
  - `SimpleCrudPage` 记忆分页大小（localStorage `erp.pageSize`），表格空数据提示“暂无数据”。
- 系统管理：
  - 操作日志新增详情弹窗（完整字段 + 原始 JSON）、CSV 导出（最多 5000 条，按当前筛选）；
  - 角色管理新增关键词与状态筛选（前端过滤）。
- 采购：
  - 订单变更记录按字段展示“旧值 → 新值”，旧值红色删除线、新值绿色；
  - 历史价格弹窗新增价格趋势折线图（按生效日期排序）。
- 员工与排班：
  - 排班计划筛选新增日期范围（后端已有 startDate/endDate）；
  - 工资“按月生成”：按在职员工生成，基本工资 = 职位工时单价 × 176 小时，加班费 = 考勤加班工时 × 单价 × 1.5，自动跳过已有当月记录；实测 2026-11 生成 10 条。
- 基础数据：
  - 导入页新增“下载错误明细”CSV 与“模板字段说明”表格；
  - BOM 列表新增“复制”：带出原 BOM 全部明细，编码自动追加 `-COPY`，状态置草稿。
- 库存/财务：
  - 库存流水 CSV 导出（当前筛选，最多 5000 条）；
  - 财务报表新增“导出月度/导出类别”CSV。
- 自测：
  - 日志详情/导出、角色筛选（5→2）、变更差异、价格趋势图、排班日期筛选、工资按月生成、模板字段说明、BOM 复制、库存流水导出、财务导出全部通过；
  - 全量 47 个页面回归，0 控制台错误。
