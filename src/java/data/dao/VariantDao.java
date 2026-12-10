package data.dao;

import java.util.List;
import model.ProductVariant;

public interface VariantDao {
    /** Biến thể đang bán của một sản phẩm (trang chi tiết). */
    List<ProductVariant> findByProduct(int productId);

    /** Tất cả biến thể của một sản phẩm, kể cả đang ẩn (trang quản trị). */
    List<ProductVariant> findAllByProduct(int productId);

    ProductVariant find(int id);

    /**
     * Lưu toàn bộ danh sách biến thể của sản phẩm trong một transaction:
     * dòng có id > 0 thì cập nhật, id = 0 thì thêm mới, biến thể cũ không còn trong danh sách sẽ bị xóa.
     */
    boolean replaceForProduct(int productId, List<ProductVariant> variants);
}
