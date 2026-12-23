<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>用户登录 - 医疗健康门诊预约服务系统</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body class="auth-page">
<div class="auth-card">
    <h1>用户登录</h1>
    <c:if test="${not empty sessionScope.flashMessage}">
        <div class="alert alert-success">${sessionScope.flashMessage}</div>
        <c:remove var="flashMessage" scope="session"/>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">${errorMessage}</div>
    </c:if>
    <form method="post" action="${ctx}/login" onsubmit="return validateLogin()">
        <div class="form-group">
            <label for="username">用户名</label>
            <input type="text" id="username" name="username" value="${username}" maxlength="50" required>
        </div>
        <div class="form-group">
            <label for="password">密码</label>
            <input type="password" id="password" name="password" maxlength="50" required>
        </div>
        <button type="submit" class="btn btn-primary btn-block">登录</button>
    </form>
    <p class="auth-tip">还没有账号？<a href="${ctx}/register.jsp">立即注册</a></p>
    <p class="auth-tip muted">测试账号：admin / admin123（管理员），patient / patient123（患者）</p>
</div>
<script src="${ctx}/js/app.js"></script>
</body>
</html>
