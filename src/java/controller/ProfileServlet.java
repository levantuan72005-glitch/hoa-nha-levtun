package controller;

import data.dao.Database;
import data.utils.API;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.regex.Pattern;
import model.User;

/** Hồ sơ cá nhân: /profile — sửa họ tên/SĐT, đổi mật khẩu. Cần đăng nhập. */
@WebServlet(name = "ProfileServlet", urlPatterns = {"/profile"})
public class ProfileServlet extends HttpServlet {

    private static final Pattern PHONE = Pattern.compile("^[0-9]{9,11}$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/account?tab=info");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String action = request.getParameter("action");

        if ("password".equals(action)) {
            String oldPw = request.getParameter("old_password") == null ? "" : request.getParameter("old_password");
            String newPw = request.getParameter("new_password") == null ? "" : request.getParameter("new_password");
            String confirm = request.getParameter("confirm") == null ? "" : request.getParameter("confirm");
            String error = null;
            if (newPw.length() < 6) error = "Mật khẩu mới phải có ít nhất 6 ký tự.";
            else if (!newPw.equals(confirm)) error = "Mật khẩu xác nhận không khớp.";
            else if (!Database.getUserDao().changePassword(user.getId(), oldPw, newPw)) error = "Mật khẩu cũ không đúng.";
            if (error != null) {
                request.setAttribute("error_password", error);
                showForm(request, response);
                return;
            }
            flash(session, "Đã đổi mật khẩu thành công.", "success");
            response.sendRedirect(request.getContextPath() + "/account?tab=" + ("password".equals(action) ? "password" : "info"));
            return;
        }

        // mặc định: cập nhật hồ sơ
        String name = trim(request.getParameter("name"));
        String phone = trim(request.getParameter("phone"));
        String error = null;
        if (name.length() < 2 || name.length() > 100) {
            error = "Họ tên phải từ 2 đến 100 ký tự.";
        } else if (!PHONE.matcher(phone).matches()) {
            error = "Số điện thoại phải gồm 9 - 11 chữ số.";
        } else if (!phone.equals(user.getPhone()) && Database.getUserDao().existsPhone(phone)) {
            error = "Số điện thoại này đã được tài khoản khác sử dụng.";
        } else if (!Database.getUserDao().updateProfile(user.getId(), name, phone)) {
            error = "Không cập nhật được hồ sơ, vui lòng thử lại.";
        }
        if (error != null) {
            request.setAttribute("error_profile", error);
            request.setAttribute("pf_name", name);
            request.setAttribute("pf_phone", phone);
            showForm(request, response);
            return;
        }
        User fresh = Database.getUserDao().findById(user.getId());
        if (fresh != null) {
            session.setAttribute("user", fresh);
            session.setAttribute("username", API.getName(fresh.getName()));
        }
        flash(session, "Đã cập nhật hồ sơ.", "success");
        response.sendRedirect(request.getContextPath() + "/account?tab=" + ("password".equals(action) ? "password" : "info"));
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Form cũ gửi lỗi về trang tài khoản mới, kèm đủ dữ liệu cho các tab.
        User user = (User) request.getSession().getAttribute("user");
        boolean passwordTab = request.getAttribute("error_password") != null;
        request.setAttribute("tab", passwordTab ? "password" : "info");
        request.setAttribute("orders", Database.getOrderDao().findByUser(user.getId()));
        request.setAttribute("addresses", Database.getAddressDao().findByUser(user.getId()));
        request.setAttribute("provinces", data.utils.Provinces.ALL);
        if (request.getAttribute("pf_name") == null) request.setAttribute("pf_name", user.getName());
        if (request.getAttribute("pf_phone") == null) request.setAttribute("pf_phone", user.getPhone());
        request.setAttribute("title", "Tài khoản của tôi");
        request.getRequestDispatcher("/views/account.jsp").forward(request, response);
    }

    private static void flash(HttpSession s, String msg, String type) {
        s.setAttribute("flash", msg);
        s.setAttribute("flashType", type);
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
}
