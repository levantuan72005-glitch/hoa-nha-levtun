package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Đặt lại mật khẩu ở mức demo: kiểm tra email có tồn tại rồi thông báo đã gửi hướng dẫn.
 * Bản demo chưa kết nối máy chủ email thật.
 */
@WebServlet(name = "ForgotPasswordServlet", urlPatterns = {"/forgot-password"})
public class ForgotPasswordServlet extends HttpServlet {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email") == null ? "" : request.getParameter("email").trim();
        request.setAttribute("forgot_email", email);
        if (!EMAIL.matcher(email).matches() || email.length() > 100) {
            request.setAttribute("error_forgot", "Email không hợp lệ.");
        } else if (!Database.getUserDao().existsEmail(email)) {
            request.setAttribute("error_forgot", "Email này chưa được đăng ký tại Hoa nhà LevTun.");
        } else {
            request.setAttribute("success_forgot",
                    "Hoa nhà LevTun đã gửi hướng dẫn đặt lại mật khẩu tới email của bạn. "
                    + "Bản demo chưa gửi email thật, vui lòng liên hệ hotline nếu cần hỗ trợ ngay.");
        }
        showForm(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("title", "Đặt lại mật khẩu");
        request.getRequestDispatcher("/views/forgotpassword.jsp").forward(request, response);
    }
}
