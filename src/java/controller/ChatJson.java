package controller;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import model.ChatConversation;
import model.ChatMessage;

/** Ghi phản hồi JSON cho chat (không cần thư viện ngoài). Nội dung được escape đầy đủ. */
final class ChatJson {

    static final int MAX_LENGTH = 1000;

    private ChatJson() { }

    static String clean(String raw) {
        return raw == null ? "" : raw.trim();
    }

    static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(clean(s));
        } catch (Exception e) {
            return def;
        }
    }

    static void error(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.print("{\"ok\":false,\"error\":\"" + escape(message) + "\"}");
        }
    }

    /** messages: các tin mới hơn afterId phía client; mine = tin do người đang xem gửi. */
    static void messages(HttpServletResponse response, List<ChatMessage> messages,
                         int currentUserId, int unread) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        try (PrintWriter out = response.getWriter()) {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"ok\":true,\"unread\":").append(unread).append(",\"messages\":[");
            for (int i = 0; i < messages.size(); i++) {
                ChatMessage m = messages.get(i);
                if (i > 0) sb.append(',');
                sb.append("{\"id\":").append(m.getId())
                        .append(",\"mine\":").append(m.getSenderId() == currentUserId)
                        .append(",\"message\":\"").append(escape(m.getMessage())).append('"')
                        .append(",\"time\":\"").append(escape(m.getCreatedAt())).append("\"}");
            }
            sb.append("]}");
            out.print(sb.toString());
        }
    }

    /** Danh sách cuộc trò chuyện cho khung chat nổi của admin, kèm tổng số chưa đọc. */
    static void conversations(HttpServletResponse response,
                              List<ChatConversation> conversations) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        int totalUnread = conversations.stream().mapToInt(ChatConversation::getUnread).sum();
        try (PrintWriter out = response.getWriter()) {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"ok\":true,\"totalUnread\":").append(totalUnread)
                    .append(",\"conversations\":[");
            for (int i = 0; i < conversations.size(); i++) {
                ChatConversation c = conversations.get(i);
                if (i > 0) sb.append(',');
                sb.append("{\"customerId\":").append(c.getCustomerId())
                        .append(",\"name\":\"").append(escape(c.getCustomerName())).append('\"')
                        .append(",\"email\":\"").append(escape(c.getEmail())).append('\"')
                        .append(",\"lastMessage\":\"").append(escape(c.getLastMessage())).append('\"')
                        .append(",\"lastTime\":\"").append(escape(c.getLastTime())).append('\"')
                        .append(",\"unread\":").append(c.getUnread()).append('}');
            }
            sb.append("]}");
            out.print(sb.toString());
        }
    }

    static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.toString();
    }
}
