# 医疗健康门诊预约服务系统 架构与数据库设计文档

| 项目 | 内容 |
| --- | --- |
| 项目名称 | 医疗健康门诊预约服务系统（health-service） |
| 文档版本 | V1.0 |
| 编写日期 | 2026-12-24 |
| 对应代码基线 | `c8ced05` |
| 技术基线 | JDK 11 · Jakarta EE 11 · Tomcat 10.1.53 · MySQL 8.x · 原生 JDBC |
| 关联文档 | `REQUIREMENT.md`（需求）、`README.md`（部署）、`AI_LOG.md`（生成留痕） |

---

## 1. 架构概述

系统采用**经典 MVC 三层架构**（表现层 / 控制层 / 数据访问层）+ 实体层 + 工具层，不使用任何 Web 框架，仅依赖 Jakarta Servlet 规范与原生 JDBC。整体是**单体 WAR 应用**，部署在外部独立 Tomcat 容器中，通过 JDBC 直连 MySQL。

设计目标：

1. 结构清晰、层次单一职责，便于教学演示与逐层讲解。
2. 零框架依赖，降低环境门槛，所有行为可追溯到 Servlet API 与 SQL。
3. 公共能力（编码、鉴权、参数解析、错误处理、转发）集中到 `BaseServlet`，避免重复代码。
4. 数据库约束与应用层校验双重保障数据一致性。

---

## 2. 总体架构

```mermaid
flowchart TB
    subgraph Client["客户端（浏览器 Chrome / Edge）"]
        B1["JSP 页面 + JSTL 渲染"]
        B2["css/style.css · js/app.js 前端校验"]
    end

    subgraph Tomcat["Tomcat 10.1.53（Jakarta EE 11 容器）"]
        direction TB
        subgraph Web["表现层 src/main/webapp"]
            W1["index.jsp / login.jsp / register.jsp"]
            W2["WEB-INF/views/*.jsp（仅可转发访问）"]
            W3["WEB-INF/web.xml（欢迎页 / 错误页 / session 30min）"]
        end
        subgraph Ctrl["控制层 com.health.servlet"]
            C0["BaseServlet（编码·鉴权·参数·转发·错误）"]
            C1["RegisterServlet / LoginServlet / LogoutServlet"]
            C2["DepartmentServlet / DoctorServlet"]
            C3["AppointmentServlet"]
            C4["AdminDepartmentServlet / AdminDoctorServlet / AdminAppointmentServlet"]
        end
        subgraph DAO["数据访问层 com.health.dao"]
            D1["UserDao"]
            D2["DepartmentDao"]
            D3["DoctorDao"]
            D4["AppointmentDao"]
        end
        subgraph Core["实体层 / 工具层"]
            E1["entity: User / Department / Doctor / Appointment"]
            U1["util: DBUtil（驱动加载·连接·资源释放·shutdown）"]
            U2["util: AppContextListener（应用停止清理）"]
        end
    end

    subgraph DB["MySQL 8.x · health_service"]
        T1[("user")]
        T2[("department")]
        T3[("doctor")]
        T4[("appointment")]
    end

    B1 -->|"HTTP 请求 / 表单提交"| Ctrl
    B2 -.->|"提交前校验"| B1
    Web -.->|"Servlet forward"| Ctrl
    Ctrl -->|"调用 DAO"| DAO
    DAO -->|"JDBC PreparedStatement"| DB
    DAO -->|"映射"| E1
    DAO -->|"getConnection / close"| U1
    U2 -.->|"contextDestroyed"| U1
    D1 --> T1
    D2 --> T2
    D3 --> T3
    D4 --> T4
    T2 -->|"1:N · ON DELETE CASCADE"| T3
    T1 -->|"1:N · CASCADE"| T4
    T3 -->|"1:N · CASCADE"| T4
    T2 -->|"1:N · CASCADE"| T4
```

### 2.1 分层职责

