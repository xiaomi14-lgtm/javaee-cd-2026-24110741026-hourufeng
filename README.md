# 医疗健康门诊预约服务系统（health-service）

基于 **Servlet + JSP + JDBC + MySQL** 的医疗健康门诊预约服务系统，采用 **Jakarta EE 11** 规范（`jakarta.*` 命名空间），运行于外部独立 **Tomcat 10.1.53**，**不使用 Spring Boot**。

## 文档索引

| 文档 | 内容 |
| --- | --- |
| [`README.md`](README.md) | 项目简介、表结构速查、数据库初始化、部署运行、常见问题、提交规范 |
| [`REQUIREMENT.md`](REQUIREMENT.md) | 需求规格说明书：角色权限矩阵、13 个功能需求与逐字段校验规则、非功能需求、验收标准、已知限制 |
| [`ARCHITECTURE.md`](ARCHITECTURE.md) | 架构与数据库设计：分层/部署架构图、关键时序图、ER 图与完整表结构、设计决策、安全与扩展设计 |
| [`AI_LOG.md`](AI_LOG.md) | AI 生成/修改留痕（按文件维度记录） |

---

## 一、项目介绍

### 1.1 角色与功能

| 角色 | 功能 |
| --- | --- |
| 患者（`PATIENT`） | 注册/登录、查看所有科室、按科室查看医生、选择科室/医生/日期提交预约、查看并取消自己的预约记录 |
| 管理员（`ADMIN`） | 注册/登录、新增/修改/删除科室、新增/修改/删除医生、查看全部预约记录 |

### 1.2 核心业务规则

1. 预约日期**不得早于当天**；时段只能是 **上午 / 下午**。
2. 同一患者对**同一医生、同一日期、同一时段**不能重复预约（仅校验状态为 `BOOKED` 的记录）。
3. 提交预约时必须校验**医生属于所选科室**，防止前端篡改科室参数。
4. 取消预约仅限**本人**且状态为 `BOOKED` 的预约，取消后状态变为 `CANCELLED`，记录保留。
5. 删除科室会**级联删除**该科室下的医生与其预约；删除医生会级联删除其预约（数据库外键 `ON DELETE CASCADE`）。
6. 未登录访问业务页面跳转登录页；患者访问 `/admin/*` 返回 403。

### 1.3 技术栈

- JDK 11
- Jakarta Servlet 6.1 / JSP 3.1 / JSTL 3.0
- JDBC + MySQL 8.x（`mysql-connector-java 8.0.33`）
- Maven（`war` 打包，`finalName=health-service`）
- Tomcat 10.1.53（外部独立部署）

### 1.4 目录结构

```
health-service
├── db/
│   └── init.sql                     数据库初始化脚本（建库建表 + 初始数据）
├── pom.xml
├── README.md                        本文件
├── REQUIREMENT.md                   需求规格说明书
├── ARCHITECTURE.md                  架构与数据库设计文档
├── AI_LOG.md                        AI 生成/修改留痕
└── src/main/
    ├── java/com/health/
    │   ├── entity/                  实体类：User、Department、Doctor、Appointment
    │   ├── dao/                     DAO 层：UserDao、DepartmentDao、DoctorDao、AppointmentDao
    │   ├── servlet/                 Servlet 层：登录注册、科室、医生、预约、管理员管理、BaseServlet
    │   └── util/                    DBUtil（JDBC 工具）、AppContextListener（应用停止清理）
    ├── resources/
    │   └── db.properties            数据库连接配置
    └── webapp/
        ├── index.jsp                入口页（按登录状态跳转）
        ├── login.jsp / register.jsp 登录、注册页
        ├── css/style.css            样式
        ├── js/app.js                前端表单校验
        └── WEB-INF/
            ├── web.xml              欢迎页、错误页、session 超时
            └── views/               业务页面（JSP，只能由 Servlet 转发访问）
```

---

## 二、数据表

