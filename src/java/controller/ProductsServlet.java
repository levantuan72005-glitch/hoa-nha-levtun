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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import model.Product;

/** Trang Sản phẩm riêng: sidebar lọc, sắp xếp và phân trang 12 sản phẩm/trang. */
@WebServlet(name = "ProductsServlet", urlPatterns = {"/products"})
public class ProductsServlet extends HttpServlet {

    private static final int PAGE_SIZE = 12;
    private static final Set<String> SORTS = Set.of(
            "newest", "name-asc", "name-desc", "price-asc", "price-desc", "best-discount");
    private static final Set<String> PRICE_RANGES = Set.of(
            "under-300", "300-500", "500-800", "over-800");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Set<Integer> categories = parseCategories(request);
        Set<String> prices = parsePrices(request);
        boolean inStock = "1".equals(request.getParameter("inStock"))
                || "on".equals(request.getParameter("inStock"));
        boolean sale = "1".equals(request.getParameter("sale"));
        String sort = request.getParameter("sort");
        if (sort == null || !SORTS.contains(sort)) sort = "newest";

        List<Product> products = Database.getProductDao()
                .filterProducts(categories, inStock, sale, prices, sort);

        // Tương thích link lọc min/max cũ nếu được chuyển hướng từ /home.
        double legacyMin = parseDouble(request.getParameter("legacyMin"), -1);
        double legacyMax = parseDouble(request.getParameter("legacyMax"), -1);
        if (legacyMin >= 0 || legacyMax >= 0) {
            products = products.stream()
                    .filter(p -> legacyMin < 0 || p.getPrice() >= legacyMin)
                    .filter(p -> legacyMax < 0 || p.getPrice() <= legacyMax)
                    .toList();
        }

        int total = products.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
        int page = parseInt(request.getParameter("page"));
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int from = (page - 1) * PAGE_SIZE;
        int to = Math.min(from + PAGE_SIZE, total);

        String baseQuery = buildQuery(categories, prices, inStock, sale, sort, legacyMin, legacyMax);
        request.setAttribute("sliders", Database.getSliderDao().findActive());
        request.setAttribute("lstProduct", products.subList(from, to));
        request.setAttribute("totalCount", total);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("selectedCategories", categories);
        request.setAttribute("selectedPrices", prices);
        request.setAttribute("inStock", inStock);
        request.setAttribute("sale", sale);
        request.setAttribute("sort", sort);
        request.setAttribute("paginationBase", "products" + (baseQuery.isEmpty() ? "?" : "?" + baseQuery + "&"));
        request.setAttribute("backUrl", "products" + (baseQuery.isEmpty() ? "" : "?" + baseQuery)
                + (page > 1 ? (baseQuery.isEmpty() ? "?" : "&") + "page=" + page : ""));
        request.setAttribute("title", "Sản phẩm");
        request.getRequestDispatcher("/views/products.jsp").forward(request, response);
    }

    private static Set<Integer> parseCategories(HttpServletRequest request) {
        Set<Integer> result = new LinkedHashSet<>();
        addCategories(result, request.getParameterValues("category"));
        addCategories(result, request.getParameterValues("id_category"));
        return result;
    }

    private static void addCategories(Set<Integer> result, String[] values) {
        if (values == null) return;
        for (String value : values) {
            if (value == null) continue;
            for (String part : value.split(",")) {
                int id = parseInt(part.trim());
                if (id > 0) result.add(id);
            }
        }
    }

    private static Set<String> parsePrices(HttpServletRequest request) {
        Set<String> result = new LinkedHashSet<>();
        String[] values = request.getParameterValues("price");
        if (values != null) {
            for (String value : values) {
                if (PRICE_RANGES.contains(value)) result.add(value);
            }
        }
        return result;
    }

    private static String buildQuery(Set<Integer> categories, Set<String> prices,
                                     boolean inStock, boolean sale, String sort,
                                     double legacyMin, double legacyMax) {
        StringBuilder query = new StringBuilder();
        for (Integer category : categories) append(query, "category", String.valueOf(category));
        for (String price : prices) append(query, "price", price);
        if (inStock) append(query, "inStock", "1");
        if (sale) append(query, "sale", "1");
        if (!"newest".equals(sort)) append(query, "sort", sort);
        if (legacyMin >= 0) append(query, "legacyMin", String.valueOf((long) legacyMin));
        if (legacyMax >= 0) append(query, "legacyMax", String.valueOf((long) legacyMax));
        return query.toString();
    }

    private static void append(StringBuilder query, String name, String value) {
        if (query.length() > 0) query.append("&");
        query.append(name).append("=").append(URLEncoder.encode(value, StandardCharsets.UTF_8));
    }

    private static int parseInt(String value) {
        try { return Integer.parseInt(value); } catch (Exception e) { return 0; }
    }

    private static double parseDouble(String value, double fallback) {
        try {
            double parsed = Double.parseDouble(value);
            return Double.isNaN(parsed) || Double.isInfinite(parsed) ? fallback : parsed;
        } catch (Exception e) {
            return fallback;
        }
    }
}
