package data.dao;

import java.util.List;
import model.Slider;

public interface SliderDao {
    /** Banner đang hiển thị, theo thứ tự sort_order (trang chủ / trang sản phẩm). */
    List<Slider> findActive();

    /** Tất cả banner cho trang quản trị. */
    List<Slider> findAll();

    Slider find(int id);

    int insert(String title, String image, String link, int sortOrder, boolean status);

    boolean update(int id, String title, String image, String link, int sortOrder, boolean status);

    boolean setStatus(int id, boolean status);

    boolean delete(int id);
}
