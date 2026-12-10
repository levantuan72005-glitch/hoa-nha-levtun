<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:if test="${not empty sessionScope.flash}">
    <div class="container mt-3">
        <div class="alert alert-${empty sessionScope.flashType ? "info" : sessionScope.flashType} mb-0" role="alert">
            <c:out value="${sessionScope.flash}"/>
        </div>
    </div>
    <c:remove var="flash" scope="session"/>
    <c:remove var="flashType" scope="session"/>
</c:if>
