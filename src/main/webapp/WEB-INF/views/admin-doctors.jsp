<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="医生管理"/>
<%@ include file="common/header.jspf" %>

<div class="page-head">
    <h2 class="page-title">医生管理</h2>
    <a class="btn btn-primary" href="${ctx}/admin/doctors?action=new">新增医生</a>
</div>

<c:choose>
    <c:when test="${empty doctors}">
        <p class="empty-tip">暂无医生，请点击“新增医生”。</p>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead>
            <tr>
                <th>编号</th>
                <th>姓名</th>
                <th>所属科室</th>
                <th>职称</th>
                <th>擅长领域</th>
                <th>联系电话</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="doc" items="${doctors}">
                <tr>
                    <td>${doc.id}</td>
                    <td>${doc.name}</td>
                    <td>${doc.departmentName}</td>
                    <td>${doc.title}</td>
                    <td>${doc.specialty}</td>
                    <td>${doc.phone}</td>
                    <td class="actions">
                        <a class="btn" href="${ctx}/admin/doctors?action=edit&id=${doc.id}">修改</a>
                        <form method="post" action="${ctx}/admin/doctors" class="inline-form"
                              onsubmit="return confirm('删除医生将同时删除其预约记录，确定继续吗？')">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${doc.id}">
                            <button type="submit" class="btn btn-danger">删除</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="common/footer.jspf" %>
