<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<div class="admin-chat">
    <section class="admin-panel admin-chat-list" aria-label="Danh sách khách hàng đã nhắn tin">
        <div class="admin-toolbar">
            <h2>Khách hàng đã nhắn tin</h2>
            <c:if test="${totalUnread > 0}">
                <span class="admin-chat-badge"><c:out value="${totalUnread}"/> chưa đọc</span>
            </c:if>
        </div>
        <c:choose>
            <c:when test="${empty conversations}">
                <p class="admin-chat-empty">Chưa có khách hàng nào nhắn tin cho shop.</p>
            </c:when>
            <c:otherwise>
                <ul class="admin-chat-customers">
                    <c:forEach var="conv" items="${conversations}">
                        <li>
                            <a class="admin-chat-customer ${not empty selected and selected.id == conv.customerId ? 'active' : ''}"
                               href="${ctx}/admin/chat?customerId=${conv.customerId}">
                                <span class="admin-chat-customer-top">
                                    <strong><c:out value="${conv.customerName}"/></strong>
                                    <c:if test="${conv.unread > 0}">
                                        <span class="admin-chat-badge"><c:out value="${conv.unread}"/></span>
                                    </c:if>
                                </span>
                                <span class="admin-chat-customer-email"><c:out value="${conv.email}"/></span>
                                <span class="admin-chat-customer-last"><c:out value="${conv.lastMessage}"/></span>
                                <span class="admin-chat-customer-time"><c:out value="${conv.lastTime}"/></span>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="admin-panel admin-chat-panel" aria-label="Cuộc trò chuyện">
        <c:choose>
            <c:when test="${empty selected}">
                <p class="admin-chat-empty">Chọn một khách hàng ở danh sách bên trái để xem và trả lời tin nhắn.</p>
            </c:when>
            <c:otherwise>
                <div class="admin-toolbar">
                    <h2><c:out value="${selected.name}"/></h2>
                    <span class="admin-chat-customer-email">
                        <c:out value="${selected.email}"/> &middot; <c:out value="${selected.phone}"/>
                    </span>
                </div>
                <div class="admin-chat-messages" id="adminChatMessages"
                     data-ctx="${ctx}" data-customer-id="${selected.id}">
                    <c:forEach var="m" items="${messages}">
                        <div class="admin-chat-row ${m.fromCustomer ? 'theirs' : 'mine'}" data-id="${m.id}">
                            <div class="admin-chat-bubble">
                                <span class="admin-chat-text"><c:out value="${m.message}"/></span>
                                <span class="admin-chat-time"><c:out value="${m.createdAt}"/></span>
                            </div>
                        </div>
                    </c:forEach>
                </div>
                <form class="admin-chat-form" id="adminChatForm">
                    <input type="text" id="adminChatInput" maxlength="1000" autocomplete="off"
                           placeholder="Nhập tin nhắn trả lời khách hàng..." aria-label="Tin nhắn trả lời"/>
                    <button type="submit">Gửi</button>
                </form>
            </c:otherwise>
        </c:choose>
    </section>
</div>
