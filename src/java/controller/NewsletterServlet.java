package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;

/** Đăng ký nhận tin ở footer, lưu thật vào CSDL và chống trùng email. */
@WebServlet(name = "NewsletterServlet", urlPatterns = {"/newsletter"})
public class NewsletterServlet extends HttpServlet {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email") == null ? "" : request.getParameter("email").trim();
        String message;
        String type;
        if (!EMAIL.matcher(email).matches() || email.length() > 100) {
            message = "Email đăng ký nhận tin không hợp lệ.";
            type = "danger";
        } else {
            int result = Database.getContentDao().subscribeNewsletter(email);
            if (result == 1) {
                message = "Đăng ký nhận tin thành công. Cảm ơn bạn đã đồng hành cùng Hoa nhà LevTun!";
                type = "success";
            } else if (result == 0) {
                message = "Email này đã đăng ký nhận tin tại Hoa nhà LevTun.";
                type = "info";
            } else {
                message = "Đăng ký nhận tin thất bại, vui lòng thử lại.";
                type = "danger";
            }
        }
        request.getSession().setAttribute("flash", message);
        request.getSession().setAttribute("flashType", type);
        response.sendRedirect(request.getContextPath() + safeBack(request.getParameter("back")));
    }

    private static String safeBack(String back) {
        if (back == null) return "/home";
        String value = back.trim();
        if (!value.startsWith("/") || value.startsWith("//") || value.contains("\\")
                || value.contains("\r") || value.contains("\n")) {
            return "/home";
        }
        return value;
    }
}
