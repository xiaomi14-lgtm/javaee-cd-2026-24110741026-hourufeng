<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="科室管理"/>
<%@ include file="common/header.jspf" %>

<div class="page-head">
    <h2 class="page-title">科室管理</h2>
    <a class="btn btn-primary" href="${ctx}/admin/departments?action=new">新增科室</a>
</div>

<c:choose>
    <c:when test="${empty departments}">
        <p class="empty-tip">暂无科室，请点击“新增科室”。</p>
    </c:when>
    <c:otherwise>
        <table class="table">
            <thead>
            <tr>
                <th>编号</th>
                <th>科室名称</th>
                <th>简介</th>
                <th>位置</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="d" items="${departments}">
                <tr>
                    <td>${d.id}</td>
                    <td>${d.name}</td>
                    <td>${d.description}</td>
                    <td>${d.location}</td>
                    <td class="actions">
                        <a class="btn" href="${ctx}/admin/departments?action=edit&id=${d.id}">修改</a>
                        <form method="post" action="${ctx}/admin/departments" class="inline-form"
                              onsubmit="return confirm('删除科室将同时删除其下医生和预约，确定继续吗？')">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${d.id}">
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
