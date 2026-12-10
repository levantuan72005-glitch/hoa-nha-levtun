package controller;

import data.dao.Database;
import data.utils.API;
import data.utils.CartUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import model.CartItem;
import model.Product;
import model.ProductVariant;

/**
 * Giỏ hàng (cần đăng nhập, xem filter.AuthFilter).
 * POST action=add|update|remove|clear với productId và variantId tùy chọn (0/không gửi = không biến thể).
 */
@WebServlet(name = "CartServlet", urlPatterns = {"/cart"})
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        double subtotal = CartUtils.getCartTotal(session);
        double shippingFee = CartUtils.shippingFee(subtotal);
        request.setAttribute("title", "Giỏ hàng");
        request.setAttribute("cart", CartUtils.getCart(session));
        request.setAttribute("cartTotal", subtotal);
        request.setAttribute("cartTotalText", API.vnd(subtotal));
        request.setAttribute("shippingFee", shippingFee);
        request.setAttribute("shippingFeeText", CartUtils.shippingFeeText(subtotal));
        request.setAttribute("grandTotal", subtotal + shippingFee);
        request.setAttribute("grandTotalText", API.vnd(subtotal + shippingFee));
        request.getRequestDispatcher("/views/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<CartItem> cart = CartUtils.getCart(session);
        String action = request.getParameter("action");
        int productId = parseInt(request.getParameter("productId"), -1);
        // variantId không gửi (form cũ) = -1: áp dụng cho mọi dòng của sản phẩm khi update/remove.
        int variantId = parseInt(request.getParameter("variantId"), -1);

        if ("add".equals(action)) {
            int qty = Math.max(1, parseInt(request.getParameter("quantity"), 1));
            addProduct(session, cart, productId, Math.max(0, variantId), qty);
            String back = request.getParameter("back");
            response.sendRedirect(isSafeBack(back) ? back : "home");
            return;
        }

        if ("remove".equals(action)) {
            cart.removeIf(item -> matches(item, productId, variantId));
        } else if ("update".equals(action)) {
            int quantity = Math.max(1, parseInt(request.getParameter("quantity"), 1));
            updateLine(session, cart, productId, variantId, quantity);
        } else if ("clear".equals(action)) {
            cart.clear();
        }
        response.sendRedirect("cart");
    }

    private static boolean matches(CartItem item, int productId, int variantId) {
        return item.getProduct().getId() == productId
                && (variantId < 0 || item.getVariantId() == variantId);
    }

    private void addProduct(HttpSession session, List<CartItem> cart, int productId, int variantId, int qty) {
        Product selected = Database.getProductDao().find(productId);
        if (selected == null || !selected.isStatus()) {
            flash(session, "Sản phẩm hiện không có sẵn.", "danger");
            return;
        }
        ProductVariant variant = null;
        int stock = selected.getQuantity();
        double unitPrice = selected.getPrice();
        String sku = selected.getSku();
        String variantName = "";
        if (variantId > 0) {
            variant = Database.getVariantDao().find(variantId);
            if (variant == null || !variant.isStatus() || variant.getIdProduct() != productId) {
                flash(session, "Kích thước đã chọn hiện không có sẵn.", "danger");
                return;
            }
            stock = variant.getQuantity();
            unitPrice = variant.getPrice();
            sku = variant.getSku();
            variantName = variant.getName();
        }
        if (stock <= 0) {
            flash(session, "Sản phẩm hiện đã hết hàng.", "danger");
            return;
        }
        for (CartItem item : cart) {
            if (item.getProduct().getId() == productId && item.getVariantId() == variantId) {
                item.setProduct(selected);
                item.setUnitPrice(unitPrice);
                item.setSku(sku);
                item.setVariantName(variantName);
                item.setQuantity(Math.min(item.getQuantity() + qty, stock));
                flash(session, "Thêm sản phẩm vào giỏ hàng thành công", "success");
                return;
            }
        }
        cart.add(new CartItem(selected, Math.min(qty, stock), variantId, variantName, sku, unitPrice));
        flash(session, "Thêm sản phẩm vào giỏ hàng thành công", "success");
    }

    private void updateLine(HttpSession session, List<CartItem> cart, int productId, int variantId, int quantity) {
        for (CartItem item : List.copyOf(cart)) {
            if (!matches(item, productId, variantId)) continue;
            Product fresh = Database.getProductDao().find(productId);
            if (fresh == null || !fresh.isStatus()) {
                cart.remove(item);
                flash(session, "Sản phẩm không còn bán nên đã được xóa khỏi giỏ.", "warning");
                continue;
            }
            int stock = fresh.getQuantity();
            double unitPrice = fresh.getPrice();
            if (item.getVariantId() > 0) {
                ProductVariant variant = Database.getVariantDao().find(item.getVariantId());
                if (variant == null || !variant.isStatus() || variant.getIdProduct() != productId) {
                    cart.remove(item);
                    flash(session, "Kích thước đã chọn không còn bán nên đã được xóa khỏi giỏ.", "warning");
                    continue;
                }
                stock = variant.getQuantity();
                unitPrice = variant.getPrice();
                item.setVariantName(variant.getName());
                item.setSku(variant.getSku());
            } else {
                item.setSku(fresh.getSku());
            }
            if (stock <= 0) {
                cart.remove(item);
                flash(session, "Sản phẩm đã hết hàng nên đã được xóa khỏi giỏ.", "warning");
                continue;
            }
            item.setProduct(fresh);
            item.setUnitPrice(unitPrice);
            item.setQuantity(Math.min(quantity, stock));
        }
    }

    /** Chỉ quay lại các trang nội bộ quen thuộc, tránh chuyển hướng ra ngoài. */
    private static boolean isSafeBack(String back) {
        return back != null && back.matches(
                "(home|products|search|blogs|blog|wishlist|cart)(\\?[A-Za-z0-9_=&%.+\\-]*)?"
                        + "|product\\?id=[0-9]+");
    }

    private static void flash(HttpSession session, String message, String type) {
        session.setAttribute("flash", message);
        session.setAttribute("flashType", type);
    }

    private static int parseInt(String value, int def) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ex) {
            return def;
        }
    }
}