| 层次 | 包 / 目录 | 职责 | 禁止事项 |
| --- | --- | --- | --- |
| 表现层 | `src/main/webapp/**` | 页面渲染、表单收集、前端基础校验、导航 | 禁止写 Java 脚本片段（`<% %>`）、禁止直接访问数据库 |
| 控制层 | `com.health.servlet` | 接收请求、参数校验、调用 DAO、组织数据、决定转发/重定向 | 禁止内嵌 SQL |
| 数据访问层 | `com.health.dao` | 拼装 SQL、参数绑定、结果集映射为实体 | 禁止处理 HTTP 对象、禁止做页面跳转 |
| 实体层 | `com.health.entity` | 承载数据，提供状态常量与展示辅助方法 | 禁止依赖 Servlet API |
| 工具层 | `com.health.util` | 数据库连接与资源释放、应用生命周期清理 | 禁止承载业务规则 |

### 2.2 包结构

```
src/main/java/com/health/
├── entity/
│   ├── User.java            # id, username, password, realName, phone, role, createTime；ROLE_PATIENT/ROLE_ADMIN；isAdmin()/isPatient()
│   ├── Department.java      # id, name, description, location, createTime
│   ├── Doctor.java          # id, name, departmentId, departmentName(联表), title, specialty, phone, createTime
│   └── Appointment.java     # id, userId, doctorId, departmentId, appointDate, timeSlot, remark, status,
│                            # patientName/doctorName/departmentName(联表), getStatusText()
├── dao/
│   ├── UserDao.java         # findByUsername, findById, insert
│   ├── DepartmentDao.java   # findAll, findById, findByName, insert, update, delete
│   ├── DoctorDao.java       # findAll, findByDepartmentId, findById, insert, update, delete（LEFT JOIN department）
│   └── AppointmentDao.java  # findByUserId, findAll, insert, existsActive, cancel（三表 LEFT JOIN）
├── servlet/
│   ├── BaseServlet.java             # service() 统一 UTF-8；currentUser/requireLogin/requireAdmin；parseLong/trim/isBlank；forward/handleError
│   ├── RegisterServlet.java         # /register
│   ├── LoginServlet.java            # /login（重建 session）
│   ├── LogoutServlet.java           # /logout
│   ├── DepartmentServlet.java       # /departments
│   ├── DoctorServlet.java           # /doctors?departmentId=
│   ├── AppointmentServlet.java      # /appointment/*（new | list | cancel）
│   ├── AdminDepartmentServlet.java  # /admin/departments（list | new | edit | save | delete）
│   ├── AdminDoctorServlet.java      # /admin/doctors（list | new | edit | save | delete）
│   └── AdminAppointmentServlet.java # /admin/appointments
└── util/
    ├── DBUtil.java                  # static 块读 db.properties + Class.forName；getConnection；close 重载；shutdown
    └── AppContextListener.java      # @WebListener，contextDestroyed → DBUtil.shutdown()
```

### 2.3 请求映射表

| URL 模式 | 方法 | Servlet | 权限 |
| --- | --- | --- | --- |
| `/`（welcome-file） | GET | `index.jsp` | 按登录状态重定向 |
| `/login`、`/login.jsp` | GET / POST | `LoginServlet` | 公开 |
| `/register`、`/register.jsp` | GET / POST | `RegisterServlet` | 公开 |
| `/logout` | GET | `LogoutServlet` | 已登录 |
| `/departments` | GET | `DepartmentServlet` | 已登录 |
| `/doctors` | GET | `DoctorServlet` | 已登录 |
| `/appointment/new` | GET / POST | `AppointmentServlet` | 已登录 |
| `/appointment/list` | GET | `AppointmentServlet` | 已登录 |
| `/appointment/cancel` | POST | `AppointmentServlet` | 已登录（仅本人） |
| `/admin/departments` | GET / POST | `AdminDepartmentServlet` | 管理员 |
| `/admin/doctors` | GET / POST | `AdminDoctorServlet` | 管理员 |
| `/admin/appointments` | GET | `AdminAppointmentServlet` | 管理员 |

