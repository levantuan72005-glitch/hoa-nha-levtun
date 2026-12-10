package data.dao;

import java.util.List;
import model.Address;

public interface AddressDao {
    /** Địa chỉ của một khách, địa chỉ mặc định lên đầu. */
    List<Address> findByUser(int userId);

    Address find(int id, int userId);

    Address findDefault(int userId);

    int insert(int userId, String receiver, String phone, String address, String province, boolean isDefault);

    boolean update(int id, int userId, String receiver, String phone, String address, String province, boolean isDefault);

    boolean delete(int id, int userId);

    boolean setDefault(int id, int userId);
}
