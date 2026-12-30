# AI 工具使用记录（AI_LOG）

本文件如实记录本课程设计中 AI 编程辅助工具的使用情况，所有 AI 输出均经本人核对、运行测试后决定是否采纳。

## 一、使用原则

- 实验一至三：不使用 AI 编程助手，全部手工完成。
- 实验四至八：使用 AI 编程助手辅助；涉及框架版本、包名、容器等建议，先核对是否满足课程技术基线。
- 课程技术基线固定为：Java EE 8（`javax.*`）、Tomcat 9、JDK 8 或 11、Maven 3.8+、MySQL 8；不引入 `jakarta.*`，不使用 Tomcat 10+。
- AI 提出的升级到 Jakarta EE / Tomcat 10+ / Spring Boot 3 的建议一律拒绝并记录，见第三节。

## 二、使用明细

| 阶段 | 使用工具 | 用途 | 采纳内容 | 人工核对、修改与拒绝说明 |
| --- | --- | --- | --- | --- |
| 实验四 | AI 编程助手（DeepSeek Harness） | 用户实体列表与新增功能的初始 MVP | 分层代码骨架、页面表单结构 | 逐行核对；AI 建议升级 Spring Boot 3.2 + Jakarta EE 10、使用 `spring-boot-starter-web` 3.x 与 MyBatis-Plus boot3 starter，因会引入 `jakarta.servlet.*` 与 Tomcat 10，与课程基线冲突，已拒绝；最终锁定 Spring Boot 2.7.18 + `javax` |
| 实验五 | AI 编程助手（DeepSeek Harness） | 个人项目核心业务闭环、部署 | 采纳用环境变量 `DB_PASSWORD` 外置数据库密码；采纳将 `server.port` 从 8080 调整为 8081（本机 8080 被旧实例占用，`application.yml` 已注明） | 本地验证通过；拒绝 AI 建议升级 Spring Boot 3 + Tomcat 10（强制 `jakarta.*`） |
| 实验六 | AI 编程助手（DeepSeek Harness） | 搭档项目环境问题排查（非业务代码） | 设置 `CATALINA_HOME`、清理重复的代理环境变量 | 本机执行验证有效后采纳，不涉及业务代码与依赖 |
| 实验七 | AI 编程助手（DeepSeek Harness） | 个人项目部署加固 | 可执行 jar + 内嵌 Tomcat 9.0.83 启动；显式配置 `server.port: 8081`、`context-path: /`；`DB_PASSWORD` 覆盖默认密码 | 启动日志显示 `Tomcat started on port(s): 8081` 与 `Started TaxSystemApplication`，访问 `http://localhost:8081/login` 返回 200；两条建议均与 Java EE 8 / javax 基线一致 |
| 实验八 | AI 编程助手（DeepSeek Harness） | 仓库说明、文档与最终提交核对 | 修正 README 中的部署方式（内嵌 Tomcat 9，无需外置 Tomcat/WAR）、JDK 版本说明与 docs 内容描述；修正 `sql/sys_taxpayer.sql` 中与实体类不一致的列名；补充接口清单 9.4 登录路由核对说明 | 逐项对照 `pom.xml`、Java 源码与数据库表结构核对；构建、启动、登录、权限与分页验证见第六节；二轮评语整改见第七节 |

## 三、AI 建议与技术基线冲突记录

| AI 建议 | 冲突点 | 处置 |
| --- | --- | --- |
| 升级到 Spring Boot 3.2 + Jakarta EE 10 | 包名变为 `jakarta.servlet.*`，容器需 Tomcat 10+ | 拒绝，降级并锁定 Spring Boot 2.7.18 + `javax.servlet` |
| 使用 `spring-boot-starter-web` 3.x 与 MyBatis-Plus boot3 starter | 传递依赖引入 Jakarta 体系 | 拒绝，改用 `mybatis-plus-boot-starter` 3.5.7 |
| 升级到 Spring Boot 3 + Tomcat 10 以获得更好性能 | 与 Java EE 8 / javax 课程基线冲突 | 拒绝，继续使用内嵌 Tomcat 9 |

## 四、本人修改示例

- 降级时，AI 尝试排除 `jakarta.annotation-api` 后 Tomcat 9 启动报 `NoClassDefFoundError: javax/annotation/PostConstruct`，因此改用类相同、坐标是 `javax` 的 `javax.annotation-api`，保证依赖树中没有 `jakarta` 制品且应用可正常启动。
- 补充 `thymeleaf-extras-java8time` 依赖，解决 Thymeleaf 3.0 下模板中 `#temporals` 无法解析的问题。
- 将 Java 14+ 的 `switch` 表达式与 `instanceof` 模式匹配改写为 Java 11 语法。

