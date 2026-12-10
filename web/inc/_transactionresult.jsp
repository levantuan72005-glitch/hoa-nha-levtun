<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="method" value="${empty paymentMethod ? order.paymentMethod : paymentMethod}"/>
<section class="container fs-inner-page fs-transaction-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <span class="current">Kết quả đặt hàng</span>
    </nav>

    <div class="fs-transaction-card">
        <span class="fs-transaction-icon" aria-hidden="true">&#10003;</span>
        <h1>Đặt hàng thành công</h1>
        <c:choose>
            <c:when test="${method == 'VNPAY'}">
                <p>Cảm ơn bạn đã đặt hoa tại Hoa nhà LevTun. Thanh toán VNPay ở bản demo này
                   không chuyển tới cổng thanh toán thật; đơn hàng của bạn đã được ghi nhận
                   và cửa hàng sẽ liên hệ xác nhận trước khi giao.</p>
            </c:when>
            <c:otherwise>
                <p>Cảm ơn bạn đã đặt hoa tại Hoa nhà LevTun. Bạn sẽ thanh toán khi nhận hàng (COD);
                   cửa hàng sẽ liên hệ xác nhận trước khi giao.</p>
            </c:otherwise>
        </c:choose>

        <dl class="fs-transaction-meta">
            <div><dt>Mã đơn hàng</dt><dd>#${order.id}</dd></div>
            <div>
                <dt>Phương thức thanh toán</dt>
                <dd>${method == 'VNPAY' ? 'VNPay (demo)' : 'Thanh toán khi nhận hàng (COD)'}</dd>
            </div>
            <c:if test="${not empty order.statusText}">
                <div><dt>Trạng thái</dt><dd><c:out value="${order.statusText}"/></dd></div>
            </c:if>
            <c:if test="${not empty order.receiver}">
                <div>
                    <dt>Người nhận</dt>
                    <dd><c:out value="${order.receiver}"/><c:if test="${not empty order.phone}"> - <c:out value="${order.phone}"/></c:if></dd>
                </div>
            </c:if>
            <c:if test="${not empty order.address}">
                <div>
                    <dt>Địa chỉ giao</dt>
                    <dd><c:out value="${order.address}"/><c:if test="${not empty order.province}">, <c:out value="${order.province}"/></c:if></dd>
                </div>
            </c:if>
            <div class="fs-transaction-total"><dt>Tổng thanh toán</dt><dd>${order.totalText}</dd></div>
        </dl>

        <c:if test="${not empty items}">
            <div class="fs-transaction-items">
                <h2>Chi tiết đơn hàng</h2>
                <c:forEach items="${items}" var="it">
                    <div class="fs-transaction-item">
                        <span>
                            <c:out value="${it.name}"/>
                            <c:if test="${not empty it.variantName}"><small><c:out value="${it.variantName}"/></small></c:if>
                            <small>${it.priceText} &times; ${it.quantity}</small>
                        </span>
                        <span>${it.subTotalText}</span>
                    </div>
                </c:forEach>
            </div>
        </c:if>

        <div class="fs-transaction-actions">
            <a class="fs-btn" href="${ctx}/orders?id=${order.id}">Xem đơn hàng</a>
            <a class="fs-btn-outline" href="${ctx}/products">Tiếp tục mua sắm</a>
        </div>
    </div>
</section>
