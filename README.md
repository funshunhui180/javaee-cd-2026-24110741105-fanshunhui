# Java EE 课程设计：税务业务基础管理系统

## 项目简介

本项目为《Java EE及高级开发课程设计》课程设计仓库，题目为税务业务基础管理系统。项目采用 Spring Boot 2.7.18 + 内嵌 Tomcat 9 + Java EE 8（javax.*）体系，实现税务基础业务管理功能。

## 技术栈

- 后端：Spring Boot 2.7.18（Spring Framework 5.3.31）、Spring MVC、Java EE 8（`javax.servlet` 4.0）、内嵌 Tomcat 9.0.83
- 视图层：Thymeleaf 3.0（thymeleaf-spring5）+ 原生 HTML / CSS / JavaScript
- 持久层：MyBatis-Plus 3.5.7（分页插件、逻辑删除、字段自动填充）
- 数据库：MySQL 8（库名 `tax_system`，字符集 utf8mb4）
- 构建工具：Maven（编译目标 Java 11）
- 版本管理：Git / GitHub

## 仓库目录结构

- `src/main/java`：Java 源代码（Controller、Service、Mapper、Entity、Interceptor、Config 等）
- `src/main/resources`：`application.yml`、Thymeleaf 模板、静态资源
- `sql`：数据库建表与初始化脚本（4 个）
- `docs/ui-preview`：系统界面预览截图（当前 14 张）
- `8个实验报告`：8 次课程实验报告（docx）
- `pom.xml`：Maven 依赖与构建配置
- `AI_LOG.md`：AI 工具使用留痕记录
- `README.md`：项目说明

## 主要功能

- 纳税人管理：纳税人信息的新增、编辑、删除、列表查询（管理员）
- 申报管理：申报单填写、编辑、删除、列表查询（管理员 / 审核员 / 纳税人；审核员查看全局并审核，纳税人仅能查看本企业数据，编辑与删除仅管理员）
- 申报审核：审核通过 / 驳回并记录审核意见，审核记录留痕（审核员；后端管理员也可调用审核接口，页面审核入口仅审核员显示）；状态机只允许待审核（`status=0`）被审核
- 登录与权限：基于 Session 的登录拦截，`@RequireRoles` 注解与 URL 规则的角色权限控制（管理员 / 审核员 / 纳税人）
- 表单校验：纳税人识别号前端 `pattern` 与后端 `@Valid` + `@Pattern` 双重校验；兼容 15 位数字与 18 位统一社会信用代码，非法输入返回表单错误提示而不是 500

## 角色权限与越权测试

权限链路由 `LoginInterceptor`（登录校验）和 `RoleInterceptor`（URL 兜底规则 + `@RequireRoles` 方法级/类级注解）组成；模板按钮标志由 `RbacView` 统一下发，后端权限不依赖前端按钮是否显示。

| 角色（会话 `role`） | `/` 首页 | `/taxpayer/**` 纳税人管理 | `/declaration/list` 申报列表 | `/declaration/add`、`/declaration/save` | `/declaration/edit/{id}`、`/update`、`/delete/{id}` | `/declaration/approve/{id}`、`/reject/{id}`、`/audit` |
| --- | --- | --- | --- | --- | --- | --- |
| 未登录 | 302 → `/login` | 302 → `/login` | 302 → `/login` | 302 → `/login` | 302 → `/login` | 302 → `/login` |
| 管理员（0） | 全局统计 | 允许（`TaxpayerController` 类级 `@RequireRoles(ADMIN)` + URL 规则兜底） | 全局数据 | 允许 | 允许 | 后端允许；页面审核按钮仅对审核员显示（现状见 `docs/接口清单.md` 9.3 I-01） |
| 审核员（1） | 全局申报统计（不展示纳税人总数） | 403 | 全局数据（含所有状态，可筛选；审核仅限 `status=0`） | 403 | 403 | 允许（状态机只允许待审核） |
| 纳税人（2） | 仅本企业 | 403 | 仅本企业 | 允许；`taxpayerId` 强制取自 Session | 403 | 403 |

**纳税人数据隔离规则**：

