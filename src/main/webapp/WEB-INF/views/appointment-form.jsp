<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="提交预约"/>
<%@ include file="common/header.jspf" %>

<h2 class="page-title">提交预约</h2>

<form method="post" action="${ctx}/appointment/new" class="form-card" onsubmit="return validateAppointment()">
    <div class="form-group">
        <label for="departmentId">选择科室 <span class="required">*</span></label>
        <select id="departmentId" name="departmentId" required
                onchange="location.href='${ctx}/appointment/new?departmentId=' + this.value">
            <option value="">-- 请选择科室 --</option>
            <c:forEach var="d" items="${departments}">
                <option value="${d.id}" <c:if test="${selectedDepartmentId eq d.id}">selected</c:if>>${d.name}</option>
            </c:forEach>
        </select>
    </div>

    <div class="form-group">
        <label for="doctorId">选择医生 <span class="required">*</span></label>
        <select id="doctorId" name="doctorId" required>
            <option value="">-- 请选择医生 --</option>
            <c:forEach var="doc" items="${doctors}">
                <option value="${doc.id}" <c:if test="${param.doctorId eq doc.id}">selected</c:if>>
                    ${doc.name}（${doc.title}）
                </option>
            </c:forEach>
        </select>
        <c:if test="${empty doctors}">
            <p class="hint">请先选择科室，再选择该科室下的医生。</p>
        </c:if>
    </div>

    <div class="form-group">
        <label for="appointDate">预约日期 <span class="required">*</span></label>
        <input type="date" id="appointDate" name="appointDate" min="${today}" required>
    </div>

    <div class="form-group">
        <label>预约时段 <span class="required">*</span></label>
        <label class="radio"><input type="radio" name="timeSlot" value="上午" checked> 上午</label>
        <label class="radio"><input type="radio" name="timeSlot" value="下午"> 下午</label>
    </div>

    <div class="form-group">
        <label for="remark">备注 / 症状描述</label>
        <textarea id="remark" name="remark" rows="3" maxlength="255"></textarea>
    </div>

    <div class="form-actions">
        <button type="submit" class="btn btn-primary">提交预约</button>
        <a class="btn" href="${ctx}/appointment/list">查看我的预约</a>
    </div>
</form>

<%@ include file="common/footer.jspf" %>
