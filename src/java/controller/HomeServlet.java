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
import java.util.Comparator;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import model.Product;

/**
 * Trang chủ theo cấu trúc trang mẫu: 6 section sản phẩm + tin tức.
 * Các link lọc cũ của /home được chuyển sang /products hoặc /search để không gãy.
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (hasLegacyFilter(request)) {
            response.sendRedirect(request.getContextPath() + legacyTarget(request));
            return;
        }

        List<Product> products = Database.getProductDao()
                .search("", 0, false, -1, -1, "newest");
        request.setAttribute("backUrl", "home");
        request.setAttribute("sliders", Database.getSliderDao().findActive());
        request.setAttribute("lstProduct", products);
        // Moi san pham chi xuat hien 1 lan tren trang chu, khong trung giua cac muc.
        java.util.Set<Integer> shown = new java.util.HashSet<>();
        List<Product> birthday = pick(products, shown, Set.of(1), 4);
        List<Product> event = pick(products, shown, Set.of(3), 3);
        List<Product> feature = pick(products, shown, Set.of(4), 3);
        List<Product> fresh = pick(products, shown, Set.of(4), 3);
        List<Product> thank = pick(products, shown, Set.of(2), 3);
        List<Product> occasion = pick(products, shown, Set.of(5, 6, 7, 8), 4);
        List<Product> sale = products.stream()
                .filter(pr -> !shown.contains(pr.getId()))
                .filter(pr -> pr.getOldPrice() > pr.getPrice() && pr.getOldPrice() > 0)
                .sorted(Comparator.comparingDouble(
                        (Product pr) -> (pr.getOldPrice() - pr.getPrice()) / pr.getOldPrice()).reversed())
                .limit(6)
                .toList();
        sale.forEach(pr -> shown.add(pr.getId()));
        List<Product> newest = pick(products, shown, null, 6);
        request.setAttribute("saleProducts", sale);
        request.setAttribute("newProducts", newest);
        request.setAttribute("birthdayProducts", birthday);
        request.setAttribute("eventProducts", event);
        request.setAttribute("featureProducts", feature);
        request.setAttribute("freshProducts", fresh);
        request.setAttribute("thankProducts", thank);
        request.setAttribute("occasionProducts", occasion);
        request.setAttribute("latestPosts", Database.getContentDao().findPosts(4));
        request.setAttribute("title", "Trang chủ");
        request.getRequestDispatcher("/views/home.jsp").forward(request, response);
    }

    private static boolean hasLegacyFilter(HttpServletRequest request) {
        return request.getParameterMap().keySet().stream().anyMatch(Set.of(
                "id_category", "q", "sale", "all", "sort", "min", "max", "page")::contains);
    }

    private static String legacyTarget(HttpServletRequest request) {
        String q = trim(request.getParameter("q"));
        if (!q.isEmpty()) {
            return "/search?q=" + encode(q);
        }
        StringBuilder target = new StringBuilder("/products");
        StringBuilder query = new StringBuilder();
        String category = trim(request.getParameter("id_category"));
        if (!category.isEmpty() && !"0".equals(category)) append(query, "category", category);
        if ("1".equals(request.getParameter("sale"))) append(query, "sale", "1");
        String sort = trim(request.getParameter("sort"));
        if (!sort.isEmpty()) append(query, "sort", sort);
        String page = trim(request.getParameter("page"));
        if (!page.isEmpty()) append(query, "page", page);
        String min = trim(request.getParameter("min"));
        String max = trim(request.getParameter("max"));
        if (!min.isEmpty() || !max.isEmpty()) {
            append(query, "legacyMin", min);
            append(query, "legacyMax", max);
        }
        if (query.length() > 0) target.append("?").append(query);
        return target.toString();
    }

    private static void append(StringBuilder query, String name, String value) {
        if (value == null || value.isEmpty()) return;
        if (query.length() > 0) query.append("&");
        query.append(name).append("=").append(encode(value));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static List<Product> pick(List<Product> products, Set<Integer> shown,
                                      Set<Integer> categories, int limit) {
        List<Product> result = products.stream()
                .filter(p -> !shown.contains(p.getId()))
                .filter(p -> categories == null || categories.contains(p.getIdCategory()))
                .limit(limit)
                .toList();
        result.forEach(p -> shown.add(p.getId()));
        return result;
    }
}
