package data.dao;

import java.util.List;
import model.Category;

public interface CategoryDao {
    List<Category> findAll();

    Category find(int id);

    /** Thêm danh mục, trả về id mới (0 nếu lỗi). */
    int insert(String name);

    boolean update(int id, String name);

    /** Xóa danh mục (chỉ thành công khi không còn sản phẩm thuộc danh mục). */
    boolean delete(int id);

    int countProducts(int id);
}
