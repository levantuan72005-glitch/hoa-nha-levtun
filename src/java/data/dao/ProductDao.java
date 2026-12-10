package data.dao;

import java.util.Collection;
import java.util.List;
import model.Product;

public interface ProductDao {
    /** Tất cả sản phẩm (kể cả đang ẩn), kèm tên danh mục, SKU, ảnh mặt sau và cờ có biến thể. */
    List<Product> findAll();

    Product find(int id);

    /** Sản phẩm đang bán mới nhất. */
    List<Product> findNewest(int limit);

    /** Sản phẩm đang bán thuộc một danh mục. */
    List<Product> findByCategory(int idCategory, int limit);

    /** Sản phẩm đang bán thuộc nhiều danh mục. */
    List<Product> findByCategories(Collection<Integer> categoryIds, int limit);

    /**
     * Tìm sản phẩm đang bán.
     * @param keyword    từ khóa trong tên (rỗng = bỏ qua)
     * @param idCategory mã danh mục (0 = tất cả)
     * @param saleOnly   true = chỉ sản phẩm đang giảm giá
     */
    List<Product> search(String keyword, int idCategory, boolean saleOnly);

    /** Tìm nâng cao: thêm khoảng giá + sắp xếp. sort: newest, price-asc, price-desc, best-discount. */
    List<Product> search(String keyword, int idCategory, boolean saleOnly,
                         double minPrice, double maxPrice, String sort);

    /**
     * Lọc cho trang Sản phẩm: nhiều danh mục, còn hàng, khuyến mãi và nhiều khoảng giá.
     * priceRanges gồm under-300, 300-500, 500-800, over-800 (đơn vị nghìn đồng).
     * sort gồm newest, name-asc, name-desc, price-asc, price-desc, best-discount.
     */
    List<Product> filterProducts(Collection<Integer> categoryIds, boolean inStockOnly,
                                 boolean saleOnly, Collection<String> priceRanges, String sort);

    /** Sản phẩm liên quan: cùng danh mục, đang bán, trừ chính nó. */
    List<Product> findRelated(int idCategory, int excludeId, int limit);

    /** Thêm sản phẩm đầy đủ (kèm ảnh mặt sau + SKU), trả về id mới (0 nếu lỗi). SKU trống sẽ tự sinh HX-xxx. */
    int insertFull(int idCategory, String image, String imageBack, String sku, String name,
                   String description, double price, double oldPrice, int quantity, boolean status);

    boolean insert(int idCategory, String image, String name, String description, double price, double oldPrice, int quantity, boolean status);

    /** Tương thích ngược: insert không có mô tả. */
    boolean insert(int idCategory, String image, String name, double price, double oldPrice, int quantity, boolean status);

    boolean updateFull(int id, int idCategory, String image, String imageBack, String sku, String name,
                       String description, double price, double oldPrice, int quantity, boolean status);

    boolean update(int id, int idCategory, String image, String name, String description, double price, double oldPrice, int quantity, boolean status);

    boolean setStatus(int id, boolean status);

    /** Xóa hẳn sản phẩm (chỉ khi chưa có trong đơn hàng nào); false nếu lỗi/ràng buộc khóa ngoại. */
    boolean delete(int id);
}
