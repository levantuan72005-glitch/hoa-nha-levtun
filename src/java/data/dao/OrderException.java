package data.dao;

/** Lỗi nghiệp vụ khi đặt hàng (hết hàng, sản phẩm ngừng bán, lỗi lưu...). Message hiển thị cho khách. */
public class OrderException extends Exception {
    private static final long serialVersionUID = 1L;

    public OrderException(String message) {
        super(message);
    }
}
