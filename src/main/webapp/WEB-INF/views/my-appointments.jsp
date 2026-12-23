<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="我的预约"/>
<%@ include file="common/header.jspf" %>

<div class="page-head">
    <h2 class="page-title">我的预约记录</h2>
    <a class="btn btn-primary" href="${ctx}/appointment/new">新建预约</a>
</div>

<c:choose>
    <c:when test="${empty appointments}">
        <p class="empty-tip">您还没有预约记录。</p>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead>
            <tr>
                <th>预约编号</th>
                <th>科室</th>
                <th>医生</th>
                <th>预约日期</th>
                <th>时段</th>
                <th>备注</th>
                <th>状态</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="a" items="${appointments}">
                <tr>
                    <td>${a.id}</td>
                    <td>${a.departmentName}</td>
                    <td>${a.doctorName}</td>
                    <td>${a.appointDate}</td>
                    <td>${a.timeSlot}</td>
                    <td>${a.remark}</td>
                    <td>
                        <span class="badge badge-${a.status}">${a.statusText}</span>
                    </td>
                    <td>
                        <c:if test="${a.status eq 'BOOKED'}">
                            <form method="post" action="${ctx}/appointment/cancel" class="inline-form"
                                  onsubmit="return confirm('确定要取消该预约吗？')">
                                <input type="hidden" name="id" value="${a.id}">
                                <button type="submit" class="btn btn-danger">取消预约</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="common/footer.jspf" %>
