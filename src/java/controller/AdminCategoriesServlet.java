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
import model.Category;

/** Admin quản lý danh mục: /admin/categories — danh sách, tìm kiếm, thêm/sửa/xóa. Chỉ admin. */
@WebServlet(name = "AdminCategoriesServlet", urlPatterns = {"/admin/categories"})
public class AdminCategoriesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = AdminSupport.trim(request.getParameter("action"));
        if ("add".equals(action) || "edit".equals(action)) {
            Category item = new Category(0, "");
            if ("edit".equals(action)) {
                int id = AdminSupport.parseInt(request.getParameter("id"), -1);
                item = id > 0 ? Database.getCategoryDao().find(id) : null;
                if (item == null) {
                    AdminSupport.flash(request.getSession(), "Không tìm thấy danh mục.", "warning");
                    response.sendRedirect(request.getContextPath() + "/admin/categories");
                    return;
                }
            }
            request.setAttribute("item", item);
            request.setAttribute("activeMenu", "categories");
            request.setAttribute("title", item.getId() > 0 ? "Sửa danh mục" : "Thêm danh mục");
            request.getRequestDispatcher("/views/admincategoryedit.jsp").forward(request, response);
            return;
        }
        String q = AdminSupport.trim(request.getParameter("q"));
        String needle = q.toLowerCase(Locale.ROOT);
        List<Category> all = Database.getCategoryDao().findAll().stream()
                .filter(c -> needle.isEmpty() || AdminSupport.contains(c.getName(), needle))
                .toList();
        request.setAttribute("categories", AdminSupport.paginate(request, all));
        request.setAttribute("q", q);
        request.setAttribute("activeMenu", "categories");
        request.setAttribute("title", "Danh mục sản phẩm");
        request.getRequestDispatcher("/views/admincategories.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String action = AdminSupport.trim(request.getParameter("action"));
        int id = AdminSupport.parseInt(request.getParameter("id"), -1);

        if ("delete".equals(action)) {
            Category existing = id > 0 ? Database.getCategoryDao().find(id) : null;
            if (existing == null) {
                AdminSupport.flash(session, "Không tìm thấy danh mục.", "danger");
            } else if (existing.getProductCount() > 0) {
                AdminSupport.flash(session, "Danh mục \"" + existing.getName() + "\" còn "
                        + existing.getProductCount() + " sản phẩm nên không xóa được.", "warning");
            } else if (Database.getCategoryDao().delete(id)) {
                AdminSupport.flash(session, "Đã xóa danh mục \"" + existing.getName() + "\".", "success");
            } else {
                AdminSupport.flash(session, "Không xóa được danh mục.", "danger");
            }
            response.sendRedirect(request.getContextPath() + "/admin/categories");
            return;
        }

        // action=save (thêm mới khi id <= 0)
        String name = AdminSupport.trim(request.getParameter("name"));
        String error = null;
        if (name.length() < 2 || name.length() > 100) {
            error = "Tên danh mục phải từ 2 đến 100 ký tự.";
        } else if (id > 0) {
            if (!Database.getCategoryDao().update(id, name)) error = "Không lưu được danh mục.";
        } else if (Database.getCategoryDao().insert(name) <= 0) {
            error = "Không lưu được danh mục.";
        }
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("item", new Category(Math.max(0, id), name));
            request.setAttribute("activeMenu", "categories");
            request.setAttribute("title", id > 0 ? "Sửa danh mục" : "Thêm danh mục");
            request.getRequestDispatcher("/views/admincategoryedit.jsp").forward(request, response);
            return;
        }
        AdminSupport.flash(session, id > 0 ? "Đã cập nhật danh mục." : "Đã thêm danh mục \"" + name + "\".", "success");
        response.sendRedirect(request.getContextPath() + "/admin/categories");
    }
}
