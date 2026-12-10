<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span>&gt;</span><span>Đặt lại mật khẩu</span>
    </nav>
    <div class="fs-auth">
        <h1>Đặt lại mật khẩu</h1>
        <p class="fs-auth-note">Nhập email đã đăng ký, Hoa nhà LevTun sẽ gửi hướng dẫn đặt lại mật khẩu cho bạn.</p>
        <c:if test="${not empty error_forgot}">
            <div class="alert alert-danger py-2"><c:out value="${error_forgot}"/></div>
        </c:if>
        <c:if test="${not empty success_forgot}">
            <div class="alert alert-success py-2"><c:out value="${success_forgot}"/></div>
        </c:if>
        <form action="${ctx}/forgot-password" method="post">
            <div class="fs-field">
                <label for="forgotEmail">Email <span>*</span></label>
                <input id="forgotEmail" type="email" name="email" maxlength="100" required
                       value="<c:out value="${forgot_email}"/>" autocomplete="email"/>
            </div>
            <button type="submit" class="fs-btn fs-auth-submit">Gửi</button>
        </form>
        <p class="fs-auth-switch"><a href="${ctx}/login">Quay lại đăng nhập</a></p>
    </div>
</section>