---

## 3. 部署架构

```mermaid
flowchart LR
    U["用户浏览器"] -->|"HTTP :8080"| T["Tomcat 10.1.53<br/>webapps/health-service<br/>（war 解包目录）"]
    T -->|"JDBC :3306"| M[("MySQL 8.x<br/>health_service 库")]
    T --- C["src/main/resources/db.properties<br/>（打入 WEB-INF/classes）"]
    J["JDK 11 运行环境"] --- T
```

| 要素 | 说明 |
| --- | --- |
| 构建产物 | `target/health-service.war`（`finalName=health-service`） |
| 部署方式 | 复制 WAR 到 `TOMCAT_HOME/webapps/`，或 IDEA 配置外部 Tomcat 的 war exploded |
| 上下文路径 | `/health-service` |
| 容器提供 | `jakarta.servlet-api 6.1.0`、`jakarta.servlet.jsp-api 3.1.1`（`provided` 作用域） |
| 随 WAR 打包 | JSTL 3.0（api + glassfish 实现）、`mysql-connector-java 8.0.33` |
| 配置外置化程度 | 数据库连接串在 `db.properties`（需重新打包生效），其余在 `web.xml` |
| 单点风险 | 应用与数据库均为单实例，无集群、无负载均衡（教学规模可接受） |

---

## 4. 关键流程设计

### 4.1 预约提交流程（含三层校验）

```mermaid
sequenceDiagram
    autonumber
    participant P as 患者浏览器
    participant F as appointment-form.jsp
    participant S as AppointmentServlet
    participant DD as DoctorDao / DepartmentDao
    participant AD as AppointmentDao
    participant DB as MySQL

    P->>F: 打开 GET /appointment/new
    F->>DD: findAll() 加载科室
    F->>DD: findByDepartmentId() 联动医生
    DD->>DB: SELECT ...
    DB-->>P: 渲染表单（today 作为日期下界）
    P->>P: js/app.js validateAppointment() 前端校验
    P->>S: POST /appointment/new（科室/医生/日期/时段/备注）
    S->>S: requireLogin（session 取 loginUser）
    S->>S: 参数校验（日期格式、不早于今天、时段枚举、备注长度）
    S->>DD: findById(doctorId)
    DD-->>S: Doctor
    S->>S: 校验医生存在且 departmentId 一致
    S->>AD: existsActive(userId, doctorId, date, slot)
    AD->>DB: SELECT COUNT(*) ... status='BOOKED'
    DB-->>AD: 0 / n
    alt 校验通过
        S->>AD: insert(appointment)（status=BOOKED）
        AD->>DB: INSERT INTO appointment
        S->>S: session.flashMessage = "预约成功！"
        S-->>P: 302 → /appointment/list（PRG 防重复提交）
    else 校验失败
        S->>S: 回填 departments / doctors / 已填值
        S-->>P: forward appointment-form.jsp + errorMessage
    end
```

### 4.2 登录与鉴权流程

```mermaid
sequenceDiagram
    autonumber
    participant B as 浏览器
    participant L as LoginServlet
    participant U as UserDao
    participant S as Session
    participant A as BaseServlet 子类（受保护资源）

    B->>L: POST /login（username, password）
    L->>U: findByUsername(username)
    U-->>L: User 或 null
    alt 账号密码匹配
        L->>S: invalidate() 旧 session（防会话固定）
        L->>S: 新建 session，setAttribute("loginUser", user)
        L-->>B: 302（ADMIN→/admin/departments，PATIENT→/departments）
    else 不匹配或为空
        L-->>B: forward login.jsp + "用户名或密码错误"
    end

    B->>A: GET /admin/departments
    A->>S: getAttribute("loginUser")
    alt 无用户
        A-->>B: 302 /login.jsp
    else 非管理员
        A-->>B: 403 + error.jsp（"无权限访问"）
    else 管理员
        A-->>B: forward admin-departments.jsp
    end
```

