package data.dao;

import java.util.List;
import model.Shipper;

public interface ShipperDao {
    List<Shipper> findAll();

    /** Shipper đang nhận giao (để gán cho đơn hàng). */
    List<Shipper> findActive();

    Shipper find(int id);

    int insert(String name, String phone, String area, boolean status);

    boolean update(int id, String name, String phone, String area, boolean status);

    boolean setStatus(int id, boolean status);

    boolean delete(int id);
}
