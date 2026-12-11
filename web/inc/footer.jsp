<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<footer class="fs-footer" id="lien-he">
    <div class="container">
        <div class="fs-footer-main">
            <div class="fs-footer-col">
                <a class="fs-logo fs-footer-logo" href="${ctx}/home" aria-label="Hoa nhà LevTun - Trang chủ">
                    <span class="fs-logo-main"><span class="fs-logo-script">Hoa nhà</span><span class="fs-logo-name">LevTun</span><svg class="fs-logo-flower" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3c1.8 2.2 1.8 5 0 7-1.8-2-1.8-4.8 0-7Z"/><path d="M20 8c-.4 2.8-2.2 4.8-4.9 5.3C15.3 10.6 17.3 8.7 20 8Z"/><path d="M4 8c2.7.7 4.7 2.6 4.9 5.3C6.2 12.8 4.4 10.8 4 8Z"/><path d="M12 21c-2.5-1.6-3.6-4.2-3-7 1.9.8 3 2.4 3 4.5 0-2.1 1.1-3.7 3-4.5.6 2.8-.5 5.4-3 7Z"/></svg></span><span class="fs-logo-sub"><span class="fs-logo-line"></span>Flower Shop<span class="fs-logo-line"></span></span>
                </a>
                <p class="fs-footer-about">Hoa tươi thiết kế cho sinh nhật, cưới hỏi, khai trương và mọi dịp đặc biệt. Hoa được cắm thủ công, kèm thiệp viết tay và giao nhanh trong ngày.</p>
                <ul class="fs-footer-contact">
                    <li>123 Đường Hoa Hồng, Quận 1, TP. Hồ Chí Minh</li>
                    <li>Hotline: <a href="tel:0999000000">0999 000 000</a></li>
                    <li>Email: <a href="mailto:levtun@example.com">levtun@example.com</a></li>
                    <li>Giờ mở cửa: 7:00 &ndash; 21:00 hằng ngày</li>
                </ul>
            </div>

            <div class="fs-footer-col">
                <h6>Chính sách khách hàng</h6>
                <ul class="fs-footer-menu">
                    <li><a href="${ctx}/policy?type=chat-luong">Cam kết chất lượng hoa</a></li>
                    <li><a href="${ctx}/policy?type=kiem-hang">Chính sách kiểm hàng</a></li>
                    <li><a href="${ctx}/policy?type=doi-tra">Chính sách đổi trả hàng hoàn tiền</a></li>
                    <li><a href="${ctx}/policy?type=thanh-toan">Chính sách thanh toán</a></li>
                    <li><a href="${ctx}/policy?type=bao-mat">Chính sách bảo mật</a></li>
                    <li><a href="${ctx}/policy?type=van-chuyen">Chính sách vận chuyển</a></li>
                </ul>
            </div>

            <div class="fs-footer-col">
                <h6>Đăng ký nhận tin</h6>
                <p>Nhận thông tin mẫu hoa mới, ưu đãi theo mùa và gợi ý chọn hoa cho từng dịp đặc biệt.</p>
                <form class="fs-newsletter" action="${ctx}/newsletter" method="post">
                    <input type="hidden" name="back" value="<c:out value="${empty currentUrl ? '/home' : currentUrl}"/>"/>
                    <input type="email" name="email" placeholder="Email của bạn" maxlength="100" required aria-label="Email của bạn"/>
                    <button type="submit">Đăng ký</button>
                </form>
                <div class="fs-payment-badges" aria-label="Phương thức thanh toán">
                    <span>COD</span><span>QR</span><span>Visa</span><span>Mastercard</span>
                </div>
            </div>

            <div class="fs-footer-col">
                <h6>Liên kết mạng xã hội</h6>
                <div class="fs-footer-social">
                    <a href="#" aria-label="Facebook của Hoa nhà LevTun">
                        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M14 8h2.5V4.5H14A4.5 4.5 0 0 0 9.5 9v2H7v3.5h2.5V21H13v-6.5h2.4l.6-3.5h-3V9c0-.6.4-1 1-1Z"/></svg>
                    </a>
                    <a href="#" aria-label="YouTube của Hoa nhà LevTun">
                        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M21.6 7.2a2.8 2.8 0 0 0-2-2C17.9 4.8 12 4.8 12 4.8s-5.9 0-7.6.4a2.8 2.8 0 0 0-2 2A29 29 0 0 0 2 12a29 29 0 0 0 .4 4.8 2.8 2.8 0 0 0 2 2c1.7.4 7.6.4 7.6.4s5.9 0 7.6-.4a2.8 2.8 0 0 0 2-2A29 29 0 0 0 22 12a29 29 0 0 0-.4-4.8ZM10 15.2V8.8L15.5 12 10 15.2Z"/></svg>
                    </a>
                    <a href="#" aria-label="Shopee của Hoa nhà LevTun">
                        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M6.2 8.5h11.6l1 12H5.2l1-12Zm2.3 0a3.5 3.5 0 0 1 7 0h-2a1.6 1.6 0 0 0-3 0h-2Z"/></svg>
                    </a>
                </div>
                <p>Theo dõi Hoa nhà LevTun để xem mẫu hoa mới và những câu chuyện nhỏ sau mỗi bó hoa.</p>
                <ul class="fs-footer-menu">
                    <li><a href="${ctx}/about">Giới thiệu</a></li>
                    <li><a href="${ctx}/blogs">Bài viết</a></li>
                    <li><a href="${ctx}/contact">Liên hệ</a></li>
                </ul>
            </div>
        </div>
        <div class="fs-copy">&copy; 2026 Hoa nhà LevTun &mdash; Hoa tươi giao tận nơi</div>
    </div>