### 4.3 关键设计决策

| 设计点 | 方案 | 原因 |
| --- | --- | --- |
| 控制器复用 | 抽象 `BaseServlet`，`service()` 统一设置 UTF-8 | 避免每个 Servlet 重复编码与鉴权代码 |
| 多动作路由 | `AppointmentServlet` 用 `@WebServlet("/appointment/*")` + `getPathInfo()`；管理端用 `?action=` | 无需引入框架即可实现一个 Servlet 多动作 |
| 提交后跳转 | PRG + `session.flashMessage` | 刷新不重复提交，提示只显示一次 |
| 视图保护 | 业务 JSP 全部放在 `WEB-INF/views`，只通过 `forward()` 访问 | 防止绕过 Servlet 直接打开页面导致无数据/越权 |
| 错误处理 | 三处兜底：Servlet `handleError()`、`web.xml` 的 404/500/Throwable 错误页 | 任何异常都落到友好中文页面，不输出堆栈 |
| 权限校验 | 双层：URL 级 `requireAdmin()` + 数据级 `WHERE user_id=?` | 前者挡功能，后者挡数据越权（如取消他人预约） |
| 状态变更 | 取消用 `UPDATE ... WHERE id=? AND user_id=? AND status='BOOKED'` | 一条语句同时完成鉴权、幂等与状态机校验 |
| 数据加载 | 预约列表由 SQL `LEFT JOIN` 三表带出姓名，不在 Java 中循环查询 | 避免 N+1 查询 |
| 连接管理 | `DBUtil` 每次 `DriverManager.getConnection`，DAO 在 `finally` 中 `close` | 实现简单；**无连接池**，并发能力有限（见 8.2） |
| 生命周期清理 | `@WebListener` 在应用停止时 `shutdown()` 驱动与清理线程 | 消除 Tomcat 热部署的 JDBC 内存泄漏告警 |

---

## 5. 数据库设计

### 5.1 ER 图

```mermaid
erDiagram
    USER ||--o{ APPOINTMENT : "提交"
    DEPARTMENT ||--o{ DOCTOR : "拥有"
    DEPARTMENT ||--o{ APPOINTMENT : "被预约"
    DOCTOR ||--o{ APPOINTMENT : "接诊"

    USER {
        bigint id PK "自增主键"
        varchar username UK "登录名，唯一"
        varchar password "登录密码"
        varchar real_name "真实姓名"
        varchar phone "手机号，可空"
        varchar role "PATIENT / ADMIN"
        datetime create_time "创建时间"
    }

    DEPARTMENT {
        bigint id PK "自增主键"
        varchar name UK "科室名称，唯一"
        varchar description "科室简介"
        varchar location "科室位置"
        datetime create_time "创建时间"
    }

    DOCTOR {
        bigint id PK "自增主键"
        varchar name "医生姓名"
        bigint department_id FK "所属科室"
        varchar title "职称"
        varchar specialty "擅长领域"
        varchar phone "联系电话"
        datetime create_time "创建时间"
    }

    APPOINTMENT {
        bigint id PK "自增主键"
        bigint user_id FK "患者用户"
        bigint doctor_id FK "医生"
        bigint department_id FK "科室（冗余）"
        date appoint_date "预约日期"
        varchar time_slot "上午 / 下午"
        varchar remark "备注"
        varchar status "BOOKED / CANCELLED / FINISHED"
        datetime create_time "创建时间"
    }
```

### 5.2 表结构明细

#### 5.2.1 `user` 用户表

