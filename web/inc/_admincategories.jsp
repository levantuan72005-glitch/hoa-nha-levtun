<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<section class="admin-panel">

    <div class="admin-toolbar">
        <h2>Danh mục sản phẩm <span class="text-muted fs-6">(${totalCount})</span></h2>
        <form class="admin-search" method="get">
            <input class="form-control" type="search" name="q" value="<c:out value="${q}"/>" placeholder="Tìm danh mục..."/>
            
            <button class="admin-btn admin-btn-outline" type="submit">Tìm kiếm</button>
            <a class="admin-btn" href="${ctx}/admin/categories?action=add">+ Thêm danh mục</a>
        </form>
    </div>
    <div class="admin-table-wrap">
        <table class="admin-table">
            <thead><tr><th>Mã</th><th>Tên danh mục</th><th>Số sản phẩm</th><th></th></tr></thead>
            <tbody>
            <c:forEach items="${categories}" var="c">
                <tr>
                    <td>#${c.id}</td>
                    <td><c:out value="${c.name}"/></td>
                    <td>${c.productCount}</td>
                    <td class="admin-actions">
                        <a class="admin-btn admin-btn-outline admin-btn-sm" href="${ctx}/admin/categories?action=edit&id=${c.id}">Sửa</a>
                        <form method="post" action="${ctx}/admin/categories" class="js-confirm"
                              data-confirm="Xóa danh mục này? Chỉ xóa được khi không còn sản phẩm.">
                            <input type="hidden" name="action" value="delete"/>
                            <input type="hidden" name="id" value="${c.id}"/>
                            <button class="admin-btn admin-btn-danger admin-btn-sm" type="submit">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty categories}"><tr><td colspan="4" class="admin-empty">Không có danh mục nào phù hợp.</td></tr></c:if>
            </tbody>
        </table>
    </div>

    <c:if test="${totalPages > 1}">
        <nav class="admin-pagination">
            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:url var="pageUrl" value="/admin/categories">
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
