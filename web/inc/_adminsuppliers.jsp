<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<section class="admin-panel">

    <div class="admin-toolbar">
        <h2>Nhà cung cấp <span class="text-muted fs-6">(${totalCount})</span></h2>
        <form class="admin-search" method="get">
            <input class="form-control" type="search" name="q" value="<c:out value="${q}"/>" placeholder="Tìm theo tên, SĐT, email..."/>
            
            <button class="admin-btn admin-btn-outline" type="submit">Tìm kiếm</button>
            <a class="admin-btn" href="${ctx}/admin/suppliers?action=add">+ Thêm nhà cung cấp</a>
        </form>
    </div>
    <div class="admin-table-wrap">
        <table class="admin-table">
            <thead><tr><th>Tên</th><th>Số điện thoại</th><th>Email</th><th>Địa chỉ</th><th>Trạng thái</th><th></th></tr></thead>
            <tbody>
            <c:forEach items="${suppliers}" var="s">
                <tr>
                    <td><c:out value="${s.name}"/></td>
                    <td><c:out value="${s.phone}"/></td>
                    <td><c:out value="${s.email}"/></td>
                    <td><c:out value="${s.address}"/></td>
                    <td><span class="admin-badge ${s.status ? '' : 'admin-badge-off'}">${s.statusText}</span></td>
                    <td class="admin-actions">
                        <a class="admin-btn admin-btn-outline admin-btn-sm" href="${ctx}/admin/suppliers?action=edit&id=${s.id}">Sửa</a>
                        <form method="post" action="${ctx}/admin/suppliers">
                            <input type="hidden" name="action" value="${s.status ? 'hide' : 'show'}"/>
                            <input type="hidden" name="id" value="${s.id}"/>
                            <button class="admin-btn admin-btn-outline admin-btn-sm" type="submit">${s.status ? 'Ẩn' : 'Hiện'}</button>
                        </form>
                        <form method="post" action="${ctx}/admin/suppliers" class="js-confirm" data-confirm="Xóa nhà cung cấp này?">
                            <input type="hidden" name="action" value="delete"/>
                            <input type="hidden" name="id" value="${s.id}"/>
                            <button class="admin-btn admin-btn-danger admin-btn-sm" type="submit">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty suppliers}"><tr><td colspan="6" class="admin-empty">Không có nhà cung cấp nào phù hợp.</td></tr></c:if>
            </tbody>
        </table>
    </div>

    <c:if test="${totalPages > 1}">
        <nav class="admin-pagination">
            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:url var="pageUrl" value="/admin/suppliers">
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