| 字段 | 类型 | 允许空 | 默认值 | 约束 / 说明 |
| --- | --- | --- | --- | --- |
| `id` | BIGINT | 否 | AUTO_INCREMENT | 主键 |
| `username` | VARCHAR(50) | 否 | — | 登录名；唯一索引 `uk_user_username` |
| `password` | VARCHAR(100) | 否 | — | 登录密码（当前明文，待改造为哈希） |
| `real_name` | VARCHAR(50) | 否 | — | 真实姓名 |
| `phone` | VARCHAR(20) | 是 | NULL | 手机号，应用层校验 `^1[3-9]\d{9}$` |
| `role` | VARCHAR(20) | 否 | `'PATIENT'` | 角色：`PATIENT` 患者 / `ADMIN` 管理员 |
| `create_time` | DATETIME | 否 | `CURRENT_TIMESTAMP` | 创建时间 |

索引：`PRIMARY KEY (id)`、`UNIQUE uk_user_username (username)`。

#### 5.2.2 `department` 科室表

| 字段 | 类型 | 允许空 | 默认值 | 约束 / 说明 |
| --- | --- | --- | --- | --- |
| `id` | BIGINT | 否 | AUTO_INCREMENT | 主键 |
| `name` | VARCHAR(50) | 否 | — | 科室名称；唯一索引 `uk_department_name` |
| `description` | VARCHAR(255) | 是 | NULL | 科室简介，应用层限 255 字符 |
| `location` | VARCHAR(100) | 是 | NULL | 科室位置，如"门诊楼1层101" |
| `create_time` | DATETIME | 否 | `CURRENT_TIMESTAMP` | 创建时间 |

索引：`PRIMARY KEY (id)`、`UNIQUE uk_department_name (name)`。

#### 5.2.3 `doctor` 医生表

| 字段 | 类型 | 允许空 | 默认值 | 约束 / 说明 |
| --- | --- | --- | --- | --- |
| `id` | BIGINT | 否 | AUTO_INCREMENT | 主键 |
| `name` | VARCHAR(50) | 否 | — | 医生姓名 |
| `department_id` | BIGINT | 否 | — | 所属科室；外键 `fk_doctor_department` → `department(id)`，`ON DELETE CASCADE` |
| `title` | VARCHAR(50) | 是 | NULL | 职称（主任医师/副主任医师/主治医师等） |
| `specialty` | VARCHAR(255) | 是 | NULL | 擅长领域 |
| `phone` | VARCHAR(20) | 是 | NULL | 联系电话，应用层校验手机号格式 |
| `create_time` | DATETIME | 否 | `CURRENT_TIMESTAMP` | 创建时间 |

索引：`PRIMARY KEY (id)`、`KEY idx_doctor_department (department_id)`。

#### 5.2.4 `appointment` 预约表

| 字段 | 类型 | 允许空 | 默认值 | 约束 / 说明 |
| --- | --- | --- | --- | --- |
| `id` | BIGINT | 否 | AUTO_INCREMENT | 主键 |
| `user_id` | BIGINT | 否 | — | 患者；外键 `fk_appointment_user` → `user(id)`，`ON DELETE CASCADE` |
| `doctor_id` | BIGINT | 否 | — | 医生；外键 `fk_appointment_doctor` → `doctor(id)`，`ON DELETE CASCADE` |
| `department_id` | BIGINT | 否 | — | 科室（冗余字段）；外键 `fk_appointment_department` → `department(id)`，`ON DELETE CASCADE` |
| `appoint_date` | DATE | 否 | — | 预约日期，应用层校验不早于当天 |
| `time_slot` | VARCHAR(20) | 是 | NULL | 时段：`上午` / `下午` |
| `remark` | VARCHAR(255) | 是 | NULL | 备注/症状描述，应用层限 255 字符 |
| `status` | VARCHAR(20) | 否 | `'BOOKED'` | `BOOKED` 已预约 / `CANCELLED` 已取消 / `FINISHED` 已完成（预留） |
| `create_time` | DATETIME | 否 | `CURRENT_TIMESTAMP` | 创建时间 |

