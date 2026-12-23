<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="科室列表"/>
<%@ include file="common/header.jspf" %>

<h2 class="page-title">全部科室</h2>

<c:choose>
    <c:when test="${empty departments}">
        <p class="empty-tip">暂无科室信息。</p>
    </c:when>
    <c:otherwise>
        <div class="card-grid">
            <c:forEach var="d" items="${departments}">
                <div class="card">
                    <h3>${d.name}</h3>
                    <p class="muted">${d.description}</p>
                    <p class="meta">位置：${d.location}</p>
                    <div class="card-actions">
                        <a class="btn btn-primary" href="${ctx}/doctors?departmentId=${d.id}">查看医生</a>
                        <c:if test="${not sessionScope.loginUser.admin}">
                            <a class="btn" href="${ctx}/appointment/new?departmentId=${d.id}">预约</a>
                        </c:if>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="common/footer.jspf" %>
