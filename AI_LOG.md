# AI_LOG.md

本文件记录本次由 AI 生成/修改的内容，便于追溯。

## 任务

在现有 Maven 项目 `health-service` 中，从零搭建「医疗健康门诊预约服务系统」：
Servlet + JSP + JDBC + MySQL，Jakarta EE 11（`jakarta.*`），JDK 11，外部独立 Tomcat 10.1.53，禁止 Spring Boot。

## 生成时间

2026-12-23

## 一、构建配置

| 文件 | 说明 |
| --- | --- |
| `pom.xml` | 重写为 `war` 打包；补充 `jakarta.servlet-api 6.1.0`（provided）、`jakarta.servlet.jsp-api 3.1.1`（provided）、JSTL 3.0（`jakarta.servlet.jsp.jstl-api` + `org.glassfish.web:jakarta.servlet.jsp.jstl`）、`mysql:mysql-connector-java:8.0.33`；配置 `maven-war-plugin`、`maven-compiler-plugin`（source/target 11，UTF-8），`finalName=health-service` |
| `src/main/resources/db.properties` | 新增数据库连接配置（url / username / password / driver） |

## 二、数据库脚本

| 文件 | 说明 |
| --- | --- |
| `db/init.sql` | 新建 `health_service` 库；创建 `user`、`department`、`doctor`、`appointment` 四张表（含主键、唯一索引、外键 `ON DELETE CASCADE`）；插入初始管理员/患者账号、4 个科室、5 名医生、1 条示例预约 |

## 三、Java 代码

### 实体类 `com.health.entity`

- `User.java`：用户（id、username、password、realName、phone、role、createTime），含 `ROLE_PATIENT`/`ROLE_ADMIN` 常量与 `isAdmin()`/`isPatient()`
- `Department.java`：科室（id、name、description、location、createTime）
- `Doctor.java`：医生（id、name、departmentId、departmentName、title、specialty、phone、createTime）
- `Appointment.java`：预约（id、userId、doctorId、departmentId、appointDate、timeSlot、remark、status、createTime，及关联展示字段 patientName/doctorName/departmentName、`getStatusText()`）

### 工具类 `com.health.util`

- `DBUtil.java`：读取 `db.properties` 加载驱动，提供 `getConnection()` 与静默关闭资源的 `close(...)` 方法

### DAO 层 `com.health.dao`

- `UserDao.java`：`findByUsername`、`findById`、`insert`
- `DepartmentDao.java`：`findAll`、`findById`、`findByName`、`insert`、`update`、`delete`
- `DoctorDao.java`：`findAll`、`findByDepartmentId`、`findById`、`insert`、`update`、`delete`（联表带出科室名称）
- `AppointmentDao.java`：`findByUserId`、`findAll`、`insert`、`existsActive`（重复预约校验）、`cancel`（仅本人可取消）

### Servlet 层 `com.health.servlet`

- `BaseServlet.java`：公共基类，统一 UTF-8 编码、`currentUser`、`requireLogin`、`requireAdmin`、`parseLong`、`trim`、`isBlank`、`forward`、`handleError`
- `RegisterServlet.java`（`/register`）：注册，含用户名/密码/手机号/角色校验与重名校验
- `LoginServlet.java`（`/login`）：登录，校验账号密码，登录后重建 session，按角色跳转
- `LogoutServlet.java`（`/logout`）：退出登录
- `DepartmentServlet.java`（`/departments`）：查看所有科室
- `DoctorServlet.java`（`/doctors`）：按科室查看医生
- `AppointmentServlet.java`（`/appointment/*`）：`/new` 预约表单与提交、`/list` 我的预约、`/cancel` 取消预约；含日期、时段、医生归属、重复预约等校验
- `AdminDepartmentServlet.java`（`/admin/departments`）：科室列表、新增、修改、删除
- `AdminDoctorServlet.java`（`/admin/doctors`）：医生列表、新增、修改、删除
- `AdminAppointmentServlet.java`（`/admin/appointments`）：查看全部预约记录

## 四、前端页面与静态资源

| 文件 | 说明 |
| --- | --- |
| `src/main/webapp/index.jsp` | 入口页，按登录状态与角色跳转 |
| `src/main/webapp/login.jsp` | 登录页 |
| `src/main/webapp/register.jsp` | 注册页 |
| `src/main/webapp/WEB-INF/views/common/header.jspf` | 公共头部（导航、提示信息） |
| `src/main/webapp/WEB-INF/views/common/footer.jspf` | 公共底部 |
| `src/main/webapp/WEB-INF/views/departments.jsp` | 科室列表 |
| `src/main/webapp/WEB-INF/views/doctors.jsp` | 科室下医生列表 |
| `src/main/webapp/WEB-INF/views/appointment-form.jsp` | 预约表单 |
| `src/main/webapp/WEB-INF/views/my-appointments.jsp` | 我的预约记录 |
| `src/main/webapp/WEB-INF/views/admin-departments.jsp` | 管理员-科室列表 |
| `src/main/webapp/WEB-INF/views/admin-department-form.jsp` | 管理员-科室新增/修改表单 |
| `src/main/webapp/WEB-INF/views/admin-doctors.jsp` | 管理员-医生列表 |
| `src/main/webapp/WEB-INF/views/admin-doctor-form.jsp` | 管理员-医生新增/修改表单 |
| `src/main/webapp/WEB-INF/views/admin-appointments.jsp` | 管理员-全部预约记录 |
| `src/main/webapp/WEB-INF/views/error.jsp` | 统一错误页 |
| `src/main/webapp/css/style.css` | 全站样式 |
| `src/main/webapp/js/app.js` | 登录/注册/预约前端表单校验 |
| `src/main/webapp/WEB-INF/web.xml` | 欢迎页、404/500/异常统一错误页、session 超时 30 分钟 |

## 五、清理

- 删除脚手架示例文件 `src/main/java/com/demo/healthservice/HelloServlet.java` 及 `com/demo` 目录
- 删除临时文件 `filelist.txt`

## 六、文档

- `README.md`：项目介绍、数据库初始化、Tomcat 部署运行步骤、访问地址
- `AI_LOG.md`：本文件

## 七、验证

- 执行 `mvn -DskipTests clean package` 编译打包成功，生成 `target/health-service.war`