## 五、其他说明

- 实验一至三未使用 AI 编程助手。
- 详细过程与验证截图见 `8个实验报告` 目录下对应报告。

## 六、部署验证记录（实验七、八复验，2026-12-30）

- **构建**：在项目根目录执行 `mvn -q -DskipTests package`，命令无错误输出，生成 `target/tax-system-0.0.1-SNAPSHOT.jar`。
- **启动**：执行 `java -jar target/tax-system-0.0.1-SNAPSHOT.jar`，日志出现 `Tomcat initialized with port(s): 8081 (http)`、`Tomcat started on port(s): 8081 (http) with context path ''`、`Started TaxSystemApplication`。
- **启动验证方式**：访问 `http://localhost:8081/login` 返回 HTTP 200（并以 `curl -I` 核对，`Content-Type: text/html;charset=UTF-8`）。**未新增健康检查接口**，未使用其他探活接口。
- **登录验证**：使用 `admin/123456`、`auditor/123456`、`user/123456` 调用 `POST /doLogin`，均返回 302 并进入各自默认页面（管理员 → `/taxpayer/list`，审核员/纳税人 → `/declaration/list`）。
- **权限验证**：未登录访问 `/` 返回 302 → `/login`；管理员访问 `/taxpayer/list`、`/declaration/list` 均 200；审核员访问 `/taxpayer/list`、`/declaration/add` 均 403，访问 `/declaration/list` 为 200；纳税人访问 `/taxpayer/list`、`/declaration/edit/1`、`/declaration/approve/1` 均 403，访问 `/declaration/list`、`/declaration/add` 为 200。
- **分页验证**：管理员 `/taxpayer/list?pageNum=1&pageSize=2` 与第 2 页均返回 2 行（总 4 条），`/declaration/list?pageNum=1&pageSize=2` 返回 2 行（总 4 条）；纳税人 `/declaration/list` 仅统计其所属企业（`taxpayer_id=1`，共 3 条），第 1 页 2 行、第 2 页 1 行。
- **截图**：`docs/ui-preview` 现有 14 张，未新增或伪造图片；待补清单见 README「界面截图与待补清单」。

## 七、二轮评语整改记录（2026-12-30）

- **SQL 数量核对**：`sql/` 仅有 `sys_taxpayer.sql`、`sys_user.sql`、`biz_declaration.sql`、`biz_audit_record.sql` 共 4 个脚本，未新增第 5 个脚本；README 写清 4 个脚本的执行顺序与 `sys_user.sql` 的初始化数据作用。
- **登录接口核对**：`LoginController` 实际为 `GET /login`（`loginPage()`）与 `POST /doLogin`（`doLogin(...)`），不存在 `/login/submit`；未改动登录接口路径，只在 `docs/接口清单.md` 第九章增加 9.4 登录接口核对说明。
- **演示数据脚本**：未创建 `src/main/resources/static/js/init-demo-data.js`，未使用前端 JS 初始化数据库，也未在 JS 中存放密码。
- **权限核对**：`RoleInterceptor` 的方法级 `@RequireRoles` 优先、无方法级时回退到类级注解；`TaxpayerController` 已是类级 `@RequireRoles({ADMIN})`，方法内没有重复的 `if(role != ADMIN)`，无需再改代码；实测审核员/纳税人访问 `/taxpayer/**` 均返回 403。
- **分页统一**：`TaxpayerController.list`、`DeclarationController.list` 使用 `@RequestParam pageNum/pageSize`，`Page` 对象已在 `TaxpayerServiceImpl.pageTaxpayers`、`DeclarationServiceImpl.pageDeclarations` 中创建，Controller 不再直接 `new Page<>(...)`。
- **Mermaid 检查**：`docs/架构设计说明书.md` 共 3 个 `mermaid` 代码块：第一章流程图 8 个 `subgraph`/8 个 `end`，第五章 `sequenceDiagram` 2 个 `alt`/2 个 `end`，第八章流程图 2 个 `subgraph`/2 个 `end`；3 个代码块均以 ``` 闭合。**第五章有 mermaid（sequenceDiagram），不是“第五章无 mermaid”的情形**。README 新增的“申报单状态流转” `stateDiagram-v2` 代码块也已闭合。
- **文档同步**：更新 `docs/架构设计说明书.md` 的 Service 分页方法、请求链路时序图、`sql/sys_taxpayer.sql` 已提交到 `main`（`ce87d1c`）；更新 `docs/数据库设计说明书.md` 的 D-01 状态；更新 `docs/接口清单.md` 的分页调用方式与 9.4 登录接口核对说明。

## 八、第三轮评语整改与实测（2026-12-30）

- **误判核对（未盲改）**：
  - `docs/架构设计说明书.md` 第五章实际为 `sequenceDiagram`（2 个 `alt`/2 个 `end`），并非 subgraph 视图层；全文 3 个 mermaid 代码块闭合检查：第一章流程图 8 个 `subgraph`/8 个 `end`、第五章 2 个 `alt`/2 个 `end`、第八章 2 个 `subgraph`/2 个 `end`，3 个代码块均以 ``` 闭合，未新增多余 `end`。
  - `LoginController` 实际为 `GET /login`、`POST /doLogin`、`GET /logout`，代码中不存在 `/login/submit`；未改登录路径、未改 `docs/接口清单.md` 第 3 章，第 9.4 节保留并补充实测：`GET /login` 200、`POST /doLogin` 302、登录后 `GET/POST /login/submit` 均 404。
  - 仓库中不存在 `src/main/resources/templates/taxpayer/form.html`、`declaration/approve-result.html`、`DataScopeSupport.filterByTaxpayer`；实际模板为 `taxpayer/edit.html`，`approve` 返回 `redirect:/declaration/list`（没有 approve-result 视图模型需要对接），实际数据过滤在 `DeclarationController.newScopedWrapper`（`DataScopeSupport` 只提供 `label(...)`）。未伪造文件或方法。
  - 现有 4 条纳税人税号的库内实际值均为 18 位统一社会信用代码（如 `91330100MA2B3C4D5G`），并非 15 位数字，模板中也没有 15 位正则；为避免所有既有纳税人档案无法编辑保存，最终规则为“15 位数字或 18 位统一社会信用代码”，14 位、16 位及含字母的非法输入仍拒绝。
