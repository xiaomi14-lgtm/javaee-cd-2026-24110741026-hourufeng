# 医疗健康门诊预约服务系统（health-service）

基于 **Servlet + JSP + JDBC + MySQL** 的医疗健康门诊预约服务系统，采用 **Jakarta EE 11** 规范（`jakarta.*` 命名空间），运行于外部独立 **Tomcat 10.1.53**，**不使用 Spring Boot**。

## 一、项目介绍

### 角色与功能

| 角色 | 功能 |
| --- | --- |
| 患者 | 注册/登录、查看所有科室、按科室查看医生、选择科室/医生/日期提交预约、查看并取消自己的预约记录 |
| 管理员 | 注册/登录、新增/修改/删除科室、新增/修改/删除医生、查看全部预约记录 |

### 技术栈

- JDK 11
- Jakarta Servlet 6.1 / JSP 3.1 / JSTL 3.0
- JDBC + MySQL 8.x（`mysql-connector-java 8.0.33`）
- Maven（`war` 打包）
- Tomcat 10.1.53（外部独立部署）

### 目录结构

```
health-service
├── db/
│   └── init.sql                     数据库初始化脚本（建库建表 + 初始数据）
├── pom.xml
├── README.md
├── AI_LOG.md
└── src/main/
    ├── java/com/health/
    │   ├── entity/                  实体类：User、Department、Doctor、Appointment
    │   ├── dao/                     DAO 层：UserDao、DepartmentDao、DoctorDao、AppointmentDao
    │   ├── servlet/                 Servlet 层：登录注册、科室、医生、预约、管理员管理
    │   └── util/                    JDBC 工具类：DBUtil
    ├── resources/
    │   └── db.properties            数据库连接配置
    └── webapp/
        ├── index.jsp                入口页（按登录状态跳转）
        ├── login.jsp / register.jsp 登录、注册页
        ├── css/style.css            样式
        ├── js/app.js                前端表单校验
        └── WEB-INF/
            ├── web.xml
            └── views/               业务页面（JSP）
```

### 数据表

| 表名 | 说明 |
| --- | --- |
| `user` | 用户表（`role`：`PATIENT` 患者 / `ADMIN` 管理员） |
| `department` | 科室表 |
| `doctor` | 医生表（外键关联科室） |
| `appointment` | 预约表（外键关联用户、医生、科室） |

## 二、数据库初始化

1. 启动本机 MySQL（8.x），确认端口 3306 可用。
2. 执行初始化脚本（会先 `DROP DATABASE IF EXISTS health_service` 再重建）：

```bash
mysql -u root -p < db/init.sql
```

或在 MySQL 客户端中执行：

```sql
source E:/LIBRARY/health-service/db/init.sql;
```

3. 修改数据库连接配置 `src/main/resources/db.properties`，按本机实际情况填写：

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

## 三、Tomcat 部署运行步骤

### 方式一：Maven 打包后手动部署（推荐）

1. 在项目根目录执行打包：

```bash
mvn clean package -DskipTests
```

2. 生成 `target/health-service.war`。
3. 将 `health-service.war` 复制到 Tomcat 的 `webapps` 目录：

```bash
copy target\health-service.war D:\apache-tomcat-10.1.53\webapps\
```

4. 启动 Tomcat：

```bash
D:\apache-tomcat-10.1.53\bin\startup.bat
```

（Linux/macOS 使用 `bin/startup.sh`）

5. 浏览器访问：

```
http://localhost:8080/health-service/
```

### 方式二：IDEA 中配置外部 Tomcat 运行

1. `Run` → `Edit Configurations` → `+` → `Tomcat Server` → `Local`。
2. `Application server` 选择本机 Tomcat 10.1.53 安装目录。
3. `Deployment` 标签页 → `+` → `Artifact` → 选择 `health-service:war exploded`。
4. `Application context` 设置为 `/health-service`。
5. 点击运行，访问 `http://localhost:8080/health-service/`。

### 访问地址与主要入口

| 页面 | 地址 |
| --- | --- |
| 首页（自动跳转） | http://localhost:8080/health-service/ |
| 登录 | http://localhost:8080/health-service/login.jsp |
| 注册 | http://localhost:8080/health-service/register.jsp |
| 科室列表（患者） | http://localhost:8080/health-service/departments |
| 提交预约（患者） | http://localhost:8080/health-service/appointment/new |
| 我的预约（患者） | http://localhost:8080/health-service/appointment/list |
| 科室管理（管理员） | http://localhost:8080/health-service/admin/departments |
| 医生管理（管理员） | http://localhost:8080/health-service/admin/doctors |
| 全部预约（管理员） | http://localhost:8080/health-service/admin/appointments |

## 四、注意事项

- 所有 Servlet 相关代码均使用 `jakarta.*` 包，**不可**在 Tomcat 9 及以下版本运行，必须使用 Tomcat 10.1.x。
- `jakarta.servlet-api`、`jakarta.servlet.jsp-api` 为 `provided` 作用域，由 Tomcat 提供；JSTL 与 MySQL 驱动会打入 WAR。
- 若启动时报数据库连接失败，请检查 MySQL 是否启动、`db.properties` 账号密码是否正确、`health_service` 库是否已初始化。
- 删除科室会级联删除该科室下的医生与预约记录；删除医生会级联删除其预约记录（数据库外键 `ON DELETE CASCADE`）。
