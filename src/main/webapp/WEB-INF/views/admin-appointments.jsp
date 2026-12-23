<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="全部预约记录"/>
<%@ include file="common/header.jspf" %>

<h2 class="page-title">全部预约记录</h2>

<c:choose>
    <c:when test="${empty appointments}">
        <p class="empty-tip">暂无预约记录。</p>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead>
            <tr>
                <th>预约编号</th>
                <th>患者</th>
                <th>科室</th>
                <th>医生</th>
                <th>预约日期</th>
                <th>时段</th>
                <th>备注</th>
                <th>状态</th>
                <th>创建时间</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="a" items="${appointments}">
                <tr>
                    <td>${a.id}</td>
                    <td>${a.patientName}</td>
                    <td>${a.departmentName}</td>
                    <td>${a.doctorName}</td>
                    <td>${a.appointDate}</td>
                    <td>${a.timeSlot}</td>
                    <td>${a.remark}</td>
                    <td><span class="badge badge-${a.status}">${a.statusText}</span></td>
                    <td>${a.createTime}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="common/footer.jspf" %>