- `DeclarationController.newScopedWrapper` 在申报列表和顶部统计中强制附加 `taxpayer_id = Session 中 loginUser.taxpayerId`；
- 未绑定纳税人（`taxpayerId == null`）时，查询条件应用为 `1 = 0`，返回空数据，不回落到全局查询；
- 填写申报页（`GET /declaration/add`）在纳税人未绑定纳税人或关联纳税人档案不存在时抛出 `ForbiddenException`，返回 403；`/declaration/save` 提交时会用 Session 中的 `taxpayerId` 覆盖表单传入值，防止修改表单进行横向越权。

**数据范围实现口径（答辩说明）**：`DataScopeSupport` 只有 `label(...)` 方法，用于生成页面上的数据范围文案；仓库中**不存在** `filterByTaxpayer` 方法。真正的数据过滤在 `DeclarationController.newScopedWrapper` 中完成，列表查询和顶部统计共用同一个 wrapper，避免口径不一致：纳税人强制 `taxpayer_id = Session.taxpayerId`；管理员、审核员不附加 `taxpayer_id` 条件（审核员看全局、包含待审核与历史审核状态；但审核动作由状态机限制为仅待审核可执行）；未绑定纳税人的纳税人账号使用 `1 = 0` 查询，因此看不到数据。

**权限注解与数据隔离的区别**：`@RequireRoles` 控制“能不能访问这个接口”（越权返回 403）；`newScopedWrapper` 控制“能看到哪些行”（纳税人只看本企业，管理员/审核员看全局）。`/declaration/list` 属于后者，不能简单加 `@RequireRoles(ADMIN)`，否则审核员和纳税人无法访问列表。

**越权预期响应（以实际代码为准）**：

- 未登录访问受保护路径：`LoginInterceptor.preHandle` 返回 **302**，重定向到 `/login`；
- 已登录但角色不满足：`RoleInterceptor.deny` 执行 `response.sendError(403, "无权访问该资源")`，返回 **403**，渲染 `templates/error/403.html`，**不是重定向**；
- 业务级拒绝（例如纳税人未绑定纳税人档案）：`ForbiddenException` 标注 `@ResponseStatus(HttpStatus.FORBIDDEN)`，返回 **403**；
- URL 兜底规则将 `/taxpayer`、`/taxpayer/**` 限定为管理员，即使某个方法漏标注解也不能越权。

**越权测试示例（真实账号见上，密码均为 123456）**：

```powershell
# 审核员访问纳税人管理：预期 403
curl.exe -s -c auditor.cookie -d "username=auditor&password=123456" http://localhost:8081/doLogin
curl.exe -s -o NUL -w "%{http_code}\n" -b auditor.cookie http://localhost:8081/taxpayer/list

# 纳税人访问纳税人管理：预期 403
curl.exe -s -c user.cookie -d "username=user&password=123456" http://localhost:8081/doLogin
curl.exe -s -o NUL -w "%{http_code}\n" -b user.cookie http://localhost:8081/taxpayer/list

# 未登录访问受保护页面：预期 302 且 Location 指向 /login
curl.exe -s -o NUL -w "%{http_code} %{redirect_url}\n" http://localhost:8081/declaration/list
```

## 申报单状态流转

```mermaid
stateDiagram-v2
    state "待审核 (status=0)" as PENDING
    state "已通过 (status=1)" as APPROVED
    state "已驳回 (status=2)" as REJECTED

    [*] --> PENDING: 提交申报（POST /declaration/save，状态置 0）
    PENDING --> APPROVED: 审核通过（/declaration/approve/{id} 或 /declaration/audit?result=1）
    PENDING --> REJECTED: 审核驳回（/declaration/reject/{id} 或 /declaration/audit?result=2）
    APPROVED --> [*]: 管理员逻辑删除（deleted=1）
    REJECTED --> [*]: 管理员逻辑删除（deleted=1）
    PENDING --> [*]: 管理员逻辑删除（deleted=1）

    note right of REJECTED
        已通过/已驳回为终态，不能直接再次审核；
        被驳回后由纳税人重新提交新的申报单（新记录 status=0）后才能再审核
    end note
```

