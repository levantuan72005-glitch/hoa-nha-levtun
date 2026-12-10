<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<section class="container fs-inner-page fs-cart-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <span class="current">Giỏ hàng</span>
    </nav>
    <h1 class="fs-cart-heading">Giỏ hàng <span>của bạn</span></h1>

    <c:choose>
        <c:when test="${empty cart}">
            <div class="fs-empty fs-cart-empty">
                <p>Giỏ hàng của bạn đang trống.</p>
                <a class="fs-btn" href="${ctx}/products">Tiếp tục mua sắm</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="fs-cart-layout">
                <div class="fs-cart-items">
                    <c:forEach items="${cart}" var="item">
                        <div class="fs-cart-item">
                            <a class="fs-cart-item-img" href="${ctx}/product?id=${item.product.id}">
                                <img src="${ctx}/assets/images/<c:out value="${empty item.product.image ? 'no-image.png' : item.product.image}"/>"
                                     onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
                                     alt="<c:out value="${item.product.name}"/>"/>
                            </a>
                            <div class="fs-cart-item-info">
                                <h2><a href="${ctx}/product?id=${item.product.id}"><c:out value="${item.product.name}"/></a></h2>
                                <c:if test="${not empty item.variantName}">
                                    <p class="fs-cart-item-variant"><c:out value="${item.variantName}"/></p>
                                </c:if>
                                <c:if test="${not empty item.sku}">
                                    <p class="fs-cart-item-sku">Mã: <c:out value="${item.sku}"/></p>
                                </c:if>
                                <p class="fs-cart-item-price">
                                    Đơn giá:
                                    <fmt:formatNumber value="${item.unitPrice}" pattern="#,##0"/>₫
                                </p>
                                <form action="${ctx}/cart" method="post" class="fs-cart-qty">
                                    <input type="hidden" name="action" value="update"/>
                                    <input type="hidden" name="productId" value="${item.product.id}"/>
                                    <input type="hidden" name="variantId" value="${item.variantId}"/>
                                    <label class="fs-sr-only" for="qty-${item.product.id}-${item.variantId}">Số lượng</label>
                                    <input type="number" id="qty-${item.product.id}-${item.variantId}"
                                           name="quantity" min="1" value="${item.quantity}" required/>
                                    <button type="submit" class="fs-btn-outline fs-btn-small">Cập nhật</button>
                                </form>
                            </div>
                            <div class="fs-cart-item-side">
                                <span class="fs-cart-item-total">${item.subTotalText}</span>
                                <form action="${ctx}/cart" method="post" class="m-0"
                                      data-confirm="Xóa sản phẩm này khỏi giỏ hàng?">
                                    <input type="hidden" name="action" value="remove"/>
                                    <input type="hidden" name="productId" value="${item.product.id}"/>
                                    <input type="hidden" name="variantId" value="${item.variantId}"/>
                                    <button type="submit" class="fs-cart-remove">Xóa</button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                    <div class="fs-cart-actions">
                        <a class="fs-btn-outline" href="${ctx}/products">&#8249; Tiếp tục mua sắm</a>
                        <form action="${ctx}/cart" method="post" class="m-0"
                              data-confirm="Xóa toàn bộ giỏ hàng?">
                            <input type="hidden" name="action" value="clear"/>
                            <button type="submit" class="fs-cart-clear">Xóa toàn bộ giỏ</button>
                        </form>
                    </div>
                </div>

                <aside class="fs-cart-summary">
                    <div class="fs-summary-row">
                        <span>Tạm tính</span><span>${cartTotalText}</span>
                    </div>
                    <div class="fs-summary-row">
                        <span>Phí vận chuyển</span>
                        <span>${empty shippingFeeText ? 'Tính khi thanh toán' : shippingFeeText}</span>
                    </div>
                    <div class="fs-summary-row fs-summary-total">
                        <span>Tổng cộng</span>
                        <span>${empty grandTotalText ? cartTotalText : grandTotalText}</span>
                    </div>
                    <a class="fs-btn fs-cart-checkout" href="${ctx}/checkout">Thanh toán ngay</a>
                    <a class="fs-btn-outline fs-cart-continue" href="${ctx}/products">Tiếp tục mua sắm</a>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</section>
