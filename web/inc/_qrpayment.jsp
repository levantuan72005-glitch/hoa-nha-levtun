<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page fs-transaction-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <a href="${ctx}/account?tab=orders">Đơn hàng của bạn</a><span aria-hidden="true">&#8250;</span>
        <span class="current">Thanh toán QR đơn #${order.id}</span>
    </nav>

    <div class="fs-transaction-card">
        <c:choose>
            <c:when test="${order.paid}">
                <span class="fs-transaction-icon" aria-hidden="true">&#10003;</span>
                <h1>Đã thanh toán</h1>
                <p>Đơn #${order.id} đã được ghi nhận đã thanh toán (demo)
                    <c:if test="${not empty order.paidAtText}">lúc ${order.paidAtText}</c:if>.
                    Shop sẽ liên hệ xác nhận trước khi giao hoa.</p>
            </c:when>
            <c:when test="${order.status == 'cancelled'}">
                <span class="fs-transaction-icon" aria-hidden="true">&#33;</span>
                <h1>Đơn hàng đã hủy</h1>
                <p>Đơn #${order.id} đã bị hủy nên không thanh toán được nữa.
                    Nếu bạn vẫn muốn đặt hoa, vui lòng đặt một đơn mới.</p>
            </c:when>
            <c:otherwise>
                <h1>Thanh toán QR (demo)</h1>
                <p>Quét mã QR bên dưới bằng điện thoại để mở trang xác nhận thanh toán
                    của đúng đơn này, kiểm tra mã đơn và số tiền rồi bấm
                    <strong>"Xác nhận thanh toán"</strong> trên điện thoại.
                    Đây là bản demo cho đồ án: <strong>không trừ tiền thật</strong>.
                    Xác nhận xong, trang này sẽ tự chuyển sang thành công.</p>

                <div id="qrBox" data-payload="<c:out value="${qrPayload}"/>"
                     style="width:260px;max-width:80vw;margin:0 auto 12px;background:#fff;padding:8px;border:1px solid #eee;border-radius:12px;"
                     role="img" aria-label="Mã QR thanh toán demo cho đơn #${order.id}"></div>
                <p><small>Quét mã bằng điện thoại để xác nhận thanh toán
                    (demo, không trừ tiền thật). Không quét được thì bấm nút bên dưới.</small></p>

                <form action="${ctx}/payment/qr" method="post" class="m-0">
                    <input type="hidden" name="orderId" value="${order.id}"/>
                    <button type="submit" class="fs-btn">Tôi đã thanh toán</button>
                </form>
                <p><small>Chưa muốn thanh toán ngay? Bạn có thể quay lại thanh toán sau
                    từ mục Đơn hàng của bạn.</small></p>
            </c:otherwise>
        </c:choose>

        <dl class="fs-transaction-meta">
            <div><dt>Mã đơn hàng</dt><dd>#${order.id}</dd></div>
            <div><dt>Phương thức thanh toán</dt><dd>${order.paymentMethodText}</dd></div>
            <div>
                <dt>Tình trạng thanh toán</dt>
                <dd><span class="badge ${order.paid ? 'bg-success' : 'bg-warning text-dark'}">${order.paymentStatusText}</span>
                    <c:if test="${order.paid && not empty order.paidAtText}">
                        <small>(${order.paidAtText})</small>
                    </c:if>
                </dd>
            </div>
            <div><dt>Trạng thái đơn</dt><dd><c:out value="${order.statusText}"/></dd></div>
            <c:if test="${not empty order.receiver}">
                <div>
                    <dt>Người nhận</dt>
                    <dd><c:out value="${order.receiver}"/><c:if test="${not empty order.phone}"> - <c:out value="${order.phone}"/></c:if></dd>
                </div>
            </c:if>
            <div class="fs-transaction-total"><dt>Số tiền cần thanh toán</dt><dd>${order.totalText}</dd></div>
        </dl>

        <c:if test="${not empty items}">
            <div class="fs-transaction-items">
                <h2>Chi tiết đơn hàng</h2>
                <c:forEach items="${items}" var="it">
                    <div class="fs-transaction-item">
                        <span>
                            <c:out value="${it.name}"/>
                            <c:if test="${not empty it.variantName}"><small><c:out value="${it.variantName}"/></small></c:if>
                            <small>${it.priceText} &times; ${it.quantity}</small>
                        </span>
                        <span>${it.subTotalText}</span>
                    </div>
                </c:forEach>
            </div>
        </c:if>

        <div class="fs-transaction-actions">
            <a class="fs-btn" href="${ctx}/orders?id=${order.id}">Xem đơn hàng</a>
            <a class="fs-btn-outline" href="${ctx}/account?tab=orders">Đơn hàng của bạn</a>
            <a class="fs-btn-outline" href="${ctx}/products">Tiếp tục mua sắm</a>
        </div>
    </div>
</section>
<c:if test="${order.qrPayable}">
    <script src="${ctx}/assets/js/qrcode-generator.js?v=20261211-3"></script>
    <script>
        (function () {
            var box = document.getElementById('qrBox');
            if (box && typeof qrcode !== 'undefined') {
                var payload = box.dataset.payload || box.getAttribute('data-payload') || '';
                var qr = qrcode(0, 'M'); // 0 = tự chọn phiên bản theo độ dài nội dung
                qr.addData(payload);
                qr.make();
                box.innerHTML = qr.createSvgTag(6, 12);
                var svg = box.querySelector('svg');
                if (svg) {
                    svg.style.width = '100%';
                    svg.style.height = 'auto';
                    svg.style.display = 'block';
                }
            }
            // Tự kiểm tra trạng thái: điện thoại xác nhận xong thì trang này tự chuyển thành công.
            var statusUrl = '${ctx}/payment/qr/status?orderId=${order.id}';
            var timer = window.setInterval(function () {
                fetch(statusUrl, { headers: { 'Accept': 'application/json' } })
                    .then(function (r) { return r.json(); })
                    .then(function (data) {
                        if (data && data.paid) {
                            window.clearInterval(timer);
                            window.location.href = '${ctx}/transaction-result?id=${order.id}&method=QR';
                        } else if (data && data.cancelled) {
                            window.clearInterval(timer);
                            window.location.reload();
                        }
                    })
                    .catch(function () { /* lần kiểm tra sau thử lại */ });
            }, 3000);
        })();
    </script>
</c:if>
