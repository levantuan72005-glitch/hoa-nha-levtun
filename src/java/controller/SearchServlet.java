package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import model.Product;

/** Trang kết quả tìm kiếm riêng, mở từ thanh tìm kiếm phủ trên cùng. */
@WebServlet(name = "SearchServlet", urlPatterns = {"/search"})
public class SearchServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = request.getParameter("q") == null ? "" : request.getParameter("q").trim();
        List<Product> products = q.isEmpty()
                ? Database.getProductDao().search("", 0, false, -1, -1, "newest")
                : Database.getProductDao().search(q, 0, false, -1, -1, "newest");
        request.setAttribute("q", q);
        request.setAttribute("lstProduct", products);
        request.setAttribute("totalCount", products.size());
        request.setAttribute("backUrl", q.isEmpty() ? "search"
                : "search?q=" + URLEncoder.encode(q, StandardCharsets.UTF_8));
        request.setAttribute("title", "Kết quả tìm kiếm");
        request.getRequestDispatcher("/views/search.jsp").forward(request, response);
    }
}
