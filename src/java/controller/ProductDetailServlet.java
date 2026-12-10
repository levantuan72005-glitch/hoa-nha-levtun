package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import model.Product;

/** Trang chi tiết sản phẩm: /product?id=... kèm biến thể, thư viện ảnh và sản phẩm liên quan. */
@WebServlet(name = "ProductDetailServlet", urlPatterns = {"/product"})
public class ProductDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = parseInt(request.getParameter("id"));
        Product p = id > 0 ? Database.getProductDao().find(id) : null;
        if (p == null || !p.isStatus()) {
            request.getSession().setAttribute("flash", "Không tìm thấy sản phẩm.");
            request.getSession().setAttribute("flashType", "warning");
            response.sendRedirect("products");
            return;
        }
        List<Product> related = Database.getProductDao().findRelated(p.getIdCategory(), p.getId(), 8);

        // Thư viện ảnh: chỉ ảnh của chính sản phẩm này (ảnh chính + ảnh góc khác), tối đa 2 ảnh.
        Set<String> gallery = new LinkedHashSet<>();
        addImage(gallery, p.getImage());
        addImage(gallery, p.getImageBack());

        request.setAttribute("product", p);
        request.setAttribute("categoryName", p.getCategoryName());
        request.setAttribute("variants", Database.getVariantDao().findByProduct(p.getId()));
        request.setAttribute("galleryImages", new ArrayList<>(gallery));
        request.setAttribute("related", related);
        request.setAttribute("backUrl", "products");
        request.setAttribute("title", p.getName());
        request.getRequestDispatcher("/views/detail.jsp").forward(request, response);
    }

    private static void addImage(Set<String> gallery, String image) {
        if (image != null && !image.isBlank()) gallery.add(image.trim());
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }
}
