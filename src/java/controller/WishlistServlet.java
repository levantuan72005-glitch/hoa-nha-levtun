package controller;

import data.dao.Database;
import data.utils.WishlistUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import model.Product;

/** Danh sách yêu thích lưu trong session: /wishlist (xem, thêm action=add, xóa action=remove). */
@WebServlet(name = "WishlistServlet", urlPatterns = {"/wishlist"})
public class WishlistServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Set<Integer> ids = WishlistUtils.getWishlist(request.getSession());
        List<Product> products = new ArrayList<>();
        for (int id : ids) {
            Product p = Database.getProductDao().find(id);
            if (p != null) products.add(p);
        }
        request.setAttribute("wishlistProducts", products);
        request.setAttribute("backUrl", "wishlist");
        request.setAttribute("title", "Danh sách yêu thích");
        request.getRequestDispatcher("/views/wishlist.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Set<Integer> ids = WishlistUtils.getWishlist(session);
        int productId = parseInt(request.getParameter("productId"));
        String action = request.getParameter("action");
        if (productId > 0 && "add".equals(action)) {
            Product p = Database.getProductDao().find(productId);
            if (p != null && p.isStatus()) {
                ids.add(productId);
                flash(session, "Đã thêm \"" + p.getName() + "\" vào danh sách yêu thích.", "success");
            }
        } else if (productId > 0 && "remove".equals(action)) {
            ids.remove(productId);
            flash(session, "Đã xóa khỏi danh sách yêu thích.", "success");
        }
        String back = request.getParameter("back");
        if (back != null && back.matches("(home(\\?[A-Za-z0-9_=&%.+-]*)?|wishlist|product\\?id=[0-9]+)")) {
            response.sendRedirect(back);
        } else {
            response.sendRedirect("wishlist");
        }
    }

    private static void flash(HttpSession s, String msg, String type) {
        s.setAttribute("flash", msg);
        s.setAttribute("flashType", type);
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }
}
