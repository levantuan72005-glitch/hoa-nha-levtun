<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ taglib tagdir="/WEB-INF/tags" prefix="fs" %>
<section class="container fs-inner-page fs-detail" data-detail>
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <a href="${ctx}/products">Sản phẩm</a><span aria-hidden="true">&#8250;</span>
        <a href="${ctx}/products?category=${product.idCategory}"><c:out value="${categoryName}"/></a><span aria-hidden="true">&#8250;</span>
        <span class="current"><c:out value="${product.name}"/></span>
    </nav>

    <div class="fs-detail-layout">
        <%-- Thư viện ảnh --%>
        <div class="fs-detail-gallery">
            <div class="fs-gallery-main" data-gallery-zoom>
                <c:if test="${product.onSale}">
                    <span class="fs-badge">-${product.discountPercent}%</span>
                </c:if>
                <img data-gallery-main
                     src="${ctx}/assets/images/<c:out value="${empty product.image ? 'no-image.png' : product.image}"/>"
                     onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
                     alt="<c:out value="${product.name}"/>"/>
            </div>
            <c:if test="${not empty galleryImages}">
                <div class="fs-gallery-thumbs">
                    <c:forEach items="${galleryImages}" var="img" varStatus="st">
                        <button type="button" class="fs-gallery-thumb ${st.first ? 'active' : ''}"
                                data-gallery-thumb
                                data-src="${ctx}/assets/images/<c:out value="${img}"/>"
                                aria-label="Xem ảnh ${st.count} của <c:out value="${product.name}"/>">
                            <img src="${ctx}/assets/images/<c:out value="${img}"/>"
                                 onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
                                 alt="" loading="lazy"/>
                        </button>
                    </c:forEach>
                </div>
            </c:if>
        </div>

        <%-- Thông tin + đặt hàng --%>
        <div class="fs-detail-info">
            <h1 class="fs-detail-title"><c:out value="${product.name}"/></h1>
            <p class="fs-detail-sku">Mã sản phẩm:
                <span class="fs-detail-sku-value" data-detail-sku><c:out value="${empty product.sku ? product.id : product.sku}"/></span>
            </p>
            <p class="fs-detail-vendor">Danh mục:
                <a href="${ctx}/products?category=${product.idCategory}"><c:out value="${categoryName}"/></a>
            </p>

            <div class="fs-detail-price-box">
                <span class="fs-detail-price" data-detail-price>${product.priceText}</span>
                <del class="fs-detail-old-price" data-detail-old-price
                     ${product.onSale ? '' : 'hidden'}>${product.oldPriceText}</del>
                <c:if test="${product.onSale}">
                    <fmt:formatNumber value="${product.oldPrice - product.price}" pattern="#,##0" var="saveAmount"/>
                    <span class="fs-detail-save" data-detail-save>Tiết kiệm ${saveAmount}₫</span>
                </c:if>
                <c:if test="${not product.onSale}">
                    <span class="fs-detail-save" data-detail-save hidden></span>
                </c:if>
            </div>

            <p class="fs-detail-stock">
                Tình trạng:
                <span data-detail-stock class="${product.quantity > 0 ? '' : 'is-out'}">
                    <c:choose>
                        <c:when test="${product.quantity > 0}">Còn hàng (${product.quantity} sản phẩm)</c:when>
                        <c:otherwise>Hết hàng</c:otherwise>
                    </c:choose>
                </span>
            </p>

            <form action="${ctx}/cart" method="post" class="fs-detail-form">
                <input type="hidden" name="action" value="add"/>
                <input type="hidden" name="productId" value="${product.id}"/>
                <input type="hidden" name="back" value="product?id=${product.id}"/>

                <c:if test="${not empty variants}">
                    <div class="fs-swatch">
                        <span class="fs-swatch-label" id="variantLabel">Kích thước / kiểu bó</span>
                        <div class="fs-swatch-items" role="radiogroup" aria-labelledby="variantLabel">
                            <c:forEach items="${variants}" var="v" varStatus="st">
                                <c:set var="vSave" value=""/>
                                <c:if test="${v.oldPrice > v.price}">
                                    <fmt:formatNumber value="${v.oldPrice - v.price}" pattern="#,##0" var="vSaveNum"/>
                                    <c:set var="vSave" value="${vSaveNum}₫"/>
                                </c:if>
                                <span class="fs-swatch-element">
                                    <input type="radio" name="variantId" id="variant-${v.id}" value="${v.id}"
                                           ${st.first ? 'checked' : ''}
                                           data-price-text="${v.priceText}"
                                           data-old-price-text="${v.oldPrice > v.price ? v.oldPriceText : ''}"
                                           data-save-text="<c:out value="${vSave}"/>"
                                           data-sku="<c:out value="${v.sku}"/>"
                                           data-stock="${v.quantity}"/>
                                    <label for="variant-${v.id}">
                                        <c:out value="${v.name}"/>
                                        <small>${v.priceText}</small>
                                    </label>
                                </span>
                            </c:forEach>
                        </div>
                    </div>
                </c:if>

                <div class="fs-detail-buy">
                    <div class="fs-quantity">
                        <span class="fs-quantity-label" id="qtyLabel">Số lượng</span>
                        <span class="fs-quantity-control">
                            <button type="button" data-qty-minus aria-label="Giảm số lượng">&minus;</button>
                            <input type="number" name="quantity" value="1" min="1"
                                   max="${product.quantity > 0 ? product.quantity : 1}"
                                   data-qty-input aria-labelledby="qtyLabel" required/>
                            <button type="button" data-qty-plus aria-label="Tăng số lượng">+</button>
                        </span>
                    </div>
                    <button type="submit" class="fs-btn fs-detail-add" data-detail-add
                            ${product.quantity > 0 ? '' : 'disabled'}>
                        ${product.quantity > 0 ? 'Thêm vào giỏ hàng' : 'Hết hàng'}
                    </button>
                </div>
            </form>

            <form action="${ctx}/wishlist" method="post" class="fs-detail-wishlist">
                <input type="hidden" name="action" value="add"/>
                <input type="hidden" name="productId" value="${product.id}"/>
                <input type="hidden" name="back" value="product?id=${product.id}"/>
                <button type="submit" class="fs-btn-outline">&#9825; Thêm vào yêu thích</button>
            </form>

            <c:if test="${not empty product.description}">
                <div class="fs-detail-desc">
                    <h2>Mô tả sản phẩm</h2>
                    <p><c:out value="${product.description}"/></p>
                </div>
            </c:if>
        </div>
    </div>

    <c:if test="${not empty related}">
        <section class="fs-section fs-detail-related">
            <div class="fs-sec-head">
                <h2 class="fs-sec-title">Sản phẩm <strong>liên quan</strong></h2>
            </div>
            <div class="fs-carousel" data-carousel>
                <button type="button" class="fs-carousel-btn prev" data-carousel-prev aria-label="Xem sản phẩm trước">&#8249;</button>
                <div class="fs-carousel-viewport" data-carousel-viewport>
                    <c:forEach items="${related}" var="p">
                        <div class="fs-carousel-item" data-carousel-item><fs:productCard product="${p}"/></div>
                    </c:forEach>
                </div>
                <button type="button" class="fs-carousel-btn next" data-carousel-next aria-label="Xem sản phẩm tiếp theo">&#8250;</button>
            </div>
        </section>
    </c:if>
</section>
