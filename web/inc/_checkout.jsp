<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page fs-checkout-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <a href="${ctx}/cart">Giỏ hàng</a><span aria-hidden="true">&#8250;</span>
        <span class="current">Thanh toán</span>
    </nav>
    <h1 class="fs-cart-heading">Thanh toán</h1>

    <form action="${ctx}/checkout" method="post" class="fs-checkout-layout">
        <div class="fs-checkout-form">
            <h2 class="fs-checkout-title">Thông tin giao hàng</h2>
            <c:if test="${not empty error_checkout}">
                <div class="alert alert-danger"><c:out value="${error_checkout}"/></div>
            </c:if>

            <c:if test="${not empty addresses}">
                <div class="fs-field">
                    <label for="savedAddress">Địa chỉ đã lưu</label>
                    <select class="form-select" id="savedAddress" data-address-picker>
                        <option value="">-- Nhập địa chỉ mới --</option>
                        <c:forEach items="${addresses}" var="addr">
                            <option value="${addr.id}" ${addr.isDefault ? 'selected' : ''}
                                    data-receiver="<c:out value="${addr.receiver}"/>"
                                    data-phone="<c:out value="${addr.phone}"/>"
                                    data-address="<c:out value="${addr.address}"/>"
                                    data-province="<c:out value="${addr.province}"/>">
                                <c:out value="${addr.receiver}"/> - <c:out value="${addr.address}"/><c:if test="${addr.isDefault}"> (mặc định)</c:if>
                            </option>
                        </c:forEach>
                    </select>
                </div>
            </c:if>

            <div class="fs-field">
                <label for="checkoutEmail">Email <span aria-hidden="true">*</span></label>
                <input type="email" id="checkoutEmail" name="email" maxlength="100" required
                       value="<c:out value="${c_email}"/>" autocomplete="email"/>
            </div>
            <div class="fs-field-row">
                <div class="fs-field">
                    <label for="checkoutReceiver">Họ tên người nhận <span aria-hidden="true">*</span></label>
                    <input type="text" id="checkoutReceiver" name="receiver" maxlength="100" required
                           value="<c:out value="${c_receiver}"/>" autocomplete="name"/>
                </div>
                <div class="fs-field">
                    <label for="checkoutPhone">Số điện thoại <span aria-hidden="true">*</span></label>
                    <input type="tel" id="checkoutPhone" name="phone" pattern="[0-9]{9,11}" maxlength="11" required
                           value="<c:out value="${c_phone}"/>" autocomplete="tel"/>
                </div>
            </div>
            <div class="fs-field">
                <label for="checkoutAddress">Địa chỉ giao hàng <span aria-hidden="true">*</span></label>
                <input type="text" id="checkoutAddress" name="address" maxlength="255" required
                       value="<c:out value="${c_address}"/>" autocomplete="street-address"/>
            </div>
            <div class="fs-field">
                <label for="checkoutProvince">Tỉnh / thành phố <span aria-hidden="true">*</span></label>
                <select class="form-select" id="checkoutProvince" name="province" required>
                    <option value="">-- Chọn tỉnh / thành phố --</option>
                    <c:forEach items="${provinces}" var="province">
                        <option value="<c:out value="${province}"/>"
                                ${province == c_province ? 'selected' : ''}><c:out value="${province}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="fs-field">
                <label for="checkoutNote">Ghi chú (lời chúc, giờ giao...)</label>
                <textarea id="checkoutNote" name="note" rows="3" maxlength="255"><c:out value="${c_note}"/></textarea>
            </div>

            <h2 class="fs-checkout-title">Phương thức thanh toán</h2>
            <label class="fs-pay-option">
                <input type="radio" name="paymentMethod" value="COD"
                       ${empty paymentMethod || paymentMethod == 'COD' ? 'checked' : ''}/>
                <span>
                    <strong>Thanh toán khi nhận hàng (COD)</strong>
                    <small>Trả tiền mặt khi hoa được giao tới nơi.</small>
                </span>
            </label>
            <label class="fs-pay-option">
                <input type="radio" name="paymentMethod" value="QR"
                       ${paymentMethod == 'QR' ? 'checked' : ''}/>
                <span>
                    <strong>Thanh toán QR (demo)</strong>
                    <small>Đặt hàng xong bạn sẽ thấy mã QR demo để quét, rồi bấm "Tôi đã thanh toán"
                        để xác nhận. Bản demo cho đồ án: không thanh toán tiền thật.</small>
                </span>
            </label>
        </div>

        <aside class="fs-checkout-summary">
            <h2 class="fs-checkout-summary-title">Đơn hàng của bạn</h2>
            <c:forEach items="${cart}" var="item">
                <div class="fs-checkout-item">
                    <img src="${ctx}/assets/images/<c:out value="${empty item.product.image ? 'no-image.png' : item.product.image}"/>"
                         onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
                         alt=""/>
                    <div class="fs-checkout-item-info">
                        <span class="fs-checkout-item-name"><c:out value="${item.product.name}"/></span>
                        <c:if test="${not empty item.variantName}">
                            <small><c:out value="${item.variantName}"/></small>
                        </c:if>
                        <small>Số lượng: ${item.quantity}</small>
                    </div>
                    <span class="fs-checkout-item-total">${item.subTotalText}</span>
                </div>
            </c:forEach>
            <div class="fs-summary-row">
                <span>Tạm tính</span><span>${cartTotalText}</span>
            </div>
            <div class="fs-summary-row">
                <span>Phí vận chuyển</span>
                <span>${empty shippingFeeText ? 'Miễn phí' : shippingFeeText}</span>
            </div>
            <div class="fs-summary-row fs-summary-total">
                <span>Tổng cộng</span>
                <span>${empty grandTotalText ? cartTotalText : grandTotalText}</span>
            </div>
            <button type="submit" class="fs-btn fs-checkout-submit">Đặt hàng</button>
            <a class="fs-btn-outline fs-checkout-back" href="${ctx}/cart">Quay lại giỏ hàng</a>
        </aside>
    </form>
</section>
