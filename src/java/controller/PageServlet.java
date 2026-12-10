package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.regex.Pattern;

/** Giới thiệu, liên hệ và các trang chính sách theo cấu trúc trang mẫu. */
@WebServlet(name = "PageServlet", urlPatterns = {"/about", "/contact", "/policy"})
public class PageServlet extends HttpServlet {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+ ]{9,15}$");
    private static final Map<String, String> POLICY_TITLES = Map.of(
            "doi-tra", "Chính sách đổi trả hàng hoàn tiền",
            "kiem-hang", "Chính sách kiểm hàng",
            "thanh-toan", "Chính sách thanh toán",
            "bao-mat", "Chính sách bảo mật",
            "van-chuyen", "Chính sách vận chuyển",
            "chat-luong", "Cam kết chất lượng hoa");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/about".equals(path)) {
            request.setAttribute("title", "Giới thiệu");
            request.getRequestDispatcher("/views/about.jsp").forward(request, response);
        } else if ("/contact".equals(path)) {
            request.setAttribute("title", "Liên hệ");
            request.getRequestDispatcher("/views/contact.jsp").forward(request, response);
        } else {
            String type = request.getParameter("type");
            if (type == null || !POLICY_TITLES.containsKey(type)) type = "doi-tra";
            request.setAttribute("policyType", type);
            request.setAttribute("policyTitle", POLICY_TITLES.get(type));
            request.setAttribute("title", POLICY_TITLES.get(type));
            request.getRequestDispatcher("/views/policy.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"/contact".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        String name = trim(request.getParameter("name"));
        String email = trim(request.getParameter("email"));
        String phone = trim(request.getParameter("phone"));
        String content = trim(request.getParameter("content"));

        String error = null;
        if (name.length() < 2 || name.length() > 100) {
            error = "Họ tên phải từ 2 đến 100 ký tự.";
        } else if (!EMAIL.matcher(email).matches() || email.length() > 100) {
            error = "Email không hợp lệ.";
        } else if (!phone.isEmpty() && !PHONE.matcher(phone).matches()) {
            error = "Số điện thoại không hợp lệ.";
        } else if (content.length() < 5 || content.length() > 2000) {
            error = "Nội dung liên hệ phải từ 5 đến 2000 ký tự.";
        } else if (!Database.getContentDao().insertContact(name, email, phone, content)) {
            error = "Gửi liên hệ thất bại, vui lòng thử lại.";
        }

        if (error != null) {
            request.setAttribute("error_contact", error);
            request.setAttribute("contact_name", name);
            request.setAttribute("contact_email", email);
            request.setAttribute("contact_phone", phone);
            request.setAttribute("contact_content", content);
            request.setAttribute("title", "Liên hệ");
            request.getRequestDispatcher("/views/contact.jsp").forward(request, response);
            return;
        }
        request.getSession().setAttribute("flash", "Hoa nhà LevTun đã nhận được liên hệ của bạn. Cảm ơn bạn!");
        request.getSession().setAttribute("flashType", "success");
        response.sendRedirect(request.getContextPath() + "/contact");
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
