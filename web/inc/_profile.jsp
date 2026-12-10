<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page fs-profile-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <a href="${ctx}/account?tab=info">Tài khoản</a><span aria-hidden="true">&#8250;</span>
        <span class="current">Hồ sơ cá nhân</span>
    </nav>
    <div class="fs-block-title">
        <h2>Hồ sơ cá nhân</h2>
        <a href="${ctx}/account?tab=orders">Đơn hàng của bạn &#8250;</a>
    </div>

    <div class="fs-panel mb-4">
        <c:if test="${not empty error_profile}">
            <div class="alert alert-danger"><c:out value="${error_profile}"/></div>
        </c:if>
        <form action="${ctx}/account" method="post" class="fs-account-form">
            <input type="hidden" name="action" value="update-profile"/>
            <div class="fs-field">
                <label for="pfEmail">Email (không đổi)</label>
                <input type="email" id="pfEmail" value="<c:out value="${sessionScope.user.email}"/>" disabled/>
            </div>
            <div class="fs-field">
                <label for="pfName">Họ tên</label>
                <input type="text" id="pfName" name="name" maxlength="100" required
                       value="<c:out value="${empty pf_name ? sessionScope.user.name : pf_name}"/>"/>
            </div>
            <div class="fs-field">
                <label for="pfPhone">Số điện thoại</label>
                <input type="tel" id="pfPhone" name="phone" maxlength="15" required
                       value="<c:out value="${empty pf_phone ? sessionScope.user.phone : pf_phone}"/>"/>
            </div>
            <button type="submit" class="fs-btn">Lưu hồ sơ</button>
        </form>
    </div>

    <div class="fs-panel">
        <h3 class="fs-account-subtitle">Đổi mật khẩu</h3>
        <c:if test="${not empty error_password}">
            <div class="alert alert-danger"><c:out value="${error_password}"/></div>
        </c:if>
        <form action="${ctx}/account" method="post" class="fs-account-form">
            <input type="hidden" name="action" value="change-password"/>
            <div class="fs-field">
                <label for="oldPassword">Mật khẩu hiện tại</label>
                <input type="password" id="oldPassword" name="oldPassword" required autocomplete="current-password"/>
            </div>
            <div class="fs-field">
                <label for="newPassword">Mật khẩu mới (ít nhất 6 ký tự)</label>
                <input type="password" id="newPassword" name="newPassword" minlength="6" required autocomplete="new-password"/>
            </div>
            <div class="fs-field">
                <label for="confirmPassword">Nhập lại mật khẩu mới</label>
                <input type="password" id="confirmPassword" name="confirmPassword" minlength="6" required autocomplete="new-password"/>
            </div>
            <button type="submit" class="fs-btn">Đổi mật khẩu</button>
        </form>
    </div>
</section>
