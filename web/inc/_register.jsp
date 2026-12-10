<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span>&gt;</span><span>Đăng ký</span>
    </nav>
    <div class="fs-auth">
        <h1>Đăng ký</h1>
        <c:if test="${not empty error_register}">
            <div class="alert alert-danger py-2"><c:out value="${error_register}"/></div>
        </c:if>
        <form action="${ctx}/register" method="post">
            <div class="fs-field">
                <label for="regLastName">Họ <span>*</span></label>
                <input id="regLastName" type="text" name="lastName" maxlength="60" required
                       value="<c:out value="${reg_last_name}"/>" autocomplete="family-name"/>
            </div>
            <div class="fs-field">
                <label for="regFirstName">Tên <span>*</span></label>
                <input id="regFirstName" type="text" name="firstName" maxlength="60" required
                       value="<c:out value="${reg_first_name}"/>" autocomplete="given-name"/>
            </div>
            <div class="fs-field">
                <label for="regEmail">Email <span>*</span></label>
                <input id="regEmail" type="email" name="email" maxlength="100" required
                       value="<c:out value="${reg_email}"/>" autocomplete="email"/>
            </div>
            <div class="fs-field">
                <label for="regPhone">Số điện thoại <span>*</span></label>
                <input id="regPhone" type="tel" name="phone" pattern="[0-9]{9,11}" maxlength="11" required
                       value="<c:out value="${reg_phone}"/>" autocomplete="tel"/>
            </div>
            <div class="fs-field">
                <label for="regPassword">Mật khẩu <span>*</span></label>
                <input id="regPassword" type="password" name="password" minlength="6" required autocomplete="new-password"/>
            </div>
            <div class="fs-field">
                <label for="regConfirm">Nhập lại mật khẩu <span>*</span></label>
                <input id="regConfirm" type="password" name="confirm" minlength="6" required autocomplete="new-password"/>
            </div>
            <button type="submit" class="fs-btn fs-auth-submit">Đăng ký</button>
        </form>

        <div class="fs-social-login" aria-label="Đăng ký bằng mạng xã hội">
            <form action="${ctx}/register" method="post">
                <input type="hidden" name="action" value="social"/>
                <input type="hidden" name="provider" value="facebook"/>
                <button type="submit" class="fs-social-btn fs-facebook">Facebook</button>
            </form>
            <form action="${ctx}/register" method="post">
                <input type="hidden" name="action" value="social"/>
                <input type="hidden" name="provider" value="google"/>
                <button type="submit" class="fs-social-btn fs-google">Google</button>
            </form>
        </div>

        <p class="fs-auth-switch">Đã có tài khoản? <a href="${ctx}/login">Đăng nhập tại đây</a></p>
    </div>
</section>
