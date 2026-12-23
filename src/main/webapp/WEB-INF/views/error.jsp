<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="操作失败"/>
<%@ include file="common/header.jspf" %>

<div class="error-box">
    <h2>操作失败</h2>
    <p class="error-text">
        <c:choose>
            <c:when test="${not empty errorMessage}">${errorMessage}</c:when>
            <c:otherwise>系统发生未知错误，请稍后重试。</c:otherwise>
        </c:choose>
    </p>
    <div class="form-actions">
        <a class="btn btn-primary" href="${ctx}/departments">返回首页</a>
        <a class="btn" href="javascript:history.back()">返回上一页</a>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