索引：
- `PRIMARY KEY (id)`
- `KEY idx_appointment_user (user_id)` —— 支撑"我的预约"
- `KEY idx_appointment_doctor (doctor_id)` —— 支撑医生维度统计/校验
- `KEY idx_appointment_department (department_id)`

### 5.3 约束与级联影响

| 外键 | 从表 → 主表 | 删除主表记录的后果 |
| --- | --- | --- |
| `fk_doctor_department` | `doctor.department_id` → `department.id` | 删除科室 → 该科室所有医生被删除 |
| `fk_appointment_user` | `appointment.user_id` → `user.id` | 删除用户 → 其全部预约被删除 |
| `fk_appointment_doctor` | `appointment.doctor_id` → `doctor.id` | 删除医生 → 其全部预约被删除（含已被科室级联删除的医生） |
| `fk_appointment_department` | `appointment.department_id` → `department.id` | 删除科室 → 该科室全部预约被删除 |

**级联风险提示：** 删除一个科室会通过两条路径（`doctor` 与 `appointment`）清除数据，属于不可逆操作；管理界面应二次确认，生产环境建议改为逻辑删除。

**数据一致性说明：** `appointment` 同时保存 `doctor_id` 与 `department_id`，存在冗余。数据库无法保证"医生属于该科室"，由 `AppointmentServlet` 在写入前校验 `doctor.departmentId == departmentId` 兜住。若后续医生可调科，需同步修复历史预约的 `department_id`。

### 5.4 字符集与引擎

- 数据库、表、连接均为 `utf8mb4` / `utf8mb4_general_ci`，支持中文与 emoji。
- 全部表 `ENGINE=InnoDB`，以支持事务与外键约束。
- 连接串附加 `useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true`，避免中文乱码与时区偏移。

### 5.5 初始化脚本要点（`db/init.sql`）

1. `DROP DATABASE IF EXISTS health_service;` → `CREATE DATABASE` → `USE`：**可重复执行**，每次重置为初始状态。
2. 建表顺序：`user` → `department` → `doctor` → `appointment`（满足外键依赖）。
3. 初始数据：2 个账号、4 个科室、5 名医生、1 条示例预约（`CURDATE()` 上午，状态 `BOOKED`）。
4. 执行方式：`mysql -u root -p < db/init.sql`。

> 注意：脚本含 `DROP DATABASE`，**不得**在有真实数据的库上重复执行。

---

## 6. 安全设计

| 层面 | 措施 | 代码位置 |
| --- | --- | --- |
| SQL 注入 | 全部 `PreparedStatement` 参数绑定，无 SQL 拼接 | 4 个 DAO |
| 认证 | session 保存 `loginUser`；登录成功重建 session 防会话固定 | `LoginServlet` |
| 授权（功能） | `requireLogin()` / `requireAdmin()` 统一拦截；非管理员返回 403 | `BaseServlet` |
| 授权（数据） | 查询/更新均带 `user_id = 当前用户` | `AppointmentDao.findByUserId/cancel` |
| 会话管理 | `session-timeout = 30` 分钟；退出即 `invalidate()` | `web.xml`、`LogoutServlet` |
| 信息泄露 | 登录失败统一文案；错误页不输出 SQL/堆栈；服务端日志记录真实原因 | `LoginServlet`、`BaseServlet.handleError` |
| 直接访问防护 | 业务 JSP 位于 `WEB-INF/views`，只能转发 | 目录结构 |
| 编码安全 | 请求/响应统一 UTF-8，避免编码型注入 | `BaseServlet.service` |
| 资源泄漏 | DAO 在 `finally` 关闭 `ResultSet/Statement/Connection`；应用停止注销驱动 | `DBUtil`、`AppContextListener` |

