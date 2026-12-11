package filter;

import data.dao.Database;
import data.utils.CartUtils;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;
import model.User;

/**
 * - Đặt UTF-8 cho mọi request (để đọc tiếng Việt từ form).
 * - Gắn số lượng giỏ hàng ("cartCount") và danh sách danh mục ("lstCategory") vào request cho thanh menu.
 * - /cart, /checkout, /orders, /profile, /account, /transaction-result, /payment/qr,
 *   /payment/qr/status yêu cầu đăng nhập. /payment/confirm là trang công khai cho điện
 *   thoại quét QR (bảo vệ bằng mã bí mật riêng của từng đơn, không cần đăng nhập).
 * - /addproduct và mọi route /admin/* chỉ dành cho admin.
 * Trang chủ, sản phẩm, tìm kiếm, bài viết, giới thiệu/liên hệ/chính sách,
 * chi tiết sản phẩm và yêu thích ai cũng xem được.
 */
@WebFilter(filterName = "AuthFilter",
        urlPatterns = {"/home", "/products", "/search", "/blogs", "/blog", "/about", "/contact", "/policy",
                       "/forgot-password", "/newsletter", "/product", "/cart", "/checkout", "/addproduct",
                       "/login", "/register", "/logout", "/orders", "/profile", "/wishlist",
                       "/account", "/transaction-result", "/payment/qr", "/payment/qr/status", "/payment/confirm",
                       "/admin", "/admin/products", "/admin/categories", "/admin/sliders",
                       "/admin/suppliers", "/admin/shippers", "/admin/customers", "/admin/orders", "/admin/chat"})
public class AuthFilter implements Filter {

    private static final Set<String> NEED_LOGIN = Set.of("/cart", "/checkout", "/addproduct", "/orders", "/profile",
            "/account", "/transaction-result", "/payment/qr", "/payment/qr/status",
            "/admin", "/admin/products", "/admin/categories", "/admin/sliders",
            "/admin/suppliers", "/admin/shippers", "/admin/customers", "/admin/orders", "/admin/chat");
    private static final Set<String> ADMIN_ONLY = Set.of("/addproduct",
            "/admin", "/admin/products", "/admin/categories", "/admin/sliders",
            "/admin/suppliers", "/admin/shippers", "/admin/customers", "/admin/orders", "/admin/chat");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String path = request.getServletPath();

        if (NEED_LOGIN.contains(path) && user == null) {
            session.setAttribute("flash", "Vui lòng đăng nhập để tiếp tục.");
            session.setAttribute("flashType", "warning");
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (ADMIN_ONLY.contains(path) && (user == null || !user.isAdmin())) {
            session.setAttribute("flash", "Chỉ quản trị viên mới được truy cập chức năng này.");
            session.setAttribute("flashType", "danger");
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        request.setAttribute("currentPath", path);
        String query = request.getQueryString();
        request.setAttribute("currentUrl", query == null ? path : path + "?" + query);
        request.setAttribute("cartCount", CartUtils.getCartCount(session));
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        chain.doFilter(req, res);
    }
}
