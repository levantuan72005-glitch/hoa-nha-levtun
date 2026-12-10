<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="admin-boxes">
    <div class="admin-box">
        <div class="admin-box-label">Sản phẩm</div>
        <div class="admin-box-value">${statProducts}</div>
        <div class="admin-box-note"><a href="${ctx}/admin/products">Quản lý sản phẩm</a></div>
    </div>
    <div class="admin-box">
        <div class="admin-box-label">Đơn hàng</div>
        <div class="admin-box-value">${statOrders}</div>
        <div class="admin-box-note"><a href="${ctx}/admin/orders">Quản lý đơn hàng</a></div>
    </div>
    <div class="admin-box">
        <div class="admin-box-label">Khách hàng</div>
        <div class="admin-box-value">${statCustomers}</div>
        <div class="admin-box-note"><a href="${ctx}/admin/customers">Quản lý khách hàng</a></div>
    </div>
    <div class="admin-box">
        <div class="admin-box-label">Doanh thu</div>
        <div class="admin-box-value">${statRevenueText}</div>
        <div class="admin-box-note">Tính trên các đơn không bị hủy</div>
    </div>
</section>

<section class="admin-panel">
    <div class="admin-toolbar"><h2>Doanh thu 7 ngày gần nhất</h2></div>
    <div class="admin-chart">
        <c:forEach items="${revenueBars}" var="bar">
            <div class="admin-chart-col">
                <div class="admin-chart-value">${bar.valueText}</div>
                <div class="admin-chart-bar" style="height:${bar.heightPercent}%" title="${bar.label}: ${bar.valueText}"></div>
            </div>
        </c:forEach>
    </div>
    <div class="admin-chart-labels">
        <c:forEach items="${revenueBars}" var="bar"><span>${bar.label}</span></c:forEach>
    </div>
</section>

<section class="admin-panel">
    <div class="admin-toolbar">
        <h2>Đơn hàng gần đây</h2>
        <a class="admin-btn admin-btn-outline" href="${ctx}/admin/orders">Xem tất cả</a>
    </div>
    <div class="admin-table-wrap">
        <table class="admin-table">
            <thead>
            <tr><th>Mã đơn</th><th>Khách hàng</th><th>Người nhận</th><th>Tổng tiền</th><th>Thanh toán</th><th>Trạng thái</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach items="${recentOrders}" var="o">
                <tr>
                    <td>#${o.id}</td>
                    <td><c:out value="${o.customerName}"/></td>
                    <td><c:out value="${o.receiver}"/></td>
                    <td>${o.totalText}</td>
                    <td>${o.paymentMethod}</td>
                    <td><span class="admin-badge ${o.status == 'cancelled' ? 'admin-badge-danger' : (o.status == 'done' ? '' : 'admin-badge-info')}">${o.statusText}</span></td>
                    <td class="admin-actions"><a class="admin-btn admin-btn-outline admin-btn-sm" href="${ctx}/admin/orders?id=${o.id}">Chi tiết</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty recentOrders}">
                <tr><td colspan="7" class="admin-empty">Chưa có đơn hàng nào.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</section>
