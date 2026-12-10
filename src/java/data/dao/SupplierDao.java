package data.dao;

import java.util.List;
import model.Supplier;

public interface SupplierDao {
    List<Supplier> findAll();

    Supplier find(int id);

    int insert(String name, String phone, String email, String address, boolean status);

    boolean update(int id, String name, String phone, String email, String address, boolean status);

    boolean setStatus(int id, boolean status);

    boolean delete(int id);
}
