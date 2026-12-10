package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import model.User;

/** Admin quản lý khách hàng: /admin/customers — sửa tên/SĐT, khóa/mở, xóa khi chưa có đơn. Chỉ admin. */
@WebServlet(name = "AdminCustomersServlet", urlPatterns = {"/admin/customers"})
public class AdminCustomersServlet extends HttpServlet {

    private static final Pattern PHONE = Pattern.compile("^[0-9]{9,11}$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = AdminSupport.trim(request.getParameter("action"));
        if ("edit".equals(action)) {
            int id = AdminSupport.parseInt(request.getParameter("id"), -1);
            User item = id > 0 ? Database.getUserDao().findById(id) : null;
            if (item == null || item.isAdmin()) {
                AdminSupport.flash(request.getSession(), "Không tìm thấy khách hàng.", "warning");
                response.sendRedirect(request.getContextPath() + "/admin/customers");
                return;
            }
            request.setAttribute("item", item);
            request.setAttribute("activeMenu", "customers");
            request.setAttribute("title", "Sửa khách hàng");
            request.getRequestDispatcher("/views/admincustomeredit.jsp").forward(request, response);
            return;
        }
        String q = AdminSupport.trim(request.getParameter("q"));
        String needle = q.toLowerCase(Locale.ROOT);
        List<User> all = Database.getUserDao().findAllCustomers().stream()
                .filter(u -> needle.isEmpty() || AdminSupport.contains(u.getName(), needle)
                        || AdminSupport.contains(u.getEmail(), needle)
                        || AdminSupport.contains(u.getPhone(), needle))
                .toList();
        request.setAttribute("customers", AdminSupport.paginate(request, all));
        request.setAttribute("q", q);
        request.setAttribute("activeMenu", "customers");
        request.setAttribute("title", "Khách hàng");
        request.getRequestDispatcher("/views/admincustomers.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String action = AdminSupport.trim(request.getParameter("action"));
        int id = AdminSupport.parseInt(request.getParameter("id"), -1);
        User existing = id > 0 ? Database.getUserDao().findById(id) : null;
        if (existing != null && existing.isAdmin()) existing = null;

        if ("delete".equals(action) || "hide".equals(action) || "show".equals(action)
                || "toggle-status".equals(action)) {
            if (existing == null) {
                AdminSupport.flash(session, "Không tìm thấy khách hàng.", "danger");
            } else if ("delete".equals(action)) {
                int orders = Database.getUserDao().countOrders(id);
                if (orders > 0) {
                    AdminSupport.flash(session, "Khách hàng đã có " + orders
                            + " đơn hàng nên không xóa được. Hãy khóa tài khoản thay thế.", "warning");
                } else if (Database.getUserDao().deleteCustomer(id)) {
                    AdminSupport.flash(session, "Đã xóa khách hàng \"" + existing.getName() + "\".", "success");
                } else {
                    AdminSupport.flash(session, "Không xóa được khách hàng.", "danger");
                }
            } else {
                boolean active = "show".equals(action)
                        || ("toggle-status".equals(action) && !existing.isActive());
                Database.getUserDao().setStatus(id, active ? 1 : 0);
                AdminSupport.flash(session, active ? "Đã mở khóa tài khoản khách hàng."
                        : "Đã khóa tài khoản khách hàng.", "success");
            }
            response.sendRedirect(request.getContextPath() + "/admin/customers");
            return;
        }

        // action=save
        String name = AdminSupport.trim(request.getParameter("name"));
        String phone = AdminSupport.trim(request.getParameter("phone"));
        int status = AdminSupport.checked(request, "status") ? 1 : 0;
        String error = null;
        if (existing == null) error = "Không tìm thấy khách hàng.";
        else if (name.length() < 2 || name.length() > 100) error = "Họ tên phải từ 2 đến 100 ký tự.";
        else if (!PHONE.matcher(phone).matches()) error = "Số điện thoại phải gồm 9 - 11 chữ số.";
        else if (!phone.equals(existing.getPhone()) && Database.getUserDao().existsPhone(phone)) {
            error = "Số điện thoại này đã được tài khoản khác sử dụng.";
        } else if (!Database.getUserDao().updateCustomer(id, name, phone, status)) {
            error = "Không lưu được khách hàng.";
        }
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("item", existing == null
                    ? new User(Math.max(0, id), name, "", phone, "user", status)
                    : new User(id, name, existing.getEmail(), phone, "user", status, existing.getOrderCount()));
            request.setAttribute("activeMenu", "customers");
            request.setAttribute("title", "Sửa khách hàng");
            request.getRequestDispatcher("/views/admincustomeredit.jsp").forward(request, response);
            return;
        }
        AdminSupport.flash(session, "Đã cập nhật khách hàng.", "success");
        response.sendRedirect(request.getContextPath() + "/admin/customers");
    }
}
