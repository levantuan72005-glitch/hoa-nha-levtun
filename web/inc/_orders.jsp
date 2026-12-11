<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <a href="${ctx}/account?tab=info">Tài khoản</a><span aria-hidden="true">&#8250;</span>
        <span class="current">Đơn hàng của bạn</span>
    </nav>
    <div class="fs-block-title">
        <h2>Đơn hàng của bạn</h2>
        <a href="${ctx}/products">&#8249; Tiếp tục mua sắm</a>
    </div>
    <c:choose>
        <c:when test="${empty orders}">
            <div class="fs-empty">
                <p>Bạn chưa có đơn hàng nào.</p>
                <a class="fs-btn" href="${ctx}/products">Mua sắm ngay</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="fs-panel">
                <div class="table-responsive">
                    <table class="table fs-orders-table">
                        <thead>
                            <tr>
                                <th>Mã đơn</th><th>Ngày đặt</th><th>Người nhận</th>
                                <th>Thanh toán</th><th>Tổng tiền</th><th>Trạng thái</th><th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${orders}" var="o">
                                <tr>
                                    <td>#${o.id}</td>
                                    <td>${fn:substring(o.createdAt, 0, 16)}</td>
                                    <td>
                                        <c:out value="${o.receiver}"/>
                                        <c:if test="${not empty o.phone}"><br/><small><c:out value="${o.phone}"/></small></c:if>
                                    </td>
                                    <td>
                                        <c:out value="${o.qrPayment ? 'QR (demo)' : 'COD'}"/>
                                        <br/><span class="badge ${o.paid ? 'bg-success' : 'bg-warning text-dark'}">${o.paymentStatusText}</span>
                                    </td>
                                    <td class="fs-orders-total">${o.totalText}</td>
                                    <td><span class="fs-order-status"><c:out value="${o.statusText}"/></span></td>
                                    <td class="text-end fs-orders-actions">
                                        <c:if test="${o.qrPayable}">
                                            <a class="fs-btn fs-btn-small" href="${ctx}/payment/qr?orderId=${o.id}">Thanh toán QR</a>
                                        </c:if>
                                        <a class="fs-btn-outline fs-btn-small" href="${ctx}/orders?id=${o.id}">Chi tiết</a>
                                        <c:if test="${o.cancellable}">
                                            <form action="${ctx}/orders" method="post" class="d-inline m-0"
                                                  data-confirm="Hủy đơn hàng #${o.id}?">
                                                <input type="hidden" name="action" value="cancel"/>
                                                <input type="hidden" name="id" value="${o.id}"/>
                                                <button type="submit" class="fs-btn-outline fs-btn-small fs-btn-danger">Hủy đơn</button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</section>
