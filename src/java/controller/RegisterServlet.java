package controller;

import data.dao.Database;
import data.dao.UserDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;

/** Đăng ký tài khoản khách hàng (role = user). */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9]{9,11}$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("user") != null) {
            response.sendRedirect("home");
            return;
        }
        request.setAttribute("title", "Đăng ký");
        request.getRequestDispatcher("/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("social".equals(request.getParameter("action"))) {
            String provider = "google".equals(request.getParameter("provider")) ? "Google" : "Facebook";
            request.setAttribute("error_register",
                    "Đăng ký bằng " + provider + " chưa được kết nối trong bản demo. Vui lòng đăng ký bằng email.");
            request.setAttribute("title", "Đăng ký");
            request.getRequestDispatcher("/views/register.jsp").forward(request, response);
            return;
        }
        String lastName = trim(request.getParameter("lastName"));
        String firstName = trim(request.getParameter("firstName"));
        String legacyName = trim(request.getParameter("name"));
        String name = !legacyName.isEmpty() ? legacyName
                : (lastName + " " + firstName).trim().replaceAll("\\s+", " ");
        String email = trim(request.getParameter("email"));
        String phone = trim(request.getParameter("phone"));
        String password = request.getParameter("password") == null ? "" : request.getParameter("password");
        String confirm = request.getParameter("confirm");

        String error = null;
        UserDao dao = Database.getUserDao();
        if (lastName.isEmpty() && legacyName.isEmpty()) {
            error = "Vui lòng nhập họ của bạn.";
        } else if (firstName.isEmpty() && legacyName.isEmpty()) {
            error = "Vui lòng nhập tên của bạn.";
        } else if (name.length() < 2 || name.length() > 100) {
            error = "Họ tên phải từ 2 đến 100 ký tự.";
        } else if (!EMAIL.matcher(email).matches() || email.length() > 100) {
            error = "Email không hợp lệ.";
        } else if (!PHONE.matcher(phone).matches()) {
            error = "Số điện thoại phải gồm 9 - 11 chữ số.";
        } else if (password.length() < 6) {
            error = "Mật khẩu phải có ít nhất 6 ký tự.";
        } else if (!password.equals(confirm)) {
            error = "Mật khẩu xác nhận không khớp.";
        } else if (dao.existsEmail(email)) {
            error = "Email này đã được đăng ký.";
        } else if (dao.existsPhone(phone)) {
            error = "Số điện thoại này đã được đăng ký.";
        } else if (!dao.insert(name, email, phone, password, "user")) {
            error = "Đăng ký thất bại, vui lòng thử lại.";
        }

        if (error != null) {
            request.setAttribute("error_register", error);
            request.setAttribute("reg_name", name);
            request.setAttribute("reg_last_name", lastName);
            request.setAttribute("reg_first_name", firstName);
            request.setAttribute("reg_email", email);
            request.setAttribute("reg_phone", phone);
            request.setAttribute("title", "Đăng ký");
            request.getRequestDispatcher("/views/register.jsp").forward(request, response);
            return;
        }
        request.getSession().setAttribute("flash", "Đăng ký thành công! Mời bạn đăng nhập.");
        request.getSession().setAttribute("flashType", "success");
        response.sendRedirect("login");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
