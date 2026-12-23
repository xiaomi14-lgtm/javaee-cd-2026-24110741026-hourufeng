<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${not empty sessionScope.loginUser}">
        <c:choose>
            <c:when test="${sessionScope.loginUser.admin}">
                <c:redirect url="/admin/departments"/>
            </c:when>
            <c:otherwise>
                <c:redirect url="/departments"/>
            </c:otherwise>
        </c:choose>
    </c:when>
    <c:otherwise>
        <c:redirect url="/login.jsp"/>
    </c:otherwise>
</c:choose>
