<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${empty department.id ? '新增科室' : '修改科室'}"/>
<%@ include file="common/header.jspf" %>

<h2 class="page-title">${empty department.id ? '新增科室' : '修改科室'}</h2>

<form method="post" action="${ctx}/admin/departments" class="form-card">
    <input type="hidden" name="action" value="save">
    <c:if test="${not empty department.id}">
        <input type="hidden" name="id" value="${department.id}">
    </c:if>

    <div class="form-group">
        <label for="name">科室名称 <span class="required">*</span></label>
        <input type="text" id="name" name="name" value="${department.name}" maxlength="50" required>
    </div>
    <div class="form-group">
        <label for="description">科室简介</label>
        <textarea id="description" name="description" rows="3" maxlength="255">${department.description}</textarea>
    </div>
    <div class="form-group">
        <label for="location">科室位置</label>
        <input type="text" id="location" name="location" value="${department.location}" maxlength="100">
    </div>

    <div class="form-actions">
        <button type="submit" class="btn btn-primary">保存</button>
        <a class="btn" href="${ctx}/admin/departments">返回列表</a>
    </div>
</form>

<%@ include file="common/footer.jspf" %>