> 说明：状态机校验在 `DeclarationServiceImpl.audit(...)` 中实现（方法带 `@Transactional(rollbackFor = Exception.class)`），状态更新与 `biz_audit_record` 写入在同一事务内完成。`approve`/`reject`/`audit` 只允许 `status=0`（待审核）的申报单；已通过或已驳回的申报单再次审核会被拒绝，Controller 重定向回列表并显示明确提示，不会返回 500。编辑申报单（`/declaration/update`）明确保留原 `status`，不能通过编辑绕过状态机。被驳回后，纳税人重新填写并通过 `/declaration/save` 提交新的申报单（生成新的 `status=0` 记录）即可再次进入审核。

## 界面截图与待补清单

`docs/ui-preview/` 当前共有 **18 张**截图：

- 原有 14 张：登录页（`login-modern.png`）、管理员首页（`home-modern.png`、`home.png`）、管理员纳税人列表（`taxpayer-list.png`）、管理员申报列表（`declaration-list-modern.png`、`declaration-list.png`）、审核员申报列表（`auditor-list-modern.png`）、纳税人填写申报（`declaration-add-fixed.png`、`declaration-form-modern.png`）、驳回弹窗（`reject-dialog-modern.png`、`reject-dialog.png`）、越权 403（`403-modern.png`）、响应式布局（`mobile.png`、`tablet-cards.png`）。
- 2026-12-30 新增 4 张真实运行截图（覆盖管理员/审核员/纳税人登录后默认页面、审核状态与纳税人数据范围）：
  - `屏幕截图 2026-12-30 174610.png`：管理员登录后默认页面（纳税人管理列表，4 条）；
  - `屏幕截图 2026-12-30 174641.png`：审核员登录后默认页面（申报管理列表，全局数据，含审核通过/驳回入口）；
  - `屏幕截图 2026-12-30 174718.png`：纳税人登录后默认页面（申报管理列表，数据范围仅本企业，共 3 条）；
  - `屏幕截图 2026-12-30 174857.png`：审核员驳回申报单后的列表状态（“已驳回”提示，待审核/已通过/已驳回统计更新）。

**待补的真实截图**：

1. 审核记录留痕：`biz_audit_record` 表中对应申报单的审核记录；当前系统没有审核记录查询页面，需用数据库查询结果截图。

## 运行与部署说明

1. 安装 JDK 11 及以上（本机环境为 JDK 21，已验证）、Maven 3.8+、MySQL 8。**Tomcat 9 已内嵌在应用中，无需单独安装，也不需要使用 WAR 部署。**
2. 初始化数据库：
   - 先创建数据库：`CREATE DATABASE tax_system DEFAULT CHARACTER SET utf8mb4;`
   - 再依次执行 `sql` 目录下的 4 个脚本，执行顺序如下：
     1. `sys_taxpayer.sql`：创建纳税人表 `sys_taxpayer`；
     2. `sys_user.sql`：创建用户表 `sys_user`，并初始化 `admin`（管理员）、`auditor`（审核员）、`user`（纳税人）3 个账号，密码均为 `123456`；其中 `user` 关联纳税人 `ID=1`；
     3. `biz_declaration.sql`：创建申报业务表 `biz_declaration`；
     4. `biz_audit_record.sql`：创建审核记录表 `biz_audit_record`。
   - 命令行方式示例：`mysql -uroot -p tax_system < sql/sys_taxpayer.sql`
   - `sql` 目录共 4 个脚本；`sys_user.sql` 是其中唯一的初始化数据脚本（其余 3 个只建表）。
3. 修改 `src/main/resources/application.yml` 中的数据库连接配置（地址、端口、库名、用户名、密码）。密码支持通过环境变量 `DB_PASSWORD` 覆盖（默认值为 `root`），部署时无需修改源码。
4. 启动方式（任选其一）：
   - 开发模式：`mvn spring-boot:run`
   - 打包后运行：`mvn clean package`，然后执行 `java -jar target/tax-system-0.0.1-SNAPSHOT.jar`
   - 在 IDE 中直接运行主类 `com.example.tax.TaxSystemApplication`
5. 启动成功后访问：http://localhost:8081/login （端口 8081 配置在 `application.yml` 中）。

## AI 使用说明

本课程允许使用 AI 编程辅助工具。项目中 AI 使用情况已在 `AI_LOG.md` 中如实记录，包括使用工具、用途、采纳内容及人工修改说明。实验一至三未使用 AI 编程助手（纯手工完成）；实验四至八的 AI 辅助内容均经本人核对与调整后采用，核心业务与设计均由本人确认。
