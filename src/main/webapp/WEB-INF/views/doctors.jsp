<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${department.name} - 医生列表"/>
<%@ include file="common/header.jspf" %>

<div class="page-head">
    <h2 class="page-title">${department.name} - 医生列表</h2>
    <a class="btn" href="${ctx}/departments">返回科室列表</a>
</div>
<p class="muted">科室位置：${department.location}</p>

<c:choose>
    <c:when test="${empty doctors}">
        <p class="empty-tip">该科室暂无医生。</p>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead>
            <tr>
                <th>姓名</th>
                <th>职称</th>
                <th>擅长领域</th>
                <th>联系电话</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="doc" items="${doctors}">
                <tr>
                    <td>${doc.name}</td>
                    <td>${doc.title}</td>
                    <td>${doc.specialty}</td>
                    <td>${doc.phone}</td>
                    <td>
                        <c:if test="${not sessionScope.loginUser.admin}">
                            <a class="btn btn-primary"
                               href="${ctx}/appointment/new?departmentId=${department.id}&doctorId=${doc.id}">预约该医生</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="common/footer.jspf" %>
