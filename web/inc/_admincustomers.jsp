<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<section class="admin-panel">

    <div class="admin-toolbar">
        <h2>Khách hàng <span class="text-muted fs-6">(${totalCount})</span></h2>
        <form class="admin-search" method="get">
            <input class="form-control" type="search" name="q" value="<c:out value="${q}"/>" placeholder="Tìm theo tên, email, SĐT..."/>
            
            <button class="admin-btn admin-btn-outline" type="submit">Tìm kiếm</button>
            
        </form>
    </div>
    <div class="admin-table-wrap">
        <table class="admin-table">
            <thead><tr><th>Họ tên</th><th>Email</th><th>Số điện thoại</th><th>Số đơn</th><th>Trạng thái</th><th></th></tr></thead>
            <tbody>
            <c:forEach items="${customers}" var="u">
                <tr>
                    <td><c:out value="${u.name}"/></td>
                    <td><c:out value="${u.email}"/></td>
                    <td><c:out value="${u.phone}"/></td>
                    <td>${u.orderCount}</td>
                    <td><span class="admin-badge ${u.active ? '' : 'admin-badge-danger'}">${u.statusText}</span></td>
                    <td class="admin-actions">
                        <a class="admin-btn admin-btn-outline admin-btn-sm" href="${ctx}/admin/customers?action=edit&id=${u.id}">Sửa</a>
                        <form method="post" action="${ctx}/admin/customers">
                            <input type="hidden" name="action" value="toggle-status"/>
                            <input type="hidden" name="id" value="${u.id}"/>
                            <button class="admin-btn admin-btn-outline admin-btn-sm" type="submit">${u.active ? 'Khóa' : 'Mở khóa'}</button>
                        </form>
                        <form method="post" action="${ctx}/admin/customers" class="js-confirm"
                              data-confirm="Xóa khách hàng này? Chỉ xóa được khi khách chưa có đơn hàng.">
                            <input type="hidden" name="action" value="delete"/>
                            <input type="hidden" name="id" value="${u.id}"/>
                            <button class="admin-btn admin-btn-danger admin-btn-sm" type="submit">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty customers}"><tr><td colspan="6" class="admin-empty">Không có khách hàng nào phù hợp.</td></tr></c:if>
            </tbody>
        </table>
    </div>

    <c:if test="${totalPages > 1}">
        <nav class="admin-pagination">
            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:url var="pageUrl" value="/admin/customers">
                    <c:param name="q" value="${q}"/>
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
