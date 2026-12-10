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
import model.Shipper;

/** Admin quản lý shipper giao hoa: /admin/shippers. Chỉ admin. */
@WebServlet(name = "AdminShippersServlet", urlPatterns = {"/admin/shippers"})
public class AdminShippersServlet extends HttpServlet {

    private static final Pattern PHONE = Pattern.compile("^[0-9]{9,11}$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = AdminSupport.trim(request.getParameter("action"));
        if ("add".equals(action) || "edit".equals(action)) {
            Shipper item = new Shipper(0, "", "", "", true);
            if ("edit".equals(action)) {
                int id = AdminSupport.parseInt(request.getParameter("id"), -1);
                item = id > 0 ? Database.getShipperDao().find(id) : null;
                if (item == null) {
                    AdminSupport.flash(request.getSession(), "Không tìm thấy shipper.", "warning");
                    response.sendRedirect(request.getContextPath() + "/admin/shippers");
                    return;
                }
            }
            request.setAttribute("item", item);
            request.setAttribute("activeMenu", "shippers");
            request.setAttribute("title", item.getId() > 0 ? "Sửa shipper" : "Thêm shipper");
            request.getRequestDispatcher("/views/adminshipperedit.jsp").forward(request, response);
            return;
        }
        String q = AdminSupport.trim(request.getParameter("q"));
        String needle = q.toLowerCase(Locale.ROOT);
        List<Shipper> all = Database.getShipperDao().findAll().stream()
                .filter(s -> needle.isEmpty() || AdminSupport.contains(s.getName(), needle)
                        || AdminSupport.contains(s.getPhone(), needle)
                        || AdminSupport.contains(s.getArea(), needle))
                .toList();
        request.setAttribute("shippers", AdminSupport.paginate(request, all));
        request.setAttribute("q", q);
        request.setAttribute("activeMenu", "shippers");
        request.setAttribute("title", "Shipper");
        request.getRequestDispatcher("/views/adminshippers.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String action = AdminSupport.trim(request.getParameter("action"));
        int id = AdminSupport.parseInt(request.getParameter("id"), -1);
        Shipper existing = id > 0 ? Database.getShipperDao().find(id) : null;

        if ("delete".equals(action) || "hide".equals(action) || "show".equals(action)
                || "toggle-status".equals(action)) {
            if (existing == null) {
                AdminSupport.flash(session, "Không tìm thấy shipper.", "danger");
            } else if ("delete".equals(action)) {
                boolean ok = Database.getShipperDao().delete(id);
                AdminSupport.flash(session, ok ? "Đã xóa shipper \"" + existing.getName() + "\"."
                        : "Không xóa được shipper.", ok ? "success" : "danger");
            } else {
                boolean show = "show".equals(action) || ("toggle-status".equals(action) && !existing.isStatus());
                Database.getShipperDao().setStatus(id, show);
                AdminSupport.flash(session, show ? "Shipper đã nhận giao trở lại." : "Shipper đang nghỉ giao hàng.",
                        "success");
            }
            response.sendRedirect(request.getContextPath() + "/admin/shippers");
            return;
        }

        String name = AdminSupport.trim(request.getParameter("name"));
        String phone = AdminSupport.trim(request.getParameter("phone"));
        String area = AdminSupport.trim(request.getParameter("area"));
        boolean status = AdminSupport.checked(request, "status");
        String error = null;
        if (name.length() < 2 || name.length() > 100) error = "Tên shipper phải từ 2 đến 100 ký tự.";
        else if (!PHONE.matcher(phone).matches()) error = "Số điện thoại phải gồm 9 - 11 chữ số.";
        else if (area.length() > 150) error = "Khu vực giao hàng tối đa 150 ký tự.";
        else if (id > 0) {
            if (existing == null) error = "Không tìm thấy shipper.";
            else if (!Database.getShipperDao().update(id, name, phone, area, status)) {
                error = "Không lưu được shipper.";
            }
        } else if (Database.getShipperDao().insert(name, phone, area, status) <= 0) {
            error = "Không lưu được shipper.";
        }
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("item", new Shipper(Math.max(0, id), name, phone, area, status));
            request.setAttribute("activeMenu", "shippers");
            request.setAttribute("title", id > 0 ? "Sửa shipper" : "Thêm shipper");
            request.getRequestDispatcher("/views/adminshipperedit.jsp").forward(request, response);
            return;
        }
        AdminSupport.flash(session, id > 0 ? "Đã cập nhật shipper." : "Đã thêm shipper \"" + name + "\".", "success");
        response.sendRedirect(request.getContextPath() + "/admin/shippers");
    }
}
