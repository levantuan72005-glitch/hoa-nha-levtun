package data.impl;

import data.dao.SupplierDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Supplier;

public class SupplierImpl implements SupplierDao {

    private static Supplier map(ResultSet rs) throws SQLException {
        return new Supplier(rs.getInt("id"), rs.getString("name"), rs.getString("phone"),
                rs.getString("email"), rs.getString("address"), rs.getBoolean("status"));
    }

    @Override
    public List<Supplier> findAll() {
        return query("select * from suppliers order by id desc", List.of());
    }

    @Override
    public Supplier find(int id) {
        List<Supplier> list = query("select * from suppliers where id=?", List.of(id));
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Supplier> query(String sql, List<Object> params) {
        List<Supplier> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) st.setObject(i + 1, params.get(i));
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public int insert(String name, String phone, String email, String address, boolean status) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "insert into suppliers(name, phone, email, address, status) values(?,?,?,?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            bind(st, name, phone, email, address, status);
            st.executeUpdate();
            try (ResultSet keys = st.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return 0;
    }

    @Override
    public boolean update(int id, String name, String phone, String email, String address, boolean status) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "update suppliers set name=?, phone=?, email=?, address=?, status=? where id=?")) {
            bind(st, name, phone, email, address, status);
            st.setInt(6, id);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    private void bind(PreparedStatement st, String name, String phone, String email,
                      String address, boolean status) throws SQLException {
        st.setString(1, name);
        setNullable(st, 2, phone);
        setNullable(st, 3, email);
        setNullable(st, 4, address);
        st.setBoolean(5, status);
    }

    @Override
    public boolean setStatus(int id, boolean status) {
        return update("update suppliers set status=? where id=?", status, id);
    }

    @Override
    public boolean delete(int id) {
        return update("delete from suppliers where id=?", id);
    }

    private boolean update(String sql, Object... params) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) st.setObject(i + 1, params[i]);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    private static void setNullable(PreparedStatement st, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) st.setNull(index, Types.VARCHAR);
        else st.setString(index, value.trim());
    }

    private static void log(SQLException ex) {
        System.getLogger(SupplierImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
