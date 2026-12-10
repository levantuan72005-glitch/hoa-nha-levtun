<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span>&gt;</span><span>Liên hệ</span>
    </nav>
    <div class="fs-auth fs-contact">
        <h1>Liên hệ</h1>
        <c:if test="${not empty error_contact}">
            <div class="alert alert-danger py-2"><c:out value="${error_contact}"/></div>
        </c:if>
        <form action="${ctx}/contact" method="post">
            <div class="fs-field">
                <label for="contactName">Họ tên <span>*</span></label>
                <input id="contactName" type="text" name="name" maxlength="100" required
                       value="<c:out value="${contact_name}"/>" autocomplete="name"/>
            </div>
            <div class="fs-field">
                <label for="contactEmail">Email <span>*</span></label>
                <input id="contactEmail" type="email" name="email" maxlength="100" required
                       value="<c:out value="${contact_email}"/>" autocomplete="email"/>
            </div>
            <div class="fs-field">
                <label for="contactPhone">Số điện thoại</label>
                <input id="contactPhone" type="tel" name="phone" maxlength="15"
                       value="<c:out value="${contact_phone}"/>" autocomplete="tel"/>
            </div>
            <div class="fs-field">
                <label for="contactContent">Nội dung</label>
                <textarea id="contactContent" name="content" rows="6" maxlength="2000" required><c:out value="${contact_content}"/></textarea>
            </div>
            <button type="submit" class="fs-btn fs-auth-submit">Gửi liên hệ</button>
        </form>
    </div>
</section>
