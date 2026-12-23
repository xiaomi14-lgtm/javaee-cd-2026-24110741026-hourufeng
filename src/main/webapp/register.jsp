<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>用户注册 - 医疗健康门诊预约服务系统</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body class="auth-page">
<div class="auth-card">
    <h1>用户注册</h1>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">${errorMessage}</div>
    </c:if>
    <form method="post" action="${ctx}/register" onsubmit="return validateRegister()">
        <div class="form-group">
            <label for="username">用户名 <span class="required">*</span></label>
            <input type="text" id="username" name="username" value="${username}" maxlength="50" required>
        </div>
        <div class="form-group">
            <label for="password">密码 <span class="required">*</span></label>
            <input type="password" id="password" name="password" maxlength="50" required>
        </div>
        <div class="form-group">
            <label for="confirmPassword">确认密码 <span class="required">*</span></label>
            <input type="password" id="confirmPassword" name="confirmPassword" maxlength="50" required>
        </div>
        <div class="form-group">
            <label for="realName">真实姓名 <span class="required">*</span></label>
            <input type="text" id="realName" name="realName" value="${realName}" maxlength="50" required>
        </div>
        <div class="form-group">
            <label for="phone">手机号</label>
            <input type="text" id="phone" name="phone" value="${phone}" maxlength="20">
        </div>
        <div class="form-group">
            <label for="role">注册身份</label>
            <select id="role" name="role">
                <option value="PATIENT" <c:if test="${empty role or role eq 'PATIENT'}">selected</c:if>>患者</option>
                <option value="ADMIN" <c:if test="${role eq 'ADMIN'}">selected</c:if>>管理员</option>
            </select>
        </div>
        <button type="submit" class="btn btn-primary btn-block">注册</button>
    </form>
    <p class="auth-tip">已有账号？<a href="${ctx}/login.jsp">返回登录</a></p>
</div>
<script src="${ctx}/js/app.js"></script>
</body>
</html>
