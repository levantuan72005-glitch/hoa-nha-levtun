<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<section class="admin-panel">

    <div class="admin-toolbar">
        <h2>Sản phẩm <span class="text-muted fs-6">(${totalCount})</span></h2>
        <form class="admin-search" method="get">
            <input class="form-control" type="search" name="q" value="<c:out value="${q}"/>" placeholder="Tìm theo tên, SKU, danh mục..."/>
            
            <button class="admin-btn admin-btn-outline" type="submit">Tìm kiếm</button>
            <a class="admin-btn" href="${ctx}/admin/products?action=add">+ Thêm sản phẩm</a>
        </form>
    </div>
    <div class="admin-table-wrap">
        <table class="admin-table">
            <thead>
            <tr><th>Ảnh</th><th>Tên / SKU</th><th>Danh mục</th><th>Giá</th><th>Tồn kho</th><th>Biến thể</th><th>Trạng thái</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach items="${products}" var="p">
                <tr>
                    <td><img class="admin-thumb" alt="" src="${ctx}/assets/images/<c:out value="${empty p.image ? 'no-image.png' : p.image}"/>"
                             onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"/></td>
                    <td><a href="${ctx}/product?id=${p.id}"><c:out value="${p.name}"/></a>
                        <div class="text-muted small"><c:out value="${p.sku}"/></div></td>
                    <td><c:out value="${p.categoryName}"/></td>
                    <td>${p.priceText}
                        <c:if test="${p.onSale}"><div class="text-muted small"><s>${p.oldPriceText}</s> (-${p.discountPercent}%)</div></c:if></td>
                    <td>${p.quantity}</td>
                    <td>${p.hasVariants ? 'Có' : 'Không'}</td>
                    <td><span class="admin-badge ${p.status ? '' : 'admin-badge-off'}">${p.status ? 'Đang bán' : 'Đã ẩn'}</span></td>
                    <td class="admin-actions">
                        <a class="admin-btn admin-btn-outline admin-btn-sm" href="${ctx}/admin/products?action=edit&id=${p.id}">Sửa</a>
                        <form method="post" action="${ctx}/admin/products">
                            <input type="hidden" name="action" value="${p.status ? 'hide' : 'show'}"/>
                            <input type="hidden" name="id" value="${p.id}"/>
                            <button class="admin-btn admin-btn-outline admin-btn-sm" type="submit">${p.status ? 'Ẩn' : 'Hiện'}</button>
                        </form>
                        <form method="post" action="${ctx}/admin/products" class="js-confirm" data-confirm="Xóa hẳn sản phẩm này? Nếu đã có trong đơn hàng, sản phẩm sẽ được ẩn thay thế.">
                            <input type="hidden" name="action" value="delete"/>
                            <input type="hidden" name="id" value="${p.id}"/>
                            <button class="admin-btn admin-btn-danger admin-btn-sm" type="submit">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty products}"><tr><td colspan="8" class="admin-empty">Không có sản phẩm nào phù hợp.</td></tr></c:if>
            </tbody>
        </table>
    </div>

    <c:if test="${totalPages > 1}">
        <nav class="admin-pagination">
            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:url var="pageUrl" value="/admin/products">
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
