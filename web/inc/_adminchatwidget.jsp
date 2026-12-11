<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Khung chat nổi cho admin: nút góc phải dưới + chấm đỏ số tin chưa đọc,
     danh sách từng khách (chấm đỏ riêng) và trả lời trực tiếp. Chỉ hiện khi admin đăng nhập. --%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-chat-widget.css?v=20261211-3">
<button class="fs-adminchat-btn" type="button" id="fsAdminChatBtn"
        aria-haspopup="dialog" aria-expanded="false">
    <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M21 11.5a8.5 8.5 0 0 1-12.4 7.5L3 21l2-5.6A8.5 8.5 0 1 1 21 11.5Z"/></svg>
    <span>Tin nhắn khách hàng</span>
    <span class="fs-adminchat-dot" id="fsAdminChatDot" hidden></span>
    <span class="fs-adminchat-badge" id="fsAdminChatBadge" hidden>0</span>
</button>
<section class="fs-adminchat-panel" id="fsAdminChatPanel" role="dialog"
         aria-label="Tin nhắn khách hàng" data-ctx="${pageContext.request.contextPath}" hidden>
    <div class="fs-adminchat-head">
        <button type="button" id="fsAdminChatBack" aria-label="Quay lại danh sách khách" hidden>&#8592;</button>
        <div>
            <strong id="fsAdminChatTitle">Tin nhắn khách hàng</strong>
            <span id="fsAdminChatSubtitle">Khách nhắn tin sẽ hiện tại đây</span>
        </div>
        <button type="button" id="fsAdminChatClose" aria-label="Đóng khung chat">&times;</button>
    </div>
    <div class="fs-adminchat-list" id="fsAdminChatList">
        <p class="fs-adminchat-hint">Đang tải danh sách khách...</p>
    </div>
    <div class="fs-adminchat-thread" id="fsAdminChatThread" hidden>
        <div class="fs-adminchat-messages" id="fsAdminChatMessages"></div>
        <form class="fs-adminchat-form" id="fsAdminChatForm">
            <input type="text" id="fsAdminChatInput" maxlength="1000" autocomplete="off"
                   placeholder="Trả lời khách..." aria-label="Tin nhắn trả lời khách">
            <button type="submit">Gửi</button>
        </form>
    </div>
</section>
<script src="${pageContext.request.contextPath}/assets/js/admin-chat-widget.js?v=20261211-4"></script>
