package data.dao;

import java.util.List;
import model.CartItem;
import model.Order;
import model.OrderItem;
import model.User;

public interface OrderDao {
    /**
     * Tạo đơn hàng đầy đủ: lưu email/tỉnh thành/phương thức thanh toán/phí vận chuyển,
     * trừ tồn kho biến thể (nếu dòng hàng có biến thể) hoặc tồn kho sản phẩm, trong một transaction.
     * total của đơn = tiền hàng + shippingFee. Trả về mã đơn.
     */
    int create(User user, List<CartItem> items, String email, String receiver, String phone,
               String address, String province, String note, String paymentMethod, double shippingFee)
            throws OrderException;

    /** Tạo đơn hàng, trừ tồn kho (trong một transaction). Trả về mã đơn. */
    int create(User user, List<CartItem> items, String receiver, String phone, String address, String note)
            throws OrderException;

    /** Đơn hàng của một khách, mới nhất trước. */
    List<Order> findByUser(int userId);

    /** Tất cả đơn hàng (cho admin), mới nhất trước. */
    List<Order> findAll();

    Order find(int id);

    /** Chi tiết các dòng của một đơn. */
    List<OrderItem> findItems(int orderId);

    /** Hủy đơn khi còn ở trạng thái new: đổi trạng thái + hoàn tồn kho, trong một transaction. */
    boolean cancel(int orderId, int userId) throws OrderException;

    /** Admin đổi trạng thái đơn (new/confirmed/shipping/done/cancelled). Hủy thì hoàn tồn kho. */
    boolean updateStatus(int orderId, String status) throws OrderException;

    /** Admin gán shipper giao đơn (shipperId = 0 để bỏ gán). */
    boolean assignShipper(int orderId, int shipperId);

    /**
     * Khách bấm "Tôi đã thanh toán" ở trang QR demo: ghi nhận đã thanh toán cho đơn QR
     * của chính khách đó, khi đơn chưa hủy và chưa thanh toán. Trả về true nếu vừa cập nhật.
     */
    boolean markPaidByCustomer(int orderId, int userId);

    /**
     * Admin xác nhận đã thu tiền (đơn COD khi giao xong, hoặc kiểm tra đơn QR):
     * ghi nhận đã thanh toán khi đơn chưa hủy và chưa thanh toán. Trả về true nếu vừa cập nhật.
     */
    boolean confirmPaidByAdmin(int orderId);
}
