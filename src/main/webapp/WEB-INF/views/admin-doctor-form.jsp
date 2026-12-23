<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${empty doctor.id ? '新增医生' : '修改医生'}"/>
<%@ include file="common/header.jspf" %>

<h2 class="page-title">${empty doctor.id ? '新增医生' : '修改医生'}</h2>

<form method="post" action="${ctx}/admin/doctors" class="form-card">
    <input type="hidden" name="action" value="save">
    <c:if test="${not empty doctor.id}">
        <input type="hidden" name="id" value="${doctor.id}">
    </c:if>

    <div class="form-group">
        <label for="name">医生姓名 <span class="required">*</span></label>
        <input type="text" id="name" name="name" value="${doctor.name}" maxlength="50" required>
    </div>
    <div class="form-group">
        <label for="departmentId">所属科室 <span class="required">*</span></label>
        <select id="departmentId" name="departmentId" required>
            <option value="">-- 请选择科室 --</option>
            <c:forEach var="d" items="${departments}">
                <option value="${d.id}" <c:if test="${doctor.departmentId eq d.id}">selected</c:if>>${d.name}</option>
            </c:forEach>
        </select>
    </div>
    <div class="form-group">
        <label for="title">职称</label>
        <input type="text" id="title" name="title" value="${doctor.title}" maxlength="50">
    </div>
    <div class="form-group">
        <label for="specialty">擅长领域</label>
        <textarea id="specialty" name="specialty" rows="3" maxlength="255">${doctor.specialty}</textarea>
    </div>
    <div class="form-group">
        <label for="phone">联系电话</label>
        <input type="text" id="phone" name="phone" value="${doctor.phone}" maxlength="20">
    </div>

    <div class="form-actions">
        <button type="submit" class="btn btn-primary">保存</button>
        <a class="btn" href="${ctx}/admin/doctors">返回列表</a>
    </div>
</form>

<%@ include file="common/footer.jspf" %>