数据库：`health_service`，字符集 `utf8mb4`，引擎 `InnoDB`，共 4 张表。完整 DDL 见 [`db/init.sql`](db/init.sql)，ER 图与设计说明见 [`ARCHITECTURE.md`](ARCHITECTURE.md#5-数据库设计)。

### 2.1 表关系

```
department 1 ──< N doctor
department 1 ──< N appointment
doctor     1 ──< N appointment
user       1 ──< N appointment
```

> `appointment` 同时保存 `doctor_id` 与 `department_id`（冗余），"医生属于该科室"由应用层校验保证。

### 2.2 `user` 用户表

| 字段 | 类型 | 允许空 | 默认值 | 约束 / 说明 |
| --- | --- | --- | --- | --- |
| `id` | BIGINT | 否 | AUTO_INCREMENT | 主键 |
| `username` | VARCHAR(50) | 否 | — | 登录用户名，唯一索引 `uk_user_username` |
| `password` | VARCHAR(100) | 否 | — | 登录密码（当前明文存储，待改造） |
| `real_name` | VARCHAR(50) | 否 | — | 真实姓名 |
| `phone` | VARCHAR(20) | 是 | NULL | 手机号，应用层校验 `^1[3-9]\d{9}$` |
| `role` | VARCHAR(20) | 否 | `'PATIENT'` | `PATIENT` 患者 / `ADMIN` 管理员 |
| `create_time` | DATETIME | 否 | `CURRENT_TIMESTAMP` | 创建时间 |

索引：`PRIMARY KEY(id)`、`UNIQUE uk_user_username(username)`。

### 2.3 `department` 科室表

| 字段 | 类型 | 允许空 | 默认值 | 约束 / 说明 |
| --- | --- | --- | --- | --- |
| `id` | BIGINT | 否 | AUTO_INCREMENT | 主键 |
| `name` | VARCHAR(50) | 否 | — | 科室名称，唯一索引 `uk_department_name`，应用层限 50 字符 |
| `description` | VARCHAR(255) | 是 | NULL | 科室简介，应用层限 255 字符 |
| `location` | VARCHAR(100) | 是 | NULL | 科室位置，如"门诊楼1层101"，应用层限 100 字符 |
| `create_time` | DATETIME | 否 | `CURRENT_TIMESTAMP` | 创建时间 |

索引：`PRIMARY KEY(id)`、`UNIQUE uk_department_name(name)`。

### 2.4 `doctor` 医生表

| 字段 | 类型 | 允许空 | 默认值 | 约束 / 说明 |
| --- | --- | --- | --- | --- |
| `id` | BIGINT | 否 | AUTO_INCREMENT | 主键 |
| `name` | VARCHAR(50) | 否 | — | 医生姓名，必填，限 50 字符 |
| `department_id` | BIGINT | 否 | — | 所属科室，**外键** `fk_doctor_department` → `department(id)`，**`ON DELETE CASCADE`** |
| `title` | VARCHAR(50) | 是 | NULL | 职称（主任医师 / 副主任医师 / 主治医师等） |
| `specialty` | VARCHAR(255) | 是 | NULL | 擅长领域，限 255 字符 |
| `phone` | VARCHAR(20) | 是 | NULL | 联系电话，填写时校验手机号格式 |
| `create_time` | DATETIME | 否 | `CURRENT_TIMESTAMP` | 创建时间 |

索引：`PRIMARY KEY(id)`、`KEY idx_doctor_department(department_id)`。

### 2.5 `appointment` 预约表

| 字段 | 类型 | 允许空 | 默认值 | 约束 / 说明 |
| --- | --- | --- | --- | --- |
| `id` | BIGINT | 否 | AUTO_INCREMENT | 主键 |
| `user_id` | BIGINT | 否 | — | 患者，**外键** `fk_appointment_user` → `user(id)`，`ON DELETE CASCADE` |
| `doctor_id` | BIGINT | 否 | — | 医生，**外键** `fk_appointment_doctor` → `doctor(id)`，`ON DELETE CASCADE` |
| `department_id` | BIGINT | 否 | — | 科室（冗余），**外键** `fk_appointment_department` → `department(id)`，`ON DELETE CASCADE` |
| `appoint_date` | DATE | 否 | — | 预约日期，应用层校验不早于当天 |
| `time_slot` | VARCHAR(20) | 是 | NULL | 预约时段：`上午` / `下午` |
| `remark` | VARCHAR(255) | 是 | NULL | 备注 / 症状描述，应用层限 255 字符 |
| `status` | VARCHAR(20) | 否 | `'BOOKED'` | `BOOKED` 已预约 / `CANCELLED` 已取消 / `FINISHED` 已完成（预留） |
| `create_time` | DATETIME | 否 | `CURRENT_TIMESTAMP` | 创建时间 |

索引：`PRIMARY KEY(id)`、`idx_appointment_user(user_id)`、`idx_appointment_doctor(doctor_id)`、`idx_appointment_department(department_id)`。

### 2.6 外键与级联行为一览

| 外键名 | 从表.字段 → 主表.字段 | 删除主表记录的影响 |
| --- | --- | --- |
| `fk_doctor_department` | `doctor.department_id` → `department.id` | 该科室下所有医生被删除 |
| `fk_appointment_user` | `appointment.user_id` → `user.id` | 该用户所有预约被删除 |
| `fk_appointment_doctor` | `appointment.doctor_id` → `doctor.id` | 该医生所有预约被删除 |
| `fk_appointment_department` | `appointment.department_id` → `department.id` | 该科室所有预约被删除 |

> ⚠️ 删除科室是**不可逆**的高风险操作，会通过上述两条路径连带清除医生与预约数据，操作前请确认或先备份。

---

## 三、数据库初始化

1. 启动本机 MySQL（8.x），确认端口 3306 可用。
2. 在项目根目录执行初始化脚本（脚本会先 `DROP DATABASE IF EXISTS health_service` 再重建，**可重复执行，但会清空数据**）：

```bash
mysql -u root -p < db/init.sql
```

或在 MySQL 客户端中执行：

```sql
source /path/to/health-service/db/init.sql;
```

3. 验证初始化结果：

```sql
USE health_service;
SHOW TABLES;                              -- 应看到 user / department / doctor / appointment
SELECT COUNT(*) FROM department;          -- 应为 4
SELECT COUNT(*) FROM doctor;              -- 应为 5
```

4. 修改数据库连接配置 `src/main/resources/db.properties`，按本机实际情况填写（修改后需重新打包）：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/health_service?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=123456
```

### 初始账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 患者 | `patient` | `patient123` |

### 初始业务数据

| 科室 | 医生 | 职称 | 擅长领域 |
| --- | --- | --- | --- |
| 内科（门诊楼1层101） | 李医生 | 主任医师 | 高血压、糖尿病等慢性病管理 |
| 内科 | 王医生 | 主治医师 | 呼吸系统疾病 |
| 外科（门诊楼2层201） | 赵医生 | 副主任医师 | 普外科手术 |
| 儿科（门诊楼1层105） | 钱医生 | 主治医师 | 小儿呼吸道感染 |
| 口腔科（门诊楼3层301） | 孙医生 | 主治医师 | 牙体牙髓病治疗 |

另含 1 条示例预约：患者 `patient` 预约李医生当日"上午"，备注"近期血压偏高，需要复诊"，状态 `BOOKED`。

---

## 四、Tomcat 部署运行步骤

### 方式一：Maven 打包后手动部署（推荐）

1. 在项目根目录执行打包：

```bash
mvn clean package -DskipTests
```

2. 生成 `target/health-service.war`。
3. 将 `health-service.war` 复制到 Tomcat 的 `webapps` 目录：

```bash
# Windows
copy target\health-service.war D:\apache-tomcat-10.1.53\webapps\
# Linux / macOS
cp target/health-service.war /opt/apache-tomcat-10.1.53/webapps/
```

4. 启动 Tomcat：

```bash
D:\apache-tomcat-10.1.53\bin\startup.bat      # Windows
/opt/apache-tomcat-10.1.53/bin/startup.sh     # Linux / macOS
```

5. 浏览器访问 `http://localhost:8080/health-service/`。

### 方式二：IDEA 中配置外部 Tomcat 运行

1. `Run` → `Edit Configurations` → `+` → `Tomcat Server` → `Local`。
2. `Application server` 选择本机 Tomcat 10.1.53 安装目录。
3. `Deployment` 标签页 → `+` → `Artifact` → 选择 `health-service:war exploded`。
4. `Application context` 设置为 `/health-service`。
5. 点击运行，访问 `http://localhost:8080/health-service/`。

### 访问地址与主要入口

| 页面 | 地址 | 权限 |
| --- | --- | --- |
| 首页（自动跳转） | http://localhost:8080/health-service/ | 公开 |
| 登录 | http://localhost:8080/health-service/login.jsp | 公开 |
| 注册 | http://localhost:8080/health-service/register.jsp | 公开 |
| 科室列表（患者） | http://localhost:8080/health-service/departments | 登录 |
| 科室医生列表 | http://localhost:8080/health-service/doctors?departmentId=1 | 登录 |
| 提交预约（患者） | http://localhost:8080/health-service/appointment/new | 登录 |
| 我的预约（患者） | http://localhost:8080/health-service/appointment/list | 登录 |
| 科室管理（管理员） | http://localhost:8080/health-service/admin/departments | 管理员 |
| 医生管理（管理员） | http://localhost:8080/health-service/admin/doctors | 管理员 |
| 全部预约（管理员） | http://localhost:8080/health-service/admin/appointments | 管理员 |

---

## 五、常见问题（FAQ）

| 现象 | 原因与处理 |
| --- | --- |
| 启动报 `ClassNotFoundException: jakarta.servlet.*` | Tomcat 版本过低，必须使用 **Tomcat 10.1.x**（`jakarta.*`）；9 及以下用的是 `javax.*` |
| 页面 404 | WAR 未正确部署或上下文路径不对；确认 `webapps/health-service/` 已解包，URL 带 `/health-service/` |
| 数据库连接失败 | 依次检查：MySQL 是否启动、3306 端口是否被占、`db.properties` 账号密码、`health_service` 库是否已初始化 |
| 中文乱码 | 确认库/表为 `utf8mb4`，连接串带 `characterEncoding=utf8`，JSP 页 `pageEncoding="UTF-8"` |
| 时间差 8 小时 | 连接串需带 `serverTimezone=Asia/Shanghai` |
| 表不存在 / `Unknown database` | 未执行 `db/init.sql`，或连接到了错误的库名 |
| 删除科室后医生和预约都没了 | 外键 `ON DELETE CASCADE` 的预期行为，详见 [2.6](#26-外键与级联行为一览) |
| 热部署时日志出现 JDBC 驱动未注销警告 | 已由 `AppContextListener` 调用 `DBUtil.shutdown()` 处理；若仍出现请确认监听器未被注释 |

---

## 六、注意事项

- 所有 Servlet 相关代码均使用 `jakarta.*` 包，**不可**在 Tomcat 9 及以下版本运行，必须使用 Tomcat 10.1.x。
- `jakarta.servlet-api`、`jakarta.servlet.jsp-api` 为 `provided` 作用域，由 Tomcat 提供；JSTL 与 MySQL 驱动会打入 WAR。
- 业务 JSP 均位于 `WEB-INF/views` 下，只能通过 Servlet 转发访问，直接输入 URL 会 404，这是有意的安全设计。
- 删除科室会级联删除该科室下的医生与预约记录；删除医生会级联删除其预约记录（数据库外键 `ON DELETE CASCADE`）。
- 当前版本已知待改进项（密码明文、注册可自选管理员、JSP 输出未转义、无连接池/分页等）详列于 [`REQUIREMENT.md` 第 7 章](REQUIREMENT.md#7-已知限制与后续迭代)。

---

## 七、提交规范

采用 Conventional Commits 风格，格式：`<type>(<scope>): <简述>`。

| type | 用途 | 示例 |
| --- | --- | --- |
| `feat` | 新功能 | `feat: 完成患者预约提交功能` |
| `fix` | 缺陷修复 | `fix: 修复预约日期早于今天仍可提交的问题` |
| `docs` | 文档变更 | `docs: 补充需求规格说明书第 3 章` |
| `refactor` | 重构（不改行为） | `refactor: 抽取 BaseServlet 公共鉴权方法` |
| `style` | 格式/样式 | `style: 统一 JSP 缩进与注释` |
| `chore` | 构建、配置、依赖 | `chore: 升级 mysql-connector-java 至 8.0.33` |
| `test` | 测试相关 | `test: 增加 AppointmentDao 重复预约校验用例` |

约定：

1. 一次提交只做一件事，避免 `Initial commit` 这类无法追溯的提交信息。
2. 文档与代码同步提交，例如改表结构时同时提交 `db/init.sql`、`README.md`、`ARCHITECTURE.md`。
3. 提交前确认 `mvn clean package` 能通过。

---

## 八、版本记录

| 版本 | 日期 | 说明 |
| --- | --- | --- |
| V1.0 | 2026-12-23 | 系统首次提交：四表建库脚本、实体/DAO/Servlet 三层实现、患者端与管理端页面（提交 `c8ced05`） |
| V1.1（文档） | 2026-12-24 | 补齐 `REQUIREMENT.md`、`ARCHITECTURE.md`；完善 README 表结构、FAQ 与提交规范 |

> （注：部分内容由豆包 AI 生成）