</footer>
<button class="fs-back-top" type="button" id="fsBackTop" aria-label="Lên đầu trang">
    <span>Lên đầu trang</span>
    <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 19V5M5 12l7-7 7 7"/></svg>
</button>
<%-- Admin đăng nhập: khung chat nổi Tin nhắn khách hàng (chấm đỏ chưa đọc).
     Khách/khách chưa đăng nhập: ChatBot theo từ khóa + chat trực tiếp với shop. --%>
<c:choose>
<c:when test="${not empty sessionScope.user and sessionScope.user.admin}">
    <jsp:include page="_adminchatwidget.jsp"/>
</c:when>
<c:otherwise>
    <button class="fs-chat-btn" type="button" id="fsChatBtn" aria-haspopup="dialog" aria-expanded="false">
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M21 11.5a8.5 8.5 0 0 1-12.4 7.5L3 21l2-5.6A8.5 8.5 0 1 1 21 11.5Z"/></svg>
        <span>ChatBot &amp; shop</span>
        <span class="fs-chat-badge" id="fsChatBadge" hidden>0</span>
    </button>
    <section class="fs-chat-panel" id="fsChatPanel" role="dialog" aria-label="ChatBot và chat với Hoa nhà LevTun"
             data-ctx="${ctx}" data-logged-in="${not empty sessionScope.user}" hidden>
        <div class="fs-chat-head">
            <div>
                <strong>Hoa nhà LevTun</strong>
                <span>ChatBot trả lời ngay &middot; Shop mở cửa 7:00 &ndash; 21:00</span>
            </div>
            <button type="button" id="fsChatClose" aria-label="Đóng khung chat">&times;</button>
        </div>
        <div class="fs-chat-tabs" role="tablist">
            <button type="button" class="fs-chat-tab active" data-chat-tab="bot" role="tab">ChatBot</button>
            <button type="button" class="fs-chat-tab" data-chat-tab="shop" role="tab">Chat với shop</button>
        </div>
        <div class="fs-chat-pane" data-chat-pane="bot">
            <div class="fs-chat-messages" id="fsBotMessages">
                <p class="fs-chat-hint">Chào bạn! Mình là ChatBot của Hoa nhà LevTun. Bạn cứ hỏi ví dụ:
                    &ldquo;hoa sinh nhật dưới 500k&rdquo;, &ldquo;tư vấn hoa tặng mẹ&rdquo;,
                    &ldquo;phí giao hàng&rdquo; hoặc &ldquo;thanh toán QR&rdquo;.</p>
            </div>
            <div class="fs-bot-quick">
                <button type="button" data-bot-q="Hoa sinh nhật">Hoa sinh nhật</button>
                <button type="button" data-bot-q="Hoa cưới">Hoa cưới</button>
                <button type="button" data-bot-q="Hoa dưới 500 nghìn">Dưới 500 nghìn</button>
                <button type="button" data-bot-q="Phí giao hàng bao nhiêu?">Phí giao hàng</button>
                <button type="button" data-bot-q="Thanh toán QR thế nào?">Thanh toán QR</button>
            </div>
            <form class="fs-chat-form" id="fsBotForm">
                <input type="text" id="fsBotInput" maxlength="500" autocomplete="off"
                       placeholder="Hỏi ChatBot..." aria-label="Câu hỏi cho ChatBot"/>
                <button type="submit">Gửi</button>
            </form>
        </div>
        <div class="fs-chat-pane" data-chat-pane="shop" hidden>
            <c:choose>
                <c:when test="${empty sessionScope.user}">
                    <div class="fs-chat-messages">
                        <p class="fs-chat-hint">Để nhắn trực tiếp với shop (admin trả lời), bạn cần đăng nhập tài khoản khách hàng.</p>
                        <p class="fs-chat-login"><a class="fs-btn" href="${ctx}/login">Đăng nhập để chat với shop</a></p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="fs-chat-messages" id="fsChatMessages">
                        <p class="fs-chat-hint">Chào bạn! Bạn cần shop tư vấn mẫu hoa nào, cứ nhắn tại đây nhé.</p>
                    </div>
                    <form class="fs-chat-form" id="fsChatForm">
                        <input type="text" id="fsChatInput" maxlength="1000" autocomplete="off"
                               placeholder="Nhập tin nhắn..." aria-label="Tin nhắn gửi shop"/>
                        <button type="submit">Gửi</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</c:otherwise>
</c:choose>
<script src="${ctx}/assets/js/hoa-xinh-20261210.js?v=20261211-3"></script>
</body>
</html>
