package controller;

import data.dao.ChatDao;
import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import model.ChatConversation;
import model.User;

/**
 * Chat phía admin:
 * GET  /admin/chat?customerId=            -> trang Tin nhắn (danh sách khách + cuộc trò chuyện).
 * GET  /admin/chat/messages?customerId=&amp;after= -> JSON tin mới (polling).
 * GET  /admin/chat/conversations         -> JSON danh sách khách + số chưa đọc (khung chat nổi).
 * POST /admin/chat/messages               -> admin trả lời khách.
 * Trang /admin/chat được AuthFilter bảo vệ (chỉ admin); endpoint JSON tự kiểm tra session.
 */
@WebServlet(name = "AdminChatServlet",
        urlPatterns = {"/admin/chat", "/admin/chat/messages", "/admin/chat/conversations"})
public class AdminChatServlet extends HttpServlet {

    private User currentAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        User user = (User) session.getAttribute("user");
        return (user != null && user.isAdmin()) ? user : null;
    }

    /** Khách hợp lệ để chat: tồn tại và không phải admin. */
    private User validCustomer(int customerId) {
        if (customerId <= 0) return null;
        User customer = Database.getUserDao().findById(customerId);
        return (customer == null || customer.isAdmin()) ? null : customer;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/admin/chat/messages".equals(request.getServletPath())) {
            doGetMessages(request, response);
            return;
        }
        if ("/admin/chat/conversations".equals(request.getServletPath())) {
            if (currentAdmin(request) == null) {
                ChatJson.error(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "Chỉ quản trị viên mới được xem tin nhắn.");
                return;
            }
            ChatJson.conversations(response, Database.getChatDao().findConversations());
            return;
        }
        ChatDao dao = Database.getChatDao();
        List<ChatConversation> conversations = dao.findConversations();
        int customerId = ChatJson.parseInt(request.getParameter("customerId"), -1);
        User selected = validCustomer(customerId);
        if (selected != null) {
            dao.markReadForAdmin(selected.getId());
            request.setAttribute("selected", selected);
            request.setAttribute("messages", dao.findByCustomer(selected.getId(), 0));
            conversations = dao.findConversations(); // cập nhật lại số chưa đọc sau khi đã đọc
        }
        int totalUnread = conversations.stream().mapToInt(ChatConversation::getUnread).sum();
        request.setAttribute("conversations", conversations);
        request.setAttribute("totalUnread", totalUnread);
        request.setAttribute("activeMenu", "chat");
        request.setAttribute("title", "Tin nhắn");
        request.getRequestDispatcher("/views/adminchat.jsp").forward(request, response);
    }

    private void doGetMessages(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User admin = currentAdmin(request);
        if (admin == null) {
            ChatJson.error(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Chỉ quản trị viên mới được xem tin nhắn.");
            return;
        }
        User customer = validCustomer(ChatJson.parseInt(request.getParameter("customerId"), -1));
        if (customer == null) {
            ChatJson.error(response, HttpServletResponse.SC_BAD_REQUEST, "Không tìm thấy khách hàng.");
            return;
        }
        ChatDao dao = Database.getChatDao();
        dao.markReadForAdmin(customer.getId()); // admin đang mở cuộc trò chuyện này
        int after = ChatJson.parseInt(request.getParameter("after"), 0);
        ChatJson.messages(response, dao.findByCustomer(customer.getId(), after), admin.getId(), 0);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        User admin = currentAdmin(request);
        if (admin == null) {
            ChatJson.error(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Chỉ quản trị viên mới được trả lời tin nhắn.");
            return;
        }
        User customer = validCustomer(ChatJson.parseInt(request.getParameter("customerId"), -1));
        if (customer == null) {
            ChatJson.error(response, HttpServletResponse.SC_BAD_REQUEST, "Không tìm thấy khách hàng.");
            return;
        }
        String message = ChatJson.clean(request.getParameter("message"));
        if (message.isEmpty()) {
            ChatJson.error(response, HttpServletResponse.SC_BAD_REQUEST, "Tin nhắn không được để trống.");
            return;
        }
        if (message.length() > ChatJson.MAX_LENGTH) {
            ChatJson.error(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Tin nhắn tối đa " + ChatJson.MAX_LENGTH + " ký tự.");
            return;
        }
        ChatDao dao = Database.getChatDao();
        if (!dao.insert(customer.getId(), admin.getId(), message)) {
            ChatJson.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Không gửi được tin nhắn, vui lòng thử lại.");
            return;
        }
        dao.markReadForAdmin(customer.getId());
        int after = ChatJson.parseInt(request.getParameter("after"), 0);
        ChatJson.messages(response, dao.findByCustomer(customer.getId(), after), admin.getId(), 0);
    }
}
