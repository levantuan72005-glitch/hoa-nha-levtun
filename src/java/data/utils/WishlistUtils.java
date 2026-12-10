package data.utils;

import jakarta.servlet.http.HttpSession;
import java.util.LinkedHashSet;
import java.util.Set;

/** Danh sách yêu thích lưu trong session (tập hợp id sản phẩm, giữ thứ tự thêm). */
public class WishlistUtils {
    private static final String KEY = "wishlist";

    @SuppressWarnings("unchecked")
    public static Set<Integer> getWishlist(HttpSession session) {
        Object v = session.getAttribute(KEY);
        if (v instanceof Set<?>) return (Set<Integer>) v;
        Set<Integer> set = new LinkedHashSet<>();
        session.setAttribute(KEY, set);
        return set;
    }
}
