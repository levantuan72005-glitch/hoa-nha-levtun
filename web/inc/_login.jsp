<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span>&gt;</span><span>Đăng nhập</span>
    </nav>
    <div class="fs-auth">
        <h1>Đăng nhập</h1>
        <c:if test="${not empty error_login}">
            <div class="alert alert-danger py-2"><c:out value="${error_login}"/></div>
        </c:if>
        <form action="${ctx}/login" method="post">
            <div class="fs-field">
                <label for="loginEmail">Email <span>*</span></label>
                <input id="loginEmail" type="email" name="emailphone" maxlength="100" required
                       value="<c:out value="${emailphone}"/>" autocomplete="email"/>
            </div>
            <div class="fs-field">
                <label for="loginPassword">Mật khẩu <span>*</span></label>
                <input id="loginPassword" type="password" name="password" required autocomplete="current-password"/>
            </div>
            <p class="fs-auth-forgot"><a href="${ctx}/forgot-password">Quên mật khẩu?</a></p>
            <button type="submit" class="fs-btn fs-auth-submit">Đăng nhập</button>
        </form>

        <div class="fs-social-login" aria-label="Đăng nhập bằng mạng xã hội">
            <form action="${ctx}/login" method="post">
                <input type="hidden" name="action" value="social"/>
                <input type="hidden" name="provider" value="facebook"/>
                <button type="submit" class="fs-social-btn fs-facebook">Facebook</button>
            </form>
            <form action="${ctx}/login" method="post">
                <input type="hidden" name="action" value="social"/>
                <input type="hidden" name="provider" value="google"/>
                <button type="submit" class="fs-social-btn fs-google">Google</button>
            </form>
        </div>

        <p class="fs-auth-switch">Khách hàng mới? <a href="${ctx}/register">Đăng ký tại đây</a></p>
    </div>
</section>
