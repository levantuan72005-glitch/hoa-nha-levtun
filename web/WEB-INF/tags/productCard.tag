<%--
    Thẻ sản phẩm Hoa nhà LevTun: ảnh trước/sau đổi khi rê chuột, nhãn giảm giá,
    danh mục nhỏ in hoa, tên, giá + giá cũ, nút toàn chiều ngang
    (Hết hàng / Tùy chọn khi có biến thể / Thêm vào giỏ hàng),
    nút yêu thích hình tim ở góc ảnh.
--%>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ attribute name="product" required="true" type="model.Product" %>
<c:set var="imgFront" value="${empty product.image ? 'no-image.png' : product.image}"/>
<c:set var="imgBack" value="${empty product.imageBack ? imgFront : product.imageBack}"/>
<div class="fs-card">
    <div class="fs-card-media">
        <c:if test="${product.onSale}">
            <span class="fs-badge">-${product.discountPercent}%</span>
        </c:if>
        <a class="fs-card-img" href="${ctx}/product?id=${product.id}"
           aria-label="Xem chi tiết <c:out value="${product.name}"/>">
            <img class="fs-card-img-front"
                 src="${ctx}/assets/images/<c:out value="${imgFront}"/>"
                 onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
                 alt="<c:out value="${product.name}"/>" loading="lazy"/>
            <img class="fs-card-img-back"
                 src="${ctx}/assets/images/<c:out value="${imgBack}"/>"
                 onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
                 alt="" aria-hidden="true" loading="lazy"/>
        </a>
        <form class="fs-card-wishlist" action="${ctx}/wishlist" method="post">
            <input type="hidden" name="action" value="add"/>
            <input type="hidden" name="productId" value="${product.id}"/>
            <input type="hidden" name="back" value="<c:out value="${backUrl}"/>"/>
            <button type="submit" class="fs-wishlist-btn"
                    title="Thêm vào danh sách yêu thích"
                    aria-label="Thêm <c:out value="${product.name}"/> vào danh sách yêu thích">&#9825;</button>
        </form>
    </div>
    <div class="fs-card-type"><c:out value="${product.categoryName}"/></div>
    <div class="fs-name"><a href="${ctx}/product?id=${product.id}"><c:out value="${product.name}"/></a></div>
    <div class="fs-price">
        <span class="now">${product.priceText}</span>
        <c:if test="${product.onSale}"><del>${product.oldPriceText}</del></c:if>
    </div>
    <div class="fs-card-actions">
        <c:choose>
            <c:when test="${product.quantity <= 0}">
                <button type="button" class="fs-btn fs-card-btn" disabled>Hết hàng</button>
            </c:when>
            <c:when test="${product.hasVariants}">
                <a class="fs-btn fs-card-btn" href="${ctx}/product?id=${product.id}">Tùy chọn</a>
            </c:when>
            <c:otherwise>
                <form action="${ctx}/cart" method="post" class="m-0">
                    <input type="hidden" name="action" value="add"/>
                    <input type="hidden" name="productId" value="${product.id}"/>
                    <input type="hidden" name="quantity" value="1"/>
                    <input type="hidden" name="back" value="<c:out value="${backUrl}"/>"/>
                    <button type="submit" class="fs-btn fs-card-btn">Thêm vào giỏ hàng</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</div>
