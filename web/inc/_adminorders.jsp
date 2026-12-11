<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="admin-panel">
    <div class="admin-toolbar">
        <h2>Đơn hàng <span class="text-muted fs-6">(${totalCount})</span></h2>
        <form class="admin-search" method="get">
            <input class="form-control" type="search" name="q" value="<c:out value="${q}"/>"
                   placeholder="Tìm mã đơn, khách, SĐT..."/>
            <select class="form-select" name="payment">
                <option value="">Tất cả thanh toán</option>
                <option value="paid" ${payment == 'paid' ? 'selected' : ''}>Đã thanh toán</option>
                <option value="unpaid" ${payment == 'unpaid' ? 'selected' : ''}>Chưa thanh toán</option>
            </select>
            <select class="form-select" name="status">
                <option value="">Tất cả trạng thái</option>
                <option value="new" ${status == 'new' ? 'selected' : ''}>Mới</option>
                <option value="confirmed" ${status == 'confirmed' ? 'selected' : ''}>Đã xác nhận</option>
                <option value="shipping" ${status == 'shipping' ? 'selected' : ''}>Đang giao</option>
                <option value="done" ${status == 'done' ? 'selected' : ''}>Hoàn thành</option>
                <option value="cancelled" ${status == 'cancelled' ? 'selected' : ''}>Đã hủy</option>
            </select>
            <button class="admin-btn admin-btn-outline" type="submit">Tìm kiếm</button>
        </form>
    </div>
    <div class="admin-table-wrap">
        <table class="admin-table">
            <thead>
            <tr><th>Mã đơn</th><th>Khách hàng</th><th>Người nhận</th><th>Sản phẩm</th><th>Tổng tiền</th>
                <th>Thanh toán</th><th>Shipper</th><th>Trạng thái</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach items="${orders}" var="o">
                <tr>
                    <td>#${o.id}</td>
                    <td><c:out value="${o.customerName}"/>
                        <div class="text-muted small"><c:out value="${o.email}"/></div></td>
                    <td><c:out value="${o.receiver}"/>
                        <div class="text-muted small"><c:out value="${o.phone}"/></div></td>
                    <td><c:out value="${empty o.productSummary ? '—' : o.productSummary}"/></td>
                    <td>${o.totalText}</td>
                    <td>${o.paymentMethodText}
                        <div><span class="admin-badge ${o.paid ? '' : 'admin-badge-warn'}">${o.paymentStatusText}</span></div>
                    </td>
                    <td><c:out value="${empty o.shipperName ? 'Chưa gán' : o.shipperName}"/></td>
                    <td><span class="admin-badge ${o.status == 'cancelled' ? 'admin-badge-danger' : (o.status == 'done' ? '' : 'admin-badge-info')}">${o.statusText}</span></td>
                    <td class="admin-actions">
                        <a class="admin-btn admin-btn-outline admin-btn-sm" href="${ctx}/admin/orders?id=${o.id}">Chi tiết</a>
                        <c:if test="${!o.paid && o.status != 'cancelled'}">
                            <form method="post" action="${ctx}/admin/orders"
                                  onsubmit="return confirm('Xác nhận đã thu tiền cho đơn #${o.id}?');">
                                <input type="hidden" name="action" value="confirm-payment"/>
                                <input type="hidden" name="id" value="${o.id}"/>
                                <input type="hidden" name="q" value="<c:out value="${q}"/>"/>
                                <input type="hidden" name="status" value="<c:out value="${status}"/>"/>
                                <input type="hidden" name="payment" value="<c:out value="${payment}"/>"/>
                                <input type="hidden" name="page" value="${page}"/>
                                <button type="submit" class="admin-btn admin-btn-sm">Xác nhận đã thu tiền</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty orders}"><tr><td colspan="9" class="admin-empty">Không có đơn hàng nào phù hợp.</td></tr></c:if>
            </tbody>
        </table>
    </div>
    <c:if test="${totalPages > 1}">
        <nav class="admin-pagination">
            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:url var="pageUrl" value="/admin/orders">
                    <c:param name="q" value="${q}"/>
                    <c:param name="status" value="${status}"/>
                    <c:param name="payment" value="${payment}"/>
                    <c:param name="page" value="${i}"/>
                </c:url>
                <c:choose>
                    <c:when test="${i == page}"><span class="current">${i}</span></c:when>
                    <c:otherwise><a href="${pageUrl}">${i}</a></c:otherwise>
                </c:choose>
            </c:forEach>
        </nav>
    </c:if>
</section>
