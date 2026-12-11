<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | Hoa nhà LevTun</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/favicon.svg">
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; font-family: "Segoe UI", Arial, sans-serif; background: #fdf6f7; color: #1c1c1c; }
        .wrap { max-width: 440px; margin: 0 auto; padding: 28px 18px 40px; }
        .brand { text-align: center; margin-bottom: 18px; }
        .brand .script { font-size: 30px; color: #b76e79; font-style: italic; }
        .brand .name { font-size: 30px; font-weight: 700; letter-spacing: .5px; }
        .brand .sub { display: block; margin-top: 2px; font-size: 11px; letter-spacing: 4px; color: #8a8a8a; }
        .card { background: #ffffff; border: 1px solid #f0e2e5; border-radius: 16px;
                padding: 26px 22px; box-shadow: 0 10px 30px rgba(183, 110, 121, .12); text-align: center; }
        .icon { display: inline-flex; align-items: center; justify-content: center;
                width: 64px; height: 64px; border-radius: 50%; font-size: 32px;
                background: #e7f6ec; color: #1e9e52; margin-bottom: 12px; }
        .icon.warn { background: #fdf0e4; color: #d97706; }
        h1 { font-size: 22px; margin: 0 0 10px; }
        p { margin: 0 0 14px; line-height: 1.55; color: #444444; }
        .meta { margin: 18px 0; border-top: 1px solid #f3e7ea; }
        .meta div { display: flex; justify-content: space-between; gap: 16px;
                    padding: 11px 2px; border-bottom: 1px solid #f3e7ea; text-align: left; }
        .meta dt { color: #777777; }
        .meta dd { margin: 0; font-weight: 600; text-align: right; }
        .meta .total dd { font-size: 20px; color: #b76e79; }
        .btn { display: block; width: 100%; padding: 15px; border: 0; border-radius: 999px;
               background: #1c1c1c; color: #ffffff; font-size: 16px; font-weight: 700; cursor: pointer; }
        .btn:active { background: #b76e79; }
        .note { margin-top: 14px; font-size: 13px; color: #888888; }
    </style>
</head>
<body>
<main class="wrap">
    <div class="brand">
        <span class="script">Hoa nhà</span> <span class="name">LevTun</span>
        <span class="sub">FLOWER SHOP</span>
    </div>
    <section class="card">
        <c:choose>
            <c:when test="${state == 'invalid'}">
                <span class="icon warn" aria-hidden="true">&#33;</span>
                <h1>Liên kết không hợp lệ</h1>
                <p>Mã QR này không đúng hoặc đã hết hiệu lực. Bạn vui lòng quay lại trang
                    thanh toán trên web của shop để quét lại mã mới nhé.</p>
            </c:when>
            <c:when test="${state == 'paid'}">
                <span class="icon" aria-hidden="true">&#10003;</span>
                <h1>Thanh toán thành công</h1>
                <p>Đơn #${order.id} đã được ghi nhận đã thanh toán (demo)
                    <c:if test="${not empty order.paidAtText}">lúc ${order.paidAtText}</c:if>.
                    Shop sẽ liên hệ xác nhận trước khi giao hoa. Cảm ơn bạn!</p>
            </c:when>
            <c:when test="${state == 'cancelled'}">
                <span class="icon warn" aria-hidden="true">&#33;</span>
                <h1>Đơn hàng đã hủy</h1>
                <p>Đơn #${order.id} đã bị hủy nên không thanh toán được nữa.
                    Nếu bạn vẫn muốn đặt hoa, vui lòng đặt một đơn mới trên web của shop.</p>
            </c:when>
            <c:otherwise>
                <h1>Xác nhận thanh toán</h1>
                <p>Bạn đang xác nhận thanh toán cho đơn hàng dưới đây.
                    Đây là bản demo cho đồ án: <strong>không trừ tiền thật</strong>.</p>
            </c:otherwise>
        </c:choose>

        <c:if test="${state != 'invalid'}">
            <dl class="meta">
                <div><dt>Mã đơn hàng</dt><dd>#${order.id}</dd></div>
                <div><dt>Phương thức</dt><dd>${order.paymentMethodText}</dd></div>
                <div><dt>Tình trạng</dt><dd>${order.paymentStatusText}</dd></div>
                <div class="total"><dt>Số tiền</dt><dd>${order.totalText}</dd></div>
            </dl>
        </c:if>

        <c:if test="${state == 'confirm'}">
            <form method="post" action="${pageContext.request.contextPath}/payment/confirm">
                <input type="hidden" name="orderId" value="${order.id}">
                <input type="hidden" name="token" value="<c:out value="${token}"/>">
                <button type="submit" class="btn">Xác nhận thanh toán</button>
            </form>
            <p class="note">Bấm xác nhận xong, trang thanh toán trên máy tính sẽ tự chuyển
                sang thành công và shop nhận được thông tin đơn đã thanh toán.</p>
        </c:if>
    </section>
</main>
</body>
</html>
