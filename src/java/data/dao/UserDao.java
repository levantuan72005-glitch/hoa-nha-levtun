package data.dao;

import java.util.List;
import model.User;

public interface UserDao {
    User findUser(String emailphone, String password);
    User findById(int id);
    boolean existsEmail(String email);
    boolean existsPhone(String phone);
    boolean insert(String name, String email, String phone, String password, String role);
    /** Cập nhật họ tên + số điện thoại (kiểm tra trùng số với tài khoản khác ở tầng servlet). */
    boolean updateProfile(int id, String name, String phone);
    /** Đổi mật khẩu: chỉ đổi khi mật khẩu cũ khớp (mật khẩu lưu dạng văn bản thuần trong CSDL). */
    boolean changePassword(int id, String oldPassword, String newPassword);

    /** Tất cả khách hàng (role=user) kèm số đơn đã đặt, cho trang quản trị. */
    List<User> findAllCustomers();

    /** Admin sửa khách hàng: họ tên, số điện thoại, trạng thái khóa/mở. */
    boolean updateCustomer(int id, String name, String phone, int status);

    boolean setStatus(int id, int status);

    /** Xóa khách hàng; chỉ thành công khi khách chưa có đơn hàng nào. */
    boolean deleteCustomer(int id);

    int countOrders(int userId);
}
