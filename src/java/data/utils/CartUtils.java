package data.utils;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import model.CartItem;

/** Các hàm dùng chung để thao tác giỏ hàng lưu trong session. */
public class CartUtils {
    private static final String CART_KEY = "cart";

    /** Phí vận chuyển mặc định; miễn phí khi tiền hàng từ 1.000.000₫. */
    public static final double SHIPPING_FEE = 30_000;
    public static final double FREE_SHIPPING_FROM = 1_000_000;

    @SuppressWarnings("unchecked")
    public static List<CartItem> getCart(HttpSession session) {
        Object value = session.getAttribute(CART_KEY);
        if (value instanceof List<?>) {
            return (List<CartItem>) value;
        }
        List<CartItem> cart = new ArrayList<>();
        session.setAttribute(CART_KEY, cart);
        return cart;
    }

    public static int getCartCount(HttpSession session) {
        int count = 0;
        for (CartItem item : getCart(session)) count += item.getQuantity();
        return count;
    }

    public static double getCartTotal(HttpSession session) {
        double total = 0;
        for (CartItem item : getCart(session)) total += item.getSubTotal();
        return total;
    }

    /** Phí vận chuyển theo tiền hàng: giỏ trống = 0, từ 1 triệu miễn phí, còn lại 30.000₫. */
    public static double shippingFee(double subtotal) {
        if (subtotal <= 0 || subtotal >= FREE_SHIPPING_FROM) return 0;
        return SHIPPING_FEE;
    }

    public static String shippingFeeText(double subtotal) {
        double fee = shippingFee(subtotal);
        return fee <= 0 ? "Miễn phí" : API.vnd(fee);
    }
}
