package controller;

import data.dao.ChatDao;
import data.dao.Database;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.User;

/**
 * Chat phía khách hàng: /chat (JSON).
 * GET  ?after=&lt;id cuối&gt;&amp;markRead=1  -> tin mới + số tin chưa đọc của chính khách đang đăng nhập.
 * POST message, after -> gửi tin cho shop rồi trả các tin mới.
 * Chỉ khách hàng (role=user) dùng; admin trả lời ở /admin/chat.
 */
@WebServlet(name = "ChatServlet", urlPatterns = {"/chat"})
public class ChatServlet extends HttpServlet {

    private User currentCustomer(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        User user = (User) session.getAttribute("user");
        return (user == null || user.isAdmin()) ? null : user;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = currentCustomer(request);
        if (user == null) {
            ChatJson.error(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Vui lòng đăng nhập để chat với shop.");
            return;
        }
        ChatDao dao = Database.getChatDao();
        if ("1".equals(request.getParameter("markRead"))) {
            dao.markReadForCustomer(user.getId());
        }
        int after = ChatJson.parseInt(request.getParameter("after"), 0);
        ChatJson.messages(response, dao.findByCustomer(user.getId(), after),
                user.getId(), dao.countUnreadForCustomer(user.getId()));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        User user = currentCustomer(request);
        if (user == null) {
            ChatJson.error(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Vui lòng đăng nhập để chat với shop.");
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
        if (!dao.insert(user.getId(), user.getId(), message)) {
            ChatJson.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Không gửi được tin nhắn, vui lòng thử lại.");
            return;
        }
        dao.markReadForCustomer(user.getId()); // đang mở khung chat nên coi như đã đọc tin của shop
        int after = ChatJson.parseInt(request.getParameter("after"), 0);
        ChatJson.messages(response, dao.findByCustomer(user.getId(), after), user.getId(), 0);
    }
}
