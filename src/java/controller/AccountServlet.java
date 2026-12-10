package controller;

import data.dao.Database;
import data.utils.API;
import data.utils.Provinces;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;
import java.util.regex.Pattern;
import model.User;

/**
 * Trang tài khoản: /account?tab=info|orders|password|addresses. Cần đăng nhập (AuthFilter).
 * POST action=update-profile|change-password|add-address|update-address|delete-address|default-address.
 */
@WebServlet(name = "AccountServlet", urlPatterns = {"/account"})
public class AccountServlet extends HttpServlet {

    private static final Pattern PHONE = Pattern.compile("^[0-9]{9,11}$");
    private static final Set<String> TABS = Set.of("info", "orders", "password", "addresses");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        request.setAttribute("pf_name", user.getName());
        request.setAttribute("pf_phone", user.getPhone());
        show(request, response, tab(request.getParameter("tab")));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String action = trim(request.getParameter("action"));
        switch (action) {
            case "change-password" -> changePassword(request, response, session, user);
            case "add-address", "update-address", "delete-address", "default-address" ->
                    address(request, response, session, user, action);
            default -> updateProfile(request, response, session, user);
        }
    }

    private void updateProfile(HttpServletRequest request, HttpServletResponse response,
                               HttpSession session, User user) throws ServletException, IOException {
        String name = firstNonBlank(request.getParameter("name"), request.getParameter("pf_name"));
        String phone = firstNonBlank(request.getParameter("phone"), request.getParameter("pf_phone"));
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
            show(request, response, "info");
            return;
        }
        User fresh = Database.getUserDao().findById(user.getId());
        if (fresh != null) {
            session.setAttribute("user", fresh);
            session.setAttribute("username", API.getName(fresh.getName()));
        }
        flash(session, "Đã cập nhật hồ sơ.", "success");
        response.sendRedirect(request.getContextPath() + "/account?tab=info");
    }

    private void changePassword(HttpServletRequest request, HttpServletResponse response,
                                HttpSession session, User user) throws ServletException, IOException {
        String oldPw = firstNonBlank(request.getParameter("old_password"), request.getParameter("oldPassword"));
        String newPw = firstNonBlank(request.getParameter("new_password"), request.getParameter("newPassword"));
        String confirm = trim(request.getParameter("confirm"));
        if (confirm.isEmpty()) confirm = trim(request.getParameter("confirm_password"));
        if (confirm.isEmpty()) confirm = trim(request.getParameter("confirmPassword"));
        String error = null;
        if (newPw.length() < 6) error = "Mật khẩu mới phải có ít nhất 6 ký tự.";
        else if (!newPw.equals(confirm)) error = "Mật khẩu xác nhận không khớp.";
        else if (!Database.getUserDao().changePassword(user.getId(), oldPw, newPw)) error = "Mật khẩu cũ không đúng.";
        if (error != null) {
            request.setAttribute("error_password", error);
            request.setAttribute("pf_name", user.getName());
            request.setAttribute("pf_phone", user.getPhone());
            show(request, response, "password");
            return;
        }
        flash(session, "Đã đổi mật khẩu thành công.", "success");
        response.sendRedirect(request.getContextPath() + "/account?tab=password");
    }

    private void address(HttpServletRequest request, HttpServletResponse response,
                         HttpSession session, User user, String action) throws ServletException, IOException {
        int addressId = parseInt(request.getParameter("addressId"));
        if (addressId <= 0) addressId = parseInt(request.getParameter("id"));
        String error = null;
        String message = null;

        if ("delete-address".equals(action)) {
            if (Database.getAddressDao().delete(addressId, user.getId())) message = "Đã xóa địa chỉ.";
            else error = "Không tìm thấy địa chỉ cần xóa.";
        } else if ("default-address".equals(action)) {
            if (Database.getAddressDao().setDefault(addressId, user.getId())) message = "Đã đặt làm địa chỉ mặc định.";
            else error = "Không tìm thấy địa chỉ.";
        } else {
            String receiver = trim(request.getParameter("receiver"));
            String phone = trim(request.getParameter("phone"));
            String address = trim(request.getParameter("address"));
            String province = trim(request.getParameter("province"));
            boolean isDefault = isChecked(request.getParameter("isDefault"))
                    || isChecked(request.getParameter("is_default"));
            if (receiver.length() < 2 || receiver.length() > 100) {
                error = "Tên người nhận phải từ 2 đến 100 ký tự.";
            } else if (!PHONE.matcher(phone).matches()) {
                error = "Số điện thoại phải gồm 9 - 11 chữ số.";
            } else if (address.length() < 5 || address.length() > 255) {
                error = "Địa chỉ phải từ 5 đến 255 ký tự.";
            } else if (province.isEmpty() || province.length() > 100) {
                error = "Vui lòng chọn tỉnh/thành phố.";
            } else if ("add-address".equals(action)) {
                if (Database.getAddressDao().insert(user.getId(), receiver, phone, address, province, isDefault) > 0) {
                    message = "Đã thêm địa chỉ mới.";
                } else {
                    error = "Không lưu được địa chỉ, vui lòng thử lại.";
                }
            } else if (Database.getAddressDao().update(addressId, user.getId(), receiver, phone, address, province, isDefault)) {
                message = "Đã cập nhật địa chỉ.";
            } else {
                error = "Không tìm thấy địa chỉ cần sửa.";
            }
        }

        if (error != null) {
            request.setAttribute("error_address", error);
            request.setAttribute("pf_name", user.getName());
            request.setAttribute("pf_phone", user.getPhone());
            show(request, response, "addresses");
            return;
        }
        flash(session, message, "success");
        response.sendRedirect(request.getContextPath() + "/account?tab=addresses");
    }

    private void show(HttpServletRequest request, HttpServletResponse response, String tab)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        request.setAttribute("tab", tab);
        request.setAttribute("orders", Database.getOrderDao().findByUser(user.getId()));
        request.setAttribute("addresses", Database.getAddressDao().findByUser(user.getId()));
        request.setAttribute("provinces", Provinces.ALL);
        if (request.getAttribute("pf_name") == null) request.setAttribute("pf_name", user.getName());
        if (request.getAttribute("pf_phone") == null) request.setAttribute("pf_phone", user.getPhone());
        request.setAttribute("title", "Tài khoản của tôi");
        request.getRequestDispatcher("/views/account.jsp").forward(request, response);
    }

    private static String tab(String value) {
        String t = trim(value);
        return TABS.contains(t) ? t : "info";
    }

    private static boolean isChecked(String value) {
        return value != null && (value.equals("1") || value.equalsIgnoreCase("on")
                || value.equalsIgnoreCase("true"));
    }

    private static void flash(HttpSession s, String msg, String type) {
        s.setAttribute("flash", msg);
        s.setAttribute("flashType", type);
    }

    private static String firstNonBlank(String a, String b) {
        String v = trim(a);
        return v.isEmpty() ? trim(b) : v;
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }
}
