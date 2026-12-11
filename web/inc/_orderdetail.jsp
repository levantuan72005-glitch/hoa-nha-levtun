<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="container fs-inner-page fs-orderdetail-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <a href="${ctx}/account?tab=orders">Đơn hàng của bạn</a><span aria-hidden="true">&#8250;</span>
        <span class="current">Đơn #${order.id}</span>
    </nav>
    <div class="fs-block-title">
        <h2>Chi tiết đơn #${order.id}</h2>
        <a href="${ctx}/account?tab=orders">&#8249; Đơn hàng của bạn</a>
    </div>
    <div class="fs-panel">
        <dl class="fs-order-meta">
            <div><dt>Ngày đặt</dt><dd>${fn:substring(order.createdAt, 0, 16)}</dd></div>
            <div><dt>Trạng thái</dt><dd><span class="fs-order-status"><c:out value="${order.statusText}"/></span></dd></div>
            <div>
                <dt>Thanh toán</dt>
                <dd>${order.paymentMethodText}
                    <span class="badge ${order.paid ? 'bg-success' : 'bg-warning text-dark'}">${order.paymentStatusText}</span>
                    <c:if test="${order.paid && not empty order.paidAtText}">
                        <br/><small>Thời gian thanh toán: ${order.paidAtText}</small>
                    </c:if>
                    <c:if test="${!order.paid && !order.qrPayment && order.status != 'cancelled'}">
                        <br/><small>Bạn trả tiền mặt khi nhận hoa; shop sẽ xác nhận đã thu tiền sau khi giao.</small>
                    </c:if>
                </dd>
            </div>
            <div>
                <dt>Người nhận</dt>
                <dd><c:out value="${order.receiver}"/><c:if test="${not empty order.phone}"> - <c:out value="${order.phone}"/></c:if></dd>
            </div>
            <c:if test="${not empty order.email}">
                <div><dt>Email</dt><dd><c:out value="${order.email}"/></dd></div>
            </c:if>
            <div>
                <dt>Địa chỉ giao</dt>
                <dd><c:out value="${order.address}"/><c:if test="${not empty order.province}">, <c:out value="${order.province}"/></c:if></dd>
            </div>
            <c:if test="${not empty order.note}">
                <div><dt>Ghi chú</dt><dd><c:out value="${order.note}"/></dd></div>
            </c:if>
        </dl>

        <div class="table-responsive">
            <table class="table fs-orders-table">
                <thead>
                    <tr><th>Sản phẩm</th><th>Đơn giá</th><th>Số lượng</th><th>Thành tiền</th></tr>
                </thead>
                <tbody>
                    <c:forEach items="${items}" var="it">
                        <tr>
                            <td>
                                <a href="${ctx}/product?id=${it.idProduct}"><c:out value="${it.name}"/></a>
                                <c:if test="${not empty it.variantName}">
                                    <br/><small><c:out value="${it.variantName}"/></small>
                                </c:if>
                                <c:if test="${not empty it.sku}">
                                    <br/><small>Mã: <c:out value="${it.sku}"/></small>
                                </c:if>
                            </td>
                            <td>${it.priceText}</td>
                            <td>${it.quantity}</td>
                            <td>${it.subTotalText}</td>
                        </tr>
                    </c:forEach>
                </tbody>
                <tfoot>
                    <tr>
                        <th colspan="3" class="text-end">Tổng cộng</th>
                        <th>${order.totalText}</th>
                    </tr>
                </tfoot>
            </table>
        </div>

        <c:if test="${order.qrPayable}">
            <p>
                <a class="fs-btn" href="${ctx}/payment/qr?orderId=${order.id}">Thanh toán QR ngay</a>
            </p>
        </c:if>
        <c:if test="${order.cancellable}">
            <form action="${ctx}/orders" method="post" class="m-0"
                  data-confirm="Hủy đơn hàng #${order.id}?">
                <input type="hidden" name="action" value="cancel"/>
                <input type="hidden" name="id" value="${order.id}"/>
                <button type="submit" class="fs-btn-outline fs-btn-danger">Hủy đơn hàng</button>
            </form>
        </c:if>
    </div>
</section>
