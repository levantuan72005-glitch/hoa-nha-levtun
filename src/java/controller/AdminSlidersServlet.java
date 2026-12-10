package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import model.Slider;

/** Admin quản lý banner: /admin/sliders — danh sách, thêm/sửa/xóa, ẩn/hiện. Chỉ admin. */
@WebServlet(name = "AdminSlidersServlet", urlPatterns = {"/admin/sliders"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class AdminSlidersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = AdminSupport.trim(request.getParameter("action"));
        if ("add".equals(action) || "edit".equals(action)) {
            Slider item = new Slider(0, "", "", "", 0, true);
            if ("edit".equals(action)) {
                int id = AdminSupport.parseInt(request.getParameter("id"), -1);
                item = id > 0 ? Database.getSliderDao().find(id) : null;
                if (item == null) {
                    AdminSupport.flash(request.getSession(), "Không tìm thấy banner.", "warning");
                    response.sendRedirect(request.getContextPath() + "/admin/sliders");
                    return;
                }
            }
            request.setAttribute("item", item);
            request.setAttribute("activeMenu", "sliders");
            request.setAttribute("title", item.getId() > 0 ? "Sửa banner" : "Thêm banner");
            request.getRequestDispatcher("/views/adminslideredit.jsp").forward(request, response);
            return;
        }
        String q = AdminSupport.trim(request.getParameter("q"));
        String needle = q.toLowerCase(Locale.ROOT);
        List<Slider> all = Database.getSliderDao().findAll().stream()
                .filter(s -> needle.isEmpty() || AdminSupport.contains(s.getTitle(), needle)
                        || AdminSupport.contains(s.getImage(), needle))
                .toList();
        request.setAttribute("sliders", AdminSupport.paginate(request, all));
        request.setAttribute("q", q);
        request.setAttribute("activeMenu", "sliders");
        request.setAttribute("title", "Slides banner");
        request.getRequestDispatcher("/views/adminsliders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String action = AdminSupport.trim(request.getParameter("action"));
        int id = AdminSupport.parseInt(request.getParameter("id"), -1);
        Slider existing = id > 0 ? Database.getSliderDao().find(id) : null;

        if ("delete".equals(action) || "hide".equals(action) || "show".equals(action)
                || "toggle-status".equals(action)) {
            if (existing == null) {
                AdminSupport.flash(session, "Không tìm thấy banner.", "danger");
            } else if ("delete".equals(action)) {
                boolean ok = Database.getSliderDao().delete(id);
                AdminSupport.flash(session, ok ? "Đã xóa banner \"" + existing.getTitle() + "\"."
                        : "Không xóa được banner.", ok ? "success" : "danger");
            } else {
                boolean show = "show".equals(action) || ("toggle-status".equals(action) && !existing.isStatus());
                Database.getSliderDao().setStatus(id, show);
                AdminSupport.flash(session, show ? "Đã hiện banner." : "Đã ẩn banner.", "success");
            }
            response.sendRedirect(request.getContextPath() + "/admin/sliders");
            return;
        }

        // action=save: ảnh có thể upload mới hoặc nhập tên file sẵn có trong assets/banners
        String title = AdminSupport.trim(request.getParameter("title"));
        String image = AdminSupport.trim(request.getParameter("imageName"));
        if (image.isEmpty()) image = AdminSupport.trim(request.getParameter("image"));
        image = image.replace('\\', '/');
        if (image.contains("/")) image = image.substring(image.lastIndexOf('/') + 1);
        String link = AdminSupport.trim(request.getParameter("link"));
        int sortOrder = AdminSupport.parseInt(request.getParameter("sortOrder"),
                AdminSupport.parseInt(request.getParameter("sort_order"), 0));
        boolean status = AdminSupport.checked(request, "status");

        String error = null;
        Part imagePart = null;
        try {
            imagePart = request.getPart("imageFile");
        } catch (IllegalStateException ex) {
            error = "Ảnh quá lớn (tối đa 5 MB).";
        }
        if (error == null && imagePart != null && imagePart.getSize() > 0) {
            String saved = AdminSupport.saveImage(getServletContext(), imagePart, "banners");
            if (saved == null) error = "Ảnh phải là file png, jpg, gif hoặc webp và phải lưu được vào máy chủ.";
            else image = saved;
        }
        if (error == null) {
            if (title.length() < 2 || title.length() > 200) error = "Tiêu đề banner phải từ 2 đến 200 ký tự.";
            else if (image.isEmpty() || image.length() > 255) error = "Vui lòng chọn ảnh banner hoặc nhập tên file ảnh.";
            else if (link.length() > 255) error = "Đường dẫn tối đa 255 ký tự.";
            else if (id > 0) {
                if (existing == null) error = "Không tìm thấy banner.";
                else if (!Database.getSliderDao().update(id, title, image, link, sortOrder, status)) {
                    error = "Không lưu được banner.";
                }
            } else if (Database.getSliderDao().insert(title, image, link, sortOrder, status) <= 0) {
                error = "Không lưu được banner.";
            }
        }
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("item", new Slider(Math.max(0, id), title, image, link, sortOrder, status));
            request.setAttribute("activeMenu", "sliders");
            request.setAttribute("title", id > 0 ? "Sửa banner" : "Thêm banner");
            request.getRequestDispatcher("/views/adminslideredit.jsp").forward(request, response);
            return;
        }
        AdminSupport.flash(session, id > 0 ? "Đã cập nhật banner." : "Đã thêm banner \"" + title + "\".", "success");
        response.sendRedirect(request.getContextPath() + "/admin/sliders");
    }
}
