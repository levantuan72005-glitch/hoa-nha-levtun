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
import model.Supplier;

/** Admin quản lý nhà cung cấp: /admin/suppliers. Chỉ admin. */
@WebServlet(name = "AdminSuppliersServlet", urlPatterns = {"/admin/suppliers"})
public class AdminSuppliersServlet extends HttpServlet {

    private static final Pattern PHONE = Pattern.compile("^[0-9]{9,11}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = AdminSupport.trim(request.getParameter("action"));
        if ("add".equals(action) || "edit".equals(action)) {
            Supplier item = new Supplier(0, "", "", "", "", true);
            if ("edit".equals(action)) {
                int id = AdminSupport.parseInt(request.getParameter("id"), -1);
                item = id > 0 ? Database.getSupplierDao().find(id) : null;
                if (item == null) {
                    AdminSupport.flash(request.getSession(), "Không tìm thấy nhà cung cấp.", "warning");
                    response.sendRedirect(request.getContextPath() + "/admin/suppliers");
                    return;
                }
            }
            request.setAttribute("item", item);
            request.setAttribute("activeMenu", "suppliers");
            request.setAttribute("title", item.getId() > 0 ? "Sửa nhà cung cấp" : "Thêm nhà cung cấp");
            request.getRequestDispatcher("/views/adminsupplieredit.jsp").forward(request, response);
            return;
        }
        String q = AdminSupport.trim(request.getParameter("q"));
        String needle = q.toLowerCase(Locale.ROOT);
        List<Supplier> all = Database.getSupplierDao().findAll().stream()
                .filter(s -> needle.isEmpty() || AdminSupport.contains(s.getName(), needle)
                        || AdminSupport.contains(s.getPhone(), needle)
                        || AdminSupport.contains(s.getEmail(), needle))
                .toList();
        request.setAttribute("suppliers", AdminSupport.paginate(request, all));
        request.setAttribute("q", q);
        request.setAttribute("activeMenu", "suppliers");
        request.setAttribute("title", "Nhà cung cấp");
        request.getRequestDispatcher("/views/adminsuppliers.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String action = AdminSupport.trim(request.getParameter("action"));
        int id = AdminSupport.parseInt(request.getParameter("id"), -1);
        Supplier existing = id > 0 ? Database.getSupplierDao().find(id) : null;

        if ("delete".equals(action) || "hide".equals(action) || "show".equals(action)
                || "toggle-status".equals(action)) {
            if (existing == null) {
                AdminSupport.flash(session, "Không tìm thấy nhà cung cấp.", "danger");
            } else if ("delete".equals(action)) {
                boolean ok = Database.getSupplierDao().delete(id);
                AdminSupport.flash(session, ok ? "Đã xóa nhà cung cấp \"" + existing.getName() + "\"."
                        : "Không xóa được nhà cung cấp.", ok ? "success" : "danger");
            } else {
                boolean show = "show".equals(action) || ("toggle-status".equals(action) && !existing.isStatus());
                Database.getSupplierDao().setStatus(id, show);
                AdminSupport.flash(session, show ? "Đã hiện nhà cung cấp." : "Đã ẩn nhà cung cấp.", "success");
            }
            response.sendRedirect(request.getContextPath() + "/admin/suppliers");
            return;
        }

        String name = AdminSupport.trim(request.getParameter("name"));
        String phone = AdminSupport.trim(request.getParameter("phone"));
        String email = AdminSupport.trim(request.getParameter("email"));
        String address = AdminSupport.trim(request.getParameter("address"));
        boolean status = AdminSupport.checked(request, "status");
        String error = null;
        if (name.length() < 2 || name.length() > 150) error = "Tên nhà cung cấp phải từ 2 đến 150 ký tự.";
        else if (!phone.isEmpty() && !PHONE.matcher(phone).matches()) error = "Số điện thoại phải gồm 9 - 11 chữ số.";
        else if (!email.isEmpty() && !EMAIL.matcher(email).matches()) error = "Email không hợp lệ.";
        else if (address.length() > 255) error = "Địa chỉ tối đa 255 ký tự.";
        else if (id > 0) {
            if (existing == null) error = "Không tìm thấy nhà cung cấp.";
            else if (!Database.getSupplierDao().update(id, name, phone, email, address, status)) {
                error = "Không lưu được nhà cung cấp.";
            }
        } else if (Database.getSupplierDao().insert(name, phone, email, address, status) <= 0) {
            error = "Không lưu được nhà cung cấp.";
        }
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("item", new Supplier(Math.max(0, id), name, phone, email, address, status));
            request.setAttribute("activeMenu", "suppliers");
            request.setAttribute("title", id > 0 ? "Sửa nhà cung cấp" : "Thêm nhà cung cấp");
            request.getRequestDispatcher("/views/adminsupplieredit.jsp").forward(request, response);
            return;
        }
        AdminSupport.flash(session, id > 0 ? "Đã cập nhật nhà cung cấp."
                : "Đã thêm nhà cung cấp \"" + name + "\".", "success");
        response.sendRedirect(request.getContextPath() + "/admin/suppliers");
    }
}