**当前缺口（须在下一版修复，与 `REQUIREMENT.md` 7.1 一致）：** 密码明文存储、注册可自选管理员角色、JSP 输出未转义（XSS）、无 CSRF token、无登录失败次数限制。

---

## 7. 性能与可扩展性

### 7.1 当前性能特征

| 项 | 现状 |
| --- | --- |
| 连接获取 | 每次请求新建物理连接（`DriverManager`），无池化 |
| 典型查询次数 | 科室列表 1 次；预约表单 2 次；提交预约 3 次（医生、重复校验、插入） |
| 索引覆盖 | 主键、用户名唯一、科室名唯一、三张外键索引均已建立 |
| 分页 | 无，列表全量返回 |
| 缓存 | 无（科室等低频变更数据可加缓存） |

### 7.2 扩展路径

1. **连接池**：引入 HikariCP 或在 `context.xml` 配置 JNDI DataSource，`DBUtil.getConnection()` 改为从池取连接。
2. **分页**：列表接口增加 `page`/`size`，SQL 用 `LIMIT ?, ?`，页面增加分页条。
3. **号源模型**：新增 `schedule(id, doctor_id, work_date, time_slot, total, booked)`，预约前用 `UPDATE ... SET booked = booked + 1 WHERE booked < total` 原子扣减，替代当前"无余量"逻辑。
4. **状态机闭环**：增加管理员"标记完成"或每日定时任务把过期 `BOOKED` 置 `FINISHED`。
5. **前后端分离演进**：控制层可平滑替换为 JSON 接口（返回 `application/json`），JSP 层换成静态页面，DAO 与实体层无需改动——这是当前分层最大的收益。
6. **可观测性**：以 SLF4J + Logback 替换 `ServletContext.log`，记录请求耗时与慢 SQL。

---

## 8. 配置与环境

| 配置项 | 文件 | 说明 |
| --- | --- | --- |
| 数据库连接 | `src/main/resources/db.properties` | `jdbc.driver/url/username/password`，打入 `WEB-INF/classes`，修改后需重新打包 |
| 欢迎页 | `src/main/webapp/WEB-INF/web.xml` | `index.jsp` |
| 错误页 | 同上 | 404 / 500 / `java.lang.Throwable` → `/WEB-INF/views/error.jsp` |
| 会话超时 | 同上 | 30 分钟 |
| 构建 | `pom.xml` | JDK 11、`war`、`finalName=health-service`、JUnit 5（test 作用域） |

**环境要求：** JDK 11+、Maven 3.6+、Tomcat 10.1.x、MySQL 8.x。Tomcat 9 及以下因 `jakarta.*` 与 `javax.*` 不兼容**无法运行**。

---

## 9. 演进路线（建议）

| 阶段 | 目标 | 关键任务 |
| --- | --- | --- |
| V1.1 安全加固 | 消除高危缺陷 | 密码 BCrypt、注册禁用 ADMIN 自选、`<c:out>` 转义、CSRF token |
| V1.2 工程化 | 可持续维护 | 连接池、分页、SLF4J 日志、JUnit 覆盖 DAO 与校验 |
| V1.3 业务完善 | 贴近真实门诊 | 排班号源、状态机闭环、预约提醒 |
| V2.0 架构升级 | 支撑更大规模 | 接口化（JSON API）、可选引入 Spring Boot 与 MyBatis |

---

## 附录 A：与文档体系的对应关系

| 文档 | 作用 |
| --- | --- |
| `README.md` | 项目简介、完整表结构速查、数据库初始化、部署运行、常见问题、提交规范 |
| `REQUIREMENT.md` | 角色权限、13 个功能需求及逐字段校验规则、非功能需求、验收标准、已知限制 |
| `ARCHITECTURE.md` | 分层架构图、部署架构、关键时序、设计决策、ER 图与表结构、安全与扩展设计 |
| `AI_LOG.md` | AI 生成/修改留痕，按文件维度记录 |

> （注：部分内容由豆包 AI 生成）