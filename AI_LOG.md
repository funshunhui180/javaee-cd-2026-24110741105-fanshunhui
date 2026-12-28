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
| 实验五 | AI 编程助手（DeepSeek Harness） | 个人项目核心业务闭环、部署 | 采纳用环境变量 `DB_PASSWORD` 外置数据库密码；采纳端口冲突时修改 `server.port` 的排查思路 | 本地验证通过；拒绝 AI 建议升级 Spring Boot 3 + Tomcat 10（强制 `jakarta.*`） |
| 实验六 | AI 编程助手（DeepSeek Harness） | 搭档项目环境问题排查（非业务代码） | 设置 `CATALINA_HOME`、清理重复的代理环境变量 | 本机执行验证有效后采纳，不涉及业务代码与依赖 |
| 实验七 | AI 编程助手（DeepSeek Harness） | 个人项目部署加固 | 可执行 jar + 内嵌 Tomcat 9.0.83 启动；显式配置 `server.port: 8081`、`context-path: /`；`DB_PASSWORD` 覆盖默认密码 | 启动日志显示 `Tomcat started on port(s): 8081` 与 `Started TaxSystemApplication`，并用独立的 `curl -I http://localhost:8081/login` 验证返回 200；两条建议均与 Java EE 8 / javax 基线一致 |
| 实验八 | AI 编程助手（DeepSeek Harness） | 仓库说明与实际项目一致性核对 | 修正 README 中的部署方式（内嵌 Tomcat 9，无需外置 Tomcat/WAR）、JDK 版本说明与 docs 内容描述；修正 `sql/sys_taxpayer.sql` 中与实体类不一致的列名 | 逐项对照 `pom.xml`、Java 源码与数据库表结构核对；其余内容由本人确认 |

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