- **状态机**：`DeclarationServiceImpl.audit` 在 Service 层校验仅 `status=0` 可审核，状态更新与审核记录写入在同一 `@Transactional` 事务内；Controller 的 approve/reject/audit 只负责转发。实测（临时数据，已清理）：待审核申报单经 `/declaration/audit?result=2` 驳回成功（status=2，审核记录 1 条）；随后 `/declaration/approve/{id}` 被拒绝（status 仍 2、审核记录仍 1 条，flash 提示“审核失败……重新提交”）；纳税人重新提交新申报单后 `/declaration/approve/{id}` 成功（status=1、审核记录 1 条），再 `/declaration/reject/{id}` 被拒绝（status 仍 1、审核记录仍 1 条）。
- **税号校验**：`Taxpayer.taxpayerIdentifyNo` 增加 `@NotBlank` + `@Pattern`，`TaxpayerController.save` 使用 `@Valid` + `BindingResult`，前端 `taxpayer/edit.html` 加入同名 `pattern`。实测：提交 14 位、16 位、含字母的非法税号均返回 HTTP 200 表单页并显示“纳税人识别号必须为15位数字或18位统一社会信用代码”，数据库无新增；15 位 `999999999999999` 新增成功（302）；用非法 14 位税号更新同一记录被拒（200），改为 18 位既有格式更新成功（302）；测试档案已删除。
- **权限与数据范围**：`TaxpayerController` 类级 `@RequireRoles({ADMIN})`，方法内没有重复 `if(role != ADMIN)`；`DeclarationController.newScopedWrapper` 是数据隔离而非接口权限，因此未给 `/declaration/list` 加 `@RequireRoles(ADMIN)`。实测：未登录访问 `/` 为 302 → `/login`；管理员、审核员访问 `/declaration/list` 均 200 且为全局数据（各 4 条），纳税人访问 200 但仅本企业（3 条，页面文案“仅本企业”）；审核员、纳税人访问 `/taxpayer/list` 均 403；审核员访问 `/declaration/add` 403；纳税人访问 `/declaration/edit/1` 403。
- **分页**：管理员 `/taxpayer/list?pageNum=1&pageSize=2` 返回 2 行/共 4 条/第 1/2 页，第 2 页 2 行；管理员、审核员 `/declaration/list?pageNum=1&pageSize=2` 返回 2 行/共 4 条；纳税人 `/declaration/list?pageNum=1&pageSize=2` 共 3 条、第 1 页 2 行、第 2 页 1 行；SQL 日志可见 `LIMIT ?` / `LIMIT ?,?`，参数为 2。
- **构建与单测**：`mvn -q test` 通过 16 个测试（`DeclarationServiceImplTest` 6、`TaxpayerValidationTest` 7、`TaxpayerControllerTest` 3）；`mvn -q -DskipTests package` 退出码 0；启动日志为 Spring Boot 2.7.18 / Spring 5.3.31 / Tomcat 9.0.83，端口 8081。本轮**未新增健康检查接口**；**未重新处理端口冲突**（沿用 `application.yml` 中既有 `server.port: 8081`）。
