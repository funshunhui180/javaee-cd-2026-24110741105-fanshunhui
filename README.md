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
- `docs/ui-preview`：系统界面预览截图
- `8个实验报告`：8 次课程实验报告（docx）
- `pom.xml`：Maven 依赖与构建配置
- `AI_LOG.md`：AI 工具使用留痕记录
- `README.md`：项目说明

## 主要功能

- 纳税人管理：纳税人信息的新增、编辑、删除、列表查询（管理员）
- 申报管理：申报单填写、编辑、删除、列表查询（管理员 / 纳税人；纳税人仅能查看本企业数据，编辑与删除仅管理员）
- 申报审核：审核通过 / 驳回并记录审核意见，审核记录留痕（审核员）
- 登录与权限：基于 Session 的登录拦截，`@RequireRoles` 注解与 URL 规则的角色权限控制（管理员 / 审核员 / 纳税人）

## 运行与部署说明

1. 安装 JDK 11 及以上（本机环境为 JDK 21，已验证）、Maven 3.8+、MySQL 8。**Tomcat 9 已内嵌在应用中，无需单独安装，也不需要使用 WAR 部署。**
2. 初始化数据库：
   - 先创建数据库：`CREATE DATABASE tax_system DEFAULT CHARACTER SET utf8mb4;`
   - 再依次执行 `sql` 目录下的 4 个脚本（共 4 个，含 `sys_user.sql`）：
    1. `sys_taxpayer.sql`：创建纳税人表；
    2. `sys_user.sql`：创建用户表 `sys_user`，初始化 `admin`（管理员）、`auditor`（审核员）、`user`（纳税人）3 个账号，密码均为 `123456`，其中 `user` 关联纳税人 `ID=1`；
    3. `biz_declaration.sql`：创建申报业务表；
    4. `biz_audit_record.sql`：创建审核记录表。
   - 命令行方式示例：`mysql -uroot -p tax_system < sql/sys_taxpayer.sql`
   - `sys_user.sql` 会初始化 3 个账号：`admin`（管理员）、`auditor`（审核员）、`user`（纳税人），密码均为 `123456`。其中 `user` 账号关联纳税人 ID=1，新建数据库后由管理员新增的第一条纳税人记录即为 id=1。
3. 修改 `src/main/resources/application.yml` 中的数据库连接配置（地址、端口、库名、用户名、密码）。密码支持通过环境变量 `DB_PASSWORD` 覆盖（默认值为 `root`），部署时无需修改源码。
4. 启动方式（任选其一）：
   - 开发模式：`mvn spring-boot:run`
   - 打包后运行：`mvn clean package`，然后执行 `java -jar target/tax-system-0.0.1-SNAPSHOT.jar`
   - 在 IDE 中直接运行主类 `com.example.tax.TaxSystemApplication`
5. 启动成功后访问：http://localhost:8081/login （端口 8081 配置在 `application.yml` 中）。

## AI 使用说明

本课程允许使用 AI 编程辅助工具。项目中 AI 使用情况已在 `AI_LOG.md` 中如实记录，包括使用工具、用途、采纳内容及人工修改说明。实验一至三未使用 AI 编程助手（纯手工完成）；实验四至八的 AI 辅助内容均经本人核对与调整后采用，核心业务与设计均由本人确认。
