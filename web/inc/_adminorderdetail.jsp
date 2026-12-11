<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="admin-panel">
    <div class="admin-toolbar">
        <h2>Đơn hàng #${order.id}
            <span class="admin-badge ${order.status == 'cancelled' ? 'admin-badge-danger' : (order.status == 'done' ? '' : 'admin-badge-info')}">${order.statusText}</span>
        </h2>
        <a class="admin-btn admin-btn-outline" href="${ctx}/admin/orders">Quay lại danh sách</a>
    </div>

    <dl class="admin-detail-grid">
        <div><dt>Khách đặt hàng</dt><dd><c:out value="${buyer.name}"/> (<c:out value="${buyer.email}"/>)</dd></div>
        <div><dt>Email nhận thông báo</dt><dd><c:out value="${empty order.email ? '—' : order.email}"/></dd></div>
        <div><dt>Người nhận</dt><dd><c:out value="${order.receiver}"/> — <c:out value="${order.phone}"/></dd></div>
        <div><dt>Địa chỉ giao</dt><dd><c:out value="${order.address}"/><c:if test="${not empty order.province}">, <c:out value="${order.province}"/></c:if></dd></div>
        <div><dt>Ghi chú</dt><dd><c:out value="${empty order.note ? '—' : order.note}"/></dd></div>
        <div><dt>Phương thức thanh toán</dt><dd>${order.paymentMethodText}</dd></div>
        <div><dt>Tình trạng thanh toán</dt>
            <dd><span class="admin-badge ${order.paid ? '' : 'admin-badge-warn'}">${order.paymentStatusText}</span>
                <c:if test="${order.paid && not empty order.paidAtText}">
                    <span class="text-muted small">lúc ${order.paidAtText}</span>
                </c:if>
            </dd>
        </div>
        <div><dt>Ngày đặt</dt><dd>${order.createdAt}</dd></div>
        <div><dt>Shipper</dt><dd><c:out value="${empty order.shipperName ? 'Chưa gán' : order.shipperName}"/></dd></div>
    </dl>

    <div class="admin-table-wrap mt-3">
        <table class="admin-table">
            <thead>
            <tr><th>Sản phẩm</th><th>Biến thể</th><th>SKU</th><th>Đơn giá</th><th>Số lượng</th><th>Thành tiền</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${items}" var="item">
                <tr>
                    <td><c:out value="${item.name}"/></td>
                    <td><c:out value="${empty item.variantName ? '—' : item.variantName}"/></td>
                    <td><c:out value="${empty item.sku ? '—' : item.sku}"/></td>
                    <td>${item.priceText}</td>
                    <td>${item.quantity}</td>
                    <td>${item.subTotalText}</td>
                </tr>
            </c:forEach>
            </tbody>
            <tfoot>
            <tr><td colspan="5" class="text-end">Tiền hàng</td><td>${order.subTotalText}</td></tr>
            <tr><td colspan="5" class="text-end">Phí vận chuyển</td><td>${order.shippingFeeText}</td></tr>
            <tr><td colspan="5" class="text-end"><strong>Tổng thanh toán</strong></td><td><strong>${order.totalText}</strong></td></tr>
            </tfoot>
        </table>
    </div>

    <c:choose>
        <c:when test="${!order.paid && order.status != 'cancelled'}">
            <form class="admin-form mt-4" method="post" action="${ctx}/admin/orders"
                  onsubmit="return confirm('Xác nhận đã thu tiền cho đơn #${order.id}?');">
                <input type="hidden" name="action" value="confirm-payment"/>
                <input type="hidden" name="id" value="${order.id}"/>
                <input type="hidden" name="back" value="detail"/>
                <p class="text-muted">Đơn này chưa thanh toán
                    (${order.qrPayment ? 'khách chưa bấm xác nhận ở trang QR demo' : 'COD — xác nhận sau khi đã thu tiền mặt khi giao hàng'}).
                    Bấm nút dưới đây khi shop đã kiểm tra/nhận được tiền.</p>
                <button class="admin-btn" type="submit">Xác nhận đã thu tiền</button>
            </form>
        </c:when>
        <c:when test="${!order.paid}">
            <p class="text-muted mt-4">Đơn đã hủy nên không xác nhận thanh toán được.</p>
        </c:when>
    </c:choose>

    <div class="row mt-4">
        <div class="col-md-6">
            <form class="admin-form" method="post" action="${ctx}/admin/orders">
                <input type="hidden" name="action" value="update-status"/>
                <input type="hidden" name="id" value="${order.id}"/>
                <input type="hidden" name="back" value="detail"/>
                <div class="form-group">
                    <label for="status">Trạng thái đơn hàng</label>
                    <select class="form-select" id="status" name="status">
                        <option value="new" ${order.status == 'new' ? 'selected' : ''}>Mới</option>
                        <option value="confirmed" ${order.status == 'confirmed' ? 'selected' : ''}>Đã xác nhận</option>
                        <option value="shipping" ${order.status == 'shipping' ? 'selected' : ''}>Đang giao</option>
                        <option value="done" ${order.status == 'done' ? 'selected' : ''}>Hoàn thành</option>
                        <option value="cancelled" ${order.status == 'cancelled' ? 'selected' : ''}>Đã hủy (hoàn tồn kho)</option>
                    </select>
                </div>
                <button class="admin-btn" type="submit">Cập nhật trạng thái</button>
            </form>
        </div>
        <div class="col-md-6">
            <form class="admin-form" method="post" action="${ctx}/admin/orders">
                <input type="hidden" name="action" value="assign-shipper"/>
                <input type="hidden" name="id" value="${order.id}"/>
                <input type="hidden" name="back" value="detail"/>
                <div class="form-group">
                    <label for="shipperId">Shipper giao hàng</label>
                    <select class="form-select" id="shipperId" name="shipperId">
                        <option value="0">-- Chưa gán shipper --</option>
                        <c:forEach items="${shippers}" var="s">
                            <option value="${s.id}" ${s.id == order.shipperId ? 'selected' : ''}>
                                <c:out value="${s.name}"/> — <c:out value="${s.phone}"/>
                                <c:if test="${not empty s.area}"> (<c:out value="${s.area}"/>)</c:if>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <button class="admin-btn" type="submit">Gán shipper</button>
            </form>
        </div>
    </div>
</section>